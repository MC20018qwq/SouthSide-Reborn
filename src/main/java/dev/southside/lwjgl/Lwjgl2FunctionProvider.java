package dev.southside.lwjgl;

import dev.southside.config.ConfigSaveHandler;
import dev.southside.util.NameMapper;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import org.lwjgl.system.FunctionProvider;

public class Lwjgl2FunctionProvider implements FunctionProvider {
   public static Class<?> glContextClass;
   public final Method getFunctionAddressMethod;

   public Lwjgl2FunctionProvider() {
      try {
         Class clazz = glContextClass;
         Class[] clazzs = new Class[]{String.class};
         this.getFunctionAddressMethod = clazz.getDeclaredMethod(NameMapper.mapMethodName("getFunctionAddress", clazz, clazzs), clazzs);
         this.getFunctionAddressMethod.setAccessible(true);
      } catch (ReflectiveOperationException reflectiveOperationException) {
         throw new RuntimeException("Error initializing LWJGL2FunctionProvider", reflectiveOperationException);
      }
   }

   @Override
   public long getFunctionAddress(ByteBuffer byteBuffer) {
      throw new UnsupportedOperationException("LWJGL 2 does not support this method");
   }

   static {
      clinit$body();
   }

   @Override
   public long getFunctionAddress(CharSequence charSequence) {
      try {
         return (Long)this.getFunctionAddressMethod.invoke(null, charSequence.toString());
      } catch (ReflectiveOperationException reflectiveOperationException) {
         throw new RuntimeException(reflectiveOperationException);
      }
   }

   private static void clinit$body() {
      String property = System.getProperty("oneconfig.lwjgl2.librarypath", "");
      if (!property.isEmpty()) {
         System.setProperty("org.lwjgl.librarypath", property);
      }

      try {
         glContextClass = Class.forName("org.lwjgl.opengl.GLContext", true, ConfigSaveHandler.class.getClassLoader());
      } catch (ReflectiveOperationException reflectiveOperationException) {
         throw new RuntimeException(reflectiveOperationException);
      }
   }
}
