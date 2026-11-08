package dev.veil.runtime;
import java.lang.invoke.MethodType;
import java.lang.reflect.*;
import java.util.concurrent.ConcurrentHashMap;
public final class Reflector {
    private Reflector() {}
    private static final ClassValue<ConcurrentHashMap<String, Method>> CACHE = new ClassValue<>() {
        @Override protected ConcurrentHashMap<String, Method> computeValue(Class<?> type) {
            return new ConcurrentHashMap<>();
        }
    };
    public static Object invoke(Class<?> owner, String name, String descriptor, Object receiver, Object[] args) {
        try {
            Method method = CACHE.get(owner).computeIfAbsent(name + descriptor, key -> {
                Class<?>[] parameters = MethodType.fromMethodDescriptorString(descriptor, owner.getClassLoader()).parameterArray();
                try { return owner.getMethod(name, parameters); }
                catch (NoSuchMethodException e) { throw new IllegalStateException(owner.getName() + "." + key, e); }
            });
            return method.invoke(receiver, args);
        } catch (InvocationTargetException e) { return Reflector.<RuntimeException, Object>raise(e.getCause()); }
        catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }
    @SuppressWarnings("unchecked")
    private static <E extends Throwable, R> R raise(Throwable cause) throws E { throw (E) cause; }
}
