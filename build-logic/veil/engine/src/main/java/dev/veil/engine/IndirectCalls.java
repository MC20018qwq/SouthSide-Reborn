package dev.veil.engine;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

final class IndirectCalls {
    static int transform(MethodNode method,Map<String,ClassNode> classes,NativeStrings strings,Remapper remapper) {
        int count=0;
        for(AbstractInsnNode n:method.instructions.toArray())if(n instanceof MethodInsnNode call&&!call.name.startsWith("<")&&call.getOpcode()!=INVOKESPECIAL) {
            ClassNode target=classes.get(call.owner);if(target==null||Annotations.mixin(target))continue;
            String descriptor=call.getOpcode()==INVOKESTATIC?call.desc:"(L"+call.owner+";"+call.desc.substring(1);
            String metadata=call.getOpcode()+"\n"+remapper.mapType(call.owner)+"\n"+remapper.mapMethodName(call.owner,call.name,call.desc)+"\n"+remapper.mapMethodDesc(call.desc);
            Handle bootstrap=new Handle(H_INVOKESTATIC,"dev/veil/runtime/NativeBootstrap","callSite","(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;I)Ljava/lang/invoke/CallSite;",false);
            method.instructions.set(call,new InvokeDynamicInsnNode("v",descriptor,bootstrap,strings.token(metadata)));count++;
        }
        for(AbstractInsnNode n:method.instructions.toArray())if(n instanceof FieldInsnNode field&&(field.getOpcode()==GETFIELD||field.getOpcode()==GETSTATIC)){
            ClassNode target=classes.get(field.owner);if(target==null||Annotations.mixin(target))continue;
            String descriptor="("+(field.getOpcode()==GETFIELD?"L"+field.owner+";":"")+")"+field.desc;
            String metadata=field.getOpcode()+"\n"+remapper.mapType(field.owner)+"\n"+remapper.mapFieldName(field.owner,field.name,field.desc)+"\n"+remapper.mapDesc(field.desc);
            Handle bootstrap=new Handle(H_INVOKESTATIC,"dev/veil/runtime/NativeBootstrap","callSite","(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;I)Ljava/lang/invoke/CallSite;",false);
            method.instructions.set(field,new InvokeDynamicInsnNode("v",descriptor,bootstrap,strings.token(metadata)));count++;
        }
        return count;
    }
}
