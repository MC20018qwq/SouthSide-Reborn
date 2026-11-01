package cc.polyfrost.oneconfig.internal.renderer;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.internal.renderer.NanoVGHelperImpl;
import cc.polyfrost.oneconfig.renderer.TinyFD;
import cc.polyfrost.oneconfig.renderer.LwjglManager;
import cc.polyfrost.oneconfig.renderer.font.FontHelper;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import cc.polyfrost.oneconfig.renderer.asset.AssetHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LwjglManagerImpl implements LwjglManager {
   public static final Logger logger;
   public static final boolean IS_POJAV;
   public AssetHelper assetHelper;
   public NanoVGHelper renderer;
   public ScissorHelper scissorHelper;
   public FontHelper fontHelper;
   public TinyFD fileDialogs;

   @Override
   public TinyFD getFileDialogs() {
      return this.fileDialogs;
   }

   static {
      logger = LogManager.getLogger("OneConfig LWJGL Manager");
      IS_POJAV = isPojav();
   }

   @Override
   public NanoVGHelper getRenderer() {
      return this.renderer;
   }

   public LwjglManagerImpl() {
      try {
         this.renderer = new NanoVGHelperImpl();
         this.scissorHelper = new ScissorHelperImpl();
         this.assetHelper = new AssetHelperImpl();
         this.fontHelper = new FontHelperImpl();
         this.fileDialogs = new TinyFDImpl();
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public AssetHelper getAssetHelper() {
      return this.assetHelper;
   }

   @Override
   public ScissorHelper getScissorHelper() {
      return this.scissorHelper;
   }

   @Override
   public FontHelper getFontHelper() {
      return this.fontHelper;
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
