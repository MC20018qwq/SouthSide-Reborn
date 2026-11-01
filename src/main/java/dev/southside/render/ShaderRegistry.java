package dev.southside.render;

import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.render.ShaderProgramInitializer;
import dev.southside.utils.render.ShaderStorageBuffer;
import dev.southside.utils.render.UniformBuffer;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.IOException;
import java.lang.ref.Reference;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Formatter;
import java.util.Locale;
import java.util.Map;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.util.Identifier;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL45C;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShaderRegistry {
   @Generated
   public static final Logger logger = LoggerFactory.getLogger(ShaderRegistry.class);
   public static final Map<String, ShaderStage> shaders = new Object2ObjectOpenHashMap<>();
   public static final Map<String, UniformBuffer> uniformBlocks = new Object2ObjectOpenHashMap<>();
   public static final Map<String, ShaderStorageBuffer> uniforms = new Object2ObjectOpenHashMap<>();

   @SneakyThrows
   public static ShaderStage createShader(ByteBuffer byteBuffer, String str, ShaderType shaderType) {
      int n = GL45C.glCreateShader(shaderType.glShaderType);
      if (n == 0) {
         return null;
      } else {
         try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            long l = memoryStack.npointer(byteBuffer);
            long l2 = memoryStack.nint(byteBuffer.remaining());
            GL45C.nglShaderSource(n, 1, l, l2);
         } finally {
            Reference.reachabilityFence(byteBuffer);
         }

         GL45C.glCompileShader(n);
         String str2 = MemoryUtil.memUTF8(byteBuffer);
         if (GL45C.glGetShaderi(n, 35713) == 0) {
            String str3 = GL45C.glGetShaderInfoLog(n);
            GL45C.glDeleteShader(n);
            createShader(str2, str3);
            return null;
         } else {
            ShaderStage shaderStage = new ShaderStage(shaderType, n, str, str2);
            shaders.put(str, shaderStage);
            return shaderStage;
         }
      }
   }

   public static void createShader(String[] strs, String[] strs2, String str) {
      Formatter formatter = new Formatter();
      formatter.format("Program linking error%n");
      formatter.format("---------------------%n");

      for (int i = 0; i < strs.length; i++) {
         if (strs2[i] != null) {
            formatter.format("%s%n", strs[i]);
            String[] strs3 = strs2[i].split("\n");

            for (int j = 0; j < strs3.length; j++) {
               formatter.format(Locale.ROOT, "%4d\t%s%n", j + 1, strs3[j]);
            }
         }
      }

      formatter.format(str);
      logger.error(formatter.toString());
   }

   public static ShaderStorageBuffer createShader(String str) {
      return uniforms.get(str);
   }

   public static UniformBuffer createUniformBlockCached(int n, String str) {
      return createUniformBlock(n);
   }

   public static UniformBuffer createUniformBlock(int n) {
      UniformBuffer uniformBuffer = new UniformBuffer();
      uniformBuffer.allocateStorage((long)n);
      return uniformBuffer;
   }

   public static ShaderStorageBuffer createShader(int n, String str) {
      return createShader(n);
   }

   public static GlProgram createShader(ShaderStage... shaderStages) {
      return createShader(false, null, shaderStages);
   }

   public static ShaderStorageBuffer createShader(String str, int n) {
      return uniforms.computeIfAbsent(str, var1x -> createShader(n, var1x));
   }

   @SneakyThrows
   public static GlProgram createShader(boolean flag, ShaderProgramInitializer shaderProgramInitializer, ShaderStage... shaderStages) {
      int n = GL45C.glCreateProgram();

      for (ShaderStage shaderStage : shaderStages) {
         shaderStage.attachProgram(n);
      }

      GL45C.glLinkProgram(n);
      if (GL45C.glGetProgrami(n, 35714) == 0) {
         Object obj;
         try {
            String str = GL45C.glGetProgramInfoLog(n);
            String[] strs = new String[shaderStages.length];

            for (int i = 0; i < strs.length; i++) {
               strs[i] = shaderStages[i].getSourceName() + " / " + shaderStages[i].getType().displayName;
            }

            String[] strs2 = new String[shaderStages.length];

            for (int j = 0; j < strs.length; j++) {
               strs2[j] = shaderStages[j].getSource();
            }

            createShader(strs, strs2, str);
            obj = null;
         } finally {
            GL45C.glDeleteProgram(n);
         }

         return (GlProgram)obj;
      } else {
         for (ShaderStage shaderStage2 : shaderStages) {
            shaderStage2.detachProgram(n);
            if (shaderStage2.isFragment()) {
               shaders.remove(shaderStage2.getSourceName()).delete();
            }
         }

         GlProgram glProgram = new GlProgram(n);
         if (flag) {
            glProgram.bindUniformBlock("MatrixBlock");
         }

         if (shaderProgramInitializer != null) {
            shaderProgramInitializer.initialize(glProgram);
         }

         return glProgram;
      }
   }

   public static GlProgram createShader(boolean flag, ShaderStage... shaderStages) {
      return createShader(flag, null, shaderStages);
   }

   public static ShaderStorageBuffer createShader(int n) {
      ShaderStorageBuffer shaderStorageBuffer = new ShaderStorageBuffer();
      shaderStorageBuffer.allocate((long)n);
      return shaderStorageBuffer;
   }

   public static void createShader(String str, String str2) {
      Formatter formatter = new Formatter();
      formatter.format("Shader compilation error%n");
      formatter.format("------------------------%n");
      String[] strs = str.split("\n");

      for (int i = 0; i < strs.length; i++) {
         formatter.format(Locale.ROOT, "%4d\t%s%n", i + 1, strs[i]);
      }

      formatter.format(str2);
      logger.error(formatter.toString());
   }

   public static ShaderStage createShader(String str, String str2, ShaderType shaderType) {
      return createShader(MemoryUtil.memUTF8(str), str2, shaderType);
   }

   public static UniformBuffer getOrCreateUniformBlock(String str) {
      return uniformBlocks.computeIfAbsent(str, var0x -> createUniformBlockCached(136, var0x));
   }

   public static GlProgram createShader(ShaderProgramInitializer shaderProgramInitializer, ShaderStage... shaderStages) {
      return createShader(false, shaderProgramInitializer, shaderStages);
   }

   public static UniformBuffer getUniformBlock(String str) {
      return uniformBlocks.get(str);
   }

   public static void bindShaderStorageBuffer(String str, int n) {
      ShaderStorageBuffer shaderStorageBuffer = createShader(str);
      if (shaderStorageBuffer != null) {
         shaderStorageBuffer.bindBase(n);
      }
   }

   public static void bindUniformBlock(String str) {
      UniformBuffer uniformBlock = getUniformBlock(str);
      if (uniformBlock != null) {
         uniformBlock.bindBase();
      }
   }

   public static void createShader() {
      uniformBlocks.values().forEach(UniformBuffer::close);
      uniforms.values().forEach(ShaderStorageBuffer::close);
      uniformBlocks.clear();
      uniforms.clear();
   }

   public static ShaderStage createShader(Identifier identifier, String str, ShaderType shaderType) {
      try {
         return createShader(IOUtils.toString(MinecraftInstance.client.getResourceManager().open(identifier), StandardCharsets.UTF_8), str, shaderType);
      } catch (IOException ioException) {
         throw new RuntimeException("Failed to compile shader ", ioException);
      }
   }
}
