package dev.southside.util.render;

import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.NanoVGRendererImpl;
import dev.southside.util.FileDialogService;
import dev.southside.util.FileDialogServiceImpl;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import lombok.SneakyThrows;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RenderServiceProviderImpl implements RenderServiceProvider {
   public static final Logger logger;
   public static final boolean FLAG;
   public final Set<String> ignoredClassPrefixes = new CopyOnWriteArraySet<>();
   public final Map<String, Class<?>> classCache = new HashMap<>();
   public TextureCache textureCache;
   public NanoVGRenderer renderer;
   public ScissorStack scissorStack;
   public NanoVg fontManager;
   public FileDialogService fileDialogs;
   public static final boolean FLAG2;

   @Override
   public FileDialogService getFileDialogs() {
      return this.fileDialogs;
   }

   static {
      boolean flag;
      if (!RenderServiceProviderImpl.class.desiredAssertionStatus()) {
         flag = true;
      } else {
         flag = false;
      }

      FLAG2 = flag;
      logger = LogManager.getLogger("OneConfig LWJGL Manager");
      FLAG = isPojav();
   }

   @Override
   public NanoVGRenderer getRenderer() {
      return this.renderer;
   }

   public RenderServiceProviderImpl() {
      try {
         this.renderer = new NanoVGRendererImpl();
         this.scissorStack = new ScissorStackImpl();
         this.textureCache = new TextureCacheImpl();
         this.fontManager = new FontManager();
         this.fileDialogs = new FileDialogServiceImpl();
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public TextureCache getTextureCache() {
      return this.textureCache;
   }

   public boolean isAllowedClass(String str) {
      for (String str2 : this.ignoredClassPrefixes) {
         if (str.startsWith(str2)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public ScissorStack getScissorStack() {
      return this.scissorStack;
   }

   @SneakyThrows
   public static synchronized URL getLwjglLegacyJarUrl() {
      File file = new File("./OneConfig/temp/oneconfig-lwjgl3.jar");
      file.mkdirs();

      try {
         file.createNewFile();
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }

      file.deleteOnExit();
      String str = "lwjgl-legacy";

      try (InputStream resourceAsStream = RenderServiceProviderImpl.class.getResourceAsStream("/" + str + ".jar")) {
         if (!FLAG2 && resourceAsStream == null) {
            throw new AssertionError();
         }

         Files.copy(resourceAsStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException ioException2) {
         ioException2.printStackTrace();
      }

      try {
         return file.toURI().toURL();
      } catch (MalformedURLException malformedURLException) {
         throw new RuntimeException(malformedURLException);
      }
   }

   @Override
   public NanoVg getFontManager() {
      return this.fontManager;
   }

   public static boolean isPojav() {
      try {
         Class.forName("org.lwjgl.glfw.CallbackBridge");
         logger.warn("Pojav detected, letting Pojav handle LWJGL.");
         return true;
      } catch (ClassNotFoundException classNotFoundException) {
         return false;
      }
   }
}
