package dev.veil.gradle;
import org.gradle.api.file.*;
import org.gradle.api.provider.*;
public abstract class VeilExtension {
    public abstract ListProperty<String> getIncludePrefixes();
    public abstract ListProperty<String> getKeepClasses();
    public abstract ListProperty<String> getReflectionPrefixes();
    public abstract ListProperty<String> getSchemaClasses();
    public abstract ListProperty<String> getHotPrefixes();
    public abstract ListProperty<String> getHotMethodPatterns();
    public abstract ConfigurableFileCollection getClasspath();
    public abstract Property<Long> getSeed();
    public abstract Property<String> getStrength();
    public abstract Property<Boolean> getMergeMixinConfigs();
    public abstract Property<Boolean> getEncodeStrings();
    public abstract Property<Boolean> getRelocatePackages();
    public abstract Property<Boolean> getNativeStrings();
    public abstract Property<Boolean> getVirtualize();
    public abstract Property<Boolean> getJavaVirtualize();
    public abstract Property<Boolean> getReassemble();
    public abstract Property<Boolean> getRenameMembers();
    public abstract Property<Boolean> getHotControlFlow();
    public abstract Property<Boolean> getMergeRegions();

    public abstract Property<Boolean> getCompileNative();
    public abstract Property<String> getSwiftCompiler();
    public abstract Property<String> getSwiftRuntimeDirectory();
    public abstract ListProperty<String> getSwiftArguments();
    public abstract RegularFileProperty getInputJar();
    public abstract RegularFileProperty getOutputJar();
}
