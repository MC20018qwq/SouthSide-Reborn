package dev.veil.engine;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

final class Hierarchy implements AutoCloseable {
    private final Map<String, ClassNode> nodes;
    private final URLClassLoader loader;
    Hierarchy(Map<String, ClassNode> nodes, List<String> classpath) throws Exception {
        this.nodes = new HashMap<>(nodes);
        URL[] urls = new URL[classpath.size()]; for (int i = 0; i < urls.length; i++) urls[i] = Path.of(classpath.get(i)).toUri().toURL();
        loader = new URLClassLoader(urls, ClassLoader.getPlatformClassLoader());
    }
    private ClassNode node(String name) {
        ClassNode cached = nodes.get(name); if (cached != null) return cached;
        try (InputStream input = loader.getResourceAsStream(name + ".class")) {
            if (input == null) throw new IllegalArgumentException("Cannot resolve frame type " + name + "; add its JAR to veil.classpath");
            ClassNode n = new ClassNode(); new ClassReader(input).accept(n, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES); nodes.put(name, n); return n;
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    private boolean assignable(String target, String source) {
        if (target.equals(source) || target.equals("java/lang/Object")) return true;
        if (source.startsWith("[")) {
            if (target.equals("java/lang/Cloneable") || target.equals("java/io/Serializable")) return true;
            if (!target.startsWith("[")) return false;
            String a = component(target), b = component(source);
            if (a.length() == 1 || b.length() == 1) return a.equals(b);
            return assignable(a, b);
        }
        if (target.startsWith("[")) return false;
        Set<String> visited = new HashSet<>(); ArrayDeque<String> pending = new ArrayDeque<>(); pending.add(source);
        while (!pending.isEmpty()) {
            String current = pending.removeFirst(); if (current.equals(target)) return true; if (!visited.add(current)) continue;
            ClassNode n = node(current); if (n.superName != null) pending.add(n.superName); pending.addAll(n.interfaces);
        }
        return false;
    }
    String common(String a, String b) {
        if (assignable(a, b)) return a; if (assignable(b, a)) return b;
        if (a.startsWith("[") && b.startsWith("[")) {
            String ca = component(a), cb = component(b);
            if (ca.length() == 1 || cb.length() == 1) return "java/lang/Object";
            String c = common(ca, cb); return "[" + (c.startsWith("[") ? c : "L" + c + ";");
        }
        if (a.startsWith("[") || b.startsWith("[")) return "java/lang/Object";
        if ((node(a).access & Opcodes.ACC_INTERFACE) != 0 || (node(b).access & Opcodes.ACC_INTERFACE) != 0) return "java/lang/Object";
        for (String parent = node(a).superName; parent != null; parent = node(parent).superName) if (assignable(parent, b)) return parent;
        return "java/lang/Object";
    }
    private static String component(String array) { String c = array.substring(1); return c.startsWith("L") ? c.substring(1, c.length() - 1) : c; }
    @Override public void close() throws IOException { loader.close(); }
}
