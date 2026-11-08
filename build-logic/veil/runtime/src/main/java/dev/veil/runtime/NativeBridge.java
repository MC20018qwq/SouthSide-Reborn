package dev.veil.runtime;
import java.io.*;
import java.nio.file.*;
import java.util.Locale;
import java.util.*;
public final class NativeBridge {
    static { load(); }
    private NativeBridge() {}
    public static native long dispatch(Object receiver, int selector, long a, long b, long c, long d);
    public static native long vm(Object receiver, int selector, long a, long b, long c, long d);
    private static native String text0(int token);
    public static native byte[] program0(int token,int page);
    private static final java.util.concurrent.ConcurrentHashMap<Integer,String> TEXT = new java.util.concurrent.ConcurrentHashMap<>();
    /** Canonical within this protected artifact; does not call String.intern(). */
    public static String text(int token) { return TEXT.computeIfAbsent(token,NativeBridge::text0); }
    // Filled with the actual dependency order by the transformer, then renamed with the runtime.
    private static String[] dependencies() { return new String[0]; }
    private static void load() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        os = os.contains("win") ? "windows" : os.contains("mac") ? "macos" : "linux";
        String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        arch = arch.equals("amd64") || arch.equals("x86_64") ? "x86_64" : arch.equals("aarch64") || arch.equals("arm64") ? "arm64" : arch;
        String file = os.equals("windows") ? "veil.dll" : os.equals("macos") ? "libveil.dylib" : "libveil.so";
        String resource = "/META-INF/veil/native/" + NativeBridge.class.getPackageName().replace('.', '/') + "/" + os + "-" + arch + "/" + file;
        try (InputStream input = NativeBridge.class.getResourceAsStream(resource)) {
            if (input == null) throw new UnsatisfiedLinkError("Missing Swift native library: " + resource);
            Map<String, byte[]> libraries = new LinkedHashMap<>();
            String directory = resource.substring(0, resource.lastIndexOf('/') + 1);
            for (String name : dependencies()) {
                try (InputStream dependency = NativeBridge.class.getResourceAsStream(directory + name)) {
                    if (dependency == null) throw new IOException("Missing native dependency: " + name);
                    libraries.put(name, dependency.readAllBytes());
                }
            }
            libraries.put(file, input.readAllBytes());
            Path library = NativeCache.extractBundle(libraries, file);
            for (String name : libraries.keySet()) if (!name.equals(file)) System.load(library.getParent().resolve(name).toAbsolutePath().toString());
            System.load(library.toAbsolutePath().toString());
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }
}
