package dev.southside.server;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.flywaydb.core.Flyway;

final class AccountStore implements AutoCloseable {
    // Set false to accept any registration card and grant permanent access.
    private static final boolean VALIDATE_REGISTRATION_CARD = true;
    private static final int ITERATIONS = 210000;
    private static final long DAY = 86400000L;
    private final HikariDataSource pool;
    private final byte[] dummySalt = NativeProtocol.randomBytes(16);
    record Account(long id, String username, boolean enabled, Long expiresAt) {}
    private record Stored(Account account, byte[] salt, byte[] verifier, int iterations, String hardware) {}

    AccountStore(ServerConfig config) {
        HikariConfig settings = new HikariConfig();
        settings.setJdbcUrl(config.databaseUrl()); settings.setUsername(config.databaseUser()); settings.setPassword(config.databasePassword());
        settings.setMaximumPoolSize(config.poolSize()); settings.setMinimumIdle(1);
        settings.setConnectionTimeout(10000); settings.setValidationTimeout(3000);
        settings.setPoolName("southside-postgresql");
        pool = new HikariDataSource(settings);
        try { Flyway.configure().dataSource(pool).locations("classpath:db/migration").load().migrate(); }
        catch (RuntimeException failure) { pool.close(); throw failure; }
    }
    Connection connection() throws SQLException { return pool.getConnection(); }

    static void validateUsername(String username) {
        if (username.isEmpty() || username.codePoints().anyMatch(c -> Character.isWhitespace(c) || Character.isISOControl(c))
                || username.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 255)
            throw new ProtocolException("Username must contain 1-255 UTF-8 bytes without whitespace or control characters.");
    }
    private static byte[] verifier(String digest, byte[] salt, int iterations) {
        char[] chars = digest.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, 256);
        Arrays.fill(chars, (char) 0);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException failure) { throw new IllegalStateException(failure); }
        finally { spec.clearPassword(); }
    }
    private static Stored read(ResultSet row) throws SQLException {
        return new Stored(new Account(row.getLong("id"), row.getString("username"), row.getBoolean("enabled"),
            row.getObject("expires_at", Long.class)), row.getBytes("password_salt"), row.getBytes("password_verifier"),
            row.getInt("password_iterations"), row.getString("hardware"));
    }
    private Stored find(Connection db, String username, boolean lock) throws SQLException {
        try (PreparedStatement statement = db.prepareStatement("SELECT * FROM accounts WHERE username=?" + (lock ? " FOR UPDATE" : ""))) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? read(result) : null; }
        }
    }
    Account authenticate(NativeProtocol.Credentials credentials) throws SQLException {
        validateUsername(credentials.username());
        if (credentials.type() == 4) return register(credentials);
        Stored known;
        try (Connection db = pool.getConnection()) { known = find(db, credentials.username(), false); }
        byte[] actual = verifier(credentials.passwordDigest(), known == null ? dummySalt : known.salt(), known == null ? ITERATIONS : known.iterations());
        boolean correct = known != null && MessageDigest.isEqual(actual, known.verifier());
        Arrays.fill(actual, (byte) 0);
        if (!correct) throw new ProtocolException("Invalid username or password.");
        try (Connection db = pool.getConnection()) {
            db.setAutoCommit(false);
            try {
                Stored current = find(db, credentials.username(), true);
                if (current == null || !MessageDigest.isEqual(known.verifier(), current.verifier())) throw new ProtocolException("Account changed. Please sign in again.");
                if (!current.account().enabled()) throw new ProtocolException("Account is disabled.");
                if (current.hardware() != null && !NativeProtocol.equal(current.hardware(), credentials.hardware()))
                    throw new ProtocolException("Hardware identifier does not match this account.");
                long now = System.currentTimeMillis();
                Long expiry = current.account().expiresAt();
                if (credentials.type() == 5) {
                    Integer days = consumeCard(db, credentials.card(), current.account().id(), now);
                    expiry = days == null || expiry == null ? null : Math.addExact(Math.max(now, expiry), Math.multiplyExact(days.longValue(), DAY));
                } else if (expiry != null && expiry <= now) throw new ProtocolException("Account has expired. Please top up.");
                try (PreparedStatement update = db.prepareStatement("UPDATE accounts SET hardware=?, expires_at=? WHERE id=?")) {
                    update.setString(1, credentials.hardware()); update.setObject(2, expiry, Types.BIGINT); update.setLong(3, current.account().id()); update.executeUpdate();
                }
                db.commit();
                return new Account(current.account().id(), current.account().username(), true, expiry);
            } catch (RuntimeException | SQLException failure) { db.rollback(); throw failure; }
        }
    }
    private Account register(NativeProtocol.Credentials credentials) throws SQLException {
        byte[] salt = NativeProtocol.randomBytes(16), hash = verifier(credentials.passwordDigest(), salt, ITERATIONS);
        try (Connection db = pool.getConnection()) {
            db.setAutoCommit(false);
            try {
                long now = System.currentTimeMillis();
                long id = insert(db, credentials.username(), salt, hash, credentials.hardware(), now, null);
                Integer days = VALIDATE_REGISTRATION_CARD ? consumeCard(db, credentials.card(), id, now) : null;
                Long expiry = days == null ? null : Math.addExact(now, Math.multiplyExact(days.longValue(), DAY));
                try (PreparedStatement update = db.prepareStatement("UPDATE accounts SET expires_at=? WHERE id=?")) {
                    update.setObject(1, expiry, Types.BIGINT); update.setLong(2, id); update.executeUpdate();
                }
                db.commit(); return new Account(id, credentials.username(), true, expiry);
            } catch (SQLException failure) {
                db.rollback();
                if ("23505".equals(failure.getSQLState())) throw new ProtocolException("Username is already registered.");
                throw failure;
            } catch (RuntimeException failure) { db.rollback(); throw failure; }
        } finally { Arrays.fill(hash, (byte) 0); }
    }
    private static long insert(Connection db, String username, byte[] salt, byte[] hash, String hardware, long now, Long expiry) throws SQLException {
        try (PreparedStatement statement = db.prepareStatement("INSERT INTO accounts(username,password_salt,password_verifier,password_iterations,hardware,created_at,expires_at) VALUES(?,?,?,?,?,?,?) RETURNING id")) {
            statement.setString(1, username); statement.setBytes(2, salt); statement.setBytes(3, hash); statement.setInt(4, ITERATIONS);
            statement.setString(5, hardware); statement.setLong(6, now); statement.setObject(7, expiry, Types.BIGINT);
            try (ResultSet result = statement.executeQuery()) { result.next(); return result.getLong(1); }
        }
    }
    private static Integer consumeCard(Connection db, String card, long user, long now) throws SQLException {
        if (card.isEmpty()) throw new ProtocolException("Activation card is required.");
        try (PreparedStatement statement = db.prepareStatement("UPDATE activation_cards SET used_by=?, redeemed_at=? WHERE digest=? AND used_by IS NULL RETURNING duration_days")) {
            statement.setLong(1, user); statement.setLong(2, now); statement.setString(3, NativeProtocol.sha256(card));
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new ProtocolException("Invalid or already redeemed activation card.");
                return result.getObject(1, Integer.class);
            }
        }
    }
    Account current(long id, String hardware) throws SQLException {
        try (Connection db = pool.getConnection(); PreparedStatement statement = db.prepareStatement("SELECT * FROM accounts WHERE id=?")) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new ProtocolException("Account is unavailable.");
                Stored current = read(result);
                if (!current.account().enabled()) throw new ProtocolException("Account is disabled.");
                if (current.account().expiresAt() != null && current.account().expiresAt() <= System.currentTimeMillis()) throw new ProtocolException("Account has expired.");
                if (!hardware.equals(current.hardware())) throw new ProtocolException("Hardware binding changed. Please sign in again.");
                return current.account();
            }
        }
    }
    boolean rememberRequest(String digest) throws SQLException {
        try (Connection db = pool.getConnection(); PreparedStatement statement = db.prepareStatement("INSERT INTO request_replays(digest,expires_at) VALUES(?,?) ON CONFLICT DO NOTHING")) {
            statement.setString(1, digest); statement.setLong(2, System.currentTimeMillis() + 600000); return statement.executeUpdate() == 1;
        }
    }
    void cleanExpiredRequests() throws SQLException {
        try (Connection db = pool.getConnection(); PreparedStatement statement = db.prepareStatement("DELETE FROM request_replays WHERE expires_at < ?")) {
            statement.setLong(1, System.currentTimeMillis()); statement.executeUpdate();
        }
    }
    void createUser(String username, char[] password, Integer days) throws SQLException {
        validateUsername(username);
        if (password.length == 0) throw new ProtocolException("Password cannot be empty.");
        String raw = new String(password);
        if (raw.indexOf(0) >= 0 || raw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 255) throw new ProtocolException("Password exceeds the native input size.");
        byte[] salt = NativeProtocol.randomBytes(16), hash = verifier(NativeProtocol.sha256(raw), salt, ITERATIONS);
        try (Connection db = pool.getConnection()) {
            long now = System.currentTimeMillis();
            insert(db, username, salt, hash, null, now, days == null ? null : now + days.longValue() * DAY);
        } catch (SQLException failure) {
            if ("23505".equals(failure.getSQLState())) throw new ProtocolException("Username is already registered.");
            throw failure;
        } finally { Arrays.fill(hash, (byte) 0); Arrays.fill(password, (char) 0); }
    }
    List<String> issueCards(Integer days, int count) throws SQLException {
        List<String> cards = new ArrayList<>();
        try (Connection db = pool.getConnection()) {
            db.setAutoCommit(false);
            try (PreparedStatement statement = db.prepareStatement("INSERT INTO activation_cards(digest,duration_days,created_at) VALUES(?,?,?)")) {
                for (int i = 0; i < count; i++) {
                    String card = "SS-" + HexFormat.of().withUpperCase().formatHex(NativeProtocol.randomBytes(16));
                    statement.setString(1, NativeProtocol.sha256(card)); statement.setObject(2, days, Types.INTEGER); statement.setLong(3, System.currentTimeMillis()); statement.addBatch();
                    cards.add(card);
                }
                statement.executeBatch(); db.commit();
            } catch (SQLException failure) { db.rollback(); throw failure; }
        }
        return cards;
    }
    List<String> users() throws SQLException {
        List<String> result = new ArrayList<>();
        try (Connection db = pool.getConnection(); PreparedStatement statement = db.prepareStatement("SELECT id,username,enabled,expires_at,hardware IS NOT NULL AS bound FROM accounts ORDER BY id"); ResultSet rows = statement.executeQuery()) {
            while (rows.next()) result.add(rows.getLong(1) + "\t" + rows.getString(2) + "\t" + rows.getBoolean(3) + "\t" + rows.getObject(4) + "\t" + rows.getBoolean(5));
        }
        return result;
    }
    void manage(String username, String action) throws SQLException {
        String change = switch (action) { case "enable" -> "enabled=TRUE"; case "disable" -> "enabled=FALSE"; case "reset-hwid" -> "hardware=NULL"; default -> throw new IllegalArgumentException("Unknown account action"); };
        try (Connection db = pool.getConnection(); PreparedStatement statement = db.prepareStatement("UPDATE accounts SET " + change + " WHERE username=?")) {
            statement.setString(1, username);
            if (statement.executeUpdate() != 1) throw new ProtocolException("Account does not exist.");
        }
    }
    @Override public void close() { pool.close(); }
}
