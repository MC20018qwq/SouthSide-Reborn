package dev.veil.engine;

import org.objectweb.asm.*;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import java.io.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Serialized virtual programs interpreted on the JVM, with independently shuffled instruction sets. */
final class JavaVm {
    private final NativeStrings strings;
    private final Random random;
    private int count;
    int fusedInstructions;
    final NativePrograms programs;
    private final Map<Integer,Integer> handlers=new HashMap<>();
    private final int[] operandSlots=new int[8];
    final Set<String> referencedMethods=new HashSet<>();
    JavaVm(NativeStrings strings,Random random){this.strings=strings;this.random=random;programs=new NativePrograms(random);
        List<Integer> slots=new ArrayList<>();for(int i=0;i<8;i++)slots.add(i);Collections.shuffle(slots,random);for(int i=0;i<8;i++)operandSlots[i]=slots.get(i);
        Set<Integer> used=new HashSet<>();for(int op=0;op<300;op++){int key;do{key=random.nextInt();}while(!used.add(key));handlers.put(op,key);}
    }
    void specialize(ClassNode node){
        for(MethodNode method:node.methods)for(AbstractInsnNode n:method.instructions.toArray()){
            if(n instanceof LdcInsnNode ldc&&ldc.cst instanceof Integer value&&value>=0x5a100000&&value<0x5a100000+300)ldc.cst=handlers.get(value-0x5a100000);
            else if(n instanceof LdcInsnNode ldc&&ldc.cst instanceof Integer value&&value>=0x5a200000&&value<0x5a200008)ldc.cst=operandSlots[value-0x5a200000];
            else if(n instanceof LookupSwitchInsnNode sw){TreeMap<Integer,LabelNode> sorted=new TreeMap<>();for(int i=0;i<sw.keys.size();i++){int k=sw.keys.get(i);sorted.put(k>=0x5a100000&&k<0x5a100000+300?handlers.get(k-0x5a100000):k,sw.labels.get(i));}sw.keys=new ArrayList<>(sorted.keySet());sw.labels=new ArrayList<>(sorted.values());}
            else if(n instanceof TableSwitchInsnNode sw&&sw.min>=0x5a100000&&sw.max<0x5a100000+300){TreeMap<Integer,LabelNode> sorted=new TreeMap<>();for(int i=0;i<sw.labels.size();i++)if(sw.labels.get(i)!=sw.dflt)sorted.put(handlers.get(sw.min+i-0x5a100000),sw.labels.get(i));method.instructions.set(sw,new LookupSwitchInsnNode(sw.dflt,sorted.keySet().stream().mapToInt(Integer::intValue).toArray(),sorted.values().toArray(LabelNode[]::new)));}
        }
    }
    int size(){return count;}
    String reason(MethodNode method) {
        if(method.name.startsWith("<")||(method.access&(ACC_NATIVE|ACC_ABSTRACT))!=0)return "constructor/abstract/native";
        if(method.instructions.size()==0||method.instructions.size()>4000)return "method size";
        for(AbstractInsnNode n:method.instructions) {
            int op=n.getOpcode();
            if(op==NEW||op==MONITORENTER||op==MONITOREXIT||op==JSR||op==RET)return "uninitialized object/monitor/legacy subroutine";
            if(n instanceof InvokeDynamicInsnNode)return "invokedynamic";
            if(n instanceof LdcInsnNode l&&(l.cst instanceof Handle||l.cst instanceof ConstantDynamic))return "method handle/constant dynamic";
            if(n instanceof MethodInsnNode m&&(m.name.equals("<init>")||m.owner.equals("java/lang/invoke/MethodHandles")&&m.name.equals("lookup")
                ||m.owner.startsWith("[")&&m.name.equals("clone")
                ||m.owner.equals("java/lang/invoke/MethodHandle")||m.owner.equals("java/lang/invoke/VarHandle")
                ||m.owner.equals("java/lang/Class")&&m.name.equals("forName")||m.owner.equals("java/lang/System")&&(m.name.equals("load")||m.name.equals("loadLibrary"))))return "caller-sensitive/signature-polymorphic call";
        }
        return null;
    }
    void convert(String owner,MethodNode method,Remapper remapper)throws Exception {
        if(reason(method)!=null)throw new IllegalArgumentException("Java VM "+owner+"."+method.name+": "+reason(method));
        AbstractInsnNode[] raw=method.instructions.toArray();Frame<BasicValue>[] frames=new Analyzer<>(new BasicInterpreter()).analyze(owner,method);
        Map<AbstractInsnNode,Frame<BasicValue>> types=new IdentityHashMap<>();for(int i=0;i<raw.length;i++)types.put(raw[i],frames[i]);
        List<AbstractInsnNode> original=Arrays.stream(raw).filter(n->n.getOpcode()>=0).toList();
        Map<AbstractInsnNode,Integer> logical=new IdentityHashMap<>();for(int i=0;i<original.size();i++)logical.put(original.get(i),i);
        Set<AbstractInsnNode> entries=Collections.newSetFromMap(new IdentityHashMap<>());
        for(AbstractInsnNode n:original){if(n instanceof JumpInsnNode j)entries.add(real(j.label));else if(n instanceof TableSwitchInsnNode sw){entries.add(real(sw.dflt));sw.labels.forEach(l->entries.add(real(l)));}else if(n instanceof LookupSwitchInsnNode sw){entries.add(real(sw.dflt));sw.labels.forEach(l->entries.add(real(l)));}}
        for(TryCatchBlockNode h:method.tryCatchBlocks){entries.add(real(h.start));entries.add(real(h.end));entries.add(real(h.handler));}
        List<List<AbstractInsnNode>> units=new ArrayList<>();Map<AbstractInsnNode,Integer> fusion=new IdentityHashMap<>();
        for(int i=0;i<original.size();){AbstractInsnNode n=original.get(i);int fused=0,length=1;
            if(i+2<original.size()&&!entries.contains(original.get(i+1))&&!entries.contains(original.get(i+2))){
                AbstractInsnNode second=original.get(i+1),third=original.get(i+2);
                if(n.getOpcode()==ILOAD&&second.getOpcode()==ILOAD){if(third.getOpcode()==IADD)fused=260;else if(third.getOpcode()==IMUL)fused=262;}
                if(n.getOpcode()==ILOAD&&intConstant(second)!=null){if(third.getOpcode()==IXOR)fused=261;else if(third.getOpcode()==IADD)fused=265;}
                if(n.getOpcode()==DLOAD&&second instanceof LdcInsnNode ldc&&ldc.cst instanceof Double&&third.getOpcode()==DMUL)fused=263;
                if(fused!=0)length=3;
            }
            if(fused==0&&i+1<original.size()&&!entries.contains(original.get(i+1))&&n.getOpcode()==ALOAD&&original.get(i+1).getOpcode()==GETFIELD){fused=264;length=2;}
            List<AbstractInsnNode> unit=original.subList(i,i+length);units.add(unit);if(fused!=0){fusion.put(n,fused);fusedInstructions+=length-1;}i+=length;
        }
        List<List<AbstractInsnNode>> shuffled=new ArrayList<>(units);Collections.shuffle(shuffled,random);
        Map<AbstractInsnNode,Integer> physical=new IdentityHashMap<>();for(int i=0;i<shuffled.size();i++)for(AbstractInsnNode n:shuffled.get(i))physical.put(n,i);
        List<String> pool=new ArrayList<>();Map<String,Integer> poolIndex=new HashMap<>();
        java.util.function.ToIntFunction<String> symbol=s->poolIndex.computeIfAbsent(s,k->{pool.add(k);return pool.size()-1;});
        int[][] records=new int[units.size()][8];List<int[]> switches=new ArrayList<>();
        for(int i=0;i<units.size();i++) {
            List<AbstractInsnNode> unit=units.get(i);AbstractInsnNode n=unit.getFirst();int op=n.getOpcode();int[] r=records[physical.get(n)];
            r[0]=handlers.get(op);r[1]=i+1<units.size()?physical.get(units.get(i+1).getFirst()):-1;r[7]=-1;
            if(fusion.containsKey(n)){
                int fused=fusion.get(n);r[0]=handlers.get(fused);r[2]=((VarInsnNode)n).var;
                if(fused==260||fused==262)r[3]=((VarInsnNode)unit.get(1)).var;
                else if(fused==261||fused==265)r[3]=intConstant(unit.get(1));
                else if(fused==263){long bits=Double.doubleToRawLongBits((Double)((LdcInsnNode)unit.get(1)).cst);r[3]=(int)bits;r[4]=(int)(bits>>>32);}
                else{FieldInsnNode f=(FieldInsnNode)unit.get(1);r[5]=r[2];r[2]=symbol.applyAsInt(remapper.mapType(f.owner));r[3]=symbol.applyAsInt(remapper.mapFieldName(f.owner,f.name,f.desc));r[4]=symbol.applyAsInt(remapper.mapDesc(f.desc));}
                continue;
            }
            if(n instanceof VarInsnNode v)r[2]=v.var;
            else if(n instanceof IincInsnNode inc){r[2]=inc.var;r[3]=inc.incr;}
            else if(n instanceof IntInsnNode v)r[2]=v.operand;
            else if(n instanceof JumpInsnNode j){r[2]=target(j.label,physical,-1);if(op>=IFEQ&&op<=IFLE)r[3]=op-IFEQ;else if(op>=IF_ICMPEQ&&op<=IF_ICMPLE)r[3]=op-IF_ICMPEQ;}
            else if(n instanceof TypeInsnNode t)r[2]=symbol.applyAsInt(remapper.mapType(t.desc));
            else if(n instanceof MultiANewArrayInsnNode a){r[2]=symbol.applyAsInt(remapper.mapDesc(a.desc));r[3]=a.dims;}
            else if(n instanceof FieldInsnNode f){r[2]=symbol.applyAsInt(remapper.mapType(f.owner));r[3]=symbol.applyAsInt(remapper.mapFieldName(f.owner,f.name,f.desc));r[4]=symbol.applyAsInt(remapper.mapDesc(f.desc));}
            else if(n instanceof MethodInsnNode m){referencedMethods.add(m.owner+"."+m.name+m.desc);r[2]=symbol.applyAsInt(remapper.mapType(m.owner));r[3]=symbol.applyAsInt(remapper.mapMethodName(m.owner,m.name,m.desc));r[4]=symbol.applyAsInt(remapper.mapMethodDesc(m.desc));}
            else if(n instanceof LdcInsnNode l){
                if(l.cst instanceof String s){r[2]=strings.token(s);r[4]=1;}
                else if(l.cst instanceof Type t){r[2]=symbol.applyAsInt(remapper.mapDesc(t.getDescriptor()));r[4]=2;}
                else constant(r,(Number)l.cst);
            } else if(n instanceof TableSwitchInsnNode sw){int[] values=new int[sw.labels.size()*2+1];values[0]=target(sw.dflt,physical,-1);for(int k=0;k<sw.labels.size();k++){values[k*2+1]=sw.min+k;values[k*2+2]=target(sw.labels.get(k),physical,-1);}r[2]=switches.size();switches.add(values);}
            else if(n instanceof LookupSwitchInsnNode sw){int[] values=new int[sw.labels.size()*2+1];values[0]=target(sw.dflt,physical,-1);for(int k=0;k<sw.labels.size();k++){values[k*2+1]=sw.keys.get(k);values[k*2+2]=target(sw.labels.get(k),physical,-1);}r[2]=switches.size();switches.add(values);}
            if(op>=ICONST_M1&&op<=DCONST_1){r[0]=handlers.get(LDC);Number value;if(op<=ICONST_5)value=op-ICONST_0;else if(op<=LCONST_1)value=(long)(op-LCONST_0);else if(op<=FCONST_2)value=(float)(op-FCONST_0);else value=(double)(op-DCONST_0);constant(r,value);}
            if(op>=POP&&op<=SWAP){int[] permutation=permutation(op,types.get(n));r[2]=permutation[0];r[3]=permutation[1];r[4]=permutation[2];}
            if(op==GOTO||op==ATHROW||op>=IRETURN&&op<=RETURN||op==TABLESWITCH||op==LOOKUPSWITCH)r[1]=-1;
        }
        List<int[]> chains=new ArrayList<>();Map<List<Integer>,Integer> chainIds=new HashMap<>();
        for(List<AbstractInsnNode> unit:units){int position=logical.get(unit.getFirst());List<Integer> chain=new ArrayList<>();
            for(TryCatchBlockNode h:method.tryCatchBlocks)if(position>=target(h.start,logical,original.size())&&position<target(h.end,logical,original.size())){chain.add(target(h.handler,physical,-1));chain.add(h.type==null?-1:symbol.applyAsInt(remapper.mapType(h.type)));}
            if(!chain.isEmpty())records[physical.get(unit.getFirst())][7]=chainIds.computeIfAbsent(chain,k->{chains.add(k.stream().mapToInt(Integer::intValue).toArray());return chains.size()-1;});
        }
        Type[] args=Type.getArgumentTypes(method.desc);boolean instance=(method.access&ACC_STATIC)==0;int slot=instance?1:0;int[] slots=new int[args.length];
        for(int i=0;i<args.length;i++){slots[i]=slot;slot+=args[i].getSize();}
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(DataOutputStream out=new DataOutputStream(bytes)){
            out.writeInt(2);out.writeInt(method.maxLocals);out.writeInt(physical.get(original.getFirst()));out.writeBoolean(instance);out.writeInt(slots.length);for(int i=0;i<slots.length;i++){out.writeInt(slots[i]);out.writeInt(args[i].getSort());}
            out.writeInt(pool.size());for(String value:pool){out.writeInt(value.length());for(char c:value.toCharArray())out.writeChar(c);}
            out.writeInt(records.length);
            out.writeInt(switches.size());for(int[] table:switches){out.writeInt(table.length);for(int value:table)out.writeInt(value);}
            out.writeInt(chains.size());for(int[] chain:chains){out.writeInt(chain.length);for(int value:chain)out.writeInt(value);}
        }
        int[][] wire=new int[records.length][8];for(int i=0;i<records.length;i++)for(int j=0;j<8;j++)wire[i][operandSlots[j]]=records[i][j];
        int token=programs.add(bytes.toByteArray(),wire);
        method.instructions.clear();method.tryCatchBlocks.clear();method.localVariables=null;method.visibleLocalVariableAnnotations=null;method.invisibleLocalVariableAnnotations=null;
        InsnList out=method.instructions;out.add(new LdcInsnNode(Type.getObjectType(owner)));out.add(new LdcInsnNode(token));out.add(instance?new VarInsnNode(ALOAD,0):new InsnNode(ACONST_NULL));
        out.add(new LdcInsnNode(args.length));out.add(new TypeInsnNode(ANEWARRAY,"java/lang/Object"));
        for(int i=0;i<args.length;i++){out.add(new InsnNode(DUP));out.add(new LdcInsnNode(i));out.add(new VarInsnNode(args[i].getOpcode(ILOAD),slots[i]));box(out,args[i]);out.add(new InsnNode(AASTORE));}
        out.add(new MethodInsnNode(INVOKESTATIC,"dev/veil/runtime/VirtualMachine","execute","(Ljava/lang/Class;ILjava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;",false));
        Type result=Type.getReturnType(method.desc);
        if(result.getSort()==Type.VOID){out.add(new InsnNode(POP));out.add(new InsnNode(RETURN));}
        else if(result.getSort()==Type.OBJECT||result.getSort()==Type.ARRAY){out.add(new TypeInsnNode(CHECKCAST,result.getInternalName()));out.add(new InsnNode(ARETURN));}
        else {String wrapper=result.getSort()==Type.LONG?"Long":result.getSort()==Type.FLOAT?"Float":result.getSort()==Type.DOUBLE?"Double":"Integer";String desc=result.getSort()<=Type.INT?"I":result.getDescriptor();
            out.add(new TypeInsnNode(CHECKCAST,"java/lang/"+wrapper));out.add(new MethodInsnNode(INVOKEVIRTUAL,"java/lang/"+wrapper,(wrapper.equals("Integer")?"int":wrapper.toLowerCase(Locale.ROOT))+"Value","()"+desc,false));out.add(new InsnNode(result.getOpcode(IRETURN)));}
        method.maxStack=12;count++;
    }
    private static AbstractInsnNode real(AbstractInsnNode n){while(n!=null&&n.getOpcode()<0)n=n.getNext();return n;}
    private static Integer intConstant(AbstractInsnNode n){int op=n.getOpcode();if(op>=ICONST_M1&&op<=ICONST_5)return op-ICONST_0;if(n instanceof IntInsnNode i&&(op==BIPUSH||op==SIPUSH))return i.operand;if(n instanceof LdcInsnNode l&&l.cst instanceof Integer i)return i;return null;}
    private static void constant(int[] r,Number value){long bits=value instanceof Double d?Double.doubleToRawLongBits(d):value instanceof Float f?Float.floatToRawIntBits(f):value.longValue();r[2]=(int)bits;r[3]=(int)(bits>>>32);r[4]=value instanceof Long?4:value instanceof Double?6:value instanceof Float?5:3;}
    private static void box(InsnList out,Type type){if(type.getSort()==Type.OBJECT||type.getSort()==Type.ARRAY)return;String wrapper=switch(type.getSort()){case Type.BOOLEAN->"Boolean";case Type.BYTE->"Byte";case Type.SHORT->"Short";case Type.CHAR->"Character";case Type.INT->"Integer";case Type.LONG->"Long";case Type.FLOAT->"Float";case Type.DOUBLE->"Double";default->throw new IllegalArgumentException();};out.add(new MethodInsnNode(INVOKESTATIC,"java/lang/"+wrapper,"valueOf","("+type.getDescriptor()+")Ljava/lang/"+wrapper+";",false));}
    private static int target(LabelNode label,Map<AbstractInsnNode,Integer> map,int end){AbstractInsnNode n=label;while(n!=null&&n.getOpcode()<0)n=n.getNext();return n==null?end:map.get(n);}
    private static int[] permutation(int op,Frame<BasicValue> f){int h=f.getStackSize();boolean top=f.getStack(h-1).getSize()==2,second=h>1&&f.getStack(h-2).getSize()==2;int pop;String sequence;
        switch(op){case POP->{pop=1;sequence="";}case POP2->{pop=top?1:2;sequence="";}case DUP->{pop=1;sequence="aa";}case DUP_X1->{pop=2;sequence="aba";}case DUP_X2->{pop=second?2:3;sequence=second?"aba":"acba";}case DUP2->{pop=top?1:2;sequence=top?"aa":"baba";}case DUP2_X1->{pop=top?2:3;sequence=top?"aba":"bacba";}case DUP2_X2->{if(top){pop=second?2:3;sequence=second?"aba":"acba";}else{boolean third=h>2&&f.getStack(h-3).getSize()==2;pop=third?3:4;sequence=third?"bacba":"badcba";}}case SWAP->{pop=2;sequence="ab";}default->throw new IllegalArgumentException();}
        int bits=0;for(int i=0;i<sequence.length();i++)bits|=(sequence.charAt(i)-'a')<<(i*3);return new int[]{pop,sequence.length(),bits};
    }
}
