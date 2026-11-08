package dev.veil.engine;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

final class NativeStrings {
    private final LinkedHashMap<String,Integer> values=new LinkedHashMap<>();
    private final Random random;
    private final int salt;
    int ldcCount,fieldCount,bootstrapCount;
    NativeStrings(Random random) { this.random=random; salt=random.nextInt(); }
    int token(String text) { return values.computeIfAbsent(text,s->values.size()^salt); }
    int size() { return values.size(); }
    InsnList load(String value) {
        InsnList code=new InsnList();
        Handle bootstrap=new Handle(H_INVOKESTATIC,"dev/veil/runtime/NativeBootstrap","text","(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;I)Ljava/lang/String;",false);
        code.add(new LdcInsnNode(new ConstantDynamic("v","Ljava/lang/String;",bootstrap,token(value))));return code;
    }
    LdcInsnNode integer(int value) {
        Handle bootstrap=new Handle(H_INVOKESTATIC,"dev/veil/runtime/NativeBootstrap","integer","(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;I)I",false);
        return new LdcInsnNode(new ConstantDynamic("v","I",bootstrap,token(Integer.toString(value))));
    }
    LdcInsnNode number(Number value) {
        String desc=value instanceof Long?"J":value instanceof Float?"F":value instanceof Double?"D":"I";
        String text=value instanceof Float v?Integer.toString(Float.floatToRawIntBits(v)):value instanceof Double v?Long.toString(Double.doubleToRawLongBits(v)):value.toString();
        Handle bootstrap=new Handle(H_INVOKESTATIC,"dev/veil/runtime/NativeBootstrap","number","(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;I)Ljava/lang/Object;",false);
        return new LdcInsnNode(new ConstantDynamic("v",desc,bootstrap,token(text)));
    }
    int numbers(ClassNode node) {
        int count=0;InsnList initialize=new InsnList();
        for(FieldNode field:node.fields)if(field.value instanceof Number value){field.value=null;initialize.add(number(value));initialize.add(new FieldInsnNode(PUTSTATIC,node.name,field.name,field.desc));count++;}
        for(MethodNode m:node.methods){
            for(AbstractInsnNode n:m.instructions.toArray()) {
                int op=n.getOpcode();Number value=null;
                if(op>=ICONST_M1&&op<=ICONST_5)value=op-ICONST_0;
                else if(op>=LCONST_0&&op<=LCONST_1)value=(long)(op-LCONST_0);
                else if(op>=FCONST_0&&op<=FCONST_2)value=(float)(op-FCONST_0);
                else if(op>=DCONST_0&&op<=DCONST_1)value=(double)(op-DCONST_0);
                else if(n instanceof IntInsnNode i&&(op==BIPUSH||op==SIPUSH))value=i.operand;
                else if(n instanceof LdcInsnNode ldc&&ldc.cst instanceof Number v)value=v;
                if(value!=null){m.instructions.set(n,number(value));count++;}
                else if(n instanceof IincInsnNode inc){InsnList code=new InsnList();code.add(new VarInsnNode(ILOAD,inc.var));code.add(number(inc.incr));code.add(new InsnNode(IADD));code.add(new VarInsnNode(ISTORE,inc.var));m.instructions.insertBefore(n,code);m.instructions.remove(n);m.maxStack+=2;count++;}
            }
        }
        if(initialize.size()>0){MethodNode clinit=node.methods.stream().filter(m->m.name.equals("<clinit>")).findFirst().orElse(null);if(clinit==null){clinit=new MethodNode(ACC_STATIC,"<clinit>","()V",null,null);clinit.instructions.add(new InsnNode(RETURN));node.methods.add(clinit);}clinit.instructions.insert(initialize);clinit.maxStack=Math.max(clinit.maxStack,2);}
        return count;
    }
    void transform(ClassNode node) {
        InsnList initialize=new InsnList();
        for(FieldNode field:node.fields) if(field.value instanceof String value) {
            field.value=null;initialize.add(load(value));initialize.add(new FieldInsnNode(PUTSTATIC,node.name,field.name,field.desc));fieldCount++;
        }
        if(initialize.size()>0) {
            MethodNode clinit=node.methods.stream().filter(m->m.name.equals("<clinit>")).findFirst().orElse(null);
            if(clinit==null) { clinit=new MethodNode(ACC_STATIC,"<clinit>","()V",null,null);clinit.instructions.add(new InsnNode(RETURN));node.methods.add(clinit); }
            clinit.instructions.insert(initialize);clinit.maxStack=Math.max(clinit.maxStack,2);
        }
        for(MethodNode method:node.methods) for(AbstractInsnNode instruction:method.instructions.toArray()) {
            if(instruction instanceof LdcInsnNode ldc&&ldc.cst instanceof String value) {
                method.instructions.insertBefore(ldc,load(value));method.instructions.remove(ldc);ldcCount++;
            } else if(instruction instanceof InvokeDynamicInsnNode indy) {
                Object[] args=indy.bsmArgs;for(int i=0;i<args.length;i++)if(args[i] instanceof ConstantDynamic d)args[i]=dynamic(d);long mask=mask(args);
                if(mask!=0) { indy.bsmArgs=arguments(indy.bsm,args,mask);indy.bsm=bootstrap(false);bootstrapCount++; }
            } else if(instruction instanceof LdcInsnNode ldc&&ldc.cst instanceof ConstantDynamic constant) ldc.cst=dynamic(constant);
        }
    }
    private long mask(Object[] arguments) {
        if(arguments.length>63) {
            if(Arrays.stream(arguments).anyMatch(v->v instanceof String)) throw new IllegalArgumentException("Bootstrap exceeds 63 arguments; cannot hide strings without a larger argument mask");
            return 0;
        }
        long mask=0;for(int i=0;i<arguments.length;i++) if(arguments[i] instanceof String) mask|=1L<<i;return mask;
    }
    private Object dynamic(ConstantDynamic value) {
        Object[] args=new Object[value.getBootstrapMethodArgumentCount()];for(int i=0;i<args.length;i++) {Object arg=value.getBootstrapMethodArgument(i);args[i]=arg instanceof ConstantDynamic nested?dynamic(nested):arg;}
        long mask=mask(args);if(mask==0) return new ConstantDynamic(value.getName(),value.getDescriptor(),value.getBootstrapMethod(),args);
        bootstrapCount++;return new ConstantDynamic(value.getName(),value.getDescriptor(),bootstrap(true),arguments(value.getBootstrapMethod(),args,mask));
    }
    private Object[] arguments(Handle original,Object[] arguments,long mask) {
        Object[] result=new Object[arguments.length+2];result[0]=original;result[1]=mask;
        for(int i=0;i<arguments.length;i++) result[i+2]=arguments[i] instanceof String s?token(s):arguments[i];
        return result;
    }
    private static Handle bootstrap(boolean constant) {
        return new Handle(H_INVOKESTATIC,"dev/veil/runtime/NativeBootstrap",constant?"constant":"link",
            "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;"+(constant?"Ljava/lang/Class;":"Ljava/lang/invoke/MethodType;")+"Ljava/lang/invoke/MethodHandle;J[Ljava/lang/Object;)"+(constant?"Ljava/lang/Object;":"Ljava/lang/invoke/CallSite;"),false);
    }
    String swift(String export) {
        ByteArrayOutputStream payload=new ByteArrayOutputStream();ByteBuffer entries=ByteBuffer.allocate(values.size()*20).order(ByteOrder.LITTLE_ENDIAN);
        byte[] key=NativeCipher.random(32),share=NativeCipher.random(32),other=new byte[32];for(int i=0;i<32;i++)other[i]=(byte)(key[i]^share[i]);
        for(String value:values.keySet()) {
            byte[] nonce=NativeCipher.random(12);entries.putInt(payload.size()).putInt(value.length()).put(nonce);
            ByteBuffer plain=ByteBuffer.allocate(value.length()*2).order(ByteOrder.LITTLE_ENDIAN);for(char c:value.toCharArray())plain.putChar(c);
            payload.writeBytes(NativeCipher.encrypt(plain.array(),key,nonce));
        }
        String metadata=HexFormat.of().formatHex(entries.array()),data=HexFormat.of().formatHex(payload.toByteArray());
        return """
            private func unhex(_ text: String) -> [UInt8] {
                let input=Array(text.utf8); var out=[UInt8]();out.reserveCapacity(input.count/2)
                func digit(_ c: UInt8) -> UInt8 { c <= 57 ? c-48 : c-87 }
                var i=0;while i<input.count {out.append((digit(input[i])<<4)|digit(input[i+1]));i+=2};return out
            }
            """+"private let stringsMetadata=unhex(\""+metadata+"\")\nprivate let stringsPayload=unhex(\""+data+"\")\n"
            +"private let keyShareA=unhex(\""+HexFormat.of().formatHex(share)+"\")\nprivate let keyShareB=unhex(\""+HexFormat.of().formatHex(other)+"\")\nprivate let stringKey=(0..<32).map {keyShareA[$0]^keyShareB[$0]}\n"+"""
            private func u32(_ data: [UInt8],_ at: Int) -> UInt32 {
                UInt32(data[at]) | (UInt32(data[at+1])<<8) | (UInt32(data[at+2])<<16) | (UInt32(data[at+3])<<24)
            }
            private func textUnits(_ token: Int32) -> [UInt16]? {
            """+"let index=Int(UInt32(bitPattern: token ^ "+salt+"))\n"+"""
                if index>=stringsMetadata.count/20 { return nil }
                let at=index*20;let offset=Int(u32(stringsMetadata,at));let count=Int(u32(stringsMetadata,at+4))
                let nonce=Array(stringsMetadata[(at+8)..<(at+20)])
                let plain=decipher(stringsPayload,offset,count*2,stringKey,nonce)
                var result=[UInt16]();result.reserveCapacity(count)
                for i in 0..<count {result.append(UInt16(plain[i*2]) | (UInt16(plain[i*2+1])<<8))}
                return result
            }
            private func nativeText(_ token: Int32) -> String { String(decoding:textUnits(token) ?? [],as:UTF16.self) }
            """+"@_cdecl(\""+export+"\")\n"+"""
            public func text0(_ env: UnsafeMutableRawPointer?,_ cls: UnsafeMutableRawPointer?,_ token: Int32) -> UnsafeMutableRawPointer? {
                guard let env=env,let units=textUnits(token) else {raise(env,"java/lang/IllegalArgumentException","Unknown string token");return nil}
                let table=env.load(as:UnsafePointer<UnsafeRawPointer?>.self)
                typealias NewString = @convention(c) (UnsafeMutableRawPointer?,UnsafePointer<UInt16>?,Int32) -> UnsafeMutableRawPointer?
                let create=unsafeBitCast(table[JNI.NewString]!,to:NewString.self)
                // JNI accepts null with length zero; UTF-16 code units preserve isolated surrogates.
                return units.withUnsafeBufferPointer { create(env,$0.baseAddress,Int32($0.count)) }
            }
            """;
    }
    Map<String,Integer> report(Map<String,ClassNode> classes) {
        int metadata=0,ldcs=0,constants=0,bootstraps=0;
        for(ClassNode node:classes.values()) {
            metadata+=annotations(node.visibleAnnotations)+annotations(node.invisibleAnnotations);
            for(FieldNode field:node.fields) {if(field.value instanceof String) constants++;metadata+=annotations(field.visibleAnnotations)+annotations(field.invisibleAnnotations);}
            for(MethodNode method:node.methods) {
                metadata+=annotations(method.visibleAnnotations)+annotations(method.invisibleAnnotations)+valueCount(method.annotationDefault);
                for(AbstractInsnNode n:method.instructions) {
                    if(n instanceof LdcInsnNode ldc&&ldc.cst instanceof String) ldcs++;
                    if(n instanceof InvokeDynamicInsnNode indy) for(Object arg:indy.bsmArgs) bootstraps+=bootstrapStrings(arg);
                    if(n instanceof LdcInsnNode ldc&&ldc.cst instanceof ConstantDynamic) bootstraps+=bootstrapStrings(ldc.cst);
                }
            }
        }
        return Map.of("nativePoolStrings",size(),"movedLdcSites",ldcCount,"movedConstantFields",fieldCount,"rewrittenBootstraps",bootstrapCount,"remainingLdcStrings",ldcs,"remainingConstantStrings",constants,"remainingBootstrapStrings",bootstraps,"annotationStrings",metadata);
    }
    private static int bootstrapStrings(Object value) {
        if(value instanceof String)return 1;
        if(value instanceof ConstantDynamic c){int count=0;for(int i=0;i<c.getBootstrapMethodArgumentCount();i++)count+=bootstrapStrings(c.getBootstrapMethodArgument(i));return count;}
        return 0;
    }
    private static int annotations(List<AnnotationNode> list) {if(list==null)return 0;int result=0;for(AnnotationNode n:list) if(n.values!=null)for(int i=1;i<n.values.size();i+=2) result+=valueCount(n.values.get(i));return result;}
    private static int valueCount(Object value) {if(value instanceof String)return 1;if(value instanceof AnnotationNode a)return annotations(List.of(a));if(value instanceof List<?> list)return list.stream().mapToInt(NativeStrings::valueCount).sum();return 0;}
}
