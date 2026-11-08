package dev.veil.runtime;

import java.io.*;
import java.lang.invoke.*;
import java.lang.reflect.Array;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** JVM-hosted interpreter. Program metadata is resolved once per caller class and native token. */
public final class VirtualMachine {
    private VirtualMachine() {}
    private static final ClassValue<ConcurrentHashMap<Integer,Program>> CACHE=new ClassValue<>() {
        @Override protected ConcurrentHashMap<Integer,Program> computeValue(Class<?> type){return new ConcurrentHashMap<>();}
    };
    private static final class Program {
        final int locals,entry,token,recordCount;final boolean instance;final int[] slots,kinds;final String[] pool;final int[][] tables,handlers;
        final ConcurrentHashMap<Integer,MethodHandle> handles=new ConcurrentHashMap<>();
        final Class<?> anchor;final MethodHandles.Lookup lookup;
        Program(Class<?> anchor,int token) {
            this.anchor=anchor;this.token=token;
            try(DataInputStream input=new DataInputStream(new ByteArrayInputStream(NativeBridge.program0(token,-1)))) {
                lookup=MethodHandles.privateLookupIn(anchor,MethodHandles.lookup());
                if(input.readInt()!=2)throw new IOException("Virtual program version");
                locals=input.readInt();entry=input.readInt();instance=input.readBoolean();int count=input.readInt();slots=new int[count];kinds=new int[count];
                for(int i=0;i<count;i++){slots[i]=input.readInt();kinds[i]=input.readInt();}
                pool=new String[input.readInt()];for(int i=0;i<pool.length;i++){char[] chars=new char[input.readInt()];for(int j=0;j<chars.length;j++)chars[j]=input.readChar();pool[i]=new String(chars);}
                recordCount=input.readInt();
                tables=new int[input.readInt()][];for(int i=0;i<tables.length;i++){tables[i]=new int[input.readInt()];for(int j=0;j<tables[i].length;j++)tables[i][j]=input.readInt();}
                handlers=new int[input.readInt()][];for(int i=0;i<handlers.length;i++){handlers[i]=new int[input.readInt()];for(int j=0;j<handlers[i].length;j++)handlers[i][j]=input.readInt();}
            }catch(IOException|ReflectiveOperationException failure){throw new IllegalStateException(failure);}
        }
        Class<?> type(String name)throws ClassNotFoundException {
            return switch(name){case "Z"->boolean.class;case "B"->byte.class;case "C"->char.class;case "S"->short.class;case "I"->int.class;case "J"->long.class;case "F"->float.class;case "D"->double.class;case "V"->void.class;
                default->Class.forName((name.startsWith("L")&&name.endsWith(";")?name.substring(1,name.length()-1):name).replace('/','.'),false,anchor.getClassLoader());};
        }
        MethodHandle handle(int index,int op,int[] r)throws ReflectiveOperationException {
            MethodHandle cached=handles.get(index);if(cached!=null)return cached;
            Class<?> owner=type(pool[r[0x5a200002]]);String name=pool[r[0x5a200003]],desc=pool[r[0x5a200004]];MethodHandle created;
            if(op==0x5a1000b2||op==0x5a1000b3||op==0x5a1000b4||op==0x5a1000b5){Class<?> field=type(desc);created=switch(op){case 0x5a1000b2->lookup.findStaticGetter(owner,name,field);case 0x5a1000b3->lookup.findStaticSetter(owner,name,field);case 0x5a1000b4->lookup.findGetter(owner,name,field);default->lookup.findSetter(owner,name,field);};}
            else{MethodType signature=MethodType.fromMethodDescriptorString(desc,anchor.getClassLoader());created=switch(op){case 0x5a1000b8->lookup.findStatic(owner,name,signature);case 0x5a1000b7->lookup.findSpecial(owner,name,signature,anchor);default->lookup.findVirtual(owner,name,signature);};}
            created=created.asFixedArity();
            MethodHandle raced=handles.putIfAbsent(index,created);return raced==null?created:raced;
        }
    }
    public static Object execute(Class<?> anchor,int token,Object receiver,Object[] arguments)throws Throwable {
        Program p=CACHE.get(anchor).computeIfAbsent(token,k->new Program(anchor,k));
        Object[] locals=new Object[p.locals];if(p.instance)locals[0]=receiver;
        for(int i=0;i<arguments.length;i++)locals[p.slots[i]]=p.kinds[i]<=8?normalize(arguments[i]):arguments[i];
        ArrayList<Object> stack=new ArrayList<>();int pc=p.entry;
        // Invocation-local two-page cache. No retained array of the whole decoded program.
        int[] pageIds={-1,-1};byte[][] pages=new byte[2][];int replacement=0;int[] r=new int[8];
        Execution state=new Execution(p,anchor,locals,stack,r);
        while(true) {
            int current=pc;if(pc<0||pc>=p.recordCount)throw new IllegalStateException("Program position");
            int page=pc>>>5,cache=pageIds[0]==page?0:pageIds[1]==page?1:-1;
            if(cache<0){cache=replacement;replacement^=1;pageIds[cache]=page;pages[cache]=NativeBridge.program0(token,page);}
            byte[] bytes=pages[cache];int offset=(pc&31)*32;
            for(int i=0;i<8;i++){int at=offset+i*4;r[i]=((bytes[at]&255)<<24)|((bytes[at+1]&255)<<16)|((bytes[at+2]&255)<<8)|(bytes[at+3]&255);}
            int op=r[0x5a200000];pc=r[0x5a200001];state.current=current;state.op=op;state.pc=pc;
            try {
                switch(op){
case 0x5a100000->Handlers0.step(state);
case 0x5a100001->Handlers1.step(state);
case 0x5a100010,0x5a100011->Handlers2.step(state);
case 0x5a100012->Handlers3.step(state);
case 0x5a100015,0x5a100016,0x5a100017,0x5a100018,0x5a100019->Handlers4.step(state);
case 0x5a100036,0x5a100037,0x5a100038,0x5a100039,0x5a10003a->Handlers5.step(state);
case 0x5a10002e,0x5a10002f,0x5a100030,0x5a100031,0x5a100032,0x5a100033,0x5a100034,0x5a100035->Handlers6.step(state);
case 0x5a10004f,0x5a100050,0x5a100051,0x5a100052,0x5a100053,0x5a100054,0x5a100055,0x5a100056->Handlers7.step(state);
case 0x5a100057,0x5a100058,0x5a100059,0x5a10005a,0x5a10005b,0x5a10005c,0x5a10005d,0x5a10005e,0x5a10005f->Handlers0.step(state);
case 0x5a100060,0x5a100064,0x5a100068,0x5a10006c,0x5a100070,0x5a100078,0x5a10007a,0x5a10007c,0x5a10007e,0x5a100080,0x5a100082->Handlers1.step(state);
case 0x5a100061,0x5a100065,0x5a100069,0x5a10006d,0x5a100071,0x5a100079,0x5a10007b,0x5a10007d,0x5a10007f,0x5a100081,0x5a100083->Handlers2.step(state);
case 0x5a100062,0x5a100066,0x5a10006a,0x5a10006e,0x5a100072->Handlers3.step(state);
case 0x5a100063,0x5a100067,0x5a10006b,0x5a10006f,0x5a100073->Handlers4.step(state);
case 0x5a100074->Handlers5.step(state);
case 0x5a100075->Handlers6.step(state);
case 0x5a100076->Handlers7.step(state);
case 0x5a100077->Handlers0.step(state);
case 0x5a100084->Handlers1.step(state);
case 0x5a100085,0x5a10008c,0x5a10008f->Handlers2.step(state);
case 0x5a100086,0x5a100089,0x5a100090->Handlers3.step(state);
case 0x5a100087,0x5a10008a,0x5a10008d->Handlers4.step(state);
case 0x5a100088,0x5a10008b,0x5a10008e->Handlers5.step(state);
case 0x5a100091->Handlers6.step(state);
case 0x5a100092->Handlers7.step(state);
case 0x5a100093->Handlers0.step(state);
case 0x5a100094->Handlers1.step(state);
case 0x5a100095,0x5a100096,0x5a100097,0x5a100098->Handlers2.step(state);
case 0x5a100099,0x5a10009a,0x5a10009b,0x5a10009c,0x5a10009d,0x5a10009e->Handlers3.step(state);
case 0x5a10009f,0x5a1000a0,0x5a1000a1,0x5a1000a2,0x5a1000a3,0x5a1000a4->Handlers4.step(state);
case 0x5a1000a5,0x5a1000a6->Handlers5.step(state);
case 0x5a1000a7->Handlers6.step(state);
case 0x5a1000aa,0x5a1000ab->Handlers7.step(state);
case 0x5a1000ac,0x5a1000ad,0x5a1000ae,0x5a1000af,0x5a1000b0->Handlers0.step(state);
case 0x5a1000b1->Handlers1.step(state);
case 0x5a1000b2,0x5a1000b3,0x5a1000b4,0x5a1000b5,0x5a1000b6,0x5a1000b7,0x5a1000b8,0x5a1000b9->Handlers2.step(state);
case 0x5a100104->Handlers3.step(state);
case 0x5a100105->Handlers4.step(state);
case 0x5a100106->Handlers5.step(state);
case 0x5a100107->Handlers6.step(state);
case 0x5a100108->Handlers7.step(state);
case 0x5a100109->Handlers0.step(state);
case 0x5a1000bc->Handlers1.step(state);
case 0x5a1000bd->Handlers2.step(state);
case 0x5a1000be->Handlers3.step(state);
case 0x5a1000bf->Handlers4.step(state);
case 0x5a1000c0->Handlers5.step(state);
case 0x5a1000c1->Handlers6.step(state);
case 0x5a1000c5->Handlers7.step(state);
case 0x5a1000c6,0x5a1000c7->Handlers0.step(state);
default->throw invalid();}
                if(state.finished)return state.result;pc=state.pc;
            } catch(Throwable error) {
                boolean handled=false;
                int[] chain=r[0x5a200007]<0?new int[0]:p.handlers[r[0x5a200007]];
                for(int i=0;i<chain.length;i+=2)if(chain[i+1]<0||p.type(p.pool[chain[i+1]]).isInstance(error)) {
                    stack.clear();stack.add(error);pc=chain[i];handled=true;break;
                }
                if(!handled)throw error;
            }
        }
    }
    private static IllegalStateException invalid(){return new IllegalStateException();}
    private static Object pop(ArrayList<Object> stack){return stack.removeLast();}
    private static Number number(Object value){return (Number)value;}
    private static int integer(Object value){return ((Number)value).intValue();}
    private static Object normalize(Object value){if(value instanceof Boolean b)return b?1:0;if(value instanceof Character c)return (int)c;if(value instanceof Byte b)return b.intValue();if(value instanceof Short s)return s.intValue();return value;}
    private static Object convert(Object value,Class<?> type){
        if(!type.isPrimitive())return value;
        if(type==boolean.class)return integer(value)!=0;if(type==byte.class)return (byte)integer(value);if(type==short.class)return (short)integer(value);if(type==char.class)return (char)integer(value);
        if(type==int.class)return number(value).intValue();if(type==long.class)return number(value).longValue();if(type==float.class)return number(value).floatValue();if(type==double.class)return number(value).doubleValue();return value;
    }
    private static boolean compare(int kind,int a,int b){return switch(kind){case 0->a==b;case 1->a!=b;case 2->a<b;case 3->a>=b;case 4->a>b;case 5->a<=b;default->throw invalid();};}

    private static final class Execution {
        final Program program;final Class<?> anchor;final Object[] locals;final ArrayList<Object> stack;final int[] row;
        int current,op,pc;Object result;boolean finished;
        Execution(Program program,Class<?> anchor,Object[] locals,ArrayList<Object> stack,int[] row){this.program=program;this.anchor=anchor;this.locals=locals;this.stack=stack;this.row=row;}
    }
    private static final class Handlers0 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a100000-> {}
case 0x5a100057,0x5a100058,0x5a100059,0x5a10005a,0x5a10005b,0x5a10005c,0x5a10005d,0x5a10005e,0x5a10005f-> {
                        Object[] values=new Object[r[0x5a200002]];for(int i=0;i<values.length;i++)values[i]=pop(stack);
                        for(int i=0;i<r[0x5a200003];i++)stack.add(values[(r[0x5a200004]>>>(i*3))&7]);
                    }
case 0x5a100077-> stack.add(-number(pop(stack)).doubleValue());
case 0x5a100093-> stack.add((int)(short)integer(pop(stack)));
case 0x5a1000ac,0x5a1000ad,0x5a1000ae,0x5a1000af,0x5a1000b0-> {f.result=pop(stack);f.finished=true;return;}
case 0x5a100109-> stack.add(integer(locals[r[0x5a200002]])+r[0x5a200003]);
case 0x5a1000c6,0x5a1000c7-> {if((pop(stack)==null)==(op==0x5a1000c6))pc=r[0x5a200002];}
default->throw invalid();}
f.pc=pc;
}}
    private static final class Handlers1 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a100001-> stack.add(null);
case 0x5a100060,0x5a100064,0x5a100068,0x5a10006c,0x5a100070,0x5a100078,0x5a10007a,0x5a10007c,0x5a10007e,0x5a100080,0x5a100082-> {
                        int b=integer(pop(stack)),a=integer(pop(stack));stack.add(switch(op){case 0x5a100060->a+b;case 0x5a100064->a-b;case 0x5a100068->a*b;case 0x5a10006c->a/b;case 0x5a100070->a%b;case 0x5a100078->a<<b;case 0x5a10007a->a>>b;case 0x5a10007c->a>>>b;case 0x5a10007e->a&b;case 0x5a100080->a|b;default->a^b;});
                    }
case 0x5a100084-> locals[r[0x5a200002]]=integer(locals[r[0x5a200002]])+r[0x5a200003];
case 0x5a100094-> {long b=number(pop(stack)).longValue(),a=number(pop(stack)).longValue();stack.add(Long.compare(a,b));}
case 0x5a1000b1-> {f.result=null;f.finished=true;return;}
case 0x5a1000bc-> {int count=integer(pop(stack));Class<?> component=switch(r[0x5a200002]){case 4->boolean.class;case 5->char.class;case 6->float.class;case 7->double.class;case 8->byte.class;case 9->short.class;case 10->int.class;case 11->long.class;default->throw invalid();};stack.add(Array.newInstance(component,count));}
default->throw invalid();}
f.pc=pc;
}}
    private static final class Handlers2 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a100010,0x5a100011-> stack.add(r[0x5a200002]);
case 0x5a100061,0x5a100065,0x5a100069,0x5a10006d,0x5a100071,0x5a100079,0x5a10007b,0x5a10007d,0x5a10007f,0x5a100081,0x5a100083-> {
                        long b=number(pop(stack)).longValue(),a=number(pop(stack)).longValue();stack.add(switch(op){case 0x5a100061->a+b;case 0x5a100065->a-b;case 0x5a100069->a*b;case 0x5a10006d->a/b;case 0x5a100071->a%b;case 0x5a100079->a<<b;case 0x5a10007b->a>>b;case 0x5a10007d->a>>>b;case 0x5a10007f->a&b;case 0x5a100081->a|b;default->a^b;});
                    }
case 0x5a100085,0x5a10008c,0x5a10008f-> stack.add(number(pop(stack)).longValue());
case 0x5a100095,0x5a100096,0x5a100097,0x5a100098-> {double b=number(pop(stack)).doubleValue(),a=number(pop(stack)).doubleValue();stack.add(Double.isNaN(a)||Double.isNaN(b)?(op==0x5a100095||op==0x5a100097?-1:1):(a<b?-1:a>b?1:0));}
case 0x5a1000b2,0x5a1000b3,0x5a1000b4,0x5a1000b5,0x5a1000b6,0x5a1000b7,0x5a1000b8,0x5a1000b9-> {
                        MethodHandle handle=p.handle(current,op,r);MethodType type=handle.type();Object[] args=new Object[type.parameterCount()];
                        for(int i=args.length-1;i>=0;i--)args[i]=convert(pop(stack),type.parameterType(i));
                        Object result=handle.invokeWithArguments(args);if(type.returnType()!=void.class)stack.add(type.returnType().isPrimitive()?normalize(result):result);
                    }
case 0x5a1000bd-> stack.add(Array.newInstance(p.type(p.pool[r[0x5a200002]]),integer(pop(stack))));
default->throw invalid();}
f.pc=pc;
}}
    private static final class Handlers3 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a100012-> {
                        long bits=Integer.toUnsignedLong(r[0x5a200002])|((long)r[0x5a200003]<<32);
                        Object value=switch(r[0x5a200004]){case 1->NativeBridge.text(r[0x5a200002]);case 2->p.pool[r[0x5a200002]].startsWith("(")?MethodType.fromMethodDescriptorString(p.pool[r[0x5a200002]],anchor.getClassLoader()):p.type(p.pool[r[0x5a200002]]);case 3->r[0x5a200002];case 4->bits;case 5->Float.intBitsToFloat(r[0x5a200002]);case 6->Double.longBitsToDouble(bits);default->throw invalid();};
                        stack.add(value);
                    }
case 0x5a100062,0x5a100066,0x5a10006a,0x5a10006e,0x5a100072-> {
                        float b=number(pop(stack)).floatValue(),a=number(pop(stack)).floatValue();stack.add(switch(op){case 0x5a100062->a+b;case 0x5a100066->a-b;case 0x5a10006a->a*b;case 0x5a10006e->a/b;default->a%b;});
                    }
case 0x5a100086,0x5a100089,0x5a100090-> stack.add(number(pop(stack)).floatValue());
case 0x5a100099,0x5a10009a,0x5a10009b,0x5a10009c,0x5a10009d,0x5a10009e-> {int a=integer(pop(stack));if(compare(r[0x5a200003],a,0))pc=r[0x5a200002];}
case 0x5a100104-> stack.add(integer(locals[r[0x5a200002]])+integer(locals[r[0x5a200003]]));
case 0x5a1000be-> stack.add(Array.getLength(pop(stack)));
default->throw invalid();}
f.pc=pc;
}}
    private static final class Handlers4 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a100015,0x5a100016,0x5a100017,0x5a100018,0x5a100019-> stack.add(locals[r[0x5a200002]]);
case 0x5a100063,0x5a100067,0x5a10006b,0x5a10006f,0x5a100073-> {
                        double b=number(pop(stack)).doubleValue(),a=number(pop(stack)).doubleValue();stack.add(switch(op){case 0x5a100063->a+b;case 0x5a100067->a-b;case 0x5a10006b->a*b;case 0x5a10006f->a/b;default->a%b;});
                    }
case 0x5a100087,0x5a10008a,0x5a10008d-> stack.add(number(pop(stack)).doubleValue());
case 0x5a10009f,0x5a1000a0,0x5a1000a1,0x5a1000a2,0x5a1000a3,0x5a1000a4-> {int b=integer(pop(stack)),a=integer(pop(stack));if(compare(r[0x5a200003],a,b))pc=r[0x5a200002];}
case 0x5a100105-> stack.add(integer(locals[r[0x5a200002]])^r[0x5a200003]);
case 0x5a1000bf-> {throw (Throwable)pop(stack);}
default->throw invalid();}
f.pc=pc;
}}
    private static final class Handlers5 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a100036,0x5a100037,0x5a100038,0x5a100039,0x5a10003a-> locals[r[0x5a200002]]=pop(stack);
case 0x5a100074-> stack.add(-integer(pop(stack)));
case 0x5a100088,0x5a10008b,0x5a10008e-> stack.add(number(pop(stack)).intValue());
case 0x5a1000a5,0x5a1000a6-> {Object b=pop(stack),a=pop(stack);if((a==b)==(op==0x5a1000a5))pc=r[0x5a200002];}
case 0x5a100106-> stack.add(integer(locals[r[0x5a200002]])*integer(locals[r[0x5a200003]]));
case 0x5a1000c0-> stack.add(p.type(p.pool[r[0x5a200002]]).cast(pop(stack)));
default->throw invalid();}
f.pc=pc;
}}
    private static final class Handlers6 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a10002e,0x5a10002f,0x5a100030,0x5a100031,0x5a100032,0x5a100033,0x5a100034,0x5a100035-> {
                        int index=integer(pop(stack));Object array=pop(stack);Object value=Array.get(array,index);stack.add(op==0x5a100032?value:normalize(value));
                    }
case 0x5a100075-> stack.add(-number(pop(stack)).longValue());
case 0x5a100091-> stack.add((int)(byte)integer(pop(stack)));
case 0x5a1000a7-> pc=r[0x5a200002];
case 0x5a100107-> stack.add(number(locals[r[0x5a200002]]).doubleValue()*Double.longBitsToDouble(Integer.toUnsignedLong(r[0x5a200003])|((long)r[0x5a200004]<<32)));
case 0x5a1000c1-> stack.add(p.type(p.pool[r[0x5a200002]]).isInstance(pop(stack))?1:0);
default->throw invalid();}
f.pc=pc;
}}
    private static final class Handlers7 {
static void step(Execution f)throws Throwable {
Program p=f.program;Class<?> anchor=f.anchor;Object[] locals=f.locals;ArrayList<Object> stack=f.stack;int[] r=f.row;int current=f.current,op=f.op,pc=f.pc;
switch(op){
case 0x5a10004f,0x5a100050,0x5a100051,0x5a100052,0x5a100053,0x5a100054,0x5a100055,0x5a100056-> {
                        Object value=pop(stack);int index=integer(pop(stack));Object array=pop(stack);
                        if(op==0x5a100053)((Object[])array)[index]=value;else Array.set(array,index,convert(value,array.getClass().getComponentType()));
                    }
case 0x5a100076-> stack.add(-number(pop(stack)).floatValue());
case 0x5a100092-> stack.add((int)(char)integer(pop(stack)));
case 0x5a1000aa,0x5a1000ab-> {int value=integer(pop(stack));int[] table=p.tables[r[0x5a200002]];pc=table[0];for(int i=1;i<table.length;i+=2)if(value==table[i]){pc=table[i+1];break;}}
case 0x5a100108-> {MethodHandle h=p.handle(current,0x5a1000b4,r);Object value=h.invokeWithArguments(locals[r[0x5a200005]]);stack.add(h.type().returnType().isPrimitive()?normalize(value):value);}
case 0x5a1000c5-> {int[] dims=new int[r[0x5a200003]];for(int i=dims.length-1;i>=0;i--)dims[i]=integer(pop(stack));Class<?> component=p.type(p.pool[r[0x5a200002]]);for(int i=0;i<dims.length;i++)component=component.getComponentType();stack.add(Array.newInstance(component,dims));}
default->throw invalid();}
f.pc=pc;
}}
}
