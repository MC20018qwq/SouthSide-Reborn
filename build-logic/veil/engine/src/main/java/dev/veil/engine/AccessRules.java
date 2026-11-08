package dev.veil.engine;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** A helper is a nestmate, not a subclass: protected access must be checked separately. */
final class AccessRules {
    private final Map<String,ClassNode> classes;
    private final Map<String,ClassNode> external=new HashMap<>();
    AccessRules(Map<String,ClassNode> classes) { this.classes=classes; }
    boolean canMove(ClassNode owner,MethodNode method) {
        for(AbstractInsnNode instruction:method.instructions) {
            if(instruction instanceof MethodInsnNode call) {
                if(call.owner.equals("java/lang/invoke/MethodHandles") && call.name.equals("lookup")) return false;
                Member member=find(call.owner,call.name,call.desc,false,new HashSet<>());
                if(member==null || !accessible(owner,member)) return false;
            } else if(instruction instanceof FieldInsnNode field) {
                Member member=find(field.owner,field.name,field.desc,true,new HashSet<>());
                if(member==null || !accessible(owner,member)) return false;
            }
        }
        return true;
    }
    private record Member(ClassNode owner,int access) {}
    private Member find(String owner,String name,String desc,boolean field,Set<String> visited) {
        if(!visited.add(owner)) return null; ClassNode node=node(owner); if(node==null) return null;
        if(field) { for(FieldNode f:node.fields) if(f.name.equals(name)&&f.desc.equals(desc)) return new Member(node,f.access); }
        else { for(MethodNode m:node.methods) if(m.name.equals(name)&&m.desc.equals(desc)) return new Member(node,m.access); }
        if(name.equals("<init>")) return null;
        if(node.superName!=null) { Member parent=find(node.superName,name,desc,field,visited); if(parent!=null) return parent; }
        for(String i:node.interfaces) { Member parent=find(i,name,desc,field,visited); if(parent!=null) return parent; }
        return null;
    }
    private boolean accessible(ClassNode caller,Member member) {
        boolean samePackage=pkg(caller.name).equals(pkg(member.owner.name));
        if((member.owner.access&ACC_PUBLIC)==0 && !samePackage) return false;
        if((member.access&ACC_PUBLIC)!=0) return true;
        if((member.access&ACC_PRIVATE)!=0) return nest(caller).equals(nest(member.owner));
        return samePackage;
    }
    private static String nest(ClassNode node) { return node.nestHostClass==null?node.name:node.nestHostClass; }
    private static String pkg(String name) { return name.substring(0,Math.max(0,name.lastIndexOf('/'))); }
    private ClassNode node(String name) {
        ClassNode node=classes.get(name); if(node!=null) return node;
        if(external.containsKey(name)) return external.get(name);
        try(InputStream input=ClassLoader.getPlatformClassLoader().getResourceAsStream(name+".class")) {
            if(input!=null) { node=new ClassNode(); new ClassReader(input).accept(node,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES); }
        } catch(IOException ignored) { /* An unresolved owner keeps its method in place. */ }
        external.put(name,node); return node;
    }
}
