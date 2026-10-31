package dev.southside.event;

import dev.southside.util.NameMapper;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.function.Consumer;

public class MethodListener implements EventListener {
   public static boolean isJava8;
   public static Constructor<Lookup> constructor;
   public static Method method;
   public final Class<?> eventClass;
   public final boolean isStatic;
   public final int priority;
   public Consumer<Object> consumer;

   @Override
   public Class getEventClass() {
      return this.eventClass;
   }

   public MethodListener(MethodListener.LambdaLookupProvider lambdaLookupProvider, Class clazz, Object obj, Method method2) {
      this.eventClass = method2.getParameters()[0].getType();
      this.isStatic = Modifier.isStatic(method2.getModifiers());
      this.priority = method2.getAnnotation(EventTarget.class).priority();

      try {
         String str = method2.getName();
         Lookup lookup = lambdaLookupProvider.lookup(method, clazz);
         MethodType methodType = MethodType.methodType(void.class, method2.getParameters()[0].getType());
         MethodHandle methodHandle;
         MethodType methodType2;
         if (this.isStatic) {
            methodHandle = lookup.findStatic(clazz, NameMapper.mapMethodName(str, clazz, methodType.parameterArray()), methodType);
            methodType2 = MethodType.methodType(Consumer.class);
         } else {
            methodHandle = lookup.findVirtual(clazz, NameMapper.mapMethodName(str, clazz, methodType.parameterArray()), methodType);
            methodType2 = MethodType.methodType(Consumer.class, clazz);
         }

         MethodHandle target = LambdaMetafactory.metafactory(lookup, "accept", methodType2, MethodType.methodType(void.class, Object.class), methodHandle, methodType).getTarget();
         if (this.isStatic) {
            this.consumer = (Consumer)target.invoke();
         } else {
            this.consumer = (Consumer)target.invoke((Object)obj);
         }
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   @Override
   public void invoke(Object obj) {
      try {
         this.consumer.accept(obj);
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   @Override
   public boolean isCancelled() {
      return this.isStatic;
   }

   @Override
   public int getPriority() {
      return this.priority;
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      try {
         isJava8 = System.getProperty("java.version").startsWith("1.8");
         if (isJava8) {
            constructor = Lookup.class.getDeclaredConstructor(Class.class);
         } else {
            method = MethodHandles.class.getDeclaredMethod("privateLookupIn", Class.class, Lookup.class);
         }
      } catch (NoSuchMethodException noSuchMethodException) {
         noSuchMethodException.printStackTrace();
      }
   }

   public interface LambdaLookupProvider {
      Lookup lookup(Method method, Class<?> clazz) throws InvocationTargetException, IllegalAccessException;
   }
}
