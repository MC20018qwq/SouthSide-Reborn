package dev.southside.bridge;

import java.lang.management.ManagementFactory;
import java.util.*;

public final class Footprint {
    private Footprint(){}
    public static String risk() {
        Set<String> flags=new TreeSet<>();
        for(String arg:ManagementFactory.getRuntimeMXBean().getInputArguments()) {
            if(arg.startsWith("-javaagent:"))flags.add("javaagent");
            if(arg.contains("jdwp")||arg.equals("-Xdebug"))flags.add("debug");
            if(arg.startsWith("-agentpath:")||arg.startsWith("-agentlib:"))flags.add("native-agent");
            if(arg.equals("-XX:+EnableDynamicAgentLoading"))flags.add("dynamic-agent");
        }
        if(Boolean.getBoolean("jdk.attach.allowAttachSelf"))flags.add("self-attach");
        return String.join(",",flags);
    }
}
