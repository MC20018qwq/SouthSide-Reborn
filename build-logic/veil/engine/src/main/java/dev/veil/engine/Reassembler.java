package dev.veil.engine;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Mix method bodies from different original classes into shared package shards. */
final class Reassembler {
    record Result(int moved,int removed,int shards) {}
    private record Destination(String owner,String name,String desc) {}
    private final Random random;
    private final Map<String,ClassNode> classes;
    private final Map<String,List<ClassNode>> shards=new TreeMap<>();
    private final Map<String,Destination> redirects=new HashMap<>();
    private final Map<String,Destination> accessors=new HashMap<>();
    private final Map<String,ClassNode> external=new HashMap<>();
    Reassembler(Map<String,ClassNode> classes,Random random){this.classes=classes;this.random=random;}
    Result run(Set<String> eligible,Set<MethodNode> nativeWrappers){
        int moved=0,removed=0;
        for(ClassNode owner:new ArrayList<>(classes.values())){
            if(!eligible.contains(owner.name)||Annotations.mixin(owner)||(owner.access&(ACC_INTERFACE|ACC_ANNOTATION))!=0)continue;
            boolean serialLambda=owner.methods.stream().anyMatch(m->m.name.equals("$deserializeLambda$"));
            for(MethodNode method:new ArrayList<>(owner.methods)){
                if(method.name.startsWith("<")||method.name.equals("$deserializeLambda$")||nativeWrappers.contains(method)||Annotations.has(method.invisibleAnnotations,"Keep")||method.instructions.size()<5
                    ||(method.access&(ACC_NATIVE|ACC_ABSTRACT|ACC_SYNCHRONIZED))!=0||serialLambda)continue;
                // NEW/uninitialized references and caller-sensitive lookup cannot be transported by an ordinary static accessor.
                if(Arrays.stream(method.instructions.toArray()).anyMatch(n->n.getOpcode()==NEW||n instanceof InvokeDynamicInsnNode||n instanceof LdcInsnNode l&&(l.cst instanceof Handle||l.cst instanceof ConstantDynamic)
                    ||n instanceof MethodInsnNode m&&m.owner.equals("java/lang/invoke/MethodHandles")&&m.name.equals("lookup")))continue;
                if(Arrays.stream(method.instructions.toArray()).anyMatch(n->n instanceof FieldInsnNode f&&unresolvedSuperclass(owner,f.owner)||n instanceof MethodInsnNode m&&unresolvedSuperclass(owner,m.owner)))continue;
                boolean instance=(method.access&ACC_STATIC)==0;
                ClassNode holder=holder(owner);String descriptor=instance?"(L"+owner.name+";"+method.desc.substring(1):method.desc;
                MethodNode body=new MethodNode(ASM9,ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC,fresh(),descriptor,null,method.exceptions.toArray(String[]::new));method.accept(body);
                body.access=ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC;body.signature=null;body.parameters=null;body.visibleParameterAnnotations=null;body.invisibleParameterAnnotations=null;
                body.visibleAnnotableParameterCount=0;body.invisibleAnnotableParameterCount=0;body.visibleAnnotations=null;body.invisibleAnnotations=null;body.visibleTypeAnnotations=null;body.invisibleTypeAnnotations=null;
                // Execute privileged operations in their original class through small accessors.
                for(AbstractInsnNode instruction:body.instructions.toArray()){
                    if(instruction instanceof FieldInsnNode field){Destination access=fieldAccessor(owner,field);body.instructions.set(field,call(access));}
                    else if(instruction instanceof MethodInsnNode call){
                        if(call.owner.equals("dev/veil/runtime/NativeBridge"))continue;
                        Destination access=methodAccessor(owner,call);body.instructions.set(call,call(access));
                    }
                }
                InsnList prelude=new InsnList();
                if(instance){prelude.add(new VarInsnNode(ALOAD,0));prelude.add(new MethodInsnNode(INVOKESTATIC,"java/util/Objects","requireNonNull","(Ljava/lang/Object;)Ljava/lang/Object;",false));prelude.add(new InsnNode(POP));}
                else prelude.add(call(initializer(owner)));
                body.instructions.insert(prelude);body.maxStack=Math.max(body.maxStack,2);holder.methods.add(body);
                Destination target=new Destination(holder.name,body.name,descriptor);
                boolean delete=(method.access&ACC_PRIVATE)!=0&&empty(method.visibleAnnotations)&&empty(method.invisibleAnnotations);
                if(delete){redirects.put(key(owner.name,method.name,method.desc),target);owner.methods.remove(method);removed++;}
                else{
                    method.instructions.clear();method.tryCatchBlocks.clear();method.localVariables=null;method.visibleLocalVariableAnnotations=null;method.invisibleLocalVariableAnnotations=null;
                    loadArguments(method.instructions,descriptor);method.instructions.add(call(target));method.instructions.add(new InsnNode(Type.getReturnType(method.desc).getOpcode(IRETURN)));method.maxStack=Math.max(2,Type.getArgumentsAndReturnSizes(descriptor)>>2);
                }
                moved++;
            }
        }
        for(ClassNode node:classes.values())for(MethodNode method:node.methods)for(AbstractInsnNode instruction:method.instructions.toArray()){
            if(instruction instanceof MethodInsnNode call){Destination dest=redirects.get(key(call.owner,call.name,call.desc));if(dest!=null)method.instructions.set(call,call(dest));}
            else if(instruction instanceof LdcInsnNode ldc)ldc.cst=rewrite(ldc.cst);
            else if(instruction instanceof InvokeDynamicInsnNode indy){indy.bsm=(Handle)rewrite(indy.bsm);for(int i=0;i<indy.bsmArgs.length;i++)indy.bsmArgs[i]=rewrite(indy.bsmArgs[i]);}
        }
        return new Result(moved,removed,shards.values().stream().mapToInt(List::size).sum());
    }
    private Object rewrite(Object value){
        if(value instanceof Handle h){Destination d=redirects.get(key(h.getOwner(),h.getName(),h.getDesc()));return d==null?h:new Handle(H_INVOKESTATIC,d.owner,d.name,d.desc,false);}
        if(value instanceof ConstantDynamic c){Object[] args=new Object[c.getBootstrapMethodArgumentCount()];for(int i=0;i<args.length;i++)args[i]=rewrite(c.getBootstrapMethodArgument(i));return new ConstantDynamic(c.getName(),c.getDescriptor(),(Handle)rewrite(c.getBootstrapMethod()),args);}
        return value;
    }
    private ClassNode holder(ClassNode owner){
        String pkg=PackageLayout.pkg(owner.name);List<ClassNode> group=shards.computeIfAbsent(pkg,k->new ArrayList<>());
        if(group.size()<5){ClassNode h=new ClassNode();h.version=owner.version;h.access=ACC_PUBLIC|ACC_FINAL|ACC_SUPER|ACC_SYNTHETIC;h.name=pkg+"/"+fresh();h.superName="java/lang/Object";classes.put(h.name,h);group.add(h);return h;}
        return group.get(random.nextInt(group.size()));
    }
    private Destination initializer(ClassNode owner){
        return accessors.computeIfAbsent(owner.name+"#init",ignored->{MethodNode method=new MethodNode(ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC,fresh(),"()V",null,null);method.instructions.add(new InsnNode(RETURN));owner.methods.add(method);return new Destination(owner.name,method.name,method.desc);});
    }
    private Destination fieldAccessor(ClassNode owner,FieldInsnNode field){
        String key=owner.name+"#"+field.getOpcode()+":"+field.owner+"."+field.name+field.desc;
        return accessors.computeIfAbsent(key,ignored->{
            boolean instance=field.getOpcode()==GETFIELD||field.getOpcode()==PUTFIELD,write=field.getOpcode()==PUTFIELD||field.getOpcode()==PUTSTATIC;
            // Protected receiver constraints use the current class, just as the original method did.
            String receiver=receiverType(owner,field.owner,field.name,field.desc,true);
            String descriptor="("+(instance?reference(receiver):"")+(write?field.desc:"")+")"+(write?"V":field.desc);
            MethodNode method=new MethodNode(ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC,fresh(),descriptor,null,null);loadArguments(method.instructions,descriptor);
            method.instructions.add(new FieldInsnNode(field.getOpcode(),field.owner,field.name,field.desc));method.instructions.add(new InsnNode(Type.getReturnType(descriptor).getOpcode(IRETURN)));
            method.maxLocals=slots(descriptor);method.maxStack=Math.max(4,method.maxLocals);owner.methods.add(method);return new Destination(owner.name,method.name,descriptor);
        });
    }
    private Destination methodAccessor(ClassNode owner,MethodInsnNode call){
        String key=owner.name+"#"+call.getOpcode()+":"+call.owner+"."+call.name+call.desc;
        return accessors.computeIfAbsent(key,ignored->{
            boolean instance=call.getOpcode()!=INVOKESTATIC;String receiver=call.getOpcode()==INVOKESPECIAL?owner.name:receiverType(owner,call.owner,call.name,call.desc,false);
            String descriptor=instance?"("+reference(receiver)+call.desc.substring(1):call.desc;
            MethodNode method=new MethodNode(ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC,fresh(),descriptor,null,null);loadArguments(method.instructions,descriptor);
            method.instructions.add(new MethodInsnNode(call.getOpcode(),call.owner,call.name,call.desc,call.itf));method.instructions.add(new InsnNode(Type.getReturnType(descriptor).getOpcode(IRETURN)));
            method.maxLocals=slots(descriptor);method.maxStack=Math.max(4,method.maxLocals+2);owner.methods.add(method);return new Destination(owner.name,method.name,descriptor);
        });
    }
    private String receiverType(ClassNode caller,String target,String name,String desc,boolean field){
        // Only protected members narrow a cross-package receiver, never public superclass methods.
        if(target.startsWith("[")||PackageLayout.pkg(target).equals(PackageLayout.pkg(caller.name)))return target;
        ClassNode declaring=node(target);
        while(declaring!=null){
            if(field){for(FieldNode f:declaring.fields)if(f.name.equals(name)&&f.desc.equals(desc))return (f.access&ACC_PROTECTED)!=0?caller.name:target;}
            else{for(MethodNode m:declaring.methods)if(m.name.equals(name)&&m.desc.equals(desc))return (m.access&ACC_PROTECTED)!=0?caller.name:target;}
            declaring=declaring.superName==null?null:node(declaring.superName);
        }
        return target;
    }
    private boolean unresolvedSuperclass(ClassNode caller,String target){
        if(target.startsWith("[")||target.equals(caller.name)||node(target)!=null)return false;
        for(String parent=caller.superName;parent!=null;){if(parent.equals(target))return true;ClassNode n=node(parent);if(n==null)break;parent=n.superName;}return false;
    }
    private ClassNode node(String name){
        ClassNode result=classes.get(name);if(result!=null)return result;if(external.containsKey(name))return external.get(name);
        try(var input=ClassLoader.getPlatformClassLoader().getResourceAsStream(name+".class")){if(input!=null){result=new ClassNode();new org.objectweb.asm.ClassReader(input).accept(result,org.objectweb.asm.ClassReader.SKIP_CODE|org.objectweb.asm.ClassReader.SKIP_DEBUG|org.objectweb.asm.ClassReader.SKIP_FRAMES);}}
        catch(java.io.IOException ignored){}
        external.put(name,result);return result;
    }
    private static String reference(String name){return name.startsWith("[")?name:"L"+name+";";}
    private static void loadArguments(InsnList list,String desc){int local=0;for(Type argument:Type.getArgumentTypes(desc)){list.add(new VarInsnNode(argument.getOpcode(ILOAD),local));local+=argument.getSize();}}
    private static int slots(String desc){return Arrays.stream(Type.getArgumentTypes(desc)).mapToInt(Type::getSize).sum();}
    private static boolean empty(List<?> values){return values==null||values.isEmpty();}
    private String fresh(){return "v"+Long.toUnsignedString(random.nextLong(),36);}
    private static String key(String owner,String name,String desc){return owner+"."+name+desc;}
    private static MethodInsnNode call(Destination destination){return new MethodInsnNode(INVOKESTATIC,destination.owner,destination.name,destination.desc,false);}
}
