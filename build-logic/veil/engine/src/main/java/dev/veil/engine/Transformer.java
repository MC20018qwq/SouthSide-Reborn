package dev.veil.engine;

import com.google.gson.*;
import dev.veil.annotation.Strength;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;
import static org.objectweb.asm.Opcodes.*;

public final class Transformer {
    public record Report(Map<String, String> classes, Map<String, String> members, int flattenedMethods,
                         int extractedMethods, int reflectiveCalls, int encodedConstants, int nativeMethods, List<String> notes) {}

    public Report run(Config config) throws Exception {
        config.validate(); Files.createDirectories(config.work());
        TreeMap<String, ClassNode> classes = new TreeMap<>(); TreeMap<String, byte[]> resources = new TreeMap<>();
        List<String> notes = new ArrayList<>();
        try (JarFile jar = new JarFile(config.input)) {
            for (JarEntry entry : Collections.list(jar.entries())) {
                if (entry.isDirectory()) continue;
                String path = entry.getName(); byte[] bytes;
                try (InputStream input = jar.getInputStream(entry)) { bytes = input.readAllBytes(); }
                if (path.startsWith("META-INF/versions/") && path.endsWith(".class")) throw new IllegalArgumentException("Multi-release input is not supported: " + path);
                if (path.equals("module-info.class")) throw new IllegalArgumentException("JPMS module-info input is not supported for this Fabric pipeline");
                if (path.endsWith(".class")) {
                    ClassNode node = new ClassNode(); new ClassReader(bytes).accept(node, ClassReader.EXPAND_FRAMES);
                    if (!path.equals(node.name + ".class") || classes.putIfAbsent(node.name, node) != null) throw new IllegalArgumentException("Duplicate or mismatched class entry: " + path);
                } else if (path.matches("(?i)META-INF/[^/]+\\.(SF|RSA|DSA|EC)")) notes.add("Removed invalidated signature: " + path);
                else if (resources.putIfAbsent(path, bytes) != null) throw new IllegalArgumentException("Duplicate resource: " + path);
            }
        }
        MixinMetadata mixins = new MixinMetadata(resources, notes);
        Set<String> pinClasses = new HashSet<>(mixins.pinnedClasses);
        config.keepClasses.forEach(n -> pinClasses.add(n.replace('.', '/')));
        Set<String> pinMembers = new HashSet<>();
        // Mixin target selectors are string based. Preserve all local target members.
        for (ClassNode node : classes.values()) {
            if (Annotations.has(node.invisibleAnnotations, "Keep")) pinClasses.add(node.name);
            if (node.methods.stream().anyMatch(m -> m.name.equals("$deserializeLambda$"))) pinMembers.add(node.name);
            // Existing binary JNI bindings are external; @Native Java bodies are renamed normally.
            if (node.methods.stream().anyMatch(m -> (m.access & ACC_NATIVE) != 0)) {
                pinClasses.add(node.name);
                notes.add("Preserved external JNI binding class: " + node.name);
            }
            if ((node.access & (ACC_RECORD | ACC_ANNOTATION)) != 0 || !config.renameMembers&&(node.access&ACC_ENUM)!=0) pinMembers.add(node.name);
            for (List<AnnotationNode> list : Arrays.asList(node.visibleAnnotations, node.invisibleAnnotations)) {
                AnnotationNode mixin = Annotations.find(list, "Lorg/spongepowered/asm/mixin/Mixin;");
                Object targets = Annotations.value(mixin, "targets");
                if (targets instanceof List<?> values) for (Object value : values) pinMembers.add(value.toString().replace('.', '/'));
                Object typed = Annotations.value(mixin, "value");
                if (typed instanceof List<?> values) for (Object value : values) if (value instanceof Type t) pinMembers.add(t.getInternalName());
            }
        }
        String awPath = accessWidener(resources);
        if (awPath != null) {
            byte[] bytes = resources.get(awPath); if (bytes == null) throw new IllegalArgumentException("Missing access widener: " + awPath);
            for (String line : new String(bytes, StandardCharsets.UTF_8).split("\\R")) {
                String[] words = line.strip().split("\\s+"); if (words.length >= 3 && !words[0].startsWith("#")) pinMembers.add(words[2]);
            }
        }
        Random random = new Random(config.seed);
        PackageLayout layout = new PackageLayout(classes, config, pinClasses, random);
        Map<String, String> classNames = new TreeMap<>(); Map<String, String> memberNames = new TreeMap<>();
        Set<String> generated = new HashSet<>(classes.keySet());
        for (ClassNode node : classes.values()) if (config.selected(node.name) && !pinClasses.contains(node.name)) {
            String prefix = PackageLayout.pkg(layout.name(node.name)) + "/"; String name;
            do { name = prefix + "V" + Long.toUnsignedString(random.nextLong(), 36); } while (!generated.add(name));
            classNames.put(node.name, name);
        }
        if(config.renameMembers)try(MemberNames planner=new MemberNames(classes,config,pinClasses,pinMembers,notes)){memberNames.putAll(planner.plan(random));}
        for (ClassNode node : classes.values()) {
            if(config.renameMembers)break;
            if (!config.selected(node.name) || pinClasses.contains(node.name) || pinMembers.contains(node.name)) continue;
            Set<String> occupied = new HashSet<>(); node.fields.forEach(f -> occupied.add(f.name)); node.methods.forEach(m -> occupied.add(m.name));
            for (FieldNode f : node.fields) if ((f.access & ACC_PRIVATE) != 0 && !f.name.equals("serialVersionUID") && !Annotations.has(f.invisibleAnnotations, "Keep")
                && !Annotations.mixinMember(f.invisibleAnnotations) && !Annotations.mixinMember(f.visibleAnnotations))
                memberNames.put(fieldKey(node.name, f.name, f.desc), fresh(occupied, random));
            if (!Annotations.mixin(node) && Annotations.strength(node.invisibleAnnotations, Strength.valueOf(config.strength)) == Strength.EXTREME) {
                // Permute real storage names: getA may now load B, and all writes follow.
                Map<String, List<FieldNode>> groups = new TreeMap<>();
                for (FieldNode f : node.fields) if (memberNames.containsKey(fieldKey(node.name, f.name, f.desc)))
                    groups.computeIfAbsent(f.desc + ":" + (f.access & ACC_STATIC), ignored -> new ArrayList<>()).add(f);
                for (List<FieldNode> group : groups.values()) if (group.size() > 1)
                    for (int i = 0; i < group.size(); i++) { FieldNode f = group.get(i); memberNames.put(fieldKey(node.name, f.name, f.desc), group.get((i + 1) % group.size()).name); }
            }
            for (MethodNode m : node.methods) if ((m.access & (ACC_PRIVATE | ACC_NATIVE)) == ACC_PRIVATE && !m.name.startsWith("<")
                && !Annotations.has(m.invisibleAnnotations, "Keep") && !Annotations.mixinMember(m.invisibleAnnotations) && !Annotations.mixinMember(m.visibleAnnotations))
                memberNames.put(methodKey(node.name, m.name, m.desc), fresh(occupied, random));
        }
        // Every build gets its own runtime namespace: multiple protected mods can coexist.
        byte[] inputHash = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(Path.of(config.input)));
        String namespace = (config.relocatePackages ? layout.root + "/r" : "dev/veil/generated") + "/v" + HexFormat.of().formatHex(inputHash, 0, 8) + Long.toUnsignedString(config.seed, 36);
        List<String> runtime = new ArrayList<>(List.of("Strings", "Reflector", "Reflector$1", "NativeBridge", "NativeCache", "NativeBootstrap", "VirtualMachine", "VirtualMachine$1", "VirtualMachine$Program", "VirtualMachine$Execution"));
        for(int i=0;i<8;i++)runtime.add("VirtualMachine$Handlers"+i);
        Set<String> runtimeNames = new HashSet<>();
        for (String simple : runtime) classNames.put("dev/veil/runtime/" + simple, namespace + "/" + fresh(runtimeNames, random));
        Remapper remapper = new Remapper(ASM9) {
            @Override public String map(String name) { return classNames.getOrDefault(name, name); }
            @Override public String mapFieldName(String owner, String name, String desc) { return resolveMember(classes, memberNames, owner, name, desc, true, new HashSet<>()); }
            @Override public String mapMethodName(String owner, String name, String desc) { return resolveMember(classes, memberNames, owner, name, desc, false, new HashSet<>()); }
            @Override public String mapInvokeDynamicMethodName(String name,String desc) {
                if(!desc.startsWith("("))return name;
                Type type=Type.getReturnType(desc);if(type.getSort()!=Type.OBJECT)return name;
                ClassNode owner=classes.get(type.getInternalName());if(owner==null)return name;
                Set<String> names=new HashSet<>();collectSamNames(classes,memberNames,owner,name,names,new HashSet<>());
                return names.size()==1?names.iterator().next():name;
            }
            @Override public String mapInvokeDynamicMethodName(String name,String desc,Handle bootstrap,Object... arguments){return mapInvokeDynamicMethodName(name,desc);}
        };
        int reflective = 0, flattened = 0, constants = 0, routedMethods = 0, routedEdges = 0, hotNativeOverrides = 0, indirectCalls=0, hotBlocks=0, hotFlowMethods=0;
        HotPaths hotPaths = new HotPaths(classes,config);
        MethodRegions.Result regions=config.reassemble&&config.mergeRegions?MethodRegions.merge(classes,config,hotPaths.methods,random):new MethodRegions.Result(0,0);
        SwiftGenerator swift = new SwiftGenerator(new Random(config.seed ^ 0x58f194adL));
        NativeStrings strings = new NativeStrings(new Random(config.seed ^ 0x719a45b3L));
        SwiftVm vm = new SwiftVm(new Random(config.seed ^ 0x681fab37L), strings);
        JavaVm javaVm = new JavaVm(strings,new Random(config.javaVirtualize?new SecureRandom().nextLong():config.seed ^ 0x261956fedL));
        swift.programs=javaVm.programs;
        Map<String,Integer> javaVmSkipped=new TreeMap<>();
        swift.strings = strings;
        if (config.virtualize) swift.vm = vm;
        Map<String,Integer> vmSkipped = new TreeMap<>();
        Set<String> extreme = new HashSet<>(); Set<MethodNode> nativeWrappers = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<MethodNode> flattenedNodes = Collections.newSetFromMap(new IdentityHashMap<>());
        for (ClassNode node : classes.values()) {
            if (!config.selected(node.name)) continue;
            Strength classStrength = Annotations.strength(node.invisibleAnnotations, Strength.valueOf(config.strength));
            if (classStrength == Strength.EXTREME) extreme.add(node.name);
            for (MethodNode method : node.methods) {
                boolean javaRequested=Annotations.has(method.invisibleAnnotations,"JavaVirtualize")||Annotations.has(node.invisibleAnnotations,"JavaVirtualize");
                if(javaRequested&&!method.name.startsWith("<")) {
                    if(!config.javaVirtualize||Annotations.mixin(node))throw new IllegalArgumentException("@JavaVirtualize requires javaVirtualize=true and a non-Mixin method: "+node.name+"."+method.name);
                    javaVm.convert(node.name,method,remapper);nativeWrappers.add(method);if(hotPaths.methods.contains(method))hotNativeOverrides++;continue;
                }
                boolean requested = Annotations.has(method.invisibleAnnotations, "Native") || Annotations.has(node.invisibleAnnotations, "Native") || Annotations.has(method.invisibleAnnotations, "Virtualize") || Annotations.has(node.invisibleAnnotations, "Virtualize");
                if(hotPaths.methods.contains(method)&&!requested) { if(config.virtualize)vmSkipped.merge("hot path",1,Integer::sum);continue; }
                if(hotPaths.methods.contains(method)&&requested)hotNativeOverrides++;
                if (config.virtualize && !method.name.startsWith("<") && !Annotations.mixin(node) && !Annotations.has(method.invisibleAnnotations,"Keep") && (requested || vm.reason(method)==null)) {
                    vm.convert(node.name,method,remapper);nativeWrappers.add(method);
                } else if (!method.name.startsWith("<") && requested) {
                    if (Annotations.mixin(node)) throw new IllegalArgumentException("@Native on Mixin methods is not supported: " + node.name + "." + method.name);
                    swift.convert(node.name, method, remapper); nativeWrappers.add(method);
                } else {
                    if(config.virtualize && !method.name.startsWith("<")) vmSkipped.merge(Annotations.mixin(node)?"Mixin method":String.valueOf(vm.reason(method)),1,Integer::sum);
                    String reason=javaVm.reason(method);
                    if(config.javaVirtualize&&!Annotations.mixin(node)&&!Annotations.has(method.invisibleAnnotations,"Keep")&&reason==null) {
                        javaVm.convert(node.name,method,remapper);nativeWrappers.add(method);
                    } else {
                        if(config.javaVirtualize)javaVmSkipped.merge(Annotations.mixin(node)?"Mixin method":String.valueOf(reason),1,Integer::sum);
                        reflective += BytecodePasses.reflect(method, classes, config, remapper);
                    }
                }
            }
            rewriteSymbolicStrings(node, classNames);
        }
        Set<MethodNode> unmoved=Collections.newSetFromMap(new IdentityHashMap<>());unmoved.addAll(nativeWrappers);unmoved.addAll(hotPaths.methods);
        for(ClassNode node:classes.values())for(MethodNode method:node.methods)if(javaVm.referencedMethods.contains(node.name+"."+method.name+method.desc))unmoved.add(method);
        Reassembler.Result assembled = config.reassemble ? new Reassembler(classes,random).run(extreme,unmoved) : new Reassembler.Result(0,0,0);
        int extracted = config.reassemble ? assembled.moved() : BytecodePasses.split(classes, extreme, random, unmoved);
        // Helpers are born in the original package and participate in the same relocation.
        for(ClassNode node:classes.values()) if(config.selected(node.name) && !classNames.containsKey(node.name) && !pinClasses.contains(node.name)) classNames.put(node.name,layout.name(node.name));
        for (ClassNode node : classes.values()) {
            if (!config.selected(node.name)) continue;
            Strength classStrength = Annotations.strength(node.invisibleAnnotations, Strength.valueOf(config.strength));
            BytecodePasses.eraseDebug(node);
            for (MethodNode method : node.methods) {
                if (method.instructions.size() == 0) continue;
                if(config.hotControlFlow&&config.nativeStrings&&hotPaths.methods.contains(method)&&!nativeWrappers.contains(method)){
                    int blocks=HotFlow.transform(node.name,method,random,strings);hotBlocks+=blocks;if(blocks>0)hotFlowMethods++;
                    if(!Annotations.mixin(node))indirectCalls+=IndirectCalls.transform(method,classes,strings,remapper);
                }
                if (nativeWrappers.contains(method) || hotPaths.methods.contains(method)) continue;
                Strength strength = Annotations.strength(method.invisibleAnnotations, classStrength);
                if (strength != Strength.STANDARD) {
                    if (Flow.flatten(node.name, method, random, strength == Strength.EXTREME)) { flattened++; flattenedNodes.add(method); }
                    else {
                        int routed = strength == Strength.EXTREME ? EdgeFlow.route(method,random) : 0;
                        if(routed>0) { routedMethods++; routedEdges+=routed; }
                        else notes.add("Flow kept structurally intact: " + node.name + "." + method.name + method.desc);
                    }
                }
                constants += BytecodePasses.constants(method, random, config.encodeStrings && !config.nativeStrings);
                if(config.nativeStrings)for(AbstractInsnNode instruction:method.instructions.toArray())if(instruction instanceof LdcInsnNode ldc&&ldc.cst instanceof Integer value)method.instructions.set(ldc,strings.integer(value));
                if(config.nativeStrings&&!Annotations.mixin(node))indirectCalls+=IndirectCalls.transform(method,classes,strings,remapper);
            }
            if(config.nativeStrings) {
                constants+=strings.numbers(node);strings.transform(node);
            }
        }
        Map<String,Integer> stringReport = strings.report(classes);
        int runtimeFlattenedHandlers=0;
        for (String simple : runtime) {
            String name = "dev/veil/runtime/" + simple;
            if (classes.containsKey(name)) throw new IllegalArgumentException("Reserved runtime class in input: " + name);
            try (InputStream input = Transformer.class.getResourceAsStream("/" + name + ".class")) {
                if (input == null) throw new IllegalStateException("Missing tool runtime: " + name);
                ClassNode node = new ClassNode(); new ClassReader(input).accept(node, ClassReader.EXPAND_FRAMES); classes.put(name, node);
                if(simple.startsWith("VirtualMachine"))javaVm.specialize(node);
                if(simple.startsWith("VirtualMachine$Handlers"))for(MethodNode method:node.methods)
                    if(Flow.flatten(name,method,random,true)||Flow.flatten(name,method,random,false)){flattenedNodes.add(method);flattened++;runtimeFlattenedHandlers++;}
                Set<String> occupied = new HashSet<>();
                node.fields.forEach(f -> occupied.add(f.name)); node.methods.forEach(m -> occupied.add(m.name));
                for (FieldNode field : node.fields) memberNames.put(fieldKey(name,field.name,field.desc),fresh(occupied,random));
                // Static runtime methods have no external overriding contract. Native exports use this same map.
                for (MethodNode method : node.methods) if (!method.name.startsWith("<") && ((method.access & (ACC_STATIC|ACC_PRIVATE)) != 0||simple.equals("VirtualMachine$Program")))
                    memberNames.put(methodKey(name,method.name,method.desc),fresh(occupied,random));
                BytecodePasses.eraseDebug(node);
            }
        }
        TreeMap<String, ClassNode> mapped = new TreeMap<>();
        Set<String> computeFrames = new HashSet<>();
        for (ClassNode node : classes.values()) {
            Annotations.eraseDirectives(node);
            ClassNode out = new ClassNode(); node.accept(new ClassRemapper(out, remapper)); mapped.put(out.name, out);
            for (int i=0;i<node.methods.size();i++) if (flattenedNodes.contains(node.methods.get(i))) {
                MethodNode method=out.methods.get(i); computeFrames.add(out.name+"."+method.name+method.desc);
            }
        }
        mixins.rewrite(classNames, config.mergeMixinConfigs);
        layout.resources(resources);
        rewriteResources(resources, classNames, remapper, awPath);
        if (swift.size() > 0 || vm.size() > 0 || javaVm.size()>0 || config.nativeStrings) {
            String bridge = remapper.map("dev/veil/runtime/NativeBridge");
            Map<String,byte[]> nativeBundle = swift.compile(config, bridge, remapper);
            resources.putAll(nativeBundle);
            configureNativeDependencies(mapped.get(bridge), remapper.mapMethodName("dev/veil/runtime/NativeBridge","dependencies","()[Ljava/lang/String;"), nativeBundle);
        }
        try (Hierarchy hierarchy = new Hierarchy(mapped, config.classpath)) {
            for (ClassNode node : mapped.values()) {
                ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS) {
                    @Override protected String getCommonSuperClass(String a, String b) { return hierarchy.common(a, b); }
                };
                node.accept(new ClassVisitor(ASM9,writer) {
                    @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions) {
                        // Unchanged control flow keeps the input's remapped frames, avoiding
                        // attempts to resolve intermediary game classes from a named classpath.
                        writer.setFlags(computeFrames.contains(node.name+"."+name+descriptor) ? ClassWriter.COMPUTE_FRAMES : ClassWriter.COMPUTE_MAXS);
                        return super.visitMethod(access,name,descriptor,signature,exceptions);
                    }
                }); resources.put(node.name + ".class", writer.toByteArray());
            }
        }
        Path output = Path.of(config.output).toAbsolutePath(); Files.createDirectories(output.getParent());
        Path temporary = Files.createTempFile(output.getParent(), ".veil-", ".jar");
        try {
            try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(temporary))) {
                for (var entry : resources.entrySet()) { JarEntry e = new JarEntry(entry.getKey()); e.setTime(0); jar.putNextEntry(e); jar.write(entry.getValue()); jar.closeEntry(); }
            }
            try { Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
        Report report = new Report(classNames, memberNames, flattened, extracted, reflective, constants, swift.size() + vm.size(), notes);
        Files.writeString(config.work().resolve("mapping.json"), new GsonBuilder().setPrettyPrinting().create().toJson(report));
        Map<String,Object> coverage = new LinkedHashMap<>();
        coverage.put("packages",layout.packages);coverage.put("virtualizedMethods",vm.size());coverage.put("vmSkipped",vmSkipped);
        coverage.put("javaVirtualizedMethods",javaVm.size());coverage.put("javaVmSkipped",javaVmSkipped);coverage.put("payloadCipher","ChaCha20 / fresh random keys and nonces");
        coverage.put("javaVmFusedInstructions",javaVm.fusedInstructions);coverage.put("javaVmProgramStorage","independent native pages; no canonical opcode map or logical instruction index");
        coverage.put("runtimeFlattenedHandlers",runtimeFlattenedHandlers);
        coverage.put("indirectCalls",indirectCalls);
        coverage.put("hotReorderedBlocks",hotBlocks);coverage.put("hotFlowMethods",hotFlowMethods);
        coverage.put("hotMethods",hotPaths.methods.size());coverage.put("hotRoots",hotPaths.roots);coverage.put("hotNativeOverrides",hotNativeOverrides);coverage.put("hotMethodNames",hotPaths.names);
        coverage.put("routedMethods",routedMethods);coverage.put("routedEdges",routedEdges);
        coverage.put("reassembledMethods",assembled.moved());coverage.put("removedPrivateMethods",assembled.removed());coverage.put("sharedShardClasses",assembled.shards());coverage.put("strings",stringReport);
        coverage.put("mergedRegionMethods",regions.methods());coverage.put("mergedRegions",regions.regions());
        Files.writeString(config.work().resolve("coverage.json"),new GsonBuilder().setPrettyPrinting().create().toJson(coverage));
        return report;
    }
    private static void configureNativeDependencies(ClassNode bridge,String name,Map<String,byte[]> bundle) {
        List<String> dependencies=bundle.keySet().stream().filter(path->path.endsWith(".dll")&&!path.endsWith("/veil.dll"))
            .map(path->path.substring(path.lastIndexOf('/')+1)).toList();
        MethodNode method=bridge.methods.stream().filter(m->m.name.equals(name)&&m.desc.equals("()[Ljava/lang/String;")).findFirst().orElseThrow();
        method.instructions.clear();
        method.instructions.add(new LdcInsnNode(dependencies.size()));method.instructions.add(new TypeInsnNode(ANEWARRAY,"java/lang/String"));
        for(int i=0;i<dependencies.size();i++) {
            method.instructions.add(new InsnNode(DUP));method.instructions.add(new LdcInsnNode(i));
            method.instructions.add(new LdcInsnNode(dependencies.get(i)));method.instructions.add(new InsnNode(AASTORE));
        }
        method.instructions.add(new InsnNode(ARETURN));method.maxStack=4;method.maxLocals=0;
    }
    private static String fresh(Set<String> used, Random random) { String name; do { name = "v" + Long.toUnsignedString(random.nextLong(), 36); } while (!used.add(name)); return name; }
    private static void collectSamNames(Map<String,ClassNode> classes,Map<String,String> names,ClassNode owner,String name,Set<String> out,Set<String> seen){
        if(!seen.add(owner.name))return;for(MethodNode m:owner.methods)if(m.name.equals(name)&&(m.access&ACC_STATIC)==0)out.add(names.getOrDefault(methodKey(owner.name,name,m.desc),name));
        for(String s:owner.interfaces){ClassNode p=classes.get(s);if(p!=null)collectSamNames(classes,names,p,name,out,seen);}
    }
    private static String resolveMember(Map<String, ClassNode> classes, Map<String, String> names, String owner, String name, String desc, boolean field, Set<String> visited) {
        if (!visited.add(owner)) return name;
        ClassNode node = classes.get(owner); if (node == null) return name;
        boolean declared = field ? node.fields.stream().anyMatch(f -> f.name.equals(name) && f.desc.equals(desc))
            : node.methods.stream().anyMatch(m -> m.name.equals(name) && m.desc.equals(desc));
        if (declared) return names.getOrDefault(field ? fieldKey(owner, name, desc) : methodKey(owner, name, desc), name);
        for (String parent : node.interfaces) { String mapped = resolveMember(classes, names, parent, name, desc, field, visited); if (!mapped.equals(name)) return mapped; }
        return node.superName == null ? name : resolveMember(classes, names, node.superName, name, desc, field, visited);
    }
    private static void rewriteSymbolicStrings(ClassNode node, Map<String, String> names) {
        for (List<AnnotationNode> annotations : Arrays.asList(node.visibleAnnotations, node.invisibleAnnotations)) {
            AnnotationNode mixin = Annotations.find(annotations, "Lorg/spongepowered/asm/mixin/Mixin;");
            Object targets = Annotations.value(mixin, "targets");
            if (targets instanceof List<?> values) {
                @SuppressWarnings("unchecked") List<Object> writable = (List<Object>) values;
                writable.replaceAll(v -> v instanceof String s ? MixinMetadata.remapText(s, names) : v);
            }
        }
        for (MethodNode method : node.methods) for (AbstractInsnNode n : method.instructions.toArray()) {
            if(method.name.equals("$deserializeLambda$") && n instanceof LdcInsnNode ldc && ldc.cst instanceof String text) ldc.cst=MixinMetadata.remapText(text,names);
            if (!(n instanceof MethodInsnNode call)) continue;
            boolean classLookup = call.owner.equals("java/lang/Class") && call.name.equals("forName") && call.desc.equals("(Ljava/lang/String;)Ljava/lang/Class;")
                || call.owner.equals("java/lang/ClassLoader") && call.name.equals("loadClass") && call.desc.equals("(Ljava/lang/String;)Ljava/lang/Class;");
            AbstractInsnNode previous = n.getPrevious(); while (previous != null && previous.getOpcode() < 0) previous = previous.getPrevious();
            if (classLookup && previous instanceof LdcInsnNode ldc && ldc.cst instanceof String s) ldc.cst = MixinMetadata.remapText(s, names);
        }
        if (Annotations.mixin(node)) for (MethodNode method : node.methods) {
            for (List<AnnotationNode> list : Arrays.asList(method.visibleAnnotations, method.invisibleAnnotations))
                if (list != null) for (AnnotationNode a : list) if (a.desc.startsWith("Lorg/spongepowered/asm/mixin/") || a.desc.startsWith("Lcom/llamalad7/mixinextras/")) rewriteAnnotation(a, names);
        }
    }
    @SuppressWarnings("unchecked")
    private static void rewriteAnnotation(AnnotationNode a, Map<String, String> names) {
        if (a.values == null) return;
        for (int i = 1; i < a.values.size(); i += 2) a.values.set(i, symbolicAnnotationValue(a.values.get(i), names));
    }
    @SuppressWarnings("unchecked")
    private static Object symbolicAnnotationValue(Object value, Map<String, String> names) {
        if (value instanceof String s) return MixinMetadata.remapText(s, names);
        if (value instanceof AnnotationNode a) rewriteAnnotation(a, names);
        if (value instanceof List<?> list) ((List<Object>) list).replaceAll(v -> symbolicAnnotationValue(v, names));
        return value;
    }
    private static String fieldKey(String owner, String name, String desc) { return owner + "." + name + ":" + desc; }
    private static String methodKey(String owner, String name, String desc) { return owner + "." + name + desc; }
    private static String accessWidener(Map<String, byte[]> resources) {
        if (!resources.containsKey("fabric.mod.json")) return null;
        JsonObject fabric = JsonParser.parseString(new String(resources.get("fabric.mod.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        return fabric.has("accessWidener") ? fabric.get("accessWidener").getAsString() : null;
    }
    private static void rewriteResources(Map<String, byte[]> resources, Map<String, String> names, Remapper remapper, String awPath) throws IOException {
        if (awPath != null) {
            StringBuilder out = new StringBuilder();
            for (String line : new String(resources.get(awPath), StandardCharsets.UTF_8).split("\\R")) {
                String stripped = line.strip();
                if (stripped.isEmpty() || stripped.startsWith("#") || stripped.startsWith("accessWidener")) { out.append(line).append('\n'); continue; }
                String[] parts = stripped.split("\\s+");
                if (parts.length >= 3) parts[2] = names.getOrDefault(parts[2], parts[2]);
                if (parts.length >= 5) parts[4] = MixinMetadata.remapText(parts[4], names);
                out.append(String.join("\t", parts)).append('\n');
            }
            resources.put(awPath, out.toString().getBytes(StandardCharsets.UTF_8));
        }
        for (String path : new ArrayList<>(resources.keySet())) if (path.startsWith("META-INF/services/")) {
            String text = new String(resources.remove(path), StandardCharsets.UTF_8); StringBuilder out = new StringBuilder();
            for (String line : text.split("\\R")) {
                int comment = line.indexOf('#'); String name = (comment >= 0 ? line.substring(0, comment) : line).strip();
                out.append(MixinMetadata.remapText(name, names)); if (comment >= 0) out.append(' ').append(line.substring(comment)); out.append('\n');
            }
            String newPath = "META-INF/services/" + MixinMetadata.remapText(path.substring("META-INF/services/".length()), names);
            resources.put(newPath, out.toString().getBytes(StandardCharsets.UTF_8));
        }
        byte[] manifest = resources.get("META-INF/MANIFEST.MF");
        if (manifest != null) {
            Manifest m = new Manifest(new ByteArrayInputStream(manifest));
            List<Attributes> attributes = new ArrayList<>(m.getEntries().values()); attributes.add(m.getMainAttributes());
            for (Attributes a : attributes) {
                for (Object key : new ArrayList<>(a.keySet())) {
                    if (key.toString().toLowerCase(Locale.ROOT).contains("digest")) a.remove(key);
                    else a.put(key, MixinMetadata.remapText(a.get(key).toString(), names));
                }
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream(); m.write(out); resources.put("META-INF/MANIFEST.MF", out.toByteArray());
        }
    }
}
