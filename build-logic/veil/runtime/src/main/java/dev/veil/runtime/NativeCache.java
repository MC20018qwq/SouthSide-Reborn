package dev.veil.runtime;

import java.io.IOException;
import java.nio.channels.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;

/** A live lease protects loaded DLLs. Next launch reclaims abandoned sessions. */
public final class NativeCache {
    private NativeCache() {}
    // Keep both objects strongly reachable. The OS releases the lease on process exit.
    private static final List<FileChannel> CHANNELS = new ArrayList<>();
    private static final List<FileLock> LEASES = new ArrayList<>();
    public static synchronized Path extract(byte[] bytes, String filename) throws IOException {
        return extractBundle(Map.of(filename, bytes), filename);
    }
    public static synchronized Path extractBundle(Map<String, byte[]> libraries, String main) throws IOException {
        Path root = Path.of(System.getProperty("java.io.tmpdir"), "veil-native-cache-v1");
        Files.createDirectories(root);
        try (FileChannel coordinator = FileChannel.open(root.resolve(".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock ignored = acquire(coordinator)) {
            clean(root);
            String hash;
            try { hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(libraries.get(main))).substring(0, 24); }
            catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
            Path session = Files.createTempDirectory(root, "session-" + hash + "-");
            FileChannel channel = FileChannel.open(session.resolve("lease"), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            FileLock lease = channel.lock();
            try {
                for (var entry : libraries.entrySet()) {
                    String filename = entry.getKey();
                    if (!filename.matches("[A-Za-z0-9_.-]+")) throw new IOException("Invalid native filename: " + filename);
                    Files.write(session.resolve(filename), entry.getValue(), StandardOpenOption.CREATE_NEW);
                }
                CHANNELS.add(channel); LEASES.add(lease);
                return session.resolve(main);
            } catch (Throwable error) {
                lease.release(); channel.close(); removeFiles(session); throw error;
            }
        }
    }
    private static FileLock acquire(FileChannel channel) throws IOException {
        // Separate class loaders may load this helper concurrently in one JVM.
        for (;;) {
            try { FileLock lock = channel.tryLock(); if (lock != null) return lock; }
            catch (OverlappingFileLockException busy) { /* A sibling loader owns it. */ }
            try { Thread.sleep(20); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException("Interrupted acquiring native cache lock", e); }
        }
    }
    private static void clean(Path root) throws IOException {
        try (DirectoryStream<Path> sessions = Files.newDirectoryStream(root, "session-*")) {
            for (Path session : sessions) {
                if (!Files.isDirectory(session, LinkOption.NOFOLLOW_LINKS)) continue;
                Path leasePath = session.resolve("lease");
                // No recursive traversal: cache contents and symlinks are never followed.
                if (Files.isSymbolicLink(leasePath)) continue;
                try (FileChannel channel = FileChannel.open(leasePath, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                    FileLock lock;
                    try { lock = channel.tryLock(); } catch (OverlappingFileLockException busy) { continue; }
                    if (lock == null) continue;
                    try (lock) {
                        try (DirectoryStream<Path> files = Files.newDirectoryStream(session)) {
                            for (Path file : files) if (!file.equals(leasePath) && !Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS)) Files.deleteIfExists(file);
                        }
                    }
                } catch (IOException busyOrDenied) { continue; }
                // Must close the lease handle before deleting it on Windows.
                try { Files.deleteIfExists(leasePath); Files.deleteIfExists(session); }
                catch (IOException busyOrDenied) { /* Retry on a subsequent launch. */ }
            }
        }
    }
    private static void removeFiles(Path directory) throws IOException {
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory)) {
            for (Path file : files) if (!Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS)) Files.deleteIfExists(file);
        }
        Files.deleteIfExists(directory);
    }
}
