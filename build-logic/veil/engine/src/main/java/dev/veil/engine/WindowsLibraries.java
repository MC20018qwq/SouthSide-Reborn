package dev.veil.engine;
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Collect application runtimes; Windows and the installed VC redistributable stay external. */
final class WindowsLibraries {
    static Map<String, byte[]> collect(Path library, Config config) throws IOException {
        List<Path> directories = new ArrayList<>();
        if (!config.swiftRuntimeDirectory.isBlank()) directories.add(Path.of(config.swiftRuntimeDirectory));
        Path compiler = Path.of(config.swiftCompiler).toAbsolutePath(); if (compiler.getParent() != null) directories.add(compiler.getParent());
        String path = System.getenv("PATH"); if (path != null) for (String p : path.split(java.io.File.pathSeparator)) if (!p.isBlank()) directories.add(Path.of(p.replace("\"", "")));
        LinkedHashMap<String, byte[]> result = new LinkedHashMap<>();
        visit(library, directories, new HashSet<>(), result);
        result.remove(library.getFileName().toString()); return result;
    }
    private static void visit(Path library, List<Path> directories, Set<String> visited, Map<String, byte[]> result) throws IOException {
        String filename = library.getFileName().toString(); if (!visited.add(filename.toLowerCase(Locale.ROOT))) return;
        byte[] bytes = Files.readAllBytes(library);
        for (String dependency : imports(bytes)) {
            // Windows API contracts are supplied by Windows itself.
            String lower = dependency.toLowerCase(Locale.ROOT);
            if (lower.startsWith("api-ms-") || lower.startsWith("ext-ms-")) continue;
            if (lower.endsWith(".dll") && (lower.startsWith("vcruntime") || lower.startsWith("msvcp")
                || lower.startsWith("msvcr") || lower.startsWith("concrt") || lower.startsWith("vccorlib"))) continue;
            Path found = null;
            for (Path directory : directories) { Path candidate = directory.resolve(dependency); if (Files.isRegularFile(candidate)) { found = candidate; break; } }
            if (found != null && !found.toAbsolutePath().toString().toLowerCase(Locale.ROOT).startsWith(System.getenv().getOrDefault("SystemRoot", "C:\\Windows").toLowerCase(Locale.ROOT) + "\\"))
                visit(found, directories, visited, result);
            else if (lower.startsWith("swift") || lower.startsWith("foundation") || lower.equals("dispatch.dll") || lower.equals("blocksruntime.dll"))
                throw new IOException("Missing Swift runtime dependency " + dependency + "; set veil.swiftRuntimeDirectory");
        }
        result.put(filename, bytes);
    }
    static List<String> imports(byte[] bytes) throws IOException {
        try {
            ByteBuffer b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            if (b.getShort(0) != 0x5a4d) throw new IOException("Not a PE library");
            int pe = b.getInt(0x3c); if (b.getInt(pe) != 0x4550) throw new IOException("Invalid PE signature");
            int count = Short.toUnsignedInt(b.getShort(pe + 6)); int optionalSize = Short.toUnsignedInt(b.getShort(pe + 20)); int optional = pe + 24;
            int magic = Short.toUnsignedInt(b.getShort(optional)); if (magic != 0x20b && magic != 0x10b) throw new IOException("Unknown PE optional header");
            int directories = optional + (magic == 0x20b ? 112 : 96); int rva = b.getInt(directories + 8);
            if (rva == 0) return List.of();
            int sections = optional + optionalSize; int descriptor = offset(b, sections, count, rva); List<String> names = new ArrayList<>();
            for (int i = 0; i < 4096; i++, descriptor += 20) {
                int name = b.getInt(descriptor + 12); if (name == 0) return names;
                int start = offset(b, sections, count, name), end = start;
                while (end < bytes.length && end - start < 260 && bytes[end] != 0) end++;
                if (end == bytes.length || end - start >= 260) throw new IOException("Invalid PE import name");
                names.add(new String(bytes,start,end-start,StandardCharsets.US_ASCII));
            }
            throw new IOException("Too many PE imports");
        } catch (IndexOutOfBoundsException e) { throw new IOException("Truncated PE library",e); }
    }
    private static int offset(ByteBuffer b, int table, int count, int rva) throws IOException {
        for (int i = 0; i < count; i++) { int s = table + i*40, start = b.getInt(s+12), size = Math.max(b.getInt(s+8),b.getInt(s+16)); if (rva >= start && rva-start < size) return b.getInt(s+20)+rva-start; }
        throw new IOException("PE RVA outside sections");
    }
}
