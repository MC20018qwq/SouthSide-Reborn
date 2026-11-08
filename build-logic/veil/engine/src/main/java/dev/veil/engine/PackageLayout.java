package dev.veil.engine;
import org.objectweb.asm.tree.*;
import java.util.*;

/** Randomize whole runtime packages, preserving package access and nest relationships. */
final class PackageLayout {
    final Map<String,String> packages=new TreeMap<>();
    final String root;
    PackageLayout(Map<String,ClassNode> classes,Config config,Set<String> pinned,Random random) {
        root="v"+Long.toUnsignedString(random.nextLong(),36);
        Set<String> fixed=new HashSet<>(),mixinPackages=new HashSet<>();
        for(ClassNode c:classes.values()) {
            if(pinned.contains(c.name)||!config.selected(c.name)) fixed.add(pkg(c.name));
            if(Annotations.mixin(c)) mixinPackages.add(pkg(c.name));
        }
        for(ClassNode c:classes.values()) if(config.selected(c.name)) {
            String p=pkg(c.name);
            packages.computeIfAbsent(p,k->!config.relocatePackages||fixed.contains(p)?p:root+(mixinPackages.contains(p)?"/m/":"/n/")+"p"+Long.toUnsignedString(random.nextLong(),36));
        }
    }
    String name(String old) { String p=pkg(old); return packages.getOrDefault(p,p)+"/"+old.substring(old.lastIndexOf('/')+1); }
    static String pkg(String name) { int end=name.lastIndexOf('/'); return end<0?"":name.substring(0,end); }
    void resources(Map<String,byte[]> resources) {
        for(var e:new ArrayList<>(resources.entrySet())) {
            String p=pkg(e.getKey()),to=packages.get(p);
            if(to!=null&&!to.equals(p)) resources.put(to+"/"+e.getKey().substring(e.getKey().lastIndexOf('/')+1),e.getValue());
        }
    }
}
