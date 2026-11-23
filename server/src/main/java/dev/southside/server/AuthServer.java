package dev.southside.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.java_websocket.WebSocket;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.exceptions.WebsocketNotConnectedException;
import org.java_websocket.extensions.DefaultExtension;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

/** Bounded WebSocket decoding with ordered, off-selector authentication work. */
final class AuthServer extends WebSocketServer implements AutoCloseable {
    private static final System.Logger LOG = System.getLogger(AuthServer.class.getName());
    private final AccountStore store;
    private final ServerConfig config;
    private final IrcChannel irc = new IrcChannel();
    private final SkinService skins;
    private final AccessLeases accessLeases;
    private final CloudBundles cloudBundles;
    private final ConcurrentHashMap<WebSocket, Session> sessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Rate> attempts = new ConcurrentHashMap<>();
    private final ThreadPoolExecutor workers;
    private final ScheduledExecutorService maintenance = Executors.newSingleThreadScheduledExecutor();
    private final CountDownLatch startup = new CountDownLatch(1);
    private volatile Exception startupError;
    private final AtomicBoolean stopped = new AtomicBoolean();

    AuthServer(AccountStore store, ServerConfig config) throws Exception {
        super(new InetSocketAddress(config.host(), config.port()), Math.min(4, config.workers()),
            List.of(new Draft_6455(List.of(new DefaultExtension()), 65536)));
        this.store = store; this.config = config;
        accessLeases = new AccessLeases(config.accessKeyFile());
        skins = new SkinService(store);
        cloudBundles = new CloudBundles();
        workers = new ThreadPoolExecutor(config.workers(), config.workers(), 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(config.maxConnections()), Thread.ofPlatform().name("auth-worker-", 0).factory());
        setReuseAddr(true);
        setConnectionLostTimeout(30);
        setMaxPendingConnections(128);
    }

    void awaitStartup() throws InterruptedException {
        if (!startup.await(15, TimeUnit.SECONDS)) throw new IllegalStateException("WebSocket bind timed out");
        if (startupError != null) throw new IllegalStateException("WebSocket bind failed", startupError);
    }
    @Override public void onStart() {
        startup.countDown();
        maintenance.scheduleAtFixedRate(this::maintain, 30, 30, TimeUnit.SECONDS);
        LOG.log(System.Logger.Level.INFO, "Native auth listening on {0}:{1}/ws/secure", config.host(), config.port());
        LOG.log(System.Logger.Level.INFO, "Legacy client login allowed: {0}", config.allowLegacyLogin());
    }
    @Override public void onOpen(WebSocket socket, ClientHandshake request) {
        if (!"/ws/secure".equals(request.getResourceDescriptor())) { socket.close(1008, "Unknown WebSocket path"); return; }
        if (getConnections().size() > config.maxConnections()) { socket.close(1013, "Server is busy"); return; }
        InetAddress peer = socket.getRemoteSocketAddress().getAddress();
        String address = peer.getHostAddress();
        if (peer.isLoopbackAddress() && (config.reverseProxy() || config.cloudflareTunnel())) {
            // The local proxy must overwrite this header with its TCP peer address.
            String header = config.reverseProxy() ? "X-Forwarded-For" : "CF-Connecting-IP";
            address = numericAddress(request.getFieldValue(header));
            if (address == null) { socket.close(1008, "Invalid proxy client address"); return; }
        }
        if (attempts.size() >= 10000 && !attempts.containsKey(address)) { socket.close(1013, "Server is busy"); return; }
        sessions.put(socket, new Session(socket, address));
    }

    private static String numericAddress(String value) {
        // Accept one numeric address, never a hostname, scoped IPv6 address or forwarded list.
        if (value.length() > 45 || !(value.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")
                || value.indexOf(':') >= 0 && value.matches("[0-9A-Fa-f:.]+"))) return null;
        try { return InetAddress.getByName(value).getHostAddress(); }
        catch (UnknownHostException invalid) { return null; }
    }
    @Override public void onClose(WebSocket socket, int code, String reason, boolean remote) {
        Session session = sessions.remove(socket);
        if (session != null) {
            session.queue.clear();
            irc.leave(socket);
        }
    }
    @Override public void onError(WebSocket socket, Exception error) {
        if (socket == null && startup.getCount() != 0) { startupError = error; startup.countDown(); }
        LOG.log(System.Logger.Level.WARNING, "WebSocket error: {0}", error.getClass().getSimpleName());
    }
    @Override public void onMessage(WebSocket socket, String message) {
        Session session = sessions.get(socket);
        if (session == null) return;
        if (message.length() > 65536 || session.queued.incrementAndGet() > 32) { socket.close(1009, "Too many pending messages"); return; }
        session.queue.add(message);
        session.schedule();
    }
    private void maintain() {
        long now = System.currentTimeMillis();
        irc.expire(now);
        sessions.values().forEach(session -> {
            if (now >= session.deadline) session.socket.close(1008, "Session expired; reconnect");
        });
        attempts.entrySet().removeIf(entry -> now - entry.getValue().started > 600000);
        try { store.cleanExpiredRequests(); }
        catch (SQLException failure) { LOG.log(System.Logger.Level.WARNING, "Maintenance failed; SQL state {0}", failure.getSQLState()); }
    }
    private static final class Rate {
        volatile long started = System.currentTimeMillis();
        int count;
        synchronized boolean accept(int maximum, long interval) {
            long now = System.currentTimeMillis();
            if (now - started >= interval) { started = now; count = 0; }
            return ++count <= maximum;
        }
    }
    private enum Phase { NEW, CHALLENGE, PROFILE, AUTHENTICATED, REJECTED }
    private final class Session {
        final WebSocket socket;
        final String address;
        final ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
        final AtomicInteger queued = new AtomicInteger();
        final AtomicBoolean draining = new AtomicBoolean();
        final Rate messages = new Rate();
        final Rate skinMessages = new Rate();
        volatile long deadline = System.currentTimeMillis() + 65000;
        Phase phase = Phase.NEW;
        AccountStore.Account account;
        String hardware, token;
        long tokenExpiry;
        boolean versionAccepted;
        long lastLeaseIssued;
        boolean signedAccess;
        final Rate cloudRequests = new Rate();
        Session(WebSocket socket, String address) { this.socket = socket; this.address = address; }
        void schedule() {
            if (!draining.compareAndSet(false, true)) return;
            try { workers.execute(this::drain); }
            catch (java.util.concurrent.RejectedExecutionException rejected) {
                draining.set(false); queue.clear(); socket.close(1013, "Server is busy");
            }
        }
        void drain() {
            try {
                for (String message; socket.isOpen() && (message = queue.poll()) != null;) {
                    queued.decrementAndGet();
                    try {
                        if (phase == Phase.AUTHENTICATED) handleApplication(message);
                        else {
                            if (!messages.accept(120, 60000)) throw new ProtocolException("Too many requests.");
                            handleAuthentication(NativeProtocol.decode(message));
                        }
                    } catch (ProtocolException rejection) {
                        reject(rejection.getMessage());
                        LOG.log(System.Logger.Level.INFO, "Authentication request rejected: {0}", rejection.getMessage());
                    } catch (SQLException failure) {
                        reject("Authentication service temporarily unavailable.");
                        LOG.log(System.Logger.Level.ERROR, "Database request failed; SQL state {0}", failure.getSQLState());
                    } catch (RuntimeException failure) {
                        reject("Malformed or unsupported request.");
                        LOG.log(System.Logger.Level.WARNING, "Request processing failed: {0}", failure.getClass().getSimpleName());
                    }
                }
            } finally {
                draining.set(false);
                if (!queue.isEmpty() && socket.isOpen()) schedule();
            }
        }
        void handleApplication(String message) throws SQLException {
            if (System.currentTimeMillis() >= deadline) throw new ProtocolException("Session expired; reconnect.");
            JsonObject packet = NativeProtocol.decode(message);
            if (signedAccess && NativeProtocol.integer(packet, "t") != 25 && System.currentTimeMillis() - lastLeaseIssued >= 90000)
                throw new ProtocolException("Access lease expired; reconnect.");
            if (NativeProtocol.integer(packet, "t") == 30) {
                if (!signedAccess) throw new ProtocolException("Cloud loading requires signed login");
                if (!cloudRequests.accept(1200, 60000)) throw new ProtocolException("Cloud download rate exceeded");
                account = store.current(account.id(), hardware);
                try { send(Map.of("t", 31, "m", cloudBundles.handle(packet, accessLeases).toString())); }
                catch (ProtocolException invalid) { throw invalid; }
                catch (Exception failure) { throw new ProtocolException("Cloud release temporarily unavailable"); }
                return;
            }
            if (NativeProtocol.integer(packet, "t") == 23) {
                if (!skinMessages.accept(1200, 60000)) {
                    JsonObject error = new JsonObject();
                    error.addProperty("rid", NativeProtocol.text(packet, "rid", 36));
                    error.addProperty("status", "error"); error.addProperty("message", "Skin query rate exceeded");
                    send(Map.of("t", 24, "m", error.toString()));
                    return;
                }
                store.current(account.id(), hardware);
                skins.handle(socket, account.id(), packet);
                return;
            }
            if (!messages.accept(120, 60000)) {
                send(Map.of("t", 20, "m", "Too many requests."));
                return;
            }
            account = store.current(account.id(), hardware);
            if (NativeProtocol.integer(packet, "t") == 25) {
                if (!signedAccess) throw new ProtocolException("Signed access was not negotiated.");
                if (System.currentTimeMillis() - lastLeaseIssued < 5000) throw new ProtocolException("Access renewal is too frequent.");
                sendAccessLease(packet, 26);
                return;
            }
            try { irc.handle(socket, packet); }
            catch (ProtocolException invalid) { send(Map.of("t", 20, "m", invalid.getMessage())); }
            catch (JsonParseException invalid) { send(Map.of("t", 20, "m", "Malformed application request.")); }
        }
        void handleAuthentication(JsonObject packet) throws SQLException {
            long kind = NativeProtocol.integer(packet, "t");
            if (kind == 1 || kind == 4 || kind == 5) {
                require(Phase.NEW);
                if (!attempts.computeIfAbsent(address, ignored -> new Rate()).accept(20, 60000)) throw new ProtocolException("Too many authentication attempts. Please wait.");
                NativeProtocol.Credentials credentials = NativeProtocol.credentials(packet);
                if (!store.rememberRequest(credentials.replayKey())) throw new ProtocolException("Request was already processed.");
                account = store.authenticate(credentials);
                hardware = credentials.hardware(); token = NativeProtocol.randomToken();
                tokenExpiry = System.currentTimeMillis() + config.sessionMinutes() * 60000L;
                if (account.expiresAt() != null) tokenExpiry = Math.min(tokenExpiry, account.expiresAt());
                phase = Phase.CHALLENGE;
                send(NativeProtocol.profile(16, account, hardware, token, tokenExpiry));
            } else if (kind == 11) {
                require(Phase.CHALLENGE);
                if (!"9999".equals(NativeProtocol.text(packet, "v", 32))) throw new ProtocolException("Unsupported client version.");
                versionAccepted = true;
            } else if (kind == 2) {
                require(Phase.CHALLENGE);
                if (!versionAccepted) throw new ProtocolException("Client version is missing.");
                String user = NativeProtocol.text(packet, "u", 255), receivedToken = NativeProtocol.text(packet, "tk", 256);
                long timestamp = NativeProtocol.timestamp(packet);
                NativeProtocol.verify(packet, user + receivedToken + timestamp);
                if (!NativeProtocol.equal(account.username(), user) || !NativeProtocol.equal(token, receivedToken)) throw new ProtocolException("Invalid session confirmation.");
                account = store.current(account.id(), hardware);
                phase = Phase.PROFILE;
                send(NativeProtocol.profile(17, account, hardware, token, tokenExpiry));
            } else if (kind == 12) {
                require(Phase.PROFILE);
                if (!"crc_salt".equals(NativeProtocol.text(packet, "ct", 32))) throw new ProtocolException("Invalid completion request.");
                signedAccess = packet.has("cn");
                if (!signedAccess && !config.allowLegacyLogin())
                    throw new ProtocolException("This client version is no longer supported. Please update Southside.");
                account = store.current(account.id(), hardware);
                if (System.currentTimeMillis() >= tokenExpiry) throw new ProtocolException("Session expired.");
                phase = Phase.AUTHENTICATED; deadline = tokenExpiry;
                if (signedAccess) sendAccessLease(packet, 19);
                else send(Map.of("t", 19, "tk", NativeProtocol.token(hardware, account.username(), token)));
                irc.join(socket, account.username(), deadline);
                LOG.log(System.Logger.Level.INFO, "Native authentication completed; account id {0}", account.id());
            } else {
                throw new ProtocolException("Authentication is required.");
            }
        }
        void sendAccessLease(JsonObject packet, int type) {
            String nonce = NativeProtocol.text(packet, "cn", 64);
            Map<String, Object> response = new java.util.LinkedHashMap<>(accessLeases.issue(account, hardware, token, tokenExpiry, nonce));
            response.put("t", type);
            if (type == 19) response.put("tk", NativeProtocol.token(hardware, account.username(), token));
            lastLeaseIssued = System.currentTimeMillis();
            send(response);
        }
        void reject(String message) {
            boolean authenticated = phase == Phase.AUTHENTICATED;
            phase = Phase.REJECTED;
            if (authenticated) irc.leave(socket);
            send(Map.of("t", 20, "m", message));
            if (authenticated) socket.close(1008, "Session rejected");
        }
        void require(Phase expected) { if (phase != expected) throw new ProtocolException("Unexpected authentication sequence."); }
        void send(Map<String, Object> packet) {
            if (socket.isOpen()) {
                try { socket.send(NativeProtocol.encode(packet)); }
                catch (WebsocketNotConnectedException ignored) { /* Socket closed before send. */ }
            }
        }
    }
    @Override public void close() {
        if (!stopped.compareAndSet(false, true)) return;
        maintenance.shutdownNow();
        skins.close();
        try { stop(5000); } catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
        workers.shutdown();
        try { if (!workers.awaitTermination(10, TimeUnit.SECONDS)) workers.shutdownNow(); }
        catch (InterruptedException interrupted) { workers.shutdownNow(); Thread.currentThread().interrupt(); }
    }
}
