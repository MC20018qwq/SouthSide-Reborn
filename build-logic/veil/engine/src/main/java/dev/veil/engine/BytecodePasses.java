package dev.veil.engine;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.commons.Remapper;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

final class BytecodePasses {
    static void eraseDebug(ClassNode node) {
        node.sourceFile = null; node.sourceDebug = null;
        for (MethodNode m : node.methods) {
            m.localVariables = null; m.parameters = null;
            m.visibleLocalVariableAnnotations = null; m.invisibleLocalVariableAnnotations = null;
            for (AbstractInsnNode n : m.instructions.toArray()) if (n instanceof LineNumberNode) m.instructions.remove(n);
        }
    }
    static int constants(MethodNode method, Random random, boolean encodeStrings) {
        int count = 0;
        for (AbstractInsnNode n : method.instructions.toArray()) {
            Integer value = null;
            if (n.getOpcode() >= ICONST_M1 && n.getOpcode() <= ICONST_5) value = n.getOpcode() - ICONST_0;
            else if (n instanceof IntInsnNode i && (i.getOpcode() == BIPUSH || i.getOpcode() == SIPUSH)) value = i.operand;
            else if (n instanceof LdcInsnNode ldc && ldc.cst instanceof Integer i) value = i;
            if (value != null) {
                int key = random.nextInt(); InsnList list = new InsnList();
                list.add(new LdcInsnNode(value ^ key)); list.add(new LdcInsnNode(key)); list.add(new InsnNode(IXOR));
                method.instructions.insertBefore(n, list); method.instructions.remove(n); count++;
            } else if (encodeStrings && n instanceof LdcInsnNode ldc && ldc.cst instanceof String s && !s.isEmpty() && s.length() < 12000) {
                int key = random.nextInt(); int state = key; StringBuilder hex = new StringBuilder();
                for (char c : s.toCharArray()) { state = state * 1664525 + 1013904223; hex.append(String.format(Locale.ROOT, "%04x", c ^ (state >>> 16))); }
                InsnList list = new InsnList(); list.add(new LdcInsnNode(hex.toString())); list.add(new LdcInsnNode(key));
                list.add(new MethodInsnNode(INVOKESTATIC, "dev/veil/runtime/Strings", "decode", "(Ljava/lang/String;I)Ljava/lang/String;", false));
                method.instructions.insertBefore(n, list); method.instructions.remove(n); count++;
            }
        }
        method.maxStack += 4;
        return count;
    }
    static int reflect(MethodNode method, Map<String, ClassNode> classes, Config config, Remapper remapper) {
        int count = 0;
        for (AbstractInsnNode n : method.instructions.toArray()) {
            if (!(n instanceof MethodInsnNode call) || call.name.startsWith("<") || call.getOpcode() == INVOKESPECIAL) continue;
            ClassNode owner = classes.get(call.owner); if (owner == null) continue;
            MethodNode target = owner.methods.stream().filter(m -> m.name.equals(call.name) && m.desc.equals(call.desc)).findFirst().orElse(null);
            if (target == null) continue;
            boolean requested = Annotations.has(owner.invisibleAnnotations, "Reflective") || Annotations.has(target.invisibleAnnotations, "Reflective")
                || config.reflectionPrefixes.stream().map(p -> p.replace('.', '/')).anyMatch(p -> call.owner.startsWith(p.endsWith("/") ? p : p + "/"));
            if (!requested) continue;
            if ((owner.access & ACC_PUBLIC) == 0 || (target.access & ACC_PUBLIC) == 0 || Annotations.mixin(owner))
                throw new IllegalArgumentException("Reflective target must be a public method on a public non-Mixin class: " + call.owner + "." + call.name);
            Type[] args = Type.getArgumentTypes(call.desc); Type result = Type.getReturnType(call.desc);
            InsnList list = new InsnList(); int[] slots = new int[args.length];
            for (int i = args.length - 1; i >= 0; i--) { slots[i] = method.maxLocals; method.maxLocals += args[i].getSize(); list.add(new VarInsnNode(args[i].getOpcode(ISTORE), slots[i])); }
            int receiver = -1;
            if (call.getOpcode() != INVOKESTATIC) { receiver = method.maxLocals++; list.add(new VarInsnNode(ASTORE, receiver)); }
            list.add(new LdcInsnNode(Type.getObjectType(call.owner))); list.add(new LdcInsnNode(remapper.mapMethodName(call.owner,call.name,call.desc))); list.add(new LdcInsnNode(remapper.mapMethodDesc(call.desc)));
            list.add(receiver < 0 ? new InsnNode(ACONST_NULL) : new VarInsnNode(ALOAD, receiver));
            list.add(new LdcInsnNode(args.length)); list.add(new TypeInsnNode(ANEWARRAY, "java/lang/Object"));
            for (int i = 0; i < args.length; i++) {
                list.add(new InsnNode(DUP)); list.add(new LdcInsnNode(i)); list.add(new VarInsnNode(args[i].getOpcode(ILOAD), slots[i]));
                box(list, args[i]); list.add(new InsnNode(AASTORE));
            }
            list.add(new MethodInsnNode(INVOKESTATIC, "dev/veil/runtime/Reflector", "invoke", "(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;", false));
            if (result.getSort() == Type.VOID) list.add(new InsnNode(POP));
            else if (result.getSort() == Type.OBJECT || result.getSort() == Type.ARRAY) list.add(new TypeInsnNode(CHECKCAST, result.getInternalName()));
            else {
                String wrapper = wrapper(result);
                list.add(new TypeInsnNode(CHECKCAST, wrapper));
                list.add(new MethodInsnNode(INVOKEVIRTUAL, wrapper, result.getClassName() + "Value", "()" + result.getDescriptor(), false));
            }
            method.instructions.insertBefore(call, list); method.instructions.remove(call); count++;
        }
        method.maxStack += 12;
        return count;
    }
    private static void box(InsnList list, Type type) {
        if (type.getSort() == Type.OBJECT || type.getSort() == Type.ARRAY) return;
        String wrapper = wrapper(type);
        list.add(new MethodInsnNode(INVOKESTATIC, wrapper, "valueOf", "(" + type.getDescriptor() + ")L" + wrapper + ";", false));
    }
    private static String wrapper(Type t) {
        return "java/lang/" + switch (t.getSort()) { case Type.BOOLEAN -> "Boolean"; case Type.BYTE -> "Byte"; case Type.CHAR -> "Character";
            case Type.SHORT -> "Short"; case Type.INT -> "Integer"; case Type.FLOAT -> "Float"; case Type.LONG -> "Long"; case Type.DOUBLE -> "Double"; default -> throw new IllegalArgumentException(t.toString()); };
    }
    static int split(Map<String, ClassNode> classes, Set<String> eligible, Random random, Set<MethodNode> excluded) {
        Map<String, List<ClassNode>> holders = new HashMap<>(); int count = 0;
        AccessRules accessRules = new AccessRules(classes);
        for (ClassNode owner : new ArrayList<>(classes.values())) {
            if (!eligible.contains(owner.name) || Annotations.mixin(owner) || (owner.access & (ACC_INTERFACE | ACC_ANNOTATION | ACC_ENUM | ACC_RECORD)) != 0) continue;
            if (owner.methods.stream().anyMatch(m -> m.name.equals("$deserializeLambda$"))) continue;
            String hostName = owner.nestHostClass == null ? owner.name : owner.nestHostClass;
            ClassNode host = classes.get(hostName); if (host == null) continue;
            for (MethodNode method : new ArrayList<>(owner.methods)) {
                if(excluded.contains(method))continue;
                if ((method.access & (ACC_PRIVATE | ACC_NATIVE | ACC_ABSTRACT | ACC_SYNCHRONIZED)) != ACC_PRIVATE
                    || method.name.startsWith("<") || Annotations.has(method.invisibleAnnotations, "Keep") || Annotations.has(method.invisibleAnnotations, "Native") || method.instructions.size() < 5) continue;
                if (Arrays.stream(method.instructions.toArray()).anyMatch(n -> n instanceof MethodInsnNode call && call.getOpcode() == INVOKESPECIAL && !call.name.equals("<init>"))) continue;
                if (!accessRules.canMove(owner, method)) continue;
                List<ClassNode> group = holders.computeIfAbsent(hostName, h -> new ArrayList<>());
                ClassNode holder;
                if (group.size() < 3) {
                    holder = new ClassNode(); holder.version = owner.version; holder.access = ACC_FINAL | ACC_SUPER | ACC_SYNTHETIC;
                    String prefix = owner.name.substring(0, owner.name.lastIndexOf('/') + 1);
                    do { holder.name = prefix + "V" + Long.toUnsignedString(random.nextLong(), 36); } while (classes.containsKey(holder.name));
                    holder.superName = "java/lang/Object"; holder.nestHostClass = hostName;
                    if (host.nestMembers == null) host.nestMembers = new ArrayList<>(); host.nestMembers.add(holder.name);
                    classes.put(holder.name, holder); group.add(holder);
                } else holder = group.get(random.nextInt(group.size()));
                boolean instance = (method.access & ACC_STATIC) == 0;
                String descriptor = instance ? "(L" + owner.name + ";" + method.desc.substring(1) : method.desc;
                MethodNode lifted = new MethodNode(ASM9, ACC_STATIC | ACC_SYNTHETIC, "v" + Long.toUnsignedString(random.nextLong(), 36), descriptor, null, method.exceptions.toArray(String[]::new));
                method.accept(lifted); lifted.access = ACC_STATIC | ACC_SYNTHETIC;
                // Parameter annotations describe the old descriptor, not the inserted receiver.
                lifted.visibleParameterAnnotations = null; lifted.invisibleParameterAnnotations = null;
                lifted.visibleAnnotableParameterCount = 0; lifted.invisibleAnnotableParameterCount = 0; lifted.parameters = null;
                holder.methods.add(lifted);
                method.instructions.clear(); method.tryCatchBlocks.clear(); method.localVariables = null;
                int slot = 0;
                if (instance) { method.instructions.add(new VarInsnNode(ALOAD, slot++)); }
                for (Type arg : Type.getArgumentTypes(method.desc)) { method.instructions.add(new VarInsnNode(arg.getOpcode(ILOAD), slot)); slot += arg.getSize(); }
                method.instructions.add(new MethodInsnNode(INVOKESTATIC, holder.name, lifted.name, descriptor, false));
                method.instructions.add(new InsnNode(Type.getReturnType(method.desc).getOpcode(IRETURN)));
                count++;
            }
        }
        return count;
    }
}
