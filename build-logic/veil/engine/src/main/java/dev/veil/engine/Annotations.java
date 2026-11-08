package dev.veil.engine;
import org.objectweb.asm.tree.*;
import java.util.*;
import dev.veil.annotation.Strength;
final class Annotations {
    static final String PREFIX = "Ldev/veil/annotation/";
    static boolean has(List<AnnotationNode> annotations, String name) { return find(annotations, PREFIX + name + ";") != null; }
    static AnnotationNode find(List<AnnotationNode> annotations, String desc) {
        if (annotations != null) for (AnnotationNode a : annotations) if (a.desc.equals(desc)) return a;
        return null;
    }
    static Object value(AnnotationNode a, String key) {
        if (a != null && a.values != null) for (int i = 0; i < a.values.size(); i += 2)
            if (a.values.get(i).equals(key)) return a.values.get(i + 1);
        return null;
    }
    static Strength strength(List<AnnotationNode> annotations, Strength fallback) {
        AnnotationNode a = find(annotations, PREFIX + "Obfuscate;");
        if (a == null) return fallback;
        Object v = value(a, "value");
        return v == null ? Strength.EXTREME : Strength.valueOf(((String[])v)[1]);
    }
    static boolean mixin(ClassNode node) {
        return find(node.invisibleAnnotations, "Lorg/spongepowered/asm/mixin/Mixin;") != null
            || find(node.visibleAnnotations, "Lorg/spongepowered/asm/mixin/Mixin;") != null;
    }
    static boolean mixinMember(List<AnnotationNode> annotations) {
        return annotations != null && annotations.stream().anyMatch(a -> Set.of(
            "Lorg/spongepowered/asm/mixin/Shadow;", "Lorg/spongepowered/asm/mixin/Overwrite;",
            "Lorg/spongepowered/asm/mixin/gen/Accessor;", "Lorg/spongepowered/asm/mixin/gen/Invoker;"
        ).contains(a.desc));
    }
    static void eraseDirectives(ClassNode node) {
        erase(node.visibleAnnotations); erase(node.invisibleAnnotations);
        for (FieldNode field : node.fields) { erase(field.visibleAnnotations); erase(field.invisibleAnnotations); }
        for (MethodNode method : node.methods) { erase(method.visibleAnnotations); erase(method.invisibleAnnotations); }
    }
    private static void erase(List<AnnotationNode> annotations) {
        if (annotations != null) annotations.removeIf(a -> a.desc.startsWith(PREFIX));
    }
}
