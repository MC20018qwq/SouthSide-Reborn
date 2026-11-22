package dev.southside.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.HexFormat;
import java.util.zip.GZIPInputStream;

/** PostgreSQL is the authoritative shared cache and durable generation queue. */
final class SkinStore {
    private final AccountStore accounts;
    record Source(String id, int mode, String url, int attempts) { }
    SkinStore(AccountStore accounts) { this.accounts = accounts; }

    SignedSkin get(String id, int mode) throws SQLException {
        try (Connection db = accounts.connection(); PreparedStatement query = db.prepareStatement("SELECT value, signature FROM skin_cache WHERE skin_id=? AND skin_mode=?")) {
            query.setString(1, id); query.setInt(2, mode);
            try (ResultSet result = query.executeQuery()) {
                if (!result.next()) return null;
                return new SignedSkin(result.getString(1), result.getString(2), mode);
            }
        }
    }

    boolean knownSource(String id, int mode) throws SQLException {
        try (Connection db = accounts.connection(); PreparedStatement query = db.prepareStatement("SELECT 1 FROM skin_sources WHERE skin_id=? AND skin_mode=?")) {
            query.setString(1, id); query.setInt(2, mode);
            try (ResultSet result = query.executeQuery()) { return result.next(); }
        }
    }

    void report(String id, int mode, String url, long account) throws SQLException {
        long now = System.currentTimeMillis();
        try (Connection db = accounts.connection(); PreparedStatement insert = db.prepareStatement("""
                INSERT INTO skin_sources(skin_id,skin_mode,source_url,reported_by,first_seen,last_seen,next_attempt)
                VALUES (?,?,?,?,?,?,?) ON CONFLICT(skin_id,skin_mode) DO UPDATE SET last_seen=EXCLUDED.last_seen
                """)) {
            insert.setString(1, id); insert.setInt(2, mode); insert.setString(3, url); insert.setLong(4, account);
            insert.setLong(5, now); insert.setLong(6, now); insert.setLong(7, now); insert.executeUpdate();
        }
    }

    Source claim() throws SQLException {
        try (Connection db = accounts.connection()) {
            db.setAutoCommit(false);
            try (PreparedStatement query = db.prepareStatement("""
                    SELECT s.skin_id,s.skin_mode,s.source_url,s.attempts FROM skin_sources s
                    WHERE s.next_attempt<=? AND NOT EXISTS
                    (SELECT 1 FROM skin_cache c WHERE c.skin_id=s.skin_id AND c.skin_mode=s.skin_mode)
                    ORDER BY s.attempts,s.first_seen LIMIT 1 FOR UPDATE OF s SKIP LOCKED
                    """)) {
                query.setLong(1, System.currentTimeMillis());
                Source source;
                try (ResultSet result = query.executeQuery()) {
                    if (!result.next()) { db.commit(); return null; }
                    source = new Source(result.getString(1), result.getInt(2), result.getString(3), result.getInt(4) + 1);
                }
                try (PreparedStatement lease = db.prepareStatement("UPDATE skin_sources SET next_attempt=?,attempts=attempts+1 WHERE skin_id=? AND skin_mode=?")) {
                    lease.setLong(1, System.currentTimeMillis() + 300000);
                    lease.setString(2, source.id()); lease.setInt(3, source.mode()); lease.executeUpdate();
                }
                db.commit();
                return source;
            } catch (SQLException failure) { db.rollback(); throw failure; }
        }
    }

    void complete(Source source, SignedSkin skin) throws SQLException {
        try (Connection db = accounts.connection()) {
            db.setAutoCommit(false);
            try {
                try (PreparedStatement insert = db.prepareStatement("INSERT INTO skin_cache VALUES (?,?,?,?,?) ON CONFLICT(skin_id,skin_mode) DO NOTHING")) {
                    insert.setString(1, source.id()); insert.setInt(2, skin.mode()); insert.setString(3, skin.value());
                    insert.setString(4, skin.signature()); insert.setLong(5, System.currentTimeMillis()); insert.executeUpdate();
                }
                try (PreparedStatement update = db.prepareStatement("UPDATE skin_sources SET next_attempt=?,last_error=NULL WHERE skin_id=? AND skin_mode=?")) {
                    update.setLong(1, Long.MAX_VALUE); update.setString(2, source.id()); update.setInt(3, source.mode()); update.executeUpdate();
                }
                db.commit();
            } catch (SQLException failure) { db.rollback(); throw failure; }
        }
    }

    void retry(Source source, long retryAt, String reason) throws SQLException {
        try (Connection db = accounts.connection(); PreparedStatement update = db.prepareStatement("UPDATE skin_sources SET next_attempt=?,last_error=? WHERE skin_id=? AND skin_mode=?")) {
            update.setLong(1, retryAt); update.setString(2, reason.length() > 255 ? reason.substring(0, 255) : reason);
            update.setString(3, source.id()); update.setInt(4, source.mode()); update.executeUpdate();
        }
    }

    void importBundled() throws Exception {
        String resource = "/skins/skin-cache.jsonl.gz";
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = SkinStore.class.getResourceAsStream(resource)) {
            if (input == null) throw new IOException("Bundled server skin seed is missing");
            byte[] buffer = new byte[65536];
            for (int size; (size = input.read(buffer)) != -1;) digest.update(buffer, 0, size);
        }
        String hash = HexFormat.of().formatHex(digest.digest());
        try (Connection db = accounts.connection()) {
            db.setAutoCommit(false);
            try {
                // Serialize first-time imports when several service instances start together.
                try (Statement lock = db.createStatement()) { lock.execute("SELECT pg_advisory_xact_lock(1397703508,1397442894)"); }
                try (PreparedStatement check = db.prepareStatement("SELECT 1 FROM skin_imports WHERE digest=?")) {
                    check.setString(1, hash);
                    try (ResultSet existing = check.executeQuery()) { if (existing.next()) { db.commit(); return; } }
                }
                int rows = 0;
                try (InputStream input = SkinStore.class.getResourceAsStream(resource);
                     var reader = new BufferedReader(new InputStreamReader(new GZIPInputStream(input), StandardCharsets.UTF_8));
                     PreparedStatement insert = db.prepareStatement("INSERT INTO skin_cache VALUES (?,?,?,?,?) ON CONFLICT(skin_id,skin_mode) DO NOTHING")) {
                    for (String line; (line = reader.readLine()) != null;) {
                        JsonObject object = JsonParser.parseString(line).getAsJsonObject();
                        String id = object.get("skinId").getAsString();
                        if (!id.matches("[A-Za-z0-9_-]{1,64}")) throw new IOException("Invalid seed identifier");
                        SignedSkin skin = SignedSkin.read(object);
                        insert.setString(1, id); insert.setInt(2, skin.mode()); insert.setString(3, skin.value());
                        insert.setString(4, skin.signature()); insert.setLong(5, System.currentTimeMillis()); insert.addBatch();
                        if (++rows % 256 == 0) insert.executeBatch();
                    }
                    if (rows % 256 != 0) insert.executeBatch();
                }
                try (PreparedStatement finish = db.prepareStatement("INSERT INTO skin_imports VALUES (?,?,?)")) {
                    finish.setString(1, hash); finish.setInt(2, rows); finish.setLong(3, System.currentTimeMillis()); finish.executeUpdate();
                }
                db.commit();
                System.getLogger(SkinStore.class.getName()).log(System.Logger.Level.INFO, "Imported {0} bundled skin rows into PostgreSQL", rows);
            } catch (Exception failure) { db.rollback(); throw failure; }
        }
    }
}
