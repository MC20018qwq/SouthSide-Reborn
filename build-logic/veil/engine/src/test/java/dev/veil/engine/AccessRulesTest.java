package dev.veil.engine;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;
class AccessRulesTest {
    @Test void nestmateCannotInheritTheHostsProtectedPrivileges() {
        ClassNode base=new ClassNode(); base.name="game/Base"; base.access=ACC_PUBLIC;
        base.fields.add(new FieldNode(ACC_PROTECTED,"value","I",null,null));
        ClassNode owner=new ClassNode(); owner.name="mod/Child"; owner.superName=base.name; owner.access=ACC_PUBLIC;
        MethodNode method=new MethodNode(); method.instructions.add(new FieldInsnNode(GETFIELD,base.name,"value","I"));
        assertFalse(new AccessRules(Map.of(base.name,base,owner.name,owner)).canMove(owner,method));
        base.fields.getFirst().access=ACC_PUBLIC;
        assertTrue(new AccessRules(Map.of(base.name,base,owner.name,owner)).canMove(owner,method));
    }
}
