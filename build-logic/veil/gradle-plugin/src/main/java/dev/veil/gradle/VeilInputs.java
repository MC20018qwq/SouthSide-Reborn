package dev.veil.gradle;
import org.gradle.api.tasks.Input;
import java.io.Serializable;
import java.util.List;
public record VeilInputs(List<String> includePrefixes, List<String> keepClasses, List<String> reflectionPrefixes, List<String> schemaClasses, List<String> hotPrefixes, List<String> hotMethodPatterns,
                         long seed, String strength, boolean mergeMixinConfigs, boolean encodeStrings,
                         boolean relocatePackages, boolean nativeStrings, boolean virtualize, boolean javaVirtualize, boolean reassemble, boolean renameMembers, boolean hotControlFlow, boolean mergeRegions,
                         boolean compileNative, String swiftCompiler, String swiftRuntimeDirectory, List<String> swiftArguments) implements Serializable {
    @Input public List<String> getIncludePrefixes() { return includePrefixes; }
    @Input public List<String> getKeepClasses() { return keepClasses; }
    @Input public List<String> getReflectionPrefixes() { return reflectionPrefixes; }
    @Input public List<String> getSchemaClasses() { return schemaClasses; }
    @Input public List<String> getHotPrefixes() { return hotPrefixes; }
    @Input public List<String> getHotMethodPatterns() { return hotMethodPatterns; }
    @Input public long getSeed() { return seed; }
    @Input public String getStrength() { return strength; }
    @Input public boolean getMergeMixinConfigs() { return mergeMixinConfigs; }
    @Input public boolean getEncodeStrings() { return encodeStrings; }
    @Input public boolean getRelocatePackages() { return relocatePackages; }
    @Input public boolean getNativeStrings() { return nativeStrings; }
    @Input public boolean getVirtualize() { return virtualize; }
    @Input public boolean getJavaVirtualize() { return javaVirtualize; }
    @Input public boolean getReassemble() { return reassemble; }
    @Input public boolean getRenameMembers() { return renameMembers; }
    @Input public boolean getHotControlFlow() { return hotControlFlow; }
    @Input public boolean getMergeRegions() { return mergeRegions; }
    @Input public boolean getCompileNative() { return compileNative; }
    @Input public String getSwiftCompiler() { return swiftCompiler; }
    @Input public String getSwiftRuntimeDirectory() { return swiftRuntimeDirectory; }
    @Input public List<String> getSwiftArguments() { return swiftArguments; }
}
