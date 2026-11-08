package dev.veil.runtime;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
class RuntimeTest {
    @TempDir Path temporary;
    @Test void staleDllDirectoriesAreReclaimedAfterProcessExit() throws Exception {
        Path first = probe(); assertTrue(Files.isRegularFile(first));
        Path second = probe(); assertFalse(Files.exists(first.getParent()), "previous process released its lease; remove the stale DLL directory");
        assertTrue(Files.isRegularFile(second));
        try (var files = Files.list(second.getParent().getParent())) { assertEquals(1,files.filter(p -> p.getFileName().toString().startsWith("session-")).count()); }
    }
    Path probe() throws Exception {
        String javaExecutable = Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").startsWith("Windows")?"java.exe":"java").toString();
        String cp = Path.of(NativeCache.class.getProtectionDomain().getCodeSource().getLocation().toURI()) + java.io.File.pathSeparator
            + Path.of(CacheProbe.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path log = temporary.resolve("probe.log");
        Process p = new ProcessBuilder(javaExecutable,"-Djava.io.tmpdir="+temporary,"-cp",cp,CacheProbe.class.getName()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        assertTrue(p.waitFor(20,TimeUnit.SECONDS)); assertEquals(0,p.exitValue(),Files.readString(log));
        return Path.of(Files.readString(log).strip());
    }
    @Test void decoderIsExplicitlyNonInterning() {
        String text = "value-\u4e2d\ud83d\ude80"; int key=991; int state=key; StringBuilder encoded=new StringBuilder();
        for(char c:text.toCharArray()) { state=state*1664525+1013904223; encoded.append(String.format("%04x", c^(state>>>16))); }
        String a=Strings.decode(encoded.toString(),key), b=Strings.decode(encoded.toString(),key);
        assertEquals(text,a); assertNotSame(text,a); assertNotSame(a,b);
    }
}
