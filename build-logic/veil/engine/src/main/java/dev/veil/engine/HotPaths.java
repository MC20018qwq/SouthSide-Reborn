package dev.veil.engine;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.regex.Pattern;
import static org.objectweb.asm.Opcodes.*;

/** Conservative static call closure from render roots; this is not a runtime profiler. */
final class HotPaths {
    final Set<MethodNode> methods=Collections.newSetFromMap(new IdentityHashMap<>());
    final List<String> names=new ArrayList<>();
    int roots;
    private record Member(ClassNode owner,MethodNode method) {}
    private final Map<String,ClassNode> classes;
    private final Map<String,List<Member>> signatures=new HashMap<>();
    private final Map<String,Boolean> subtypes=new HashMap<>();
    private final ArrayDeque<Member> pending=new ArrayDeque<>();
    HotPaths(Map<String,ClassNode> classes,Config config) {
        this.classes=classes;
        List<Pattern> patterns=config.hotMethodPatterns.stream().map(s->Pattern.compile(Arrays.stream(s.split("\\*",-1)).map(Pattern::quote).collect(java.util.stream.Collectors.joining(".*")))).toList();
        for(ClassNode owner:classes.values()) if(config.selected(owner.name)) for(MethodNode method:owner.methods)
            signatures.computeIfAbsent(method.name+method.desc,k->new ArrayList<>()).add(new Member(owner,method));
        for(ClassNode owner:classes.values()) if(config.selected(owner.name)) {
            boolean root=Annotations.has(owner.invisibleAnnotations,"HotPath")||config.hotPrefixes.stream().map(s->s.replace('.','/'))
                .anyMatch(s->owner.name.equals(s)||owner.name.startsWith(s+"/")||owner.name.startsWith(s+"$"));
            for(MethodNode method:owner.methods) if(!method.name.startsWith("<")&&(root||Annotations.has(method.invisibleAnnotations,"HotPath")||patterns.stream().anyMatch(p->p.matcher(method.name).matches()))) {
                add(new Member(owner,method));roots++;
            }
        }
        while(!pending.isEmpty()) {
            Member member=pending.removeFirst();
            for(AbstractInsnNode n:member.method.instructions) {
                if(n instanceof MethodInsnNode call) follow(call.owner,call.name,call.desc,call.getOpcode()==INVOKEVIRTUAL||call.getOpcode()==INVOKEINTERFACE);
                else if(n instanceof InvokeDynamicInsnNode indy) for(Object argument:indy.bsmArgs) if(argument instanceof Handle h) follow(h.getOwner(),h.getName(),h.getDesc(),h.getTag()==H_INVOKEVIRTUAL||h.getTag()==H_INVOKEINTERFACE);
            }
        }
        Collections.sort(names);
    }
    private void follow(String owner,String name,String desc,boolean virtual) {
        if(name.startsWith("<"))return;
        for(Member candidate:signatures.getOrDefault(name+desc,List.of())) {
            String target=candidate.owner.name;
            if(target.equals(owner)||subtype(owner,target)||(virtual&&subtype(target,owner)))add(candidate);
        }
    }
    private boolean subtype(String child,String parent) {
        String key=child+":"+parent;Boolean cached=subtypes.get(key);if(cached!=null)return cached;
        Set<String> seen=new HashSet<>();ArrayDeque<String> queue=new ArrayDeque<>();queue.add(child);boolean result=false;
        while(!queue.isEmpty()) {
            String current=queue.removeFirst();if(current.equals(parent)){result=true;break;}if(!seen.add(current))continue;
            ClassNode node=classes.get(current);if(node==null)continue;
            if(node.superName!=null)queue.add(node.superName);queue.addAll(node.interfaces);
        }
        subtypes.put(key,result);return result;
    }
    private void add(Member member) {
        if(methods.add(member.method)){pending.add(member);names.add(member.owner.name+"."+member.method.name+member.method.desc);}
    }
}
