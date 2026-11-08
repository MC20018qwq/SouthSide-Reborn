package dev.veil.engine;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Merge compatible method bodies before virtualization so their blocks share one program. */
final class MethodRegions {
    record Result(int methods,int regions){}
    static Result merge(Map<String,ClassNode> classes,Config config,Set<MethodNode> hot,Random random){
        int methods=0,regions=0;
        for(ClassNode owner:classes.values()){
            if(!config.selected(owner.name)||Annotations.mixin(owner)||(owner.access&(ACC_INTERFACE|ACC_ANNOTATION))!=0||directive(owner.invisibleAnnotations))continue;
            Map<String,List<MethodNode>> groups=new TreeMap<>();
            for(MethodNode m:owner.methods){
                if(m.name.startsWith("<")||m.name.equals("$deserializeLambda$")||hot.contains(m)||(m.access&(ACC_NATIVE|ACC_ABSTRACT|ACC_SYNCHRONIZED))!=0||directive(m.invisibleAnnotations)||Annotations.has(m.invisibleAnnotations,"Keep")||m.instructions.size()<8||m.instructions.size()>700)continue;
                if(m.instructions.iterator().hasNext()&&Arrays.stream(m.instructions.toArray()).anyMatch(n->n.getOpcode()==JSR||n.getOpcode()==RET))continue;
                String desc=(m.access&ACC_STATIC)!=0?m.desc:"(L"+owner.name+";"+m.desc.substring(1);groups.computeIfAbsent(desc,k->new ArrayList<>()).add(m);
            }
            for(var e:groups.entrySet())for(int from=0;from<e.getValue().size();from+=4){
                List<MethodNode> group=e.getValue().subList(from,Math.min(from+4,e.getValue().size()));if(group.size()<2)continue;
                String desc=e.getKey(),mergedDesc=desc.replace(")","I)");int selector=0;List<Object> args=new ArrayList<>();
                for(Type t:Type.getArgumentTypes(desc)){selector+=t.getSize();args.add(frame(t));}if(selector>=250)continue;args.add(INTEGER);
                String name;do{name="v"+Long.toUnsignedString(random.nextLong(),36);}while(has(owner,name));
                MethodNode merged=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,name,mergedDesc,null,null);
                TreeMap<Integer,LabelNode> targets=new TreeMap<>();List<Integer> ids=new ArrayList<>();for(MethodNode m:group){int key;do{key=random.nextInt();}while(targets.containsKey(key));ids.add(key);targets.put(key,new LabelNode());}
                LabelNode invalid=new LabelNode();merged.instructions.add(new VarInsnNode(ILOAD,selector));merged.instructions.add(new LookupSwitchInsnNode(invalid,targets.keySet().stream().mapToInt(Integer::intValue).toArray(),targets.values().toArray(LabelNode[]::new)));
                List<Integer> order=new ArrayList<>();for(int i=0;i<group.size();i++)order.add(i);Collections.shuffle(order,random);
                for(int i:order){MethodNode m=group.get(i);merged.instructions.add(targets.get(ids.get(i)));merged.instructions.add(new FrameNode(F_NEW,args.size(),args.toArray(),0,new Object[0]));
                    Map<LabelNode,LabelNode> labels=new IdentityHashMap<>();for(AbstractInsnNode n:m.instructions)if(n instanceof LabelNode l)labels.put(l,new LabelNode());
                    for(AbstractInsnNode n:m.instructions){AbstractInsnNode clone=n.clone(labels);
                        if(clone instanceof VarInsnNode v&&v.var>=selector)v.var++;
                        if(clone instanceof IincInsnNode inc&&inc.var>=selector)inc.var++;
                        if(clone instanceof FrameNode f){if(f.type!=F_NEW)throw new IllegalStateException("Expected expanded frames");insertLocal(f,selector);}
                        merged.instructions.add(clone);
                    }
                    for(TryCatchBlockNode h:m.tryCatchBlocks)merged.tryCatchBlocks.add(new TryCatchBlockNode(labels.get(h.start),labels.get(h.end),labels.get(h.handler),h.type));
                    merged.maxStack=Math.max(merged.maxStack,m.maxStack);merged.maxLocals=Math.max(merged.maxLocals,m.maxLocals+1);
                    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
                    int slot=0;for(Type t:Type.getArgumentTypes(desc)){m.instructions.add(new VarInsnNode(t.getOpcode(ILOAD),slot));slot+=t.getSize();}
                    m.instructions.add(new LdcInsnNode(ids.get(i)));m.instructions.add(new MethodInsnNode(INVOKESTATIC,owner.name,name,mergedDesc,false));m.instructions.add(new InsnNode(Type.getReturnType(desc).getOpcode(IRETURN)));m.maxStack=Math.max(m.maxStack,selector+1);
                }
                merged.instructions.add(invalid);merged.instructions.add(new FrameNode(F_NEW,args.size(),args.toArray(),0,new Object[0]));merged.instructions.add(new InsnNode(ACONST_NULL));merged.instructions.add(new InsnNode(ATHROW));merged.maxStack=Math.max(merged.maxStack,1);owner.methods.add(merged);methods+=group.size();regions++;
            }
        }
        return new Result(methods,regions);
    }
    private static boolean directive(List<AnnotationNode> list){return Annotations.has(list,"Keep")||Annotations.has(list,"Native")||Annotations.has(list,"Virtualize")||Annotations.has(list,"JavaVirtualize");}
    private static boolean has(ClassNode owner,String name){return owner.methods.stream().anyMatch(m->m.name.equals(name));}
    private static Object frame(Type type){return switch(type.getSort()){case Type.FLOAT->FLOAT;case Type.LONG->LONG;case Type.DOUBLE->DOUBLE;case Type.OBJECT,Type.ARRAY->type.getInternalName();default->INTEGER;};}
    private static void insertLocal(FrameNode frame,int slot){
        List<Object> expanded=new ArrayList<>();for(Object v:frame.local){expanded.add(v);if(v.equals(LONG)||v.equals(DOUBLE))expanded.add(TOP);}
        while(expanded.size()<slot)expanded.add(TOP);expanded.add(slot,INTEGER);List<Object> result=new ArrayList<>();for(int i=0;i<expanded.size();i++){Object v=expanded.get(i);result.add(v);if(v.equals(LONG)||v.equals(DOUBLE))i++;}frame.local=result;
    }
}
