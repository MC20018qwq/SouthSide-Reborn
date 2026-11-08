package dev.veil.engine;
import java.nio.file.*;
import java.util.*;
public final class Config {
    public String input;
    public String output;
    public String workDirectory;
    public List<String> includePrefixes = new ArrayList<>();
    public List<String> keepClasses = new ArrayList<>();
    public List<String> reflectionPrefixes = new ArrayList<>();
    public List<String> schemaClasses = new ArrayList<>();
    public List<String> hotPrefixes = new ArrayList<>();
    public List<String> hotMethodPatterns = new ArrayList<>();
    public List<String> classpath = new ArrayList<>();
    public long seed = 864731L;
    public String strength = "EXTREME";
    public boolean mergeMixinConfigs = true;
    /** Explicit opt-in: changes literal identity; only value comparisons are supported. */
    public boolean encodeStrings = false;
    public boolean relocatePackages = false;
    public boolean nativeStrings = false;
    public boolean virtualize = false;
    public boolean javaVirtualize = false;
    public boolean reassemble = false;
    public boolean renameMembers = true;
    public boolean hotControlFlow = true;
    public boolean mergeRegions = true;
    public boolean compileNative = true;
    public String swiftCompiler = "swiftc";
    public String swiftRuntimeDirectory = "";
    public List<String> swiftArguments = new ArrayList<>();
    public boolean selected(String name) {
        return includePrefixes.stream().map(s -> s.replace('.', '/')).anyMatch(s -> name.startsWith(s.endsWith("/") ? s : s + "/"));
    }
    public Path work() { return Path.of(workDirectory); }
    public void validate() {
        if (input == null || output == null || workDirectory == null || includePrefixes.isEmpty())
            throw new IllegalArgumentException("input, output, workDirectory and explicit includePrefixes are required");
        if (Path.of(input).toAbsolutePath().normalize().equals(Path.of(output).toAbsolutePath().normalize()))
            throw new IllegalArgumentException("Input and output must be different files");
        dev.veil.annotation.Strength.valueOf(strength);
    }
}
