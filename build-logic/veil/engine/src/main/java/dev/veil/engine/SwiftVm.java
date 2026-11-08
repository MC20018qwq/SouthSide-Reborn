package dev.veil.engine;

import org.objectweb.asm.*;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import java.nio.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** A shared native interpreter, not one generated native function per Java method. */
final class SwiftVm {
    private static final int PUSH=1000,LOAD=1001,STORE=1002,PERMUTE=1003,FIELD=1004,SWITCH=1005;
    private final Random random;
    private final NativeStrings strings;
    private final Map<Integer,List<Integer>> opcodes=new LinkedHashMap<>();
    private final Set<Integer> usedOpcodes=new HashSet<>();
    private final Map<Integer,Program> programs=new LinkedHashMap<>();
    private record Program(byte[] key,byte[] nonce,int locals,int stack,int entry,int[] arguments,boolean instance,long[] words) {}
    SwiftVm(Random random,NativeStrings strings) {this.random=random;this.strings=strings;}
    int size(){return programs.size();}
    String reason(MethodNode method) {
        if(method.name.startsWith("<")||(method.access&(ACC_NATIVE|ACC_ABSTRACT))!=0)return "constructor/abstract/native";
        if(!method.tryCatchBlocks.isEmpty())return "exception handler";
        Type[] arguments=Type.getArgumentTypes(method.desc);Type result=Type.getReturnType(method.desc);
        if(arguments.length>4||Arrays.stream(arguments).anyMatch(t->!numeric(t))||!(numeric(result)||result.getSort()==Type.VOID))return "object/float signature or more than four parameters";
        if(method.instructions.size()==0||method.instructions.size()>6000)return "method size";
        for(AbstractInsnNode n:method.instructions)if(n.getOpcode()>=0&&!supported(n))return "opcode "+n.getOpcode();
        return null;
    }
    private static boolean numeric(Type t){return t.getSort()>=Type.BOOLEAN&&t.getSort()<=Type.INT||t.getSort()==Type.LONG;}
    private static boolean supported(AbstractInsnNode n) {
        int op=n.getOpcode();
        if(n instanceof LdcInsnNode l)return l.cst instanceof Integer||l.cst instanceof Long;
        if(n instanceof FieldInsnNode f)return numeric(Type.getType(f.desc));
        if(n instanceof VarInsnNode)return Set.of(ILOAD,LLOAD,ALOAD,ISTORE,LSTORE,ASTORE).contains(op);
        if(n instanceof IincInsnNode||n instanceof TableSwitchInsnNode||n instanceof LookupSwitchInsnNode)return true;
        if(n instanceof JumpInsnNode)return op>=IFEQ&&op<=GOTO||op==IFNULL||op==IFNONNULL;
        return Set.of(NOP,ACONST_NULL,ICONST_M1,ICONST_0,ICONST_1,ICONST_2,ICONST_3,ICONST_4,ICONST_5,LCONST_0,LCONST_1,BIPUSH,SIPUSH,
            POP,POP2,DUP,DUP_X1,DUP_X2,DUP2,DUP2_X1,DUP2_X2,SWAP,IADD,LADD,ISUB,LSUB,IMUL,LMUL,IDIV,LDIV,IREM,LREM,INEG,LNEG,
            ISHL,LSHL,ISHR,LSHR,IUSHR,LUSHR,IAND,LAND,IOR,LOR,IXOR,LXOR,I2L,L2I,I2B,I2C,I2S,LCMP,IRETURN,LRETURN,RETURN).contains(op);
    }
    int convert(String owner,MethodNode method,Remapper remapper) throws AnalyzerException {
        String reason=reason(method);if(reason!=null)throw new IllegalArgumentException("VM "+owner+"."+method.name+method.desc+": "+reason);
        AbstractInsnNode[] raw=method.instructions.toArray();Frame<BasicValue>[] frames=new Analyzer<>(new BasicInterpreter()).analyze(owner,method);
        IdentityHashMap<AbstractInsnNode,Frame<BasicValue>> types=new IdentityHashMap<>();for(int i=0;i<raw.length;i++)types.put(raw[i],frames[i]);
        List<AbstractInsnNode> code=Arrays.stream(raw).filter(n->n.getOpcode()>=0).toList();List<AbstractInsnNode> shuffled=new ArrayList<>(code);Collections.shuffle(shuffled,random);
        IdentityHashMap<AbstractInsnNode,Integer> offsets=new IdentityHashMap<>();for(int i=0;i<shuffled.size();i++)offsets.put(shuffled.get(i),i*6);
        ArrayList<Long> words=new ArrayList<>(Collections.nCopies(code.size()*6,0L));
        for(int index=0;index<code.size();index++) {
            AbstractInsnNode n=code.get(index);int op=n.getOpcode(),at=offsets.get(n);long a=0,b=0,c=0,d=0;
            int next=index+1<code.size()?offsets.get(code.get(index+1)):-1;
            if(op==ACONST_NULL){op=PUSH;}
            else if(op>=ICONST_M1&&op<=ICONST_5){a=op-ICONST_0;op=PUSH;}
            else if(op==LCONST_0||op==LCONST_1){a=op-LCONST_0;op=PUSH;}
            else if(n instanceof IntInsnNode value){a=value.operand;op=PUSH;}
            else if(n instanceof LdcInsnNode value){a=((Number)value.cst).longValue();op=PUSH;}
            else if(n instanceof VarInsnNode local){a=local.var;op=op>=ISTORE?STORE:LOAD;}
            else if(n instanceof IincInsnNode inc){a=inc.var;b=inc.incr;}
            else if(n instanceof JumpInsnNode jump){a=target(jump.label,offsets);}
            else if(n instanceof FieldInsnNode f){a=strings.token(remapper.mapType(f.owner));b=strings.token(remapper.mapFieldName(f.owner,f.name,f.desc));c=strings.token(f.desc);d=(op==PUTFIELD||op==PUTSTATIC?1:0)|(op==GETSTATIC||op==PUTSTATIC?2:0);op=FIELD;}
            else if(n instanceof TableSwitchInsnNode sw){a=words.size();b=sw.labels.size();c=target(sw.dflt,offsets);for(int i=0;i<sw.labels.size();i++){words.add((long)sw.min+i);words.add((long)target(sw.labels.get(i),offsets));}op=SWITCH;}
            else if(n instanceof LookupSwitchInsnNode sw){a=words.size();b=sw.labels.size();c=target(sw.dflt,offsets);for(int i=0;i<sw.labels.size();i++){words.add((long)sw.keys.get(i));words.add((long)target(sw.labels.get(i),offsets));}op=SWITCH;}
            else if(op>=POP&&op<=SWAP){long[] permutation=permutation(op,types.get(n));a=permutation[0];b=permutation[1];c=permutation[2];op=PERMUTE;}
            words.set(at,(long)opcode(op));words.set(at+1,(long)next);words.set(at+2,a);words.set(at+3,b);words.set(at+4,c);words.set(at+5,d);
        }
        int id;do{id=random.nextInt();}while(programs.containsKey(id));
        Type[] args=Type.getArgumentTypes(method.desc);boolean instance=(method.access&ACC_STATIC)==0;int slot=instance?1:0;int[] slots=new int[args.length];
        for(int i=0;i<args.length;i++){slots[i]=slot;slot+=args[i].getSize();}
        programs.put(id,new Program(NativeCipher.random(32),NativeCipher.random(12),method.maxLocals,method.maxStack,offsets.get(code.getFirst()),slots,instance,words.stream().mapToLong(Long::longValue).toArray()));
        method.instructions.clear();method.localVariables=null;method.tryCatchBlocks.clear();method.visibleLocalVariableAnnotations=null;method.invisibleLocalVariableAnnotations=null;
        method.instructions.add(instance?new VarInsnNode(ALOAD,0):new InsnNode(ACONST_NULL));method.instructions.add(new LdcInsnNode(id));
        for(int i=0;i<args.length;i++){method.instructions.add(new VarInsnNode(args[i].getOpcode(ILOAD),slots[i]));if(args[i].getSort()!=Type.LONG)method.instructions.add(new InsnNode(I2L));}
        for(int i=args.length;i<4;i++)method.instructions.add(new InsnNode(LCONST_0));
        method.instructions.add(new MethodInsnNode(INVOKESTATIC,"dev/veil/runtime/NativeBridge","vm","(Ljava/lang/Object;IJJJJ)J",false));
        Type result=Type.getReturnType(method.desc);
        if(result.getSort()==Type.VOID){method.instructions.add(new InsnNode(POP2));method.instructions.add(new InsnNode(RETURN));}
        else{if(result.getSort()!=Type.LONG)method.instructions.add(new InsnNode(L2I));method.instructions.add(new InsnNode(result.getOpcode(IRETURN)));}
        method.maxStack=12;return id;
    }
    private int opcode(int javaOpcode){
        List<Integer> variants=opcodes.computeIfAbsent(javaOpcode,op->{List<Integer> list=new ArrayList<>();for(int i=0;i<4;i++){int code;do{code=random.nextInt();}while(!usedOpcodes.add(code));list.add(code);}return list;});
        return variants.get(random.nextInt(variants.size()));
    }
    private static int target(LabelNode label,Map<AbstractInsnNode,Integer> offsets){AbstractInsnNode n=label;while(n!=null&&n.getOpcode()<0)n=n.getNext();return offsets.get(n);}
    private static long[] permutation(int op,Frame<BasicValue> frame){
        int height=frame.getStackSize();boolean top=frame.getStack(height-1).getSize()==2,second=height>1&&frame.getStack(height-2).getSize()==2;int pop;String sequence;
        switch(op){
            case POP->{pop=1;sequence="";}case POP2->{pop=top?1:2;sequence="";}case DUP->{pop=1;sequence="aa";}
            case DUP_X1->{pop=2;sequence="aba";}case DUP_X2->{pop=second?2:3;sequence=second?"aba":"acba";}
            case DUP2->{pop=top?1:2;sequence=top?"aa":"baba";}case DUP2_X1->{pop=top?2:3;sequence=top?"aba":"bacba";}
            case DUP2_X2->{if(top){pop=second?2:3;sequence=second?"aba":"acba";}else{boolean third=height>2&&frame.getStack(height-3).getSize()==2;pop=third?3:4;sequence=third?"bacba":"badcba";}}
            case SWAP->{pop=2;sequence="ab";}default->throw new IllegalArgumentException();
        }
        long bits=0;for(int i=0;i<sequence.length();i++)bits|=(long)(sequence.charAt(i)-'a')<<(i*3);return new long[]{pop,sequence.length(),bits};
    }
    String swift(String export){
        StringBuilder data=new StringBuilder(),secrets=new StringBuilder();StringBuilder setup=new StringBuilder();int byteOffset=0,secretOffset=0;
        for(var entry:programs.entrySet()){
            Program p=entry.getValue();ByteBuffer buffer=ByteBuffer.allocate(p.words.length*8).order(ByteOrder.LITTLE_ENDIAN);
            for(long word:p.words)buffer.putLong(word);
            data.append(HexFormat.of().formatHex(NativeCipher.encrypt(buffer.array(),p.key,p.nonce)));
            byte[] share=NativeCipher.random(32),other=new byte[32];for(int i=0;i<32;i++)other[i]=(byte)(share[i]^p.key[i]);
            secrets.append(HexFormat.of().formatHex(share)).append(HexFormat.of().formatHex(other)).append(HexFormat.of().formatHex(p.nonce));
            setup.append("case ").append(entry.getKey()).append(": base=").append(byteOffset).append("; count=").append(p.words.length).append("; secret=").append(secretOffset)
                .append("; locals=[Int64](repeating:0,count:").append(Math.max(p.locals,1)).append("); pc=").append(p.entry).append("; stack.reserveCapacity(").append(Math.max(p.stack,8)).append(")\n");
            if(p.instance)setup.append("locals[0]=receiver.map{Int64(bitPattern:UInt64(UInt(bitPattern:$0)))} ?? 0\n");
            for(int i=0;i<p.arguments.length;i++)setup.append("locals[").append(p.arguments[i]).append("]=").append("abcd".charAt(i)).append('\n');
            byteOffset+=p.words.length*8;
            secretOffset+=76;
        }
        StringBuilder out=new StringBuilder("\nprivate let vmPayload=unhex(\""+data+"\")\nprivate let vmSecrets=unhex(\""+secrets+"\")\n");
        out.append("@_cdecl(\"").append(export).append("\")\n");
        out.append("""
            public func vm(_ env: UnsafeMutableRawPointer?,_ cls: UnsafeMutableRawPointer?,_ receiver: UnsafeMutableRawPointer?,_ id: Int32,_ a: Int64,_ b: Int64,_ c: Int64,_ d: Int64) -> Int64 {
                var base=0;var count=0;var secret=0;var locals=[Int64]();var stack=[Int64]();var pc=0
                switch id {
            """).append(setup).append("""
                default:raise(env,"java/lang/UnsatisfiedLinkError","Unknown virtual program");return 0
                }
                let key=(0..<32).map {vmSecrets[secret+$0]^vmSecrets[secret+32+$0]}
                let nonce=Array(vmSecrets[(secret+64)..<(secret+76)])
                var cachedBlock = -1;var clear=[UInt8]()
                @inline(never) func word(_ index:Int)->Int64 {
                    let block=index/8
                    if block != cachedBlock {
                        let stream=chachaBlock(key,nonce,UInt32(block)+1)
                        let length=min(64,(count-block*8)*8)
                        clear=(0..<length).map {vmPayload[base+block*64+$0]^stream[$0]};cachedBlock=block
                    }
                    let offset=(index%8)*8
                    return Int64(bitPattern:UInt64(u32(clear,offset)) | (UInt64(u32(clear,offset+4))<<32))
                }
                while true {
                    if pc<0 || pc+5>=count {raise(env,"java/lang/IllegalStateException","Invalid virtual program counter");return 0}
                    let operation=word(pc);let next=Int(word(pc+1));let x=word(pc+2);let y=word(pc+3);let z=word(pc+4);let flags=word(pc+5)
                    pc=next
                    switch operation {
            """);
        List<Map.Entry<Integer,List<Integer>>> handlers=new ArrayList<>(opcodes.entrySet());Collections.shuffle(handlers,random);
        for(var entry:handlers)out.append("case ").append(entry.getValue().stream().map(Object::toString).collect(java.util.stream.Collectors.joining(","))).append(":\n").append(operation(entry.getKey()));
        return out.append("default:raise(env,\"java/lang/IllegalStateException\",\"Invalid virtual opcode\");return 0\n}\n}\n}\n").toString();
    }
    private static String operation(int op){
        return switch(op){
            case PUSH->"stack.append(x)\n";case LOAD->"stack.append(locals[Int(x)])\n";case STORE->"locals[Int(x)]=stack.removeLast()\n";
            case NOP,I2L->"break\n";
            case IINC->"locals[Int(x)]=Int64(Int32(truncatingIfNeeded:locals[Int(x)]) &+ Int32(truncatingIfNeeded:y))\n";
            case GOTO->"pc=Int(x)\n";
            case IRETURN,LRETURN->"return stack.removeLast()\n";case RETURN->"return 0\n";
            case PERMUTE->"var values=[Int64]();for _ in 0..<Int(x){values.append(stack.removeLast())};for i in 0..<Int(y){stack.append(values[Int((z>>(i*3))&7)])}\n";
            case FIELD->"let value = ((flags & 1) != 0) ? stack.removeLast() : 0; let object = ((flags & 2) != 0) ? 0 : stack.removeLast(); let valueOut = field(env, object, nativeText(Int32(truncatingIfNeeded: x)), nativeText(Int32(truncatingIfNeeded: y)), nativeText(Int32(truncatingIfNeeded: z)), (flags & 2) != 0, (flags & 1) != 0, value); if pending(env) { return 0 }; if (flags & 1) == 0 { stack.append(valueOut) }\n";
            case SWITCH->"let value=stack.removeLast();pc=Int(z);for i in 0..<Int(y){if value==word(Int(x)+i*2){pc=Int(word(Int(x)+i*2+1));break}}\n";
            case LCMP->"let r=stack.removeLast();let l=stack.removeLast();stack.append(l<r ? -1:(l>r ? 1:0))\n";
            case L2I->"let v=stack.removeLast();stack.append(Int64(Int32(truncatingIfNeeded:v)))\n";
            case I2B->"let v=stack.removeLast();stack.append(Int64(Int8(truncatingIfNeeded:v)))\n";
            case I2S->"let v=stack.removeLast();stack.append(Int64(Int16(truncatingIfNeeded:v)))\n";
            case I2C->"let v=stack.removeLast();stack.append(Int64(UInt16(truncatingIfNeeded:v)))\n";
            case INEG->"let v=stack.removeLast();stack.append(Int64(0 &- Int32(truncatingIfNeeded:v)))\n";
            case LNEG->"let v=stack.removeLast();stack.append(0 &- v)\n";
            default->arithmeticOrBranch(op);
        };
    }
    private static String arithmeticOrBranch(int op){
        if(op>=IFEQ&&op<=IF_ACMPNE||op==IFNULL||op==IFNONNULL){
            String compare=switch(op){case IFEQ,IF_ICMPEQ,IF_ACMPEQ,IFNULL->"==";case IFNE,IF_ICMPNE,IF_ACMPNE,IFNONNULL->"!=";case IFLT,IF_ICMPLT->"<";case IFGE,IF_ICMPGE->">=";case IFGT,IF_ICMPGT->">";case IFLE,IF_ICMPLE->"<=";default->throw new IllegalArgumentException();};
            return (op>=IF_ICMPEQ&&op<=IF_ACMPNE?"let r=stack.removeLast();let l=stack.removeLast()\n":"let l=stack.removeLast();let r:Int64=0\n")+"if l "+compare+" r {pc=Int(x)}\n";
        }
        boolean wide=Set.of(LADD,LSUB,LMUL,LDIV,LREM,LAND,LOR,LXOR,LSHL,LSHR,LUSHR).contains(op);String type=wide?"Int64":"Int32";
        String symbol=switch(op){case IADD,LADD->"&+";case ISUB,LSUB->"&-";case IMUL,LMUL->"&*";case IDIV,LDIV->"/";case IREM,LREM->"%";case IAND,LAND->"&";case IOR,LOR->"|";case IXOR,LXOR->"^";case ISHL,LSHL->"&<<";case ISHR,LSHR,IUSHR,LUSHR->"&>>";default->throw new IllegalArgumentException("No VM implementation for "+op);};
        String setup="let r="+type+"(truncatingIfNeeded:stack.removeLast());let l="+type+"(truncatingIfNeeded:stack.removeLast())\n";
        if(op==IDIV||op==LDIV||op==IREM||op==LREM)return setup+"if r==0{raise(env,\"java/lang/ArithmeticException\",\"/ by zero\");return 0};if l=="+type+".min && r == -1 {stack.append("+(symbol.equals("/")?"Int64(l)":"0")+")}else{stack.append(Int64(l "+symbol+" r))}\n";
        if(op==IUSHR)return setup+"stack.append(Int64(Int32(bitPattern:UInt32(bitPattern:l) &>> UInt32(truncatingIfNeeded:r))))\n";
        if(op==LUSHR)return setup+"stack.append(Int64(bitPattern:UInt64(bitPattern:l) &>> UInt64(bitPattern:r)))\n";
        return setup+"stack.append(Int64(l "+symbol+" r))\n";
    }
}
