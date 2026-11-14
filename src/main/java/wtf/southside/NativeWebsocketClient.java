package wtf.southside;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicBoolean;

/** JDK transport and JNI boundary. Widgets, credentials and authentication live in the DLL. */
public final class NativeWebsocketClient extends WebsocketClient {
    static { loadNativeLibrary(); }
    private final AtomicBoolean windowOpen = new AtomicBoolean();
    private volatile long nativeHandle = create0();
    private final Object transportLock = new Object();
    private volatile WebSocket socket;
    private CompletableFuture<WebSocket> pendingSend = CompletableFuture.completedFuture(null);
    private volatile WebsocketState transportState = WebsocketState.DISCONNECTED;
    private volatile long lastReceived = System.currentTimeMillis();

    private native long create0();
    private native boolean showLogin0(long handle);
    private native void onOpen0(long handle);
    private native void receive0(long handle, String packet);
    private native void disconnected0(long handle);
    private native boolean authenticated0(long handle);
    private native void release0(long handle);
    private native void chat0(long handle, String message);
    private native void presence0(long handle, String uuid, boolean enabled);

    public static boolean initializeLogin() {
        NativeWebsocketClient connection = new NativeWebsocketClient();
        WebsocketClient.install(connection);
        return connection.showLogin();
    }

    private boolean showLogin() {
        if (!windowOpen.compareAndSet(false, true)) throw new IllegalStateException("Login window is already open");
        try {
            long handle = nativeHandle;
            if (handle == 0) throw new IllegalStateException("Native login connection is closed");
            return showLogin0(handle);
        } finally {
            windowOpen.set(false);
        }
    }

    /** Original i(): create a JDK client and wait for buildAsync().join(). */
    private void connectTransport(String endpoint) {
        WebSocket previous;
        long handle;
        synchronized (transportLock) {
            handle = nativeHandle;
            if (handle == 0) throw new IllegalStateException("Native login connection is closed");
            previous = socket;
            socket = null;
            transportState = WebsocketState.CONNECTING;
        }
        if (previous != null) previous.abort();
        try {
            HttpClient.newHttpClient().newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .buildAsync(URI.create(endpoint), new Listener(handle)).join();
        } catch (RuntimeException failure) {
            synchronized (transportLock) {
                if (nativeHandle == handle && socket == null) transportState = WebsocketState.DISCONNECTED;
            }
            throw failure;
        }
    }

    @Override public WebsocketState getState() {
        long handle = nativeHandle;
        if (handle != 0 && transportState == WebsocketState.CONNECTED && authenticated0(handle))
            return WebsocketState.CONNECTED;
        return transportState == WebsocketState.CONNECTED ? WebsocketState.CONNECTING : transportState;
    }

    @Override public CompletableFuture<Void> connect() {
        if (isConnected()) return CompletableFuture.completedFuture(null);
        return CompletableFuture.runAsync(() -> {
            if (!showLogin()) throw new IllegalStateException("Native login was closed without authentication");
        });
    }

    @Override public void disconnect() {
        long handle;
        WebSocket value;
        synchronized (transportLock) {
            handle = nativeHandle;
            nativeHandle = 0;
            transportState = WebsocketState.DISCONNECTED;
            value = socket;
            socket = null;
        }
        if (value != null) value.abort();
        if (handle != 0) release0(handle);
    }

    /** This JNI send callback must also work before authentication completes. */
    @Override public boolean sendServerMessage(String message) {
        synchronized (transportLock) {
            WebSocket value = socket;
            if (message == null || value == null || value.isOutputClosed() || pendingSend.isCompletedExceptionally()) return false;
            // The native handshake sends its version and challenge response back to back.
            pendingSend = pendingSend.thenCompose(ignored -> value.sendText(message, true));
            return true;
        }
    }
    @Override public boolean sendChatMessage(String message) {
        if (!isConnected() || message == null) return false;
        chat0(nativeHandle, message);
        return true;
    }
    @Override public boolean updateLocalPresence(String uuid, boolean enabled) {
        if (!isConnected() || uuid == null) return false;
        presence0(nativeHandle, uuid, enabled);
        return true;
    }
    @Override public boolean clearLocalPresence(String uuid) {
        return updateLocalPresence("", false);
    }

    private final class Listener implements WebSocket.Listener {
        private final long handle;
        private final StringBuilder fragments = new StringBuilder();
        Listener(long handle) { this.handle = handle; }
        @Override public void onOpen(WebSocket value) {
            synchronized (transportLock) {
                if (nativeHandle != handle || handle == 0) { value.abort(); return; }
                socket = value;
                pendingSend = CompletableFuture.completedFuture(value);
                transportState = WebsocketState.CONNECTED;
            }
            value.request(1);
            onOpen0(handle);
        }
        @Override public CompletionStage<?> onText(WebSocket value, CharSequence text, boolean last) {
            if (nativeHandle != handle || socket != value) return null;
            fragments.append(text);
            if (last) {
                receive0(handle, fragments.toString());
                fragments.setLength(0);
            }
            value.request(1);
            lastReceived = System.currentTimeMillis();
            return null;
        }
        @Override public CompletionStage<?> onPong(WebSocket value, ByteBuffer message) {
            if (nativeHandle != handle || socket != value) return null;
            lastReceived = System.currentTimeMillis();
            value.request(1);
            return null;
        }
        @Override public void onError(WebSocket value, Throwable error) {
            if (clearSocket(value)) System.err.println("连接错误：" + error.getMessage());
        }
        @Override public CompletionStage<?> onClose(WebSocket value, int code, String reason) {
            clearSocket(value);
            return null;
        }
        private boolean clearSocket(WebSocket value) {
            synchronized (transportLock) {
                if (nativeHandle != handle || socket != value) return false;
                socket = null;
                transportState = WebsocketState.DISCONNECTED;
            }
            disconnected0(handle);
            return true;
        }
    }

    private static void loadNativeLibrary() {
        String resource = "/native/windows-x86_64/southside_auth.dll";
        try (InputStream input = NativeWebsocketClient.class.getResourceAsStream(resource)) {
            if (input == null) throw new IOException("Missing bundled native login DLL: " + resource);
            Path directory = Files.createTempDirectory("southside-native-");
            Path library = directory.resolve("southside_auth.dll");
            directory.toFile().deleteOnExit();
            library.toFile().deleteOnExit();
            Files.copy(input, library, StandardCopyOption.REPLACE_EXISTING);
            System.load(library.toAbsolutePath().toString());
        } catch (IOException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }
}
