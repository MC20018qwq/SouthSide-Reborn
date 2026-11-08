package dev.veil.gradle;
import org.gradle.api.*;
import org.gradle.api.tasks.*;
import org.gradle.api.tasks.bundling.AbstractArchiveTask;
import java.util.List;
public final class VeilPlugin implements Plugin<Project> {
    @Override public void apply(Project project) {
        project.getPluginManager().apply("java");
        VeilExtension ext = project.getExtensions().create("veil", VeilExtension.class);
        ext.getIncludePrefixes().convention(List.of()); ext.getKeepClasses().convention(List.of()); ext.getReflectionPrefixes().convention(List.of());
        ext.getHotPrefixes().convention(List.of());ext.getHotMethodPatterns().convention(List.of());
        ext.getSchemaClasses().convention(List.of());
        ext.getSeed().convention(864731L); ext.getStrength().convention("EXTREME"); ext.getMergeMixinConfigs().convention(true);
        ext.getEncodeStrings().convention(false); ext.getCompileNative().convention(true); ext.getSwiftCompiler().convention("swiftc"); ext.getSwiftArguments().convention(List.of());
        ext.getRelocatePackages().convention(false);
        ext.getNativeStrings().convention(false);
        ext.getVirtualize().convention(false);
        ext.getJavaVirtualize().convention(false);
        ext.getReassemble().convention(false);
        ext.getRenameMembers().convention(true);ext.getHotControlFlow().convention(true);
        ext.getMergeRegions().convention(true);
        ext.getSwiftRuntimeDirectory().convention("");
        ext.getOutputJar().convention(project.getLayout().getBuildDirectory().file("libs/" + project.getName() + "-veil.jar"));
        var task = project.getTasks().register("obfuscateJar", ObfuscateTask.class, t -> {
            t.setGroup("build"); t.setDescription("Obfuscates the final Fabric remapJar and compiles annotated methods with Swift");
            t.getInputJar().set(ext.getInputJar()); t.getOutputJar().set(ext.getOutputJar());
            t.getWorkDirectory().set(project.getLayout().getBuildDirectory().dir("veil"));
            t.getClasspath().from(ext.getClasspath());
            // Always rerun: Swift SDK changes are not represented by a compiler path string.
            t.getOutputs().upToDateWhen(ignored -> false);
        });
        project.afterEvaluate(p -> {
            String source = p.getTasks().findByName("remapJar") == null ? "jar" : "remapJar";
            var archive = p.getTasks().named(source, AbstractArchiveTask.class);
            ext.getInputJar().convention(archive.flatMap(AbstractArchiveTask::getArchiveFile));
            task.configure(t -> {
                t.dependsOn(archive);
                t.getOptions().set(new VeilInputs(ext.getIncludePrefixes().get(), ext.getKeepClasses().get(), ext.getReflectionPrefixes().get(),ext.getSchemaClasses().get(),
                    ext.getHotPrefixes().get(), ext.getHotMethodPatterns().get(),
                    ext.getSeed().get(), ext.getStrength().get(), ext.getMergeMixinConfigs().get(), ext.getEncodeStrings().get(),
                    ext.getRelocatePackages().get(), ext.getNativeStrings().get(), ext.getVirtualize().get(), ext.getJavaVirtualize().get(), ext.getReassemble().get(),ext.getRenameMembers().get(),ext.getHotControlFlow().get(),ext.getMergeRegions().get(),
                    ext.getCompileNative().get(), ext.getSwiftCompiler().get(), ext.getSwiftRuntimeDirectory().get(), ext.getSwiftArguments().get()));
            });
        });
        project.getTasks().named("assemble").configure(t -> t.dependsOn(task));
        // Dependency JARs are read for frame hierarchy only; never transformed or bundled.
        var sourceSets = project.getExtensions().getByType(SourceSetContainer.class);
        ext.getClasspath().from(sourceSets.named("main").map(SourceSet::getCompileClasspath));
    }
}
