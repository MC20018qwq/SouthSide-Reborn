package dev.veil.gradle;
import org.gradle.testkit.runner.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.jar.*;
import static org.junit.jupiter.api.Assertions.*;
class PluginTest {
    @TempDir Path root;
    @Test void finalRemapJarIsUsedAndConfigurationCacheWorks() throws Exception {
        Files.writeString(root.resolve("settings.gradle"), "rootProject.name='fixture'");
        Files.writeString(root.resolve("build.gradle"), """
            plugins { id 'java'; id 'dev.veil.fabric' }
            tasks.register('remapJar', Jar) { from sourceSets.main.output; archiveClassifier='remapped'; manifest { attributes('Veil-Stage':'remapped') } }
            veil { includePrefixes=['sample']; strength='EXTREME'; compileNative=false; hotPrefixes=['sample.ui']; hotMethodPatterns=['render*'] }
            """);
        Path java = root.resolve("src/main/java/sample/Main.java"); Files.createDirectories(java.getParent());
        Files.writeString(java, "package sample; public class Main { public static int value(int a) { int r=0; for(int i=0;i<8;i++) r=r*31+a; return r; } }");
        GradleRunner runner = GradleRunner.create().withProjectDir(root.toFile()).withPluginClasspath().withArguments("assemble", "--configuration-cache", "--console=plain");
        BuildResult first = runner.build(); assertEquals(TaskOutcome.SUCCESS, first.task(":obfuscateJar").getOutcome());
        try (JarFile jar = new JarFile(root.resolve("build/libs/fixture-veil.jar").toFile())) { assertEquals("remapped", jar.getManifest().getMainAttributes().getValue("Veil-Stage")); }
        assertTrue(runner.build().getOutput().contains("Reusing configuration cache"));
    }
}
