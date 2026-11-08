package dev.veil.engine;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import org.objectweb.asm.commons.Remapper;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.objectweb.asm.Opcodes.*;

/** Strict numeric bytecode -> Swift state machines; no Java fallback bodies. */
final class SwiftGenerator {
    private final Random random;
    private final StringBuilder functions = new StringBuilder();
    private final Map<Integer, String> selectors = new LinkedHashMap<>();
    NativeStrings strings;
    NativePrograms programs;
    SwiftVm vm;
    SwiftGenerator(Random random) { this.random = random; }
    int size() { return selectors.size(); }
    void convert(String owner, MethodNode method) {
        convert(owner, method, new Remapper(ASM9) {});
    }
    void convert(String owner, MethodNode method, Remapper remapper) {
        String where = owner + "." + method.name + method.desc;
        if ((method.access & (ACC_NATIVE | ACC_ABSTRACT)) != 0 || !method.tryCatchBlocks.isEmpty())
            throw unsupported(where, "requires a concrete method without exception handlers");
        Type[] args = Type.getArgumentTypes(method.desc);
        Type result = Type.getReturnType(method.desc);
        if (args.length > 4 || Arrays.stream(args).anyMatch(t -> !numeric(t)) || (result.getSort() != Type.VOID && !numeric(result)))
            throw unsupported(where, "supports up to four boolean/byte/short/char/int/long arguments and numeric/void return");
        List<AbstractInsnNode> code = Arrays.stream(method.instructions.toArray()).filter(n -> n.getOpcode() >= 0).toList();
        if (code.isEmpty()) throw unsupported(where, "empty method");
        IdentityHashMap<AbstractInsnNode, Frame<BasicValue>> frames = new IdentityHashMap<>();
        try {
            AbstractInsnNode[] raw = method.instructions.toArray(); Frame<BasicValue>[] values = new Analyzer<>(new BasicInterpreter()).analyze(owner, method);
            for (int i = 0; i < raw.length; i++) frames.put(raw[i], values[i]);
        } catch (AnalyzerException e) { throw unsupported(where, "invalid bytecode: " + e.getMessage()); }
        IdentityHashMap<AbstractInsnNode, Integer> states = new IdentityHashMap<>();
        Set<Integer> used = new HashSet<>();
        for (var n : code) { int key; do { key = random.nextInt(); } while (!used.add(key)); states.put(n, key); }
        int id; do { id = random.nextInt(); } while (selectors.containsKey(id));
        String name = "v" + Long.toUnsignedString(random.nextLong(), 16);
        StringBuilder body = new StringBuilder("\n@inline(never) private func " + name + "(_ e: UnsafeMutableRawPointer?, _ receiver: UnsafeMutableRawPointer?, _ a: Int64, _ b: Int64, _ c: Int64, _ d: Int64) -> Int64 {\n");
        body.append("var l = [Int64](repeating: 0, count: ").append(Math.max(method.maxLocals, 1)).append(")\nvar s = [Int64]()\ns.reserveCapacity(").append(Math.max(method.maxStack, 4)).append(")\n");
        boolean instance = (method.access & ACC_STATIC) == 0;
        int slot = instance ? 1 : 0;
        if (instance) body.append("l[0] = receiver.map { Int64(bitPattern: UInt64(UInt(bitPattern: $0))) } ?? 0\n");
        for (int i = 0; i < args.length; i++) {
            String arg = "abcd".substring(i, i + 1);
            body.append("l[").append(slot).append("] = ").append(args[i].getSort() == Type.LONG ? arg : "Int64(Int32(truncatingIfNeeded: " + arg + "))").append('\n');
            slot += args[i].getSize();
        }
        body.append("let z = Int32(truncatingIfNeeded: a ^ b) ^ ").append(random.nextInt()).append("\nvar p: Int32 = ").append(states.get(code.getFirst())).append(" ^ z\nwhile true { switch p ^ z {\n");
        List<AbstractInsnNode> shuffled = new ArrayList<>(code); Collections.shuffle(shuffled, random);
        for (var n : shuffled) {
            int position = code.indexOf(n);
            int next = position + 1 < code.size() ? states.get(code.get(position + 1)) : 0;
            body.append("case ").append(states.get(n)).append(":\n");
            int op = n.getOpcode(); boolean terminal = false;
            if (op == NOP) body.append("// nop advances to the next state\n");
            else if (op == ACONST_NULL) body.append("s.append(0)\n");
            else if (op >= ICONST_M1 && op <= ICONST_5) push(body, op - ICONST_0);
            else if (op == LCONST_0 || op == LCONST_1) push(body, op - LCONST_0);
            else if (n instanceof IntInsnNode value && (op == BIPUSH || op == SIPUSH)) push(body, value.operand);
            else if (n instanceof LdcInsnNode ldc && (ldc.cst instanceof Integer || ldc.cst instanceof Long)) push(body, ((Number)ldc.cst).longValue());
            else if (n instanceof VarInsnNode v && (op == ILOAD || op == LLOAD || op == ALOAD)) body.append("s.append(l[").append(v.var).append("])\n");
            else if (n instanceof VarInsnNode v && (op == ISTORE || op == LSTORE || op == ASTORE)) body.append("l[").append(v.var).append("] = s.removeLast()\n");
            else if (n instanceof FieldInsnNode field && numeric(Type.getType(field.desc))) {
                boolean write = op == PUTFIELD || op == PUTSTATIC, isStatic = op == GETSTATIC || op == PUTSTATIC;
                body.append(write ? "let value = s.removeLast()\n" : "let value: Int64 = 0\n");
                body.append(isStatic ? "let object: Int64 = 0\n" : "let object = s.removeLast()\n");
                body.append("let result = field(e, object, \"").append(remapper.mapType(field.owner)).append("\", \"")
                    .append(remapper.mapFieldName(field.owner,field.name,field.desc)).append("\", \"").append(field.desc).append("\", ")
                    .append(isStatic).append(", ").append(write).append(", value)\nif pending(e) { return 0 }\n");
                if (!write) body.append("s.append(result)\n");
            }
            else if (n instanceof IincInsnNode inc) body.append("l[").append(inc.var).append("] = Int64(Int32(truncatingIfNeeded: l[").append(inc.var).append("]) &+ Int32(").append(inc.incr).append("))\n");
            else if (op == IRETURN || op == LRETURN) { body.append("return s.removeLast()\n"); terminal = true; }
            else if (op == RETURN) { body.append("return 0\n"); terminal = true; }
            else if (n instanceof JumpInsnNode jump) {
                int target = state(jump.label, states);
                String comparison = switch (op) {
                    case IFEQ, IF_ICMPEQ, IFNULL, IF_ACMPEQ -> "=="; case IFNE, IF_ICMPNE, IFNONNULL, IF_ACMPNE -> "!="; case IFLT, IF_ICMPLT -> "<";
                    case IFGE, IF_ICMPGE -> ">="; case IFGT, IF_ICMPGT -> ">"; case IFLE, IF_ICMPLE -> "<=";
                    case GOTO -> null; default -> throw unsupported(where, "opcode " + op);
                };
                if (op == GOTO) body.append("p = ").append(target).append(" ^ z\n");
                else {
                    if (op >= IF_ICMPEQ && op <= IF_ACMPNE) body.append("let y = s.removeLast(); let x = s.removeLast()\n");
                    else body.append("let x = s.removeLast(); let y: Int64 = 0\n");
                    body.append("p = (x ").append(comparison).append(" y ? ").append(target).append(" : ").append(next).append(") ^ z\n");
                }
                body.append("continue\n"); terminal = true;
            } else if (n instanceof TableSwitchInsnNode sw) {
                body.append("switch s.removeLast() {\n");
                for (int i = 0; i < sw.labels.size(); i++) body.append("case ").append(sw.min + i).append(": p = ").append(state(sw.labels.get(i), states)).append(" ^ z\n");
                body.append("default: p = ").append(state(sw.dflt, states)).append(" ^ z\n}\ncontinue\n"); terminal = true;
            } else if (n instanceof LookupSwitchInsnNode sw) {
                body.append("switch s.removeLast() {\n");
                for (int i = 0; i < sw.labels.size(); i++) body.append("case ").append(sw.keys.get(i)).append(": p = ").append(state(sw.labels.get(i), states)).append(" ^ z\n");
                body.append("default: p = ").append(state(sw.dflt, states)).append(" ^ z\n}\ncontinue\n"); terminal = true;
            } else if (op == I2L) body.append("// int values are already sign extended\n");
            else if (op == L2I) body.append("let x = s.removeLast(); s.append(Int64(Int32(truncatingIfNeeded: x)))\n");
            else if (op == I2B) body.append("let x = s.removeLast(); s.append(Int64(Int8(truncatingIfNeeded: x)))\n");
            else if (op == I2S) body.append("let x = s.removeLast(); s.append(Int64(Int16(truncatingIfNeeded: x)))\n");
            else if (op == I2C) body.append("let x = s.removeLast(); s.append(Int64(UInt16(truncatingIfNeeded: x)))\n");
            else if (op == INEG) body.append("let x = s.removeLast(); s.append(Int64(0 &- Int32(truncatingIfNeeded: x)))\n");
            else if (op == LNEG) body.append("let x = s.removeLast(); s.append(0 &- x)\n");
            else if (op == LCMP) body.append("let y = s.removeLast(); let x = s.removeLast(); s.append(x < y ? -1 : (x > y ? 1 : 0))\n");
            else if (op == POP) body.append("_ = s.removeLast()\n");
            else if (op == DUP) body.append("let x = s.last!; s.append(x)\n");
            else if (op >= POP2 && op <= SWAP && stackOperation(body, op, frames.get(n))) { /* category-aware stack permutation */ }
            else if (!binary(body, op)) throw unsupported(where, "opcode " + op + " at instruction " + position);
            if (!terminal) body.append("p = ").append(next).append(" ^ z\n");
        }
        body.append("default: raise(e, \"java/lang/IllegalStateException\", \"Invalid native state\"); return 0\n}\n}\n}\n");
        selectors.put(id, name); functions.append(body);
        method.instructions.clear(); method.tryCatchBlocks.clear(); method.localVariables = null;
        method.visibleLocalVariableAnnotations = null; method.invisibleLocalVariableAnnotations = null;
        method.instructions.add(instance ? new VarInsnNode(ALOAD,0) : new InsnNode(ACONST_NULL));
        method.instructions.add(new LdcInsnNode(id)); slot = instance ? 1 : 0;
        for (Type arg : args) {
            method.instructions.add(new VarInsnNode(arg.getOpcode(ILOAD), slot));
            if (arg.getSort() != Type.LONG) method.instructions.add(new InsnNode(I2L));
            slot += arg.getSize();
        }
        for (int i = args.length; i < 4; i++) method.instructions.add(new InsnNode(LCONST_0));
        method.instructions.add(new MethodInsnNode(INVOKESTATIC, "dev/veil/runtime/NativeBridge", "dispatch", "(Ljava/lang/Object;IJJJJ)J", false));
        if (result.getSort() == Type.VOID) { method.instructions.add(new InsnNode(POP2)); method.instructions.add(new InsnNode(RETURN)); }
        else { if (result.getSort() != Type.LONG) method.instructions.add(new InsnNode(L2I)); method.instructions.add(new InsnNode(result.getOpcode(IRETURN))); }
        method.maxStack = 12;
    }
    private static boolean stackOperation(StringBuilder out, int opcode, Frame<BasicValue> frame) {
        if (frame == null) return false;
        int height = frame.getStackSize();
        boolean topWide = frame.getStack(height - 1).getSize() == 2;
        boolean secondWide = height > 1 && frame.getStack(height - 2).getSize() == 2;
        String permutation;
        int pop;
        switch (opcode) {
            case POP2 -> { pop = topWide ? 1 : 2; permutation = ""; }
            case DUP_X1 -> { pop = 2; permutation = "aba"; }
            case DUP_X2 -> { pop = secondWide ? 2 : 3; permutation = secondWide ? "aba" : "acba"; }
            case DUP2 -> { pop = topWide ? 1 : 2; permutation = topWide ? "aa" : "baba"; }
            case DUP2_X1 -> { pop = topWide ? 2 : 3; permutation = topWide ? "aba" : "bacba"; }
            case DUP2_X2 -> {
                if (topWide) { pop = secondWide ? 2 : 3; permutation = secondWide ? "aba" : "acba"; }
                else { boolean thirdWide = height > 2 && frame.getStack(height - 3).getSize() == 2; pop = thirdWide ? 3 : 4; permutation = thirdWide ? "bacba" : "badcba"; }
            }
            case SWAP -> { pop = 2; permutation = "ab"; }
            default -> { return false; }
        }
        for (int i = 0; i < pop; i++) out.append("let v").append((char)('a' + i)).append(" = s.removeLast()\n");
        for (char c : permutation.toCharArray()) out.append("s.append(v").append(c).append(")\n");
        return true;
    }
    private boolean binary(StringBuilder b, int opcode) {
        boolean wide = switch (opcode) { case LADD, LSUB, LMUL, LDIV, LREM, LAND, LOR, LXOR, LSHL, LSHR, LUSHR -> true; default -> false; };
        String operation = switch (opcode) {
            case IADD, LADD -> "&+"; case ISUB, LSUB -> "&-"; case IMUL, LMUL -> "&*";
            case IDIV, LDIV -> "/"; case IREM, LREM -> "%"; case IAND, LAND -> "&";
            case IOR, LOR -> "|"; case IXOR, LXOR -> "^"; case ISHL, LSHL -> "&<<";
            case ISHR, LSHR, IUSHR, LUSHR -> "&>>"; default -> null;
        };
        if (operation == null) return false;
        String type = wide ? "Int64" : "Int32";
        b.append("let y = ").append(type).append("(truncatingIfNeeded: s.removeLast()); let x = ").append(type).append("(truncatingIfNeeded: s.removeLast())\n");
        if (operation.equals("/") || operation.equals("%")) {
            b.append("if y == 0 { raise(e, \"java/lang/ArithmeticException\", \"/ by zero\"); return 0 }\n");
            b.append("if x == ").append(type).append(".min && y == -1 { s.append(").append(operation.equals("/") ? "Int64(x)" : "0").append(") } else { s.append(Int64(x ").append(operation).append(" y)) }\n");
        } else if (opcode == IUSHR) b.append("s.append(Int64(Int32(bitPattern: UInt32(bitPattern: x) &>> UInt32(truncatingIfNeeded: y))))\n");
        else if (opcode == LUSHR) b.append("s.append(Int64(bitPattern: UInt64(bitPattern: x) &>> UInt64(bitPattern: y)))\n");
        else b.append("s.append(Int64(x ").append(operation).append(" y))\n");
        return true;
    }
    private void push(StringBuilder b, long value) {
        long key = random.nextLong();
        b.append("s.append(k(0x").append(Long.toUnsignedString(value ^ key, 16)).append(", 0x").append(Long.toUnsignedString(key, 16)).append("))\n");
    }
    private static boolean numeric(Type t) { return t.getSort() >= Type.BOOLEAN && t.getSort() <= Type.INT || t.getSort() == Type.LONG; }
    private static int state(LabelNode label, Map<AbstractInsnNode, Integer> states) {
        AbstractInsnNode n = label; while (n != null && n.getOpcode() < 0) n = n.getNext();
        if (n == null || !states.containsKey(n)) throw new IllegalArgumentException("Native branch has no executable target");
        return states.get(n);
    }
    private static IllegalArgumentException unsupported(String where, String reason) { return new IllegalArgumentException("@Native " + where + ": " + reason); }
    String source(String bridge, Remapper remapper) {
        StringBuilder out = new StringBuilder("""
            // Generated numeric state machines. No C/C++ implementation is used.
            @inline(never) private func k(_ a: UInt64, _ b: UInt64) -> Int64 { Int64(bitPattern: a ^ b) }
            private func raise(_ env: UnsafeMutableRawPointer?, _ type: String, _ message: String) {
                guard let env = env else { return }
                let table = env.load(as: UnsafePointer<UnsafeRawPointer?>.self)
                typealias Find = @convention(c) (UnsafeMutableRawPointer?, UnsafePointer<CChar>?) -> UnsafeMutableRawPointer?
                typealias Throw = @convention(c) (UnsafeMutableRawPointer?, UnsafeMutableRawPointer?, UnsafePointer<CChar>?) -> Int32
                typealias Delete = @convention(c) (UnsafeMutableRawPointer?, UnsafeMutableRawPointer?) -> Void
                let find = unsafeBitCast(table[JNI.FindClass]!, to: Find.self)
                let throwNew = unsafeBitCast(table[JNI.ThrowNew]!, to: Throw.self)
                let delete = unsafeBitCast(table[JNI.DeleteLocalRef]!, to: Delete.self)
                let cls = type.withCString { find(env, $0) }
                if let cls = cls { _ = message.withCString { throwNew(env, cls, $0) }; delete(env, cls) }
            }
            """);
        out.append(JniAbi.swiftConstants()); out.append(fieldRuntime()); out.append(functions);
        if(strings!=null) {out.append(NativeCipher.swift());out.append(strings.swift(nativeSymbol(bridge,"text0","(I)Ljava/lang/String;",remapper)));}
        if(vm!=null) out.append(vm.swift(nativeSymbol(bridge,"vm","(Ljava/lang/Object;IJJJJ)J",remapper)));
        if(programs!=null)out.append(programs.swift(nativeSymbol(bridge,"program0","(II)[B",remapper)));
        out.append("\n@_cdecl(\"").append(nativeSymbol(bridge,"dispatch","(Ljava/lang/Object;IJJJJ)J",remapper)).append("\")\npublic func dispatch(_ e: UnsafeMutableRawPointer?, _ cls: UnsafeMutableRawPointer?, _ receiver: UnsafeMutableRawPointer?, _ id: Int32, _ a: Int64, _ b: Int64, _ c: Int64, _ d: Int64) -> Int64 {\nswitch id {\n");
        selectors.forEach((id, name) -> out.append("case ").append(id).append(": return ").append(name).append("(e, receiver, a, b, c, d)\n"));
        out.append("default: raise(e, \"java/lang/UnsatisfiedLinkError\", \"Unknown native selector\"); return 0\n}\n}\n");
        return out.toString();
    }
    private static String fieldRuntime() {
        StringBuilder out = new StringBuilder("""
            private func pending(_ env: UnsafeMutableRawPointer?) -> Bool {
                guard let env = env else { return true }
                let table = env.load(as: UnsafePointer<UnsafeRawPointer?>.self)
                typealias Check = @convention(c) (UnsafeMutableRawPointer?) -> UInt8
                return unsafeBitCast(table[JNI.ExceptionCheck]!, to: Check.self)(env) != 0
            }
            private func field(_ env: UnsafeMutableRawPointer?, _ object: Int64, _ owner: String, _ name: String, _ signature: String, _ isStatic: Bool, _ write: Bool, _ value: Int64) -> Int64 {
                guard let env = env else { return 0 }
                if !isStatic && object == 0 { raise(env, "java/lang/NullPointerException", "null native field receiver"); return 0 }
                let table = env.load(as: UnsafePointer<UnsafeRawPointer?>.self)
                typealias Find = @convention(c) (UnsafeMutableRawPointer?, UnsafePointer<CChar>?) -> UnsafeMutableRawPointer?
                typealias Delete = @convention(c) (UnsafeMutableRawPointer?, UnsafeMutableRawPointer?) -> Void
                typealias FieldID = @convention(c) (UnsafeMutableRawPointer?, UnsafeMutableRawPointer?, UnsafePointer<CChar>?, UnsafePointer<CChar>?) -> UnsafeMutableRawPointer?
                let find = unsafeBitCast(table[JNI.FindClass]!, to: Find.self)
                let delete = unsafeBitCast(table[JNI.DeleteLocalRef]!, to: Delete.self)
                guard let cls = owner.withCString({ find(env, $0) }) else { return 0 }
                defer { delete(env, cls) }
                let lookup = unsafeBitCast(table[isStatic ? JNI.GetStaticFieldID : JNI.GetFieldID]!, to: FieldID.self)
                let identifier = name.withCString { n in signature.withCString { d in lookup(env, cls, n, d) } }
                guard let identifier = identifier else { return 0 }
                let target = isStatic ? cls : UnsafeMutableRawPointer(bitPattern: UInt(truncatingIfNeeded: object))
                switch signature {
            """);
        String[] descriptors = {"Z","B","C","S","I","J"}; String[] types = {"UInt8","Int8","UInt16","Int16","Int32","Int64"};
        String[] jniTypes = {"Boolean","Byte","Char","Short","Int","Long"};
        for (int i=0;i<types.length;i++) {
            out.append("case \"").append(descriptors[i]).append("\":\n")
                .append("typealias Get = @convention(c) (UnsafeMutableRawPointer?, UnsafeMutableRawPointer?, UnsafeMutableRawPointer?) -> ").append(types[i]).append('\n')
                .append("typealias Set = @convention(c) (UnsafeMutableRawPointer?, UnsafeMutableRawPointer?, UnsafeMutableRawPointer?, ").append(types[i]).append(") -> Void\n")
                .append("if write { let set = unsafeBitCast(table[isStatic ? JNI.SetStatic").append(jniTypes[i]).append("Field : JNI.Set").append(jniTypes[i]).append("Field]!, to: Set.self); set(env, target, identifier, ")
                .append(types[i]).append("(truncatingIfNeeded: value)); return 0 }\n")
                .append("let get = unsafeBitCast(table[isStatic ? JNI.GetStatic").append(jniTypes[i]).append("Field : JNI.Get").append(jniTypes[i]).append("Field]!, to: Get.self); return Int64(get(env, target, identifier))\n");
        }
        return out.append("default: raise(env, \"java/lang/IllegalStateException\", \"Unsupported native field\"); return 0\n}\n}\n").toString();
    }
    static String jni(String value) {
        StringBuilder out = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c == '/') out.append('_'); else if (c == '_') out.append("_1");
            else if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9') out.append(c);
            else out.append(String.format("_0%04x", (int)c));
        }
        return out.toString();
    }
    private static String nativeSymbol(String bridge,String name,String descriptor,Remapper remapper) {
        return "Java_" + jni(bridge) + "_" + jni(remapper.mapMethodName("dev/veil/runtime/NativeBridge",name,descriptor));
    }
    Map<String, byte[]> compile(Config config, String bridge, Remapper remapper) throws Exception {
        Map<String,Integer> layout=JniAbi.verifyCurrentJdk();
        Files.createDirectories(config.work().resolve("native"));
        Files.writeString(config.work().resolve("native/jni-layout.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(layout));
        Path source = config.work().resolve("native/Veil.swift"); Files.createDirectories(source.getParent()); Files.writeString(source, SwiftNames.scramble(source(bridge,remapper),config.seed));
        if (!config.compileNative) throw new IllegalArgumentException("@Native methods found but compileNative=false. Generated source: " + source + ". Enable Swift compilation to create a runnable JAR.");
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        os = os.contains("win") ? "windows" : os.contains("mac") ? "macos" : "linux";
        String arch = System.getProperty("os.arch"); arch = arch.equals("amd64") || arch.equals("x86_64") ? "x86_64" : arch.equals("aarch64") ? "arm64" : arch;
        String filename = os.equals("windows") ? "veil.dll" : os.equals("macos") ? "libveil.dylib" : "libveil.so";
        Path library = source.resolveSibling(filename);
        List<String> command = new ArrayList<>(List.of(config.swiftCompiler, "-O", "-whole-module-optimization", "-emit-library", "-module-name", "v"+Long.toUnsignedString(config.seed^0x361f7ab892L,36), source.toAbsolutePath().toString(), "-o", library.toAbsolutePath().toString()));
        command.addAll(config.swiftArguments);
        Path log = source.resolveSibling("compile.log");
        Process process;
        try {
            ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile());
            if (!config.swiftRuntimeDirectory.isBlank()) {
                String inheritedPath = builder.environment().entrySet().stream().filter(e -> e.getKey().equalsIgnoreCase("PATH")).map(Map.Entry::getValue).findFirst().orElse("");
                // Windows environment keys are case-insensitive; Swift rejects duplicates.
                builder.environment().keySet().removeIf(k -> k.equalsIgnoreCase("PATH"));
                builder.environment().put("PATH", config.swiftRuntimeDirectory + java.io.File.pathSeparator + inheritedPath);
            }
            process = builder.start();
        }
        catch (java.io.IOException e) { throw new IllegalArgumentException("Cannot start Swift compiler '" + config.swiftCompiler + "'. Install Swift for this host or set veil.swiftCompiler. Source: " + source, e); }
        if (!process.waitFor(5, TimeUnit.MINUTES)) { process.destroyForcibly(); throw new IllegalStateException("Swift compilation timed out; log: " + log); }
        if (process.exitValue() != 0) throw new IllegalStateException("Swift compilation failed; " + log + "\n" + Files.readString(log));
        String packageName = bridge.substring(0, bridge.lastIndexOf('/'));
        String prefix = "META-INF/veil/native/" + packageName + "/" + os + "-" + arch + "/";
        Map<String, byte[]> bundle = new LinkedHashMap<>();
        if (os.equals("windows")) {
            Map<String, byte[]> dependencies = WindowsLibraries.collect(library, config);
            dependencies.forEach((name, bytes) -> bundle.put(prefix + name, bytes));
        }
        bundle.put(prefix + filename, Files.readAllBytes(library)); return bundle;
    }
}
