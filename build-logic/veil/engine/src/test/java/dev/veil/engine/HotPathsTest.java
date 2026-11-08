package dev.veil.engine;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;
import static org.junit.jupiter.api.Assertions.*;
class HotPathsTest {
    @Test void renderRootsReachVirtualOverridesAndHelpersWithoutIncludingUnrelatedLogic() {
        ClassNode base=node("sample/Base","java/lang/Object"),child=node("sample/Child",base.name),helper=node("sample/Helper","java/lang/Object"),renderer=node("sample/Renderer","java/lang/Object");
        MethodNode parent=method(base,"paint","(I)I"),override=method(child,"paint","(I)I"),mix=method(helper,"mix","(I)I"),cold=method(helper,"license","(I)I");
        MethodNode render=method(renderer,"render","(Lsample/Base;I)I");
        render.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,base.name,"paint","(I)I",false));
        override.instructions.add(new MethodInsnNode(INVOKESTATIC,helper.name,"mix","(I)I",false));
        Config config=new Config();config.includePrefixes=List.of("sample");config.hotMethodPatterns=List.of("render*");
        Map<String,ClassNode> classes=new TreeMap<>();for(ClassNode node:List.of(base,child,helper,renderer))classes.put(node.name,node);
        HotPaths hot=new HotPaths(classes,config);
        assertEquals(Set.of(render,parent,override,mix),hot.methods);assertFalse(hot.methods.contains(cold));assertEquals(1,hot.roots);
    }
    private static ClassNode node(String name,String parent){ClassNode n=new ClassNode();n.name=name;n.superName=parent;return n;}
    private static MethodNode method(ClassNode owner,String name,String desc){MethodNode m=new MethodNode(ACC_PUBLIC,name,desc,null,null);owner.methods.add(m);return m;}
}
