package dev.veil.engine;
import com.google.gson.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import javax.tools.ToolProvider;
import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

class TransformerTest {
    @TempDir Path temporary;
    Path fixture(String resource) throws Exception {
        Path source = temporary.resolve(resource.replace(".txt", ""));
        try (InputStream input = getClass().getResourceAsStream("/" + resource)) { Files.write(source, input.readAllBytes()); }
        Path compiled = temporary.resolve("compiled-" + resource); Files.createDirectories(compiled);
        String annotations = Path.of(dev.veil.annotation.Native.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        List<String> compile = new ArrayList<>(List.of("--release", "25", "-g", "-cp", annotations, "-d", compiled.toString(), source.toString()));
        if (resource.equals("NativeFixture.java.txt")) {
            Path smoke = temporary.resolve("NativeSmoke.java");
            Files.writeString(smoke,"""
                package sample;
                public class NativeSmoke {
                    public static void main(String[] args) {
                        NativeFixture f = new NativeFixture();
                        long total=0;
                        for(int i=0;i<50;i++) total += f.access(i,Long.MIN_VALUE+i)+NativeFixture.assign(i);
                        try { NativeFixture.divide(3,0); throw new AssertionError(); } catch(ArithmeticException expected) {}
                        System.out.print(total+":"+NativeFixture.divide(Integer.MIN_VALUE,-1));
                    }
                }
                """);
            compile.add(smoke.toString());
        }
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, compile.toArray(String[]::new)));
        Path jar = temporary.resolve(resource + ".jar");
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar)); var files = Files.walk(compiled)) {
            for (Path p : files.filter(Files::isRegularFile).toList()) {
                byte[] bytes = Files.readAllBytes(p);
                if(p.getFileName().toString().equals("Fixture.class")) {
                    ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
                    Handle bootstrap=new Handle(H_INVOKESTATIC,"java/lang/invoke/ConstantBootstraps","explicitCast","(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;",false);
                    ConstantDynamic inner=new ConstantDynamic("inner","Ljava/lang/String;",bootstrap,"deep-native-constant");
                    MethodNode method=new MethodNode(ACC_PUBLIC|ACC_STATIC,"dynamic","()Ljava/lang/String;",null,null);
                    method.instructions.add(new LdcInsnNode(new ConstantDynamic("outer","Ljava/lang/String;",bootstrap,inner)));method.instructions.add(new InsnNode(ARETURN));method.maxStack=1;
                    node.methods.add(method);ClassWriter writer=new ClassWriter(0);node.accept(writer);bytes=writer.toByteArray();
                }
                if (p.getFileName().toString().equals("NativeFixture.class")) {
                    ClassNode node = new ClassNode(); new ClassReader(bytes).accept(node,0);
                    node.methods.stream().filter(m -> m.name.equals("math")).findFirst().orElseThrow().instructions.insert(new InsnNode(NOP));
                    ClassWriter writer = new ClassWriter(0); node.accept(writer); bytes = writer.toByteArray();
                }
                put(out, compiled.relativize(p).toString().replace('\\', '/'), bytes);
            }
        }
        return jar;
    }
    Config config(Path input) {
        Config c = new Config(); c.input = input.toString(); c.output = temporary.resolve("out.jar").toString();
        c.workDirectory = temporary.resolve("work").toString(); c.includePrefixes = List.of("sample"); c.compileNative = false; c.strength = "EXTREME";
        // Historical differential fixtures use their public API as the observation boundary.
        // Closed-world renaming and entry routing have dedicated integration tests below.
        c.renameMembers=false;c.hotControlFlow=false;c.mergeRegions=false;return c;
    }
    static URLClassLoader loader(Path file) throws Exception { return new URLClassLoader(new URL[]{file.toUri().toURL()}, ClassLoader.getPlatformClassLoader()); }
    static Object invoke(Class<?> type, String method, Class<?>[] types, Object... args) throws Exception { return type.getMethod(method, types).invoke(null, args); }
    void nativeConfig(Config c) {
        String compiler=System.getenv("VEIL_TEST_SWIFTC");Assumptions.assumeTrue(compiler!=null&&!compiler.isBlank());c.compileNative=true;c.swiftCompiler=compiler;
        c.swiftRuntimeDirectory=System.getenv().getOrDefault("VEIL_TEST_SWIFT_RUNTIME","");String sdk=System.getenv("VEIL_TEST_SWIFT_SDK");if(sdk!=null)c.swiftArguments=List.of("-sdk",sdk);
    }
    @Test void closedWorldNamesCoupledFlowHotLayoutAndPagedVm() throws Exception {
        Path input=fixture("ClosedWorldFixture.java.txt");
        for(boolean virtual:new boolean[]{false,true}){
            Config c=config(input);nativeConfig(c);c.renameMembers=true;c.hotControlFlow=true;c.nativeStrings=true;c.relocatePackages=true;c.javaVirtualize=virtual;c.reassemble=true;c.mergeRegions=true;
            c.schemaClasses=List.of("sample.ClosedWorldFixture$Child");
            c.output=temporary.resolve(virtual?"vm.jar":"flow.jar").toString();c.workDirectory=temporary.resolve(virtual?"vm-work":"flow-work").toString();
            var report=new Transformer().run(c);String owner="sample/ClosedWorldFixture";
            assertNotNull(report.members().get(owner+".render(ID)D"));
            assertNotNull(report.members().get(owner+"$Base.value:I"));
            assertNotNull(report.members().get(owner+"$Mode.JUMP:L"+owner+"$Mode;"));
            assertEquals(report.members().get(owner+"$Base.getValue()Ljava/lang/Number;"),report.members().get(owner+"$Child.getValue()Ljava/lang/Number;"));
            var coverage=JsonParser.parseString(Files.readString(c.work().resolve("coverage.json"))).getAsJsonObject();assertTrue(coverage.get("hotFlowMethods").getAsInt()>0);
            assertTrue(coverage.get("mergedRegionMethods").getAsInt()>0);
            assertEquals(8,coverage.get("runtimeFlattenedHandlers").getAsInt());
            if(virtual)assertTrue(coverage.get("javaVmFusedInstructions").getAsInt()>0);
            try(var before=loader(input);var after=new URLClassLoader(new URL[]{Path.of(c.output).toUri().toURL()},getClass().getClassLoader())){
                Class<?> a=before.loadClass(owner.replace('/','.')),b=after.loadClass(report.classes().get(owner).replace('/','.'));
                Random random=new Random(713);
                for(int i=0;i<160;i++){
                    int x=random.nextInt(),y=random.nextInt();
                    for(String name:List.of("intMath","fused"))assertEquals(invoke(a,name,new Class[]{int.class,int.class},x,y),invoke(b,report.members().get(owner+"."+name+"(II)I"),new Class[]{int.class,int.class},x,y));
                    for(String name:List.of("render","rate"))for(double value:new double[]{x,Double.NaN,Double.POSITIVE_INFINITY,-0.0})assertEquals(invoke(a,name,new Class[]{int.class,double.class},i%4,value),invoke(b,report.members().get(owner+"."+name+"(ID)D"),new Class[]{int.class,double.class},i%4,value));
                    for(String name:List.of("dispatch","handled"))assertEquals(invoke(a,name,new Class[]{int.class},i),invoke(b,report.members().get(owner+"."+name+"(I)I"),new Class[]{int.class},i));
                }
                assertEquals(7,invoke(b,report.members().get(owner+".reflect()I"),new Class[0]));
                assertEquals("JUMPSWIM",invoke(b,report.members().get(owner+".modes()Ljava/lang/String;"),new Class[0]));
                assertEquals(Double.doubleToRawLongBits(-0.0),Double.doubleToRawLongBits((Double)invoke(b,report.members().get(owner+".signedZero()D"),new Class[0])));
                assertEquals(0x123456789abcdef0L,invoke(b,report.members().get(owner+".wide()J"),new Class[0]));
                Class<?> child=after.loadClass(report.classes().get(owner+"$Child").replace('/','.'));assertEquals("{\"value\":7}",new Gson().toJson(child.getConstructor().newInstance()));
                Class<?> mode=after.loadClass(report.classes().get(owner+"$Mode").replace('/','.'));assertEquals("\"JUMP\"",new Gson().toJson(mode.getEnumConstants()[0]));
            }
        }
    }
    @Test void reassemblyPreservesProtectedAccessArraysHandlesAndReferenceFrames() throws Exception {
        Path input=fixture("ReassemblyFixture.java.txt"); Config c=config(input); c.reassemble=true; c.relocatePackages=true;
        var report=new Transformer().run(c);
        JsonObject coverage=JsonParser.parseString(Files.readString(c.work().resolve("coverage.json"))).getAsJsonObject();
        assertTrue(coverage.get("removedPrivateMethods").getAsInt()>0);
        try(var before=loader(input);var after=loader(Path.of(c.output))) {
            Class<?> a=before.loadClass("sample.ReassemblyFixture"),b=after.loadClass(report.classes().get("sample/ReassemblyFixture").replace('/','.'));
            Random random=new Random(912);
            for(int i=0;i<200;i++) {
                int value=random.nextInt();
                for(String method:List.of("direct","handle")) assertEquals(invoke(a,method,new Class[]{int.class},value),invoke(b,method,new Class[]{int.class},value));
                assertEquals(invoke(a,"cloneArray",new Class[]{int[].class},new int[]{value}),invoke(b,"cloneArray",new Class[]{int[].class},new int[]{value}));
                Object[] array={null,"text",31,"tail"};
                assertEquals(invoke(a,"references",new Class[]{Object[].class,int.class},array,value),invoke(b,"references",new Class[]{Object[].class,int.class},array,value));
            }
            var bytes=new ByteArrayInputStream(new byte[]{1,2});
            Object original=a.getConstructor(InputStream.class).newInstance(bytes),changed=b.getConstructor(InputStream.class).newInstance(bytes);
            java.io.FilterInputStream other=new java.io.BufferedInputStream(new ByteArrayInputStream(new byte[0]));
            assertEquals(a.getMethod("publicParent",java.io.FilterInputStream.class).invoke(original,other),b.getMethod("publicParent",java.io.FilterInputStream.class).invoke(changed,other));
            assertEquals(a.getMethod("protectedParent").invoke(original),b.getMethod("protectedParent").invoke(changed));
        }
    }
    void assertNativeNamesHidden(Config c,Transformer.Report report) throws Exception {
        assertNotEquals("sample/NativeFixture",report.classes().get("sample/NativeFixture"));
        String bridge=report.classes().get("dev/veil/runtime/NativeBridge");
        assertFalse(bridge.endsWith("/NativeBridge"));
        try(JarFile jar=new JarFile(c.output)) {
            assertNull(jar.getJarEntry("sample/NativeFixture.class"));
            List<String> nativeEntries=jar.stream().map(JarEntry::getName).filter(n->n.startsWith("META-INF/veil/native/")).toList();
            assertFalse(nativeEntries.stream().anyMatch(n->n.endsWith("libraries.list")));
            assertFalse(nativeEntries.stream().map(n->n.toLowerCase(Locale.ROOT)).anyMatch(n->n.contains("/vcruntime")||n.contains("/msvcp")));
            if(System.getProperty("os.name").startsWith("Windows")) assertEquals(2,nativeEntries.stream().filter(n->n.endsWith(".dll")).count());
            ClassNode node=new ClassNode();new ClassReader(jar.getInputStream(jar.getJarEntry(bridge+".class"))).accept(node,0);
            String swift=Files.readString(c.work().resolve("native/Veil.swift"));
            for(MethodNode method:node.methods) if((method.access&ACC_NATIVE)!=0) {
                assertFalse(Set.of("dispatch","vm","text0").contains(method.name));
                if(method.desc.equals("(I)Ljava/lang/String;")&&!c.nativeStrings&&!c.virtualize)continue;
                if(!c.virtualize&&method.name.equals(report.members().get("dev/veil/runtime/NativeBridge.vm(Ljava/lang/Object;IJJJJ)J")))continue;
                assertTrue(swift.contains("@_cdecl(\"Java_"+SwiftGenerator.jni(bridge)+"_"+SwiftGenerator.jni(method.name)+"\")"));
            }
        }
    }
    @Test void aggressiveLayoutVmNativeStringsAndReassembly() throws Exception {
        Path input=fixture("Fixture.java.txt");Config c=config(input);nativeConfig(c);
        c.nativeStrings=true;c.relocatePackages=true;c.virtualize=true;c.reassemble=true;
        var report=new Transformer().run(c);
        JsonObject coverage=JsonParser.parseString(Files.readString(c.work().resolve("coverage.json"))).getAsJsonObject();
        assertTrue(coverage.get("virtualizedMethods").getAsInt()>0);assertTrue(coverage.get("reassembledMethods").getAsInt()>0);
        assertEquals(2,coverage.get("hotMethods").getAsInt());assertEquals(0,coverage.get("hotNativeOverrides").getAsInt());
        try(JarFile jar=new JarFile(c.output)) {
            ClassNode transformed=new ClassNode();new ClassReader(jar.getInputStream(jar.getJarEntry(report.classes().get("sample/Fixture")+".class"))).accept(transformed,0);
            String helper=report.members().get("sample/Fixture.hotHelper(I)I");
            for(String name:List.of("renderHot",helper)) {
                MethodNode method=transformed.methods.stream().filter(m->m.name.equals(name)).findFirst().orElseThrow();
                assertFalse(Arrays.stream(method.instructions.toArray()).anyMatch(n->n instanceof LookupSwitchInsnNode));
                assertFalse(Arrays.stream(method.instructions.toArray()).anyMatch(n->n instanceof MethodInsnNode call&&call.owner.equals(report.classes().get("dev/veil/runtime/NativeBridge"))));
            }
            MethodNode constant=transformed.methods.stream().filter(m->m.name.equals("constant")).findFirst().orElseThrow();
            assertTrue(Arrays.stream(constant.instructions.toArray()).anyMatch(n->n instanceof LdcInsnNode ldc&&ldc.cst instanceof ConstantDynamic));
        }
        assertTrue(coverage.get("routedMethods").getAsInt()>0);
        assertEquals(0,coverage.getAsJsonObject("strings").get("remainingLdcStrings").getAsInt());
        assertEquals(0,coverage.getAsJsonObject("strings").get("remainingBootstrapStrings").getAsInt());
        assertFalse(report.classes().get("sample/Fixture").startsWith("sample/"));
        try(var before=loader(input);var after=loader(Path.of(c.output))){
            Class<?> a=before.loadClass("sample.Fixture"),b=after.loadClass(report.classes().get("sample/Fixture").replace('/','.'));
            Random random=new Random(591);
            for(int i=0;i<150;i++){
                int value=random.nextInt();long wide=random.nextLong();
                for(String name:List.of("calculate","sparse","reflection","lambda","exceptional","renderHot"))assertEquals(invoke(a,name,new Class[]{int.class},value),invoke(b,name,new Class[]{int.class},value),name);
                assertEquals(invoke(a,"wide",new Class[]{long.class,int.class},wide,value),invoke(b,"wide",new Class[]{long.class,int.class},wide,value));
                assertEquals(invoke(a,"concat",new Class[]{int.class,Object.class},value,i%2==0?null:"object"),invoke(b,"concat",new Class[]{int.class,Object.class},value,i%2==0?null:"object"));
                assertEquals(invoke(a,"objectFlow",new Class[]{Object.class,int.class},i%2==0?null:"input",value),invoke(b,"objectFlow",new Class[]{Object.class,int.class},i%2==0?null:"input",value));
                assertEquals(invoke(a,"referenceLoop",new Class[]{String.class,int.class},i%2==0?null:"input",value),invoke(b,"referenceLoop",new Class[]{String.class,int.class},i%2==0?null:"input",value));
            }
            assertEquals(invoke(a,"constant",new Class[0]),invoke(b,"constant",new Class[0]));
            assertEquals(invoke(a,"dynamic",new Class[0]),invoke(b,"dynamic",new Class[0]));
            assertEquals(invoke(a,"ordinary",new Class[0]),invoke(b,"ordinary",new Class[0]));assertEquals(true,invoke(b,"identity",new Class[0]));
            assertSame(b,invoke(b,"lookup",new Class[0]));assertEquals(20,invoke(b,"nested",new Class[0]));
            assertEquals("Pair[x=19, y=record-data]",invoke(b,"record",new Class[]{int.class},19));
        }
    }
    @Test void javaInterpreterObjectsFloatingPointArraysAndHandlers() throws Exception {
        Path input=fixture("JavaVmFixture.java.txt");Config c=config(input);nativeConfig(c);c.javaVirtualize=true;c.nativeStrings=true;c.relocatePackages=true;c.reassemble=true;
        var report=new Transformer().run(c);
        JsonObject coverage=JsonParser.parseString(Files.readString(c.work().resolve("coverage.json"))).getAsJsonObject();
        assertTrue(coverage.get("javaVirtualizedMethods").getAsInt()>=12,coverage.toString());
        try(var before=loader(input);var after=loader(Path.of(c.output))) {
            Class<?> a=before.loadClass("sample.JavaVmFixture"),b=after.loadClass(report.classes().get("sample/JavaVmFixture").replace('/','.'));
            Object original=a.getConstructor().newInstance(),changed=b.getConstructor().newInstance();Random random=new Random(726);
            for(int i=0;i<150;i++) {
                int x=i==0?0:random.nextInt();long y=random.nextLong();float f=random.nextFloat()*500-250;double d=i==0?0:random.nextDouble()*500-250;
                assertEquals(a.getMethod("objects",String.class,int.class).invoke(original,"abc",x),b.getMethod("objects",String.class,int.class).invoke(changed,"abc",x));
                assertEquals(invoke(a,"numbers",new Class[]{int.class,long.class,float.class,double.class},x,y,f,d),invoke(b,"numbers",new Class[]{int.class,long.class,float.class,double.class},x,y,f,d));
                assertEquals(invoke(a,"floats",new Class[]{float.class,double.class},f,d),invoke(b,"floats",new Class[]{float.class,double.class},f,d));
                for(String name:List.of("arrays","handled","select"))assertEquals(invoke(a,name,new Class[]{int.class},x),invoke(b,name,new Class[]{int.class},x));
                assertEquals(invoke(a,"references",new Class[]{Object.class},i%2==0?null:"text"),invoke(b,"references",new Class[]{Object.class},i%2==0?null:"text"));
                assertEquals(invoke(a,"bool",new Class[]{boolean.class,byte.class,char.class,short.class},i%2==0,(byte)x,(char)x,(short)x),invoke(b,"bool",new Class[]{boolean.class,byte.class,char.class,short.class},i%2==0,(byte)x,(char)x,(short)x));
                assertEquals(invoke(a,"arrayFailure",new Class[]{Object.class},i%2==0?"text":31),invoke(b,"arrayFailure",new Class[]{Object.class},i%2==0?"text":31));
            }
            for(double value:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,-0.0,0.0})assertEquals(invoke(a,"compare",new Class[]{double.class,double.class},value,0.0),invoke(b,"compare",new Class[]{double.class,double.class},value,0.0));
            assertSame(String[].class,invoke(b,"klass",new Class[0]));
            assertEquals("alpha:31",invoke(b,"varargs",new Class[]{Object[].class},(Object)new Object[]{"alpha",31}));
        }
    }
    @Test void virtualMachineNumericFieldAndExceptionDifferential() throws Exception {
        Path input=fixture("NativeFixture.java.txt");Config c=config(input);nativeConfig(c);c.virtualize=true;c.nativeStrings=true;c.relocatePackages=true;c.reassemble=true;
        var report=new Transformer().run(c);
        assertNativeNamesHidden(c,report);
        assertEquals(runWithoutSwiftPath(input,"sample.NativeSmoke"),runWithoutSwiftPath(Path.of(c.output),report.classes().get("sample/NativeSmoke").replace('/','.')));
        try(var before=loader(input);var after=loader(Path.of(c.output))){
            Class<?> a=before.loadClass("sample.NativeFixture"),b=after.loadClass(report.classes().get("sample/NativeFixture").replace('/','.'));
            Object original=a.getConstructor().newInstance(),changed=b.getConstructor().newInstance();Random random=new Random(61);
            for(int i=0;i<200;i++){
                int x=i==0?Integer.MIN_VALUE:random.nextInt(),y=i==0?-1:random.nextInt();long l=i==0?Long.MIN_VALUE:random.nextLong(),r=i==0?-1:random.nextLong();
                for(String name:List.of("math","divide"))assertEquals(invoke(a,name,new Class[]{int.class,int.class},x,y),invoke(b,name,new Class[]{int.class,int.class},x,y));
                for(String name:List.of("wide","remainder"))assertEquals(invoke(a,name,new Class[]{long.class,long.class},l,r),invoke(b,name,new Class[]{long.class,long.class},l,r));
                for(String name:List.of("loop","select"))assertEquals(invoke(a,name,new Class[]{int.class},x),invoke(b,name,new Class[]{int.class},x));
                for(String name:List.of("access","fields"))assertEquals(a.getMethod(name,int.class,long.class).invoke(original,x,l),b.getMethod(name,int.class,long.class).invoke(changed,x,l));
            }
            assertInstanceOf(ArithmeticException.class,assertThrows(InvocationTargetException.class,()->invoke(b,"divide",new Class[]{int.class,int.class},4,0)).getCause());
            assertInstanceOf(NullPointerException.class,assertThrows(InvocationTargetException.class,()->invoke(b,"nullField",new Class[0])).getCause());
        }
    }
    @Test void java25BehaviorAndRemapping() throws Exception {
        Path input = fixture("Fixture.java.txt"); Config c = config(input); var report = new Transformer().run(c);
        assertTrue(report.flattenedMethods() >= 4, report.toString()); assertTrue(report.extractedMethods() >= 2); assertTrue(report.reflectiveCalls() >= 3);
        try (var before = loader(input); var after = loader(Path.of(c.output))) {
            Class<?> a = before.loadClass("sample.Fixture"), b = after.loadClass(report.classes().get("sample/Fixture").replace('/', '.'));
            Random r = new Random(892);
            int[] edges = {0, 1, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, -1000, 7789};
            for (int i = 0; i < 250; i++) {
                int x = i < edges.length ? edges[i] : r.nextInt(); long y = r.nextLong();
                for (String method : List.of("calculate", "sparse", "reflection", "lambda", "exceptional"))
                    assertEquals(invoke(a, method, new Class[]{int.class}, x), invoke(b, method, new Class[]{int.class}, x), method + "(" + x + ")");
                assertEquals(invoke(a, "wide", new Class[]{long.class, int.class}, y, x), invoke(b, "wide", new Class[]{long.class, int.class}, y, x));
            }
            assertEquals("sample.Fixture", invoke(b, "ordinary", new Class[0]));
            assertEquals(true, invoke(b, "identity", new Class[0]));
            assertSame(b, invoke(b, "lookup", new Class[0]));
            assertEquals(20, invoke(b, "nested", new Class[0]));
            Object instance = b.getConstructor().newInstance(); assertEquals(7, b.getMethod("getA").invoke(instance)); assertEquals(13, b.getMethod("getB").invoke(instance));
        }
        byte[] first = Files.readAllBytes(Path.of(c.output)); new Transformer().run(c); assertArrayEquals(first, Files.readAllBytes(Path.of(c.output)), "deterministic seed");
    }
    @Test void mixinNamesRefmapAndOrder() throws Exception {
        Path input = temporary.resolve("mixins.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(input))) {
            put(jar, "sample/mix/A.class", mixin("sample/mix/A")); put(jar, "sample/mix/B.class", mixin("sample/mix/B"));
            put(jar, "fabric.mod.json", "{\"schemaVersion\":1,\"id\":\"fixture\",\"version\":\"1\",\"mixins\":[\"a.json\",\"b.json\",{\"config\":\"client.json\",\"environment\":\"client\"}]}");
            put(jar, "a.json", "{\"required\":true,\"package\":\"sample.mix\",\"mixins\":[\"A\"],\"refmap\":\"a.refmap.json\"}");
            put(jar, "b.json", "{\"required\":true,\"package\":\"sample.mix\",\"mixins\":[\"B\"],\"refmap\":\"b.refmap.json\"}");
            put(jar, "client.json", "{\"required\":true,\"package\":\"sample.mix\",\"client\":[\"B\"]}");
            put(jar, "a.refmap.json", "{\"mappings\":{\"sample/mix/A\":{\"tick()V\":\"Lnet/minecraft/class_1;method_1()V\"}},\"data\":{\"named:intermediary\":{\"sample/mix/A\":{\"tick()V\":\"method_1()V\"}}}}");
            put(jar, "b.refmap.json", "{\"mappings\":{\"sample/mix/B\":{\"tick()V\":\"Lnet/minecraft/class_2;method_2()V\"}}}");
        }
        Config c = config(input); var report = new Transformer().run(c);
        try (JarFile jar = new JarFile(c.output)) {
            JsonArray declarations = json(jar, "fabric.mod.json").getAsJsonArray("mixins"); assertEquals(2, declarations.size());
            JsonObject merged = json(jar, declarations.get(0).getAsString()); JsonArray list = merged.getAsJsonArray("mixins");
            assertEquals("sample.mix", merged.get("package").getAsString());
            assertEquals(report.classes().get("sample/mix/A").replace('/', '.'), merged.get("package").getAsString() + "." + list.get(0).getAsString());
            assertEquals(report.classes().get("sample/mix/B").replace('/', '.'), merged.get("package").getAsString() + "." + list.get(1).getAsString());
            JsonObject refs = json(jar, merged.get("refmap").getAsString());
            assertTrue(refs.getAsJsonObject("mappings").has(report.classes().get("sample/mix/A")));
            assertTrue(refs.getAsJsonObject("data").getAsJsonObject("named:intermediary").has(report.classes().get("sample/mix/A")));
            assertEquals("client", declarations.get(1).getAsJsonObject().get("environment").getAsString());
        }
    }
    @Test void nativeRejectsUnsupportedInstructionsRatherThanPublishingBrokenJar() throws Exception {
        MethodNode m = new MethodNode(ACC_PUBLIC | ACC_STATIC, "abs", "(I)I", null, null);
        m.instructions.add(new VarInsnNode(ILOAD, 0)); m.instructions.add(new MethodInsnNode(INVOKESTATIC, "java/lang/Math", "abs", "(I)I", false)); m.instructions.add(new InsnNode(IRETURN)); m.maxLocals=1; m.maxStack=1;
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new SwiftGenerator(new Random(1)).convert("sample/Unsupported",m));
        assertTrue(e.getMessage().contains("sample/Unsupported.abs(I)I")); assertTrue(e.getMessage().contains("opcode 184"));
        assertEquals(3,m.instructions.size());
    }
    @Test void nativeDifferentialWhenSwiftIsConfigured() throws Exception {
        String compiler = System.getenv("VEIL_TEST_SWIFTC"); Assumptions.assumeTrue(compiler != null && !compiler.isBlank(), "Set VEIL_TEST_SWIFTC to run real Swift/JNI integration");
        Path input = fixture("NativeFixture.java.txt"); Config c = config(input); c.compileNative = true; c.swiftCompiler = compiler;
        c.swiftRuntimeDirectory = System.getenv().getOrDefault("VEIL_TEST_SWIFT_RUNTIME", "");
        String sdk = System.getenv("VEIL_TEST_SWIFT_SDK"); if (sdk != null) c.swiftArguments = List.of("-sdk", sdk);
        var report = new Transformer().run(c); assertEquals(11, report.nativeMethods());
        assertNativeNamesHidden(c,report);
        try (var before = loader(input); var after = loader(Path.of(c.output))) {
            Class<?> a = before.loadClass("sample.NativeFixture"), b = after.loadClass(report.classes().get("sample/NativeFixture").replace('/', '.'));
            Object original = a.getConstructor().newInstance(), transformed = b.getConstructor().newInstance();
            Random r = new Random(94);
            for (int i = 0; i < 200; i++) {
                int x = i == 0 ? Integer.MIN_VALUE : r.nextInt(), y = i == 0 ? -1 : r.nextInt(); long l = i == 0 ? Long.MIN_VALUE : r.nextLong(), k = i == 0 ? -1 : r.nextLong();
                for (String method : List.of("math", "divide")) assertEquals(invoke(a, method, new Class[]{int.class,int.class},x,y),invoke(b, method,new Class[]{int.class,int.class},x,y));
                for (String method : List.of("wide", "remainder")) assertEquals(invoke(a, method,new Class[]{long.class,long.class},l,k),invoke(b,method,new Class[]{long.class,long.class},l,k));
                for (String method : List.of("loop", "select")) assertEquals(invoke(a,method,new Class[]{int.class},x),invoke(b,method,new Class[]{int.class},x));
                assertEquals(invoke(a,"narrow",new Class[]{long.class},l),invoke(b,"narrow",new Class[]{long.class},l));
                assertEquals(invoke(a,"assign",new Class[]{long.class},l),invoke(b,"assign",new Class[]{long.class},l));
                assertEquals(a.getMethod("access",int.class,long.class).invoke(original,x,l), b.getMethod("access",int.class,long.class).invoke(transformed,x,l));
                assertEquals(a.getMethod("fields",int.class,long.class).invoke(original,x,l), b.getMethod("fields",int.class,long.class).invoke(transformed,x,l));
            }
            InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> invoke(b,"divide",new Class[]{int.class,int.class},123,0));
            assertInstanceOf(ArithmeticException.class, exception.getCause());
            InvocationTargetException nullField = assertThrows(InvocationTargetException.class, () -> invoke(b,"nullField",new Class[0]));
            assertInstanceOf(NullPointerException.class,nullField.getCause());
        }
        assertEquals(runWithoutSwiftPath(input,"sample.NativeSmoke"), runWithoutSwiftPath(Path.of(c.output),report.classes().get("sample/NativeSmoke").replace('/','.')));
    }
    String runWithoutSwiftPath(Path jar, String main) throws Exception {
        String executable=Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").startsWith("Windows")?"java.exe":"java").toString();
        ProcessBuilder builder=new ProcessBuilder(executable,"-Xverify:all","-Xcheck:jni","--enable-native-access=ALL-UNNAMED","-cp",jar.toString(),main);
        for(String key:new ArrayList<>(builder.environment().keySet())) if(key.equalsIgnoreCase("PATH")) {
            String filtered=Arrays.stream(builder.environment().get(key).split(java.io.File.pathSeparator)).filter(p->!p.toLowerCase(Locale.ROOT).contains("swift")).collect(java.util.stream.Collectors.joining(java.io.File.pathSeparator));
            builder.environment().put(key,filtered);
        }
        Path log=temporary.resolve("child-"+main+".log");
        Process process=builder.redirectErrorStream(true).redirectOutput(log.toFile()).start();
        if(!process.waitFor(30,java.util.concurrent.TimeUnit.SECONDS)) { process.destroyForcibly(); fail("Native child JVM timed out"); }
        assertEquals(0,process.exitValue(),Files.readString(log)); return Files.readString(log);
    }
    static byte[] mixin(String name) {
        ClassWriter cw = new ClassWriter(0); cw.visit(V25, ACC_PUBLIC, name, null, "java/lang/Object", null);
        AnnotationVisitor a = cw.visitAnnotation("Lorg/spongepowered/asm/mixin/Mixin;", false); AnnotationVisitor targets = a.visitArray("targets"); targets.visit(null,"net.minecraft.SomeTarget"); targets.visitEnd(); a.visitEnd();
        MethodVisitor m = cw.visitMethod(ACC_PRIVATE | ACC_STATIC,"handler","(I)I",null,null); m.visitCode(); m.visitVarInsn(ILOAD,0); m.visitInsn(ICONST_1); m.visitInsn(IADD); m.visitInsn(IRETURN); m.visitMaxs(2,1); m.visitEnd(); cw.visitEnd(); return cw.toByteArray();
    }
    static void put(JarOutputStream jar, String name, String value) throws IOException { put(jar,name,value.getBytes(StandardCharsets.UTF_8)); }
    static void put(JarOutputStream jar, String name, byte[] value) throws IOException { jar.putNextEntry(new JarEntry(name)); jar.write(value); jar.closeEntry(); }
    static JsonObject json(JarFile jar, String name) throws IOException { try (InputStream input = jar.getInputStream(jar.getJarEntry(name))) { return JsonParser.parseString(new String(input.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject(); } }
}
