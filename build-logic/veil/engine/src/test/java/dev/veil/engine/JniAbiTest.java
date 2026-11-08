package dev.veil.engine;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
class JniAbiTest {
    @Test void slotsIncludeTheFourReservedPointers() throws Exception {
        var table=JniAbi.verifyCurrentJdk();
        assertEquals(0,table.get("reserved0")); assertEquals(3,table.get("reserved3")); assertEquals(4,table.get("GetVersion"));
        assertEquals(100,table.get("GetIntField")); assertEquals(109,table.get("SetIntField")); assertEquals(150,table.get("GetStaticIntField")); assertEquals(159,table.get("SetStaticIntField"));
    }
    @Test void displacedLayoutFailsBeforeNativeCompilation() throws Exception {
        String header=Files.readString(Path.of(System.getProperty("java.home"),"include","jni.h"));
        header=header.replace("struct JNINativeInterface_ {","struct JNINativeInterface_ {\n void (JNICALL *UnexpectedSlot)(JNIEnv* env);");
        String modified=header;
        IOException exception=assertThrows(IOException.class,()->JniAbi.verifyHeader(modified));
        assertTrue(exception.getMessage().contains("JNI ABI mismatch"));
    }
}
