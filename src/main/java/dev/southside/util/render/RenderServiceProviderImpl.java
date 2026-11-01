package dev.southside.util.render;

import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.NanoVGRendererImpl;
import dev.southside.util.FileDialogService;
import dev.southside.util.FileDialogServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RenderServiceProviderImpl implements RenderServiceProvider {
   public static final Logger logger;
   public static final boolean IS_POJAV;
   public TextureCache textureCache;
   public NanoVGRenderer renderer;
   public ScissorStack scissorStack;
   public NanoVg fontManager;
   public FileDialogService fileDialogs;
   public static final boolean ASSERTIONS_DISABLED;

   @Override
   public FileDialogService getFileDialogs() {
      return this.fileDialogs;
   }

   static {
      boolean flag = !RenderServiceProviderImpl.class.desiredAssertionStatus();

      ASSERTIONS_DISABLED = flag;
      logger = LogManager.getLogger("OneConfig LWJGL Manager");
      IS_POJAV = isPojav();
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

   @Override
   public ScissorStack getScissorStack() {
      return this.scissorStack;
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
