package dev.veil.engine;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Zero-based ABI slots include the four reserved pointers at the start. */
final class JniAbi {
    static final Map<String,Integer> EXPECTED;
    static {
        LinkedHashMap<String,Integer> map = new LinkedHashMap<>();
        for(int i=0;i<4;i++) map.put("reserved"+i,i);
        map.put("GetVersion",4); map.put("FindClass",6); map.put("ThrowNew",14); map.put("DeleteLocalRef",23);
        map.put("GetFieldID",94); map.put("GetStaticFieldID",144); map.put("ExceptionCheck",228); map.put("NewString",163);
        map.put("NewByteArray",176);map.put("SetByteArrayRegion",208);
        String[] types={"Boolean","Byte","Char","Short","Int","Long"};
        for(int i=0;i<types.length;i++) {
            map.put("Get"+types[i]+"Field",96+i); map.put("Set"+types[i]+"Field",105+i);
            map.put("GetStatic"+types[i]+"Field",146+i); map.put("SetStatic"+types[i]+"Field",155+i);
        }
        EXPECTED=Collections.unmodifiableMap(map);
    }
    static Map<String,Integer> verifyCurrentJdk() throws IOException {
        Path header=Path.of(System.getProperty("java.home"),"include","jni.h");
        if(!Files.isRegularFile(header)) throw new IOException("JNI ABI validation requires a full JDK with include/jni.h: "+header);
        String arch=System.getProperty("os.arch");
        if(!Set.of("amd64","x86_64","aarch64","arm64").contains(arch)) throw new IOException("Swift JNI backend is restricted to 64-bit x86_64/arm64; found "+arch);
        return verifyHeader(Files.readString(header));
    }
    static Map<String,Integer> verifyHeader(String source) throws IOException {
        String declaration="struct JNINativeInterface_ {"; int start=source.indexOf(declaration);
        int end=start<0?-1:source.indexOf("\n};",start);
        if(start<0 || end<0) throw new IOException("Cannot locate JNINativeInterface_ in jni.h");
        Matcher matcher=Pattern.compile("void\\s*\\*\\s*(reserved\\d+)\\s*;|\\(\\s*JNICALL\\s*\\*\\s*(\\w+)\\s*\\)").matcher(source.substring(start,end));
        Map<String,Integer> actual=new LinkedHashMap<>(); int slot=0;
        while(matcher.find()) actual.put(matcher.group(1)!=null?matcher.group(1):matcher.group(2),slot++);
        for(var entry:EXPECTED.entrySet()) if(!entry.getValue().equals(actual.get(entry.getKey())))
            throw new IOException("JNI ABI mismatch: "+entry.getKey()+" expected slot "+entry.getValue()+", header slot "+actual.get(entry.getKey()));
        return actual;
    }
    static String swiftConstants() {
        StringBuilder out=new StringBuilder("\n// Slots verified against the build JDK's jni.h, including reserved0..3.\nprivate enum JNI {\n");
        EXPECTED.forEach((name,index)->out.append("static let ").append(name).append(" = ").append(index).append('\n'));
        return out.append("}\n").toString();
    }
}
