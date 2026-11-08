package dev.veil.engine;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import org.objectweb.asm.commons.AnalyzerAdapter;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Typed stack spills, exact reference casts and local-slot separation keep dispatcher frames valid. */
final class Flow {
    private record Slot(int original, int loadOpcode) {}
    private record Spill(int local, Type type, boolean nil) {}
    static boolean flatten(String owner, MethodNode method, Random random, boolean extreme) throws AnalyzerException {
        int originalLocals=method.maxLocals;
        if (method.name.startsWith("<") || !method.tryCatchBlocks.isEmpty() || (method.access & (ACC_ABSTRACT | ACC_NATIVE)) != 0) return false;
        AbstractInsnNode[] raw = method.instructions.toArray();
        if (raw.length < 8 || raw.length > 3000) return false;
        // Uninitialized objects cannot cross the dispatcher. Initialized reference values are spilled as Object and restored with exact casts.
        for (var n : raw) if (n.getOpcode() == MONITORENTER || n.getOpcode() == MONITOREXIT || n.getOpcode() == NEW
            || n.getOpcode() == JSR || n.getOpcode() == RET) return false;
        IdentityHashMap<AbstractInsnNode,List<Object>> preciseStacks=new IdentityHashMap<>();
        IdentityHashMap<AbstractInsnNode,Object> loads=new IdentityHashMap<>();
        AnalyzerAdapter adapter=new AnalyzerAdapter(owner,method.access,method.name,method.desc,null);
        for(AbstractInsnNode n:raw) {
            if(adapter.stack!=null) preciseStacks.put(n,compact(adapter.stack));
            if(n instanceof VarInsnNode v && v.getOpcode()==ALOAD && adapter.locals!=null) loads.put(n,adapter.locals.get(v.var));
            n.accept(adapter);
        }
        Frame<BasicValue>[] analysis = new Analyzer<>(new BasicInterpreter()).analyze(owner, method);
        List<AbstractInsnNode> code = Arrays.stream(raw).filter(n -> n.getOpcode() >= 0).toList();
        IdentityHashMap<AbstractInsnNode, Frame<BasicValue>> frames = new IdentityHashMap<>();
        for (int i = 0; i < raw.length; i++) if (raw[i].getOpcode() >= 0) frames.put(raw[i], analysis[i]);
        IdentityHashMap<AbstractInsnNode, Integer> indices = new IdentityHashMap<>();
        for (int i = 0; i < code.size(); i++) indices.put(code.get(i), i);
        TreeSet<Integer> boundaries = new TreeSet<>(); boundaries.add(0);
        for (int i = 0; i < code.size(); i++) {
            var n = code.get(i);
            if (n instanceof JumpInsnNode j) { boundaries.add(target(j.label, indices)); if (i + 1 < code.size()) boundaries.add(i + 1); }
            else if (n instanceof TableSwitchInsnNode s) { boundaries.add(target(s.dflt, indices)); s.labels.forEach(l -> boundaries.add(target(l, indices))); if (i + 1 < code.size()) boundaries.add(i + 1); }
            else if (n instanceof LookupSwitchInsnNode s) { boundaries.add(target(s.dflt, indices)); s.labels.forEach(l -> boundaries.add(target(l, indices))); if (i + 1 < code.size()) boundaries.add(i + 1); }
            else if (ends(n) && i + 1 < code.size()) boundaries.add(i + 1);
            Frame<BasicValue> f = frames.get(n);
            if (extreme && i > 0 && f != null && spillable(preciseStacks.get(n))) boundaries.add(i);
        }
        if (boundaries.size() < 2 || boundaries.size() > 400) return false;
        for (int i : boundaries) { Frame<BasicValue> f = frames.get(code.get(i)); if (f == null || !spillable(preciseStacks.get(code.get(i)))) return false; }
        List<Integer> blocks = new ArrayList<>(boundaries);
        Map<Slot, Integer> locals = new LinkedHashMap<>(); Set<Slot> parameters = new HashSet<>();
        int argumentSlot = (method.access & ACC_STATIC) != 0 ? 0 : 1;
        for (Type arg : Type.getArgumentTypes(method.desc)) {
            if (arg.getSort() != Type.OBJECT && arg.getSort() != Type.ARRAY) { Slot slot = new Slot(argumentSlot, arg.getOpcode(ILOAD)); locals.put(slot, argumentSlot); parameters.add(slot); }
            argumentSlot += arg.getSize();
        }
        int nextLocal = method.maxLocals;
        Map<Integer,Integer> referenceParameters=new LinkedHashMap<>();
        argumentSlot=(method.access&ACC_STATIC)!=0?0:1;
        if((method.access&ACC_STATIC)==0) { locals.put(new Slot(0,ALOAD),nextLocal);referenceParameters.put(0,nextLocal++); }
        for(Type arg:Type.getArgumentTypes(method.desc)) {
            if(arg.getSort()==Type.OBJECT||arg.getSort()==Type.ARRAY) { locals.put(new Slot(argumentSlot,ALOAD),nextLocal);referenceParameters.put(argumentSlot,nextLocal++); }
            argumentSlot+=arg.getSize();
        }
        for (var n : code) {
            Slot slot = n instanceof IincInsnNode inc ? new Slot(inc.var, ILOAD)
                : n instanceof VarInsnNode v ? new Slot(v.var, v.getOpcode() >= ISTORE ? v.getOpcode() - ISTORE + ILOAD : v.getOpcode()) : null;
            if (slot != null && !locals.containsKey(slot)) { locals.put(slot, nextLocal); nextLocal += width(slot.loadOpcode); }
        }
        Map<Integer, List<Spill>> spills = new HashMap<>();
        for (int block : blocks) {
            List<Spill> list = new ArrayList<>(); Frame<BasicValue> f = frames.get(code.get(block));
            for (Object value:preciseStacks.get(code.get(block))) { Type type = type(value); list.add(new Spill(nextLocal,type,value.equals(NULL)));nextLocal+=type.getSize(); }
            spills.put(block, list);
        }
        int stateLocal = nextLocal++, keyLocal=nextLocal++, nextKey=nextLocal++; method.maxLocals = nextLocal;
        List<Integer> protectedLocals=locals.entrySet().stream().filter(e->e.getKey().loadOpcode==ILOAD).map(Map.Entry::getValue).distinct().toList();
        Map<Integer, Integer> states = new HashMap<>(); Map<Integer, LabelNode> labels = new HashMap<>(); Set<Integer> used = new HashSet<>();
        for (int block : blocks) { int key; do { key = random.nextInt(); } while (!used.add(key)); states.put(block, key); labels.put(block, new LabelNode()); }
        int mask = random.nextInt(); LabelNode dispatch = new LabelNode(), invalid = new LabelNode();
        InsnList out = new InsnList();
        // An initial TOP merged with a loop's initialized local is still TOP.
        for (var e : locals.entrySet()) if (!parameters.contains(e.getKey())) initialize(out, e.getValue(), e.getKey().loadOpcode);
        for (var list : spills.values()) for (var s : list) initialize(out, s.local, s.type.getOpcode(ILOAD));
        for(var entry:referenceParameters.entrySet()) { out.add(new VarInsnNode(ALOAD,entry.getKey()));out.add(new TypeInsnNode(CHECKCAST,"java/lang/Object"));out.add(new VarInsnNode(ASTORE,entry.getValue())); }
        out.add(new InsnNode(ICONST_0));out.add(new VarInsnNode(ISTORE,keyLocal));
        Router router = new Router(out, spills, states, stateLocal, mask, dispatch, invalid, random, extreme,keyLocal,nextKey,protectedLocals);
        router.go(blocks.getFirst());
        out.add(dispatch); out.add(new VarInsnNode(ILOAD, stateLocal)); out.add(new VarInsnNode(ILOAD,keyLocal));out.add(new InsnNode(IXOR));out.add(new LdcInsnNode(mask)); out.add(new InsnNode(IXOR));
        List<Integer> sorted = blocks.stream().sorted(Comparator.comparingInt(states::get)).toList();
        out.add(new LookupSwitchInsnNode(invalid, sorted.stream().mapToInt(states::get).toArray(), sorted.stream().map(labels::get).toArray(LabelNode[]::new)));
        List<Integer> shuffled = new ArrayList<>(blocks); Collections.shuffle(shuffled, random);
        for (int block : shuffled) {
            out.add(labels.get(block)); for (var spill : spills.get(block)) {
                if(spill.nil) out.add(new InsnNode(ACONST_NULL));
                else { out.add(new VarInsnNode(spill.type.getOpcode(ILOAD),spill.local)); if(reference(spill.type))out.add(new TypeInsnNode(CHECKCAST,spill.type.getInternalName())); }
            }
            int index = blocks.indexOf(block), end = index + 1 < blocks.size() ? blocks.get(index + 1) : code.size();
            for (int i = block; i < end; i++) {
                AbstractInsnNode n = code.get(i);
                if (n instanceof JumpInsnNode jump) {
                    if (n.getOpcode() == GOTO) router.go(target(jump.label, indices));
                    else { LabelNode yes = new LabelNode(); out.add(new JumpInsnNode(n.getOpcode(), yes)); router.go(blocks.get(index + 1)); out.add(yes); router.go(target(jump.label, indices)); }
                } else if (n instanceof TableSwitchInsnNode s) {
                    LabelNode d = new LabelNode(); LabelNode[] ls = s.labels.stream().map(v -> new LabelNode()).toArray(LabelNode[]::new);
                    out.add(new TableSwitchInsnNode(s.min, s.max, d, ls)); out.add(d); router.go(target(s.dflt, indices));
                    for (int k = 0; k < ls.length; k++) { out.add(ls[k]); router.go(target(s.labels.get(k), indices)); }
                } else if (n instanceof LookupSwitchInsnNode s) {
                    LabelNode d = new LabelNode(); LabelNode[] ls = s.labels.stream().map(v -> new LabelNode()).toArray(LabelNode[]::new);
                    out.add(new LookupSwitchInsnNode(d, s.keys.stream().mapToInt(Integer::intValue).toArray(), ls)); out.add(d); router.go(target(s.dflt, indices));
                    for (int k = 0; k < ls.length; k++) { out.add(ls[k]); router.go(target(s.labels.get(k), indices)); }
                } else if (n instanceof VarInsnNode v) {
                    int load = v.getOpcode() >= ISTORE ? v.getOpcode() - ISTORE + ILOAD : v.getOpcode();
                    if(v.getOpcode()==ALOAD && NULL.equals(loads.get(n))) out.add(new InsnNode(ACONST_NULL));
                    else {
                        if(v.getOpcode()==ASTORE) out.add(new TypeInsnNode(CHECKCAST,"java/lang/Object"));
                        if(v.getOpcode()==ISTORE){out.add(new VarInsnNode(ILOAD,keyLocal));out.add(new InsnNode(IXOR));}
                        out.add(new VarInsnNode(v.getOpcode(),locals.get(new Slot(v.var,load))));
                        if(v.getOpcode()==ILOAD){out.add(new VarInsnNode(ILOAD,keyLocal));out.add(new InsnNode(IXOR));}
                        if(v.getOpcode()==ALOAD) out.add(new TypeInsnNode(CHECKCAST,type(loads.get(n)).getInternalName()));
                    }
                } else if (n instanceof IincInsnNode inc) {
                    int slot=locals.get(new Slot(inc.var,ILOAD));out.add(new VarInsnNode(ILOAD,slot));out.add(new VarInsnNode(ILOAD,keyLocal));out.add(new InsnNode(IXOR));out.add(new LdcInsnNode(inc.incr));out.add(new InsnNode(IADD));out.add(new VarInsnNode(ILOAD,keyLocal));out.add(new InsnNode(IXOR));out.add(new VarInsnNode(ISTORE,slot));
                }
                else out.add(n.clone(new HashMap<>()));
            }
            AbstractInsnNode last = code.get(end - 1);
            if (!(last instanceof JumpInsnNode) && !(last instanceof TableSwitchInsnNode) && !(last instanceof LookupSwitchInsnNode) && !ends(last)) router.go(blocks.get(index + 1));
        }
        out.add(invalid); out.add(new TypeInsnNode(NEW, "java/lang/IllegalStateException")); out.add(new InsnNode(DUP));
        out.add(new MethodInsnNode(INVOKESPECIAL, "java/lang/IllegalStateException", "<init>", "()V", false)); out.add(new InsnNode(ATHROW));
        // Keep the original method intact if coupling all live integer locals would exceed a JVM Code budget.
        org.objectweb.asm.commons.CodeSizeEvaluator size=new org.objectweb.asm.commons.CodeSizeEvaluator(null);out.accept(size);
        if(size.getMaxSize()>24000){method.maxLocals=originalLocals;return false;}
        method.instructions = out; method.localVariables = null; method.visibleLocalVariableAnnotations = null; method.invisibleLocalVariableAnnotations = null;
        method.maxStack += 8; return true;
    }
    private static List<Object> compact(List<Object> input) {
        List<Object> out=new ArrayList<>(); for(int i=0;i<input.size();i++){Object value=input.get(i);out.add(value);if(value.equals(LONG)||value.equals(DOUBLE))i++;}return out;
    }
    private static boolean spillable(List<Object> values){return values!=null&&values.stream().noneMatch(v->v instanceof Label||v.equals(UNINITIALIZED_THIS)||v.equals(TOP));}
    private static boolean reference(Type type){return type.getSort()==Type.OBJECT||type.getSort()==Type.ARRAY;}
    private static Type type(Object value){
        if(value instanceof String name)return Type.getObjectType(name);
        if(NULL.equals(value))return Type.getType(Object.class);
        if(INTEGER.equals(value))return Type.INT_TYPE;if(FLOAT.equals(value))return Type.FLOAT_TYPE;if(LONG.equals(value))return Type.LONG_TYPE;if(DOUBLE.equals(value))return Type.DOUBLE_TYPE;
        throw new IllegalArgumentException("Unsupported frame value "+value);
    }
    private static boolean ends(AbstractInsnNode n) { return n.getOpcode() >= IRETURN && n.getOpcode() <= RETURN || n.getOpcode() == ATHROW; }
    private static int width(int load) { return load == LLOAD || load == DLOAD ? 2 : 1; }
    private static void initialize(InsnList out, int local, int load) {
        out.add(new InsnNode(switch (load) { case ILOAD -> ICONST_0; case LLOAD -> LCONST_0; case FLOAD -> FCONST_0; case DLOAD -> DCONST_0; case ALOAD -> ACONST_NULL; default -> throw new IllegalArgumentException("Unexpected numeric local"); }));
        out.add(new VarInsnNode(load - ILOAD + ISTORE, local));
    }
    private static int target(LabelNode label, Map<AbstractInsnNode, Integer> indices) { AbstractInsnNode n = label; while (n != null && n.getOpcode() < 0) n = n.getNext(); return indices.get(n); }
    private record Router(InsnList out, Map<Integer, List<Spill>> spills, Map<Integer, Integer> states, int local, int mask, LabelNode dispatch, LabelNode invalid, Random random, boolean extreme,int keyLocal,int nextKey,List<Integer> protectedLocals) {
        void go(int target) {
            List<Spill> stack = spills.get(target);
            for (int i = stack.size() - 1; i >= 0; i--) { Spill s = stack.get(i); if(reference(s.type))out.add(new TypeInsnNode(CHECKCAST,"java/lang/Object")); out.add(new VarInsnNode(s.type.getOpcode(ISTORE), s.local)); }
            // The next representation depends on live business data and the prior representation.
            // A transition must rekey stored integers, not just select a jump destination.
            out.add(new VarInsnNode(ILOAD,keyLocal));
            if(!protectedLocals.isEmpty())out.add(new VarInsnNode(ILOAD,protectedLocals.get(random.nextInt(protectedLocals.size()))));
            else if(!stack.isEmpty()&&stack.getFirst().type.getSort()==Type.INT)out.add(new VarInsnNode(ILOAD,stack.getFirst().local));
            else out.add(new LdcInsnNode(random.nextInt()));
            out.add(new InsnNode(IADD));out.add(new LdcInsnNode(random.nextInt()));out.add(new InsnNode(IXOR));out.add(new LdcInsnNode(1+random.nextInt(31)));
            out.add(new MethodInsnNode(INVOKESTATIC,"java/lang/Integer","rotateLeft","(II)I",false));out.add(new VarInsnNode(ISTORE,nextKey));
            List<Integer> shuffled=new ArrayList<>(protectedLocals);Collections.shuffle(shuffled,random);
            for(int slot:shuffled){out.add(new VarInsnNode(ILOAD,slot));out.add(new VarInsnNode(ILOAD,keyLocal));out.add(new InsnNode(IXOR));out.add(new VarInsnNode(ILOAD,nextKey));out.add(new InsnNode(IXOR));out.add(new VarInsnNode(ISTORE,slot));}
            out.add(new VarInsnNode(ILOAD,nextKey));out.add(new VarInsnNode(ISTORE,keyLocal));
            out.add(new VarInsnNode(ILOAD,keyLocal));out.add(new LdcInsnNode(states.get(target)^mask));out.add(new InsnNode(IXOR));out.add(new VarInsnNode(ISTORE,local));
            out.add(new JumpInsnNode(GOTO, dispatch));
        }
    }
}
