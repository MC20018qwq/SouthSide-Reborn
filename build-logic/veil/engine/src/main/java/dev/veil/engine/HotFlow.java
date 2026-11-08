package dev.veil.engine;

import org.objectweb.asm.*;
import org.objectweb.asm.commons.AnalyzerAdapter;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Physical block layout and switch-key encoding without an interpreter or per-call JNI. */
final class HotFlow {
    static int transform(String owner,MethodNode method,Random random,NativeStrings strings){
        if(method.name.startsWith("<")||method.instructions.size()<8||method.instructions.size()>1800||!method.tryCatchBlocks.isEmpty())return 0;
        List<AbstractInsnNode> code=Arrays.stream(method.instructions.toArray()).filter(n->n.getOpcode()>=0).toList();
        Map<AbstractInsnNode,Integer> indices=new IdentityHashMap<>();for(int i=0;i<code.size();i++)indices.put(code.get(i),i);
        Map<AbstractInsnNode,FrameNode> frames=new IdentityHashMap<>();AnalyzerAdapter adapter=new AnalyzerAdapter(owner,method.access,method.name,method.desc,null);
        for(AbstractInsnNode n:method.instructions){
            if(n.getOpcode()>=0&&adapter.locals!=null&&adapter.stack!=null){List<Object> local=compact(adapter.locals),stack=compact(adapter.stack);if(safe(local)&&safe(stack))frames.put(n,new FrameNode(F_NEW,local.size(),local.toArray(),stack.size(),stack.toArray()));}
            n.accept(adapter);
        }
        TreeSet<Integer> starts=new TreeSet<>();starts.add(0);
        for(int i=0;i<code.size();i++){
            AbstractInsnNode n=code.get(i);boolean end=false;
            if(n instanceof JumpInsnNode j){starts.add(index(j.label,indices));end=true;}
            if(n instanceof TableSwitchInsnNode s){starts.add(index(s.dflt,indices));s.labels.forEach(l->starts.add(index(l,indices)));end=true;}
            if(n instanceof LookupSwitchInsnNode s){starts.add(index(s.dflt,indices));s.labels.forEach(l->starts.add(index(l,indices)));end=true;}
            if(n.getOpcode()>=IRETURN&&n.getOpcode()<=RETURN||n.getOpcode()==ATHROW)end=true;
            if(end&&i+1<code.size())starts.add(i+1);
            FrameNode frame=frames.get(n);if(i>0&&frame!=null&&frame.stack.isEmpty()&&random.nextInt(5)==0)starts.add(i);
        }
        if(starts.size()<2||starts.size()>240||starts.stream().anyMatch(i->!frames.containsKey(code.get(i))))return 0;
        List<Integer> logical=new ArrayList<>(starts),physical=new ArrayList<>(starts);Collections.shuffle(physical,random);
        Map<Integer,LabelNode> labels=new HashMap<>();starts.forEach(i->labels.put(i,new LabelNode()));
        Map<LabelNode,LabelNode> remap=new IdentityHashMap<>();for(AbstractInsnNode n:method.instructions)if(n instanceof LabelNode l){Integer at=indices.get(real(l));if(at!=null&&labels.containsKey(at))remap.put(l,labels.get(at));}
        InsnList out=new InsnList();out.add(new JumpInsnNode(GOTO,labels.get(0)));
        for(int start:physical){out.add(labels.get(start));out.add(frames.get(code.get(start)));int k=logical.indexOf(start),end=k+1<logical.size()?logical.get(k+1):code.size();
            for(int i=start;i<end;i++){
                AbstractInsnNode n=code.get(i);
                if(n instanceof TableSwitchInsnNode s){int mask=random.nextInt();out.add(strings.integer(mask));out.add(new InsnNode(IXOR));TreeMap<Integer,LabelNode> targets=new TreeMap<>();for(int j=0;j<s.labels.size();j++)targets.put((s.min+j)^mask,remap.get(s.labels.get(j)));out.add(new LookupSwitchInsnNode(remap.get(s.dflt),targets.keySet().stream().mapToInt(Integer::intValue).toArray(),targets.values().toArray(LabelNode[]::new)));}
                else if(n instanceof LookupSwitchInsnNode s){int mask=random.nextInt();out.add(strings.integer(mask));out.add(new InsnNode(IXOR));TreeMap<Integer,LabelNode> targets=new TreeMap<>();for(int j=0;j<s.labels.size();j++)targets.put(s.keys.get(j)^mask,remap.get(s.labels.get(j)));out.add(new LookupSwitchInsnNode(remap.get(s.dflt),targets.keySet().stream().mapToInt(Integer::intValue).toArray(),targets.values().toArray(LabelNode[]::new)));}
                else out.add(n.clone(remap));
            }
            int op=code.get(end-1).getOpcode();if(op!=GOTO&&op!=ATHROW&&op!=TABLESWITCH&&op!=LOOKUPSWITCH&&!(op>=IRETURN&&op<=RETURN))out.add(new JumpInsnNode(GOTO,labels.get(end)));
        }
        method.instructions=out;method.localVariables=null;method.visibleLocalVariableAnnotations=null;method.invisibleLocalVariableAnnotations=null;method.maxStack+=2;return starts.size();
    }
    private static AbstractInsnNode real(AbstractInsnNode n){while(n!=null&&n.getOpcode()<0)n=n.getNext();return n;}
    private static int index(LabelNode label,Map<AbstractInsnNode,Integer> indices){return indices.get(real(label));}
    private static boolean safe(List<Object> values){return values.stream().noneMatch(v->v instanceof Label||v.equals(UNINITIALIZED_THIS));}
    private static List<Object> compact(List<Object> input){List<Object> result=new ArrayList<>();for(int i=0;i<input.size();i++){Object value=input.get(i);result.add(value);if(value.equals(LONG)||value.equals(DOUBLE))i++;}return result;}
}
