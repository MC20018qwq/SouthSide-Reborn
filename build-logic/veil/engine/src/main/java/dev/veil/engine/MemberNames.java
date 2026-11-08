package dev.veil.engine;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Closed-world member naming. Visibility is not an exemption; external contracts are. */
final class MemberNames implements AutoCloseable {
    private final Map<String,ClassNode> input,types=new HashMap<>();
    private final Config config;
    private final Set<String> pinnedClasses,pinnedOwners;
    private final Map<String,String> parent=new HashMap<>(),pins=new TreeMap<>();
    private final Map<String,MethodNode> methods=new TreeMap<>();
    private final URLClassLoader loader;
    private final List<Lookup> lookups=new ArrayList<>();
    private final List<String> notes;
    private final Set<String> schemas=new HashSet<>();
    record Lookup(LdcInsnNode literal,String owner,String name,boolean field) {}
    MemberNames(Map<String,ClassNode> input,Config config,Set<String> pinnedClasses,Set<String> pinnedOwners,List<String> notes)throws Exception {
        this.input=input;this.config=config;this.pinnedClasses=pinnedClasses;this.pinnedOwners=pinnedOwners;this.notes=notes;types.putAll(input);
        URL[] urls=new URL[config.classpath.size()];for(int i=0;i<urls.length;i++)urls[i]=Path.of(config.classpath.get(i)).toUri().toURL();
        loader=new URLClassLoader(urls,ClassLoader.getPlatformClassLoader());
    }
    static String method(String owner,String name,String desc){return owner+"."+name+desc;}
    static String field(String owner,String name,String desc){return owner+"."+name+":"+desc;}
    private ClassNode type(String name) {
        if(types.containsKey(name))return types.get(name);
        ClassNode value=null;try(var stream=loader.getResourceAsStream(name+".class")){
            if(stream!=null){value=new ClassNode();new ClassReader(stream).accept(value,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);}
        }catch(IOException e){throw new UncheckedIOException(e);}types.put(name,value);return value;
    }
    private List<ClassNode> ancestors(ClassNode node,Set<String> missing){
        List<ClassNode> result=new ArrayList<>();Set<String> seen=new HashSet<>();ArrayDeque<String> q=new ArrayDeque<>();q.add(node.name);
        while(!q.isEmpty()){String name=q.remove();if(!seen.add(name))continue;ClassNode n=type(name);if(n==null){missing.add(name);continue;}result.add(n);if(n.superName!=null)q.add(n.superName);q.addAll(n.interfaces);}return result;
    }
    private String root(String key){String p=parent.computeIfAbsent(key,k->k);if(!p.equals(key)){p=root(p);parent.put(key,p);}return p;}
    private void union(String a,String b){a=root(a);b=root(b);if(!a.equals(b))parent.put(b,a);}
    private static boolean virtual(MethodNode m){return !m.name.startsWith("<")&&(m.access&(ACC_PRIVATE|ACC_STATIC))==0;}
    private boolean eligible(ClassNode c){return config.selected(c.name)&&!pinnedClasses.contains(c.name)&&!pinnedOwners.contains(c.name)&&(c.access&(ACC_RECORD|ACC_ANNOTATION))==0;}
    private static boolean keep(List<AnnotationNode> a){return Annotations.has(a,"Keep")||Annotations.mixinMember(a);}
    Map<String,String> plan(Random random)throws Exception {
        discoverSchemas();
        for(ClassNode c:input.values())for(MethodNode m:c.methods){String k=method(c.name,m.name,m.desc);methods.put(k,m);root(k);
            if(!eligible(c)||m.name.startsWith("<")||(m.access&ACC_NATIVE)!=0||keep(m.visibleAnnotations)||keep(m.invisibleAnnotations)
                ||m.name.equals("main")&&m.desc.equals("([Ljava/lang/String;)V")
                ||Set.of("readObject","writeObject","readResolve","writeReplace","readObjectNoData","$deserializeLambda$").contains(m.name)
                ||(c.access&ACC_ENUM)!=0&&(m.name.equals("values")||m.name.equals("valueOf")))pins.put(k,"external/metadata contract");
        }
        // A concrete type may inherit an implementation and an interface declaration from different parents.
        for(ClassNode c:input.values()) {
            Set<String> missing=new TreeSet<>();List<ClassNode> supers=ancestors(c,missing);Map<String,List<String>> groups=new HashMap<>();
            for(ClassNode a:supers)for(MethodNode m:a.methods)if(virtual(m)&&((m.access&(ACC_PUBLIC|ACC_PROTECTED))!=0||a.name.equals(c.name)||PackageLayout.pkg(a.name).equals(PackageLayout.pkg(c.name)))){
                String k=method(a.name,m.name,m.desc);root(k);groups.computeIfAbsent(m.name+m.desc,x->new ArrayList<>()).add(k);
                if(!input.containsKey(a.name))pins.put(k,"external override: "+a.name);
            }
            for(List<String> group:groups.values())for(int i=1;i<group.size();i++)union(group.getFirst(),group.get(i));
            if(!missing.isEmpty())for(MethodNode m:c.methods)if(virtual(m))pins.put(method(c.name,m.name,m.desc),"unresolved external hierarchy: "+String.join(",",missing));
        }
        discoverLookups();
        Set<String> pinnedRoots=new HashSet<>();pins.keySet().forEach(k->pinnedRoots.add(root(k)));
        Set<String> occupied=new HashSet<>();for(ClassNode c:input.values()){c.fields.forEach(f->occupied.add(f.name));c.methods.forEach(m->occupied.add(m.name));}
        Map<String,String> result=new TreeMap<>(),familyNames=new HashMap<>();
        for(var e:methods.entrySet())if(!pinnedRoots.contains(root(e.getKey())))result.put(e.getKey(),familyNames.computeIfAbsent(root(e.getKey()),k->fresh(occupied,random)));
        for(ClassNode c:input.values())if(eligible(c))for(FieldNode f:c.fields){String key=field(c.name,f.name,f.desc);
            if(!f.name.equals("serialVersionUID")&&!f.name.equals("serialPersistentFields")&&!keep(f.visibleAnnotations)&&!keep(f.invisibleAnnotations)&&!pins.containsKey(key)){
                result.put(key,fresh(occupied,random));
                // Reflective JSON serializers must retain their on-disk schema after a symbol rename.
                if(schemas.contains(c.name)&&(f.access&(ACC_STATIC|ACC_TRANSIENT))==0)serializedName(f);
                if(input.containsKey("cc/polyfrost/oneconfig/config/migration/JsonName")&&migrationField(c,f)&&Annotations.find(f.visibleAnnotations,"Lcc/polyfrost/oneconfig/config/migration/JsonName;")==null){
                    if(f.visibleAnnotations==null)f.visibleAnnotations=new ArrayList<>();AnnotationNode a=new AnnotationNode("Lcc/polyfrost/oneconfig/config/migration/JsonName;");a.values=new ArrayList<>(List.of("value",f.name));f.visibleAnnotations.add(a);
                }
            }
        }
        for(Lookup lookup:lookups){Set<String> choices=new HashSet<>();resolveNames(lookup.owner,lookup.name,lookup.field,result,choices,new HashSet<>());if(choices.size()==1)lookup.literal.cst=choices.iterator().next();}
        Map<String,String> reasons=new TreeMap<>();for(String key:methods.keySet())if(pinnedRoots.contains(root(key))){String reason=pins.get(key);if(reason==null)reason="override family contract";reasons.put(key,reason);}
        for(var e:pins.entrySet())if(e.getKey().contains(":"))reasons.put(e.getKey(),e.getValue());
        Files.writeString(config.work().resolve("member-keeps.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(reasons));
        notes.add("Member naming: renamed "+result.size()+" declarations; explicit contract reasons in member-keeps.json");return result;
    }
    private void discoverSchemas(){
        config.schemaClasses.forEach(n->schemas.add(n.replace('.','/')));
        for(ClassNode c:input.values())for(MethodNode m:c.methods){
            boolean gson=false;for(AbstractInsnNode n:m.instructions)if(n instanceof MethodInsnNode call&&call.owner.equals("com/google/gson/Gson")&&Set.of("fromJson","getAdapter","fromJsonTree").contains(call.name))gson=true;
            if(gson)for(AbstractInsnNode n:m.instructions)if(n instanceof LdcInsnNode l&&l.cst instanceof Type t&&t.getSort()==Type.OBJECT&&input.containsKey(t.getInternalName()))schemas.add(t.getInternalName());
        }
        ArrayDeque<String> queue=new ArrayDeque<>(schemas);while(!queue.isEmpty()){
            ClassNode c=input.get(queue.remove());if(c==null)continue;
            if(c.superName!=null&&input.containsKey(c.superName)&&schemas.add(c.superName))queue.add(c.superName);
            for(FieldNode f:c.fields)if((f.access&(ACC_STATIC|ACC_TRANSIENT))==0){
                Type t=Type.getType(f.desc);while(t.getSort()==Type.ARRAY)t=t.getElementType();if(t.getSort()==Type.OBJECT&&input.containsKey(t.getInternalName())&&schemas.add(t.getInternalName()))queue.add(t.getInternalName());
                if(f.signature!=null){java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("L([^;<]+)").matcher(f.signature);while(matcher.find()){String name=matcher.group(1);if(input.containsKey(name)&&schemas.add(name))queue.add(name);}}
            }
        }
        notes.add("JSON schema names retained for "+schemas.size()+" explicitly configured or statically discovered DTO classes; dynamic Gson schemas need schemaClasses");
    }
    private boolean migrationField(ClassNode owner,FieldNode field){
        if((field.access&(ACC_STATIC|ACC_TRANSIENT))!=0)return false;
        Set<String> ignored=new HashSet<>();return ancestors(owner,ignored).stream().anyMatch(c->c.name.equals("cc/polyfrost/oneconfig/config/Config")||c.name.equals("cc/polyfrost/oneconfig/internal/config/InternalConfig"));
    }
    private void resolveNames(String owner,String name,boolean field,Map<String,String> names,Set<String> out,Set<String> seen){
        if(!seen.add(owner))return;ClassNode c=type(owner);if(c==null)return;
        if(field){for(FieldNode f:c.fields)if(f.name.equals(name)){out.add(names.getOrDefault(field(c.name,name,f.desc),name));return;}}
        else for(MethodNode m:c.methods)if(m.name.equals(name))out.add(names.getOrDefault(method(c.name,name,m.desc),name));
        if(c.superName!=null)resolveNames(c.superName,name,field,names,out,seen);for(String s:c.interfaces)resolveNames(s,name,field,names,out,seen);
    }
    private void discoverLookups()throws AnalyzerException {
        for(ClassNode c:input.values())for(MethodNode m:c.methods){
            if(m.instructions.size()==0)continue;
            boolean has=false;for(AbstractInsnNode n:m.instructions)if(n instanceof MethodInsnNode call&&call.owner.equals("java/lang/Class")&&Set.of("getField","getDeclaredField","getMethod","getDeclaredMethod").contains(call.name))has=true;
            if(!has)continue;
            Frame<SourceValue>[] frames=new Analyzer<>(new SourceInterpreter()).analyze(c.name,m);AbstractInsnNode[] nodes=m.instructions.toArray();
            for(int i=0;i<nodes.length;i++)if(nodes[i] instanceof MethodInsnNode call&&call.owner.equals("java/lang/Class")&&Set.of("getField","getDeclaredField","getMethod","getDeclaredMethod").contains(call.name)){
                Frame<SourceValue> frame=frames[i];if(frame==null)continue;int argc=Type.getArgumentTypes(call.desc).length,base=frame.getStackSize()-argc-1;
                AbstractInsnNode receiver=only(frame.getStack(base)),name=only(frame.getStack(base+1));
                if(!(name instanceof LdcInsnNode literal)||!(literal.cst instanceof String text)){notes.add("Dynamic reflective member name requires @Keep at "+c.name+"."+m.name);continue;}
                boolean field=call.name.endsWith("Field");
                if(receiver instanceof LdcInsnNode ld&&ld.cst instanceof Type t&&t.getSort()==Type.OBJECT){
                    List<ClassNode> supers=new ArrayList<>();ClassNode owner=type(t.getInternalName());if(owner!=null)supers=ancestors(owner,new HashSet<>());
                    List<String> overloads=new ArrayList<>();for(ClassNode a:supers)for(MethodNode target:a.methods)if(target.name.equals(text)&&!field)overloads.add(method(a.name,text,target.desc));
                    for(int j=1;j<overloads.size();j++)union(overloads.getFirst(),overloads.get(j));
                    lookups.add(new Lookup(literal,t.getInternalName(),text,field));
                }else for(ClassNode a:input.values()){
                    if(field)for(FieldNode f:a.fields)if(f.name.equals(text))pins.put(field(a.name,text,f.desc),"reflective lookup with unresolved owner");
                    if(!field)for(MethodNode target:a.methods)if(target.name.equals(text))pins.put(method(a.name,text,target.desc),"reflective lookup with unresolved owner");
                }
            }
        }
    }
    private static AbstractInsnNode only(SourceValue value){return value.insns.size()==1?value.insns.iterator().next():null;}
    private static void serializedName(FieldNode field){
        if(Annotations.find(field.visibleAnnotations,"Lcom/google/gson/annotations/SerializedName;")!=null)return;
        if(field.visibleAnnotations==null)field.visibleAnnotations=new ArrayList<>();AnnotationNode a=new AnnotationNode("Lcom/google/gson/annotations/SerializedName;");a.values=new ArrayList<>(List.of("value",field.name));field.visibleAnnotations.add(a);
    }
    private static String fresh(Set<String> used,Random random){String n;do{n="v"+Long.toUnsignedString(random.nextLong(),36);}while(!used.add(n));return n;}
    public void close()throws IOException{loader.close();}
}
