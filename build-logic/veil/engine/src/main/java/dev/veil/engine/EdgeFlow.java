package dev.veil.engine;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Route existing branch edges through shuffled multi-stage switches without merging frames. */
final class EdgeFlow {
    static int route(MethodNode method,Random random) {
        if(method.name.startsWith("<")||method.instructions.size()<8||method.instructions.size()>2400)return 0;
        LinkedHashSet<LabelNode> targets=new LinkedHashSet<>();
        for(AbstractInsnNode n:method.instructions) {
            if(n instanceof JumpInsnNode j&&j.getOpcode()!=JSR)targets.add(j.label);
            else if(n instanceof TableSwitchInsnNode s){targets.add(s.dflt);targets.addAll(s.labels);}
            else if(n instanceof LookupSwitchInsnNode s){targets.add(s.dflt);targets.addAll(s.labels);}
        }
        if(targets.isEmpty()||targets.size()>100)return 0;
        Map<LabelNode,LabelNode> replacements=new IdentityHashMap<>();List<InsnList> blocks=new ArrayList<>();
        for(LabelNode target:targets){
            FrameNode frame=frame(target);if(frame==null||hasUninitialized(frame))continue;
            LabelNode[] route={new LabelNode(),new LabelNode(),new LabelNode()};replacements.put(target,route[0]);
            for(int stage=0;stage<route.length;stage++){
                LabelNode next=stage+1<route.length?route[stage+1]:target;
                InsnList block=new InsnList();block.add(route[stage]);block.add(copy(frame));
                int local=intLocal(frame);int key=random.nextInt();
                if(local>=0){
                    // x*(x+1)&1 remains zero for all wrapping JVM integers.
                    block.add(new VarInsnNode(ILOAD,local));block.add(new InsnNode(DUP));block.add(new InsnNode(ICONST_1));block.add(new InsnNode(IADD));
                    block.add(new InsnNode(IMUL));block.add(new InsnNode(ICONST_1));block.add(new InsnNode(IAND));
                }else {int value=random.nextInt();block.add(new LdcInsnNode(value));block.add(new LdcInsnNode(value));block.add(new InsnNode(IXOR));}
                block.add(new LdcInsnNode(key));block.add(new InsnNode(IXOR));
                int decoy=key^0x5a71f3d9;int[] keys={Math.min(key,decoy),Math.max(key,decoy)};
                // Only the encoded key advances; alternate edges form cycles among compatible frames.
                LabelNode decoyTarget=route[(stage+2)%route.length];
                block.add(new LookupSwitchInsnNode(route[stage],keys,key<decoy?new LabelNode[]{next,decoyTarget}:new LabelNode[]{decoyTarget,next}));blocks.add(block);
            }
        }
        for(AbstractInsnNode n:method.instructions){
            if(n instanceof JumpInsnNode j)j.label=replacements.getOrDefault(j.label,j.label);
            else if(n instanceof TableSwitchInsnNode s){s.dflt=replacements.getOrDefault(s.dflt,s.dflt);s.labels.replaceAll(l->replacements.getOrDefault(l,l));}
            else if(n instanceof LookupSwitchInsnNode s){s.dflt=replacements.getOrDefault(s.dflt,s.dflt);s.labels.replaceAll(l->replacements.getOrDefault(l,l));}
        }
        Collections.shuffle(blocks,random);blocks.forEach(method.instructions::add);method.maxStack+=5;return replacements.size();
    }
    private static FrameNode frame(LabelNode label){for(AbstractInsnNode n=label;n!=null&&n.getOpcode()<0;n=n.getNext())if(n instanceof FrameNode f)return f.type==F_NEW?f:null;return null;}
    private static boolean hasUninitialized(FrameNode frame){return frame.local.stream().anyMatch(v->v instanceof LabelNode||v.equals(UNINITIALIZED_THIS))||frame.stack.stream().anyMatch(v->v instanceof LabelNode||v.equals(UNINITIALIZED_THIS));}
    private static FrameNode copy(FrameNode frame){return new FrameNode(F_NEW,frame.local.size(),frame.local.toArray(),frame.stack.size(),frame.stack.toArray());}
    private static int intLocal(FrameNode frame){int index=0;for(Object value:frame.local){if(value.equals(INTEGER))return index;index+=value.equals(LONG)||value.equals(DOUBLE)?2:1;}return -1;}
}
