package dev.southside.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** JDK transport and JNI boundary. Widgets, credentials and authentication live in the DLL. */
public final class NativeWebsocketClient extends WebsocketClient {
    static { loadNativeLibrary(); }
    private static final Logger LOG = LogManager.getLogger(NativeWebsocketClient.class);
    private static final int PING_SECONDS = 3;
    // Allow several missed heartbeats before treating a quiet transport as lost.
    private static final int HEALTH_CHECK_SECONDS = 30;
    private static final int MAX_RETRY_SECONDS = 30;
    private final AtomicBoolean windowOpen = new AtomicBoolean();
    private final HttpClient publicHttp = HttpClient.newHttpClient();
    private HttpClient privateHttp;
    private final ScheduledExecutorService maintenance = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "Southside IRC connection");
        thread.setDaemon(true);
        return thread;
    });
    private final Object receiveLock = new Object();
    private final Object transportLock = new Object();
    private volatile long nativeHandle = create0();
    private volatile WebSocket socket;
    private Listener activeListener;
    private CompletableFuture<WebSocket> pendingSend = CompletableFuture.completedFuture(null);
    private volatile WebsocketState transportState = WebsocketState.DISCONNECTED;
    private volatile boolean keepConnected;
    private long lastReceived;
    // Only the maintenance thread updates retry state.
    private boolean reconnecting;
    private long retryAt;
    private int retrySeconds = PING_SECONDS;

    private native long create0();
    private native boolean showLogin0(long handle);
    private native boolean reconnect0(long handle);
    private native void onOpen0(long handle);
    private native void receive0(long handle, String packet);
    private native void disconnected0(long handle, boolean revokeAccess);
    private native boolean authenticated0(long handle);
    private native boolean access0(long handle, int capability);
    private native boolean renewAccess0(long handle);
    private native void release0(long handle);
    private native boolean chat0(long handle, byte[] message);
    private native boolean presence0(long handle, String uuid, boolean enabled);
    private native boolean cloud0(long handle, String request);

    public boolean requestCloud(String request) {
        return request != null && request.length() <= 2048 && isConnected() && cloud0(nativeHandle, request);
    }

    private static NativeWebsocketClient authenticatedConnection;

    public static synchronized boolean initializeLogin() {
        if (authenticatedConnection != null) {
            return WebsocketClient.getInstance() == authenticatedConnection && authenticatedConnection.hasAccess(7);
        }
        NativeWebsocketClient connection = new NativeWebsocketClient();
        WebsocketClient.install(connection);
        boolean completed = false;
        try {
            if (!connection.showLogin() || !connection.hasAccess(7)) return false;
            authenticatedConnection = connection;
            Runtime.getRuntime().addShutdownHook(new Thread(connection::disconnect, "Southside authentication shutdown"));
            completed = true;
            return true;
        } finally {
            if (!completed) connection.disconnect();
        }
    }

    /** Game initialization must reuse the native session opened before any game window. */
    public static synchronized void requireAuthenticated() {
        if (authenticatedConnection == null || WebsocketClient.getInstance() != authenticatedConnection
                || !authenticatedConnection.hasAccess(7)) {
            throw new IllegalStateException("Southside must authenticate before the game window is created");
        }
    }

    private boolean showLogin() {
        if (!windowOpen.compareAndSet(false, true)) throw new IllegalStateException("Login window is already open");
        try {
            if (keepConnected) throw new IllegalStateException("IRC connection is already managed");
            long handle = nativeHandle;
            if (handle == 0) throw new IllegalStateException("Native login connection is closed");
            if (!showLogin0(handle)) return false;
            synchronized (receiveLock) {
                if (nativeHandle != handle) return false;
                keepConnected = true;
                lastReceived = System.nanoTime();
                maintenance.scheduleWithFixedDelay(this::ping, PING_SECONDS, PING_SECONDS, TimeUnit.SECONDS);
                maintenance.scheduleWithFixedDelay(this::checkConnection, PING_SECONDS, 1, TimeUnit.SECONDS);
            }
            return true;
        } finally {
            windowOpen.set(false);
        }
    }

    /** Original i(): create a JDK client and wait for buildAsync().join(). */
    private void connectTransport(String endpoint) {
        URI uri = URI.create(endpoint);
        if (!"wss".equals(uri.getScheme()) || uri.getHost() == null) throw new IllegalArgumentException("Southside requires a WSS endpoint");
        WebSocket previous;
        Listener listener;
        synchronized (receiveLock) {
            synchronized (transportLock) {
                if (nativeHandle == 0) throw new IllegalStateException("Native login connection is closed");
                listener = new Listener(nativeHandle);
                activeListener = listener;
                previous = socket;
                socket = null;
                transportState = WebsocketState.CONNECTING;
            }
        }
        if (previous != null) previous.abort();
        try {
            httpClientFor(uri).newWebSocketBuilder().connectTimeout(Duration.ofSeconds(10))
                .buildAsync(uri, listener).join();
        } catch (RuntimeException failure) {
            synchronized (transportLock) {
                if (activeListener == listener && socket == null) {
                    activeListener = null;
                    transportState = WebsocketState.DISCONNECTED;
                }
            }
            throw failure;
        }
    }

    @Override public boolean hasAccess(int capability) {
        long handle = nativeHandle;
        return handle != 0 && access0(handle, capability);
    }

    @Override public WebsocketState getState() {
        long handle = nativeHandle;
        if (handle != 0 && transportState == WebsocketState.CONNECTED && authenticated0(handle))
            return WebsocketState.CONNECTED;
        return transportState == WebsocketState.CONNECTED ? WebsocketState.CONNECTING : transportState;
    }

    @Override public CompletableFuture<Void> connect() {
        if (isConnected()) return CompletableFuture.completedFuture(null);
        if (keepConnected) return CompletableFuture.failedFuture(new IllegalStateException("IRC is reconnecting in the background"));
        return CompletableFuture.runAsync(() -> {
            if (!showLogin()) throw new IllegalStateException("Native login was closed without authentication");
        });
    }

    @Override public void disconnect() {
        synchronized (receiveLock) {
            long handle;
            WebSocket value;
            synchronized (transportLock) {
                handle = nativeHandle;
                nativeHandle = 0;
                keepConnected = false;
                transportState = WebsocketState.DISCONNECTED;
                value = socket;
                socket = null;
                activeListener = null;
                pendingSend = CompletableFuture.completedFuture(null);
            }
            maintenance.shutdownNow();
            if (value != null) value.abort();
            shutdownHttpClients();
            if (handle != 0) release0(handle);
            ApplicationPackets.clear();
            dev.southside.bootstrap.CloudChannel.disconnected();
        }
    }

    private void ping() {
        WebSocket value = socket;
        if (value != null && !value.isOutputClosed() && !value.isInputClosed()) {
            value.sendPing(ByteBuffer.allocate(0)).exceptionally(failure -> null);
        }
    }

    private void checkConnection() {
        long handle;
        WebSocket value;
        synchronized (receiveLock) {
            handle = nativeHandle;
            if (handle == 0) return;
            value = socket;
            if (value != null) {
                long idleNanos = System.nanoTime() - lastReceived;
                String reason;
                if (value.isInputClosed() || value.isOutputClosed()) {
                    reason = "transport closed";
                } else if (idleNanos > TimeUnit.SECONDS.toNanos(HEALTH_CHECK_SECONDS)) {
                    reason = "no inbound traffic for " + TimeUnit.NANOSECONDS.toSeconds(idleNanos) + " seconds";
                } else {
                    try {
                        boolean renewed = renewAccess0(handle);
                        boolean authorized = authenticated0(handle);
                        if (renewed && authorized) return;
                        reason = authorized ? "access renewal could not be sent" : "signed access expired or revoked";
                    } catch (RuntimeException failure) {
                        reason = "access renewal failed (" + failure.getClass().getSimpleName() + ")";
                    }
                }
                if (clearSocket(value)) LOG.warn("IRC connection reset: {}.", reason);
            }
        }
        if (reconnecting && System.nanoTime() - retryAt < 0) return;
        if (!reconnecting) {
            reconnecting = true;
            LOG.info("IRC disconnected; reconnecting.");
        }
        boolean connected = false;
        try {
            connected = reconnect0(handle);
        } catch (RuntimeException failure) {
            LOG.warn("IRC reconnect failed: {}", failure.getMessage());
        }
        synchronized (receiveLock) {
            if (nativeHandle != handle) return;
            value = socket;
            if (connected && value != null && !value.isInputClosed() && !value.isOutputClosed()) {
                reconnecting = false;
                retrySeconds = PING_SECONDS;
                LOG.info("IRC reconnected and authenticated.");
                ApplicationPackets.syncPresence();
                return;
            }
            if (value != null) clearSocket(value);
        }
        retryAt = System.nanoTime() + TimeUnit.SECONDS.toNanos(retrySeconds);
        retrySeconds = Math.min(MAX_RETRY_SECONDS, retrySeconds * 2);
    }

    /** Serializes inbound callbacks with clearing their socket and resetting the native handshake. */
    private boolean clearSocket(WebSocket value) {
        return clearSocket(value, false);
    }

    private boolean clearSocket(WebSocket value, boolean revokeAccess) {
        synchronized (receiveLock) {
            long handle;
            synchronized (transportLock) {
                handle = nativeHandle;
                if (handle == 0 || socket != value) return false;
                socket = null;
                activeListener = null;
                transportState = WebsocketState.DISCONNECTED;
                pendingSend = CompletableFuture.completedFuture(null);
            }
            value.abort();
            disconnected0(handle, revokeAccess);
            ApplicationPackets.clear();
            dev.southside.bootstrap.CloudChannel.disconnected();
            return true;
        }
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
        return isConnected() && message != null && chat0(nativeHandle, message.getBytes(StandardCharsets.UTF_8));
    }
    @Override public boolean updateLocalPresence(String uuid, boolean enabled) {
        return isConnected() && uuid != null && presence0(nativeHandle, uuid, enabled);
    }
    @Override public boolean clearLocalPresence() {
        return updateLocalPresence("", false);
    }

    /** Called by the native dispatcher with a UTF-8 payload from the authenticated session. */
    private void receiveApplicationPacket(int type, byte[] payload) {
        String text = new String(payload, StandardCharsets.UTF_8);
        if (type == 31) dev.southside.bootstrap.CloudChannel.receive(text);
        else if (type == 20 || type == 21 || type == 22) ApplicationPackets.receive(type, text);
    }

    private final class Listener implements WebSocket.Listener {
        private final long handle;
        private final StringBuilder fragments = new StringBuilder();
        Listener(long handle) { this.handle = handle; }
        @Override public void onOpen(WebSocket value) {
            synchronized (receiveLock) {
                synchronized (transportLock) {
                    if (nativeHandle != handle || activeListener != this) { value.abort(); return; }
                    lastReceived = System.nanoTime();
                    socket = value;
                    pendingSend = CompletableFuture.completedFuture(value);
                    transportState = WebsocketState.CONNECTED;
                }
                onOpen0(handle);
                value.request(1);
            }
        }
        @Override public CompletionStage<?> onText(WebSocket value, CharSequence text, boolean last) {
            synchronized (receiveLock) {
                if (socket != value) return null;
                lastReceived = System.nanoTime();
                fragments.append(text);
                if (last) {
                    receive0(handle, fragments.toString());
                    fragments.setLength(0);
                }
                value.request(1);
            }
            return null;
        }
        @Override public CompletionStage<?> onPing(WebSocket value, ByteBuffer message) {
            synchronized (receiveLock) {
                if (socket != value) return null;
                lastReceived = System.nanoTime();
                // JDK WebSocket sends the Pong automatically; keep receiving callbacks.
                value.request(1);
            }
            return null;
        }
        @Override public CompletionStage<?> onPong(WebSocket value, ByteBuffer message) {
            synchronized (receiveLock) {
                if (socket != value) return null;
                lastReceived = System.nanoTime();
                value.request(1);
            }
            return null;
        }
        @Override public void onError(WebSocket value, Throwable error) {
            if (clearSocket(value)) LOG.warn("IRC transport error ({}); reconnecting.", error.getClass().getSimpleName());
        }
        @Override public CompletionStage<?> onClose(WebSocket value, int code, String reason) {
            // The auth server uses 1008 when it rejects or expires a session.
            if (clearSocket(value, code == 1008)) LOG.info("IRC connection closed by peer (code {}).", code);
            return null;
        }
    }

    private synchronized HttpClient httpClientFor(URI endpoint) {
        String host = endpoint.getHost();
        if (host.indexOf(':') < 0 && !host.matches("[0-9.]+")) return publicHttp;
        if (privateHttp == null) privateHttp = createPrivateHttpClient();
        return privateHttp;
    }

    private synchronized void shutdownHttpClients() {
        publicHttp.shutdownNow();
        if (privateHttp != null) privateHttp.shutdownNow();
    }

    private static HttpClient createPrivateHttpClient() {
        // Keep private CA trust scoped to IP-based deployments. HTTPS identity checks still apply.
        try (InputStream input = NativeWebsocketClient.class.getResourceAsStream("auth-ca.pem")) {
            if (input == null) throw new IOException("Missing Southside authentication CA");
            KeyStore trust = KeyStore.getInstance("PKCS12");
            trust.load(null, null);
            trust.setCertificateEntry("southside-auth", CertificateFactory.getInstance("X.509").generateCertificate(input));
            TrustManagerFactory trustManagers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagers.init(trust);
            SSLContext tls = SSLContext.getInstance("TLS");
            tls.init(null, trustManagers.getTrustManagers(), null);
            return HttpClient.newBuilder().sslContext(tls).build();
        } catch (IOException | GeneralSecurityException failure) {
            throw new IllegalStateException("Could not load the Southside authentication CA", failure);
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
