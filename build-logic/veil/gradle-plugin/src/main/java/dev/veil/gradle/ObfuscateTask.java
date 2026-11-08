package dev.veil.gradle;
import dev.veil.engine.*;
import org.gradle.api.*;
import org.gradle.api.file.*;
import org.gradle.api.tasks.*;
import org.gradle.work.DisableCachingByDefault;
@DisableCachingByDefault(because = "Native compilation depends on the host Swift/SDK installation")
public abstract class ObfuscateTask extends DefaultTask {
    @Nested public abstract org.gradle.api.provider.Property<VeilInputs> getOptions();
    @InputFile @PathSensitive(PathSensitivity.NONE) public abstract RegularFileProperty getInputJar();
    @OutputFile public abstract RegularFileProperty getOutputJar();
    @OutputDirectory public abstract DirectoryProperty getWorkDirectory();
    @Classpath public abstract ConfigurableFileCollection getClasspath();
    @TaskAction public void obfuscate() {
        VeilInputs o = getOptions().get(); Config c = new Config();
        c.input = getInputJar().get().getAsFile().getAbsolutePath(); c.output = getOutputJar().get().getAsFile().getAbsolutePath();
        c.workDirectory = getWorkDirectory().get().getAsFile().getAbsolutePath();
        c.includePrefixes = o.getIncludePrefixes(); c.keepClasses = o.getKeepClasses(); c.reflectionPrefixes = o.getReflectionPrefixes();
        c.schemaClasses=o.getSchemaClasses();
        c.hotPrefixes=o.getHotPrefixes();c.hotMethodPatterns=o.getHotMethodPatterns();
        c.seed = o.getSeed(); c.strength = o.getStrength(); c.mergeMixinConfigs = o.getMergeMixinConfigs(); c.encodeStrings = o.getEncodeStrings();
        c.compileNative = o.getCompileNative(); c.swiftCompiler = o.getSwiftCompiler(); c.swiftArguments = o.getSwiftArguments();
        c.relocatePackages = o.getRelocatePackages();
        c.nativeStrings = o.getNativeStrings();
        c.virtualize = o.getVirtualize();
        c.javaVirtualize=o.getJavaVirtualize();
        c.reassemble = o.getReassemble();
        c.renameMembers=o.getRenameMembers();c.hotControlFlow=o.getHotControlFlow();
        c.mergeRegions=o.getMergeRegions();
        c.swiftRuntimeDirectory = o.getSwiftRuntimeDirectory();
        c.classpath = getClasspath().getFiles().stream().map(java.io.File::getAbsolutePath).toList();
        try {
            var r = new dev.veil.engine.Transformer().run(c);
            getLogger().lifecycle("Veil: {} flow methods, {} extracted methods, {} reflective calls, {} native methods; {}", r.flattenedMethods(), r.extractedMethods(), r.reflectiveCalls(), r.nativeMethods(), c.output);
        } catch (Exception e) { throw new GradleException("Veil: " + e.getMessage(), e); }
    }
}
