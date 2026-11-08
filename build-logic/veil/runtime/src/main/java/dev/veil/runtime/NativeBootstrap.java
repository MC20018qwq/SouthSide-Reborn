package dev.veil.runtime;
import java.lang.invoke.*;
import java.util.*;
/** Restore native-backed bootstrap strings before invoking the original JVM bootstrap. */
public final class NativeBootstrap {
    private NativeBootstrap() {}
    /** JVM-cached constant: render loops execute LDC without map lookups or JNI. */
    public static String text(MethodHandles.Lookup lookup,String name,Class<?> type,int token) {
        return NativeBridge.text(token);
    }
    public static int integer(MethodHandles.Lookup lookup,String name,Class<?> type,int token) {
        return Integer.parseInt(NativeBridge.text(token));
    }
    public static Object number(MethodHandles.Lookup lookup,String name,Class<?> type,int token) {
        String value=NativeBridge.text(token);
        if(type==long.class)return Long.valueOf(value);
        if(type==float.class)return Float.intBitsToFloat(Integer.parseInt(value));
        if(type==double.class)return Double.longBitsToDouble(Long.parseLong(value));
        return Integer.valueOf(value);
    }
    public static CallSite callSite(MethodHandles.Lookup lookup,String name,MethodType site,int token)throws ReflectiveOperationException {
        String[] data=NativeBridge.text(token).split("\n",4);ClassLoader loader=lookup.lookupClass().getClassLoader();
        Class<?> owner=Class.forName(data[1].replace('/','.'),false,loader);int op=Integer.parseInt(data[0]);MethodHandle target;
        if(op==178||op==180){Class<?> type=MethodType.fromMethodDescriptorString("()"+data[3],loader).returnType();target=op==178?lookup.findStaticGetter(owner,data[2],type):lookup.findGetter(owner,data[2],type);}
        else{MethodType type=MethodType.fromMethodDescriptorString(data[3],loader);target=op==184?lookup.findStatic(owner,data[2],type):lookup.findVirtual(owner,data[2],type);}
        return new ConstantCallSite(target.asType(site));
    }
    public static CallSite link(MethodHandles.Lookup lookup,String name,MethodType type,MethodHandle target,long mask,Object... arguments) throws Throwable {
        return (CallSite)call(lookup,name,type,target,mask,arguments);
    }
    public static Object constant(MethodHandles.Lookup lookup,String name,Class<?> type,MethodHandle target,long mask,Object... arguments) throws Throwable {
        return call(lookup,name,type,target,mask,arguments);
    }
    private static Object call(MethodHandles.Lookup lookup,String name,Object type,MethodHandle target,long mask,Object[] arguments) throws Throwable {
        List<Object> values=new ArrayList<>(arguments.length+3); values.add(lookup);values.add(name);values.add(type);
        for(int i=0;i<arguments.length;i++) values.add((mask&(1L<<i))!=0?NativeBridge.text((Integer)arguments[i]):arguments[i]);
        return target.invokeWithArguments(values);
    }
}
