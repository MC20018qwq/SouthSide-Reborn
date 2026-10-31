package dev.southside.render;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11C;

public class DepthState {
   public static void disableDepthWrite() {
      GlStateManager._depthMask(false);
      GlStateManager._colorMask(true, true, true, true);
   }

   public static void beginDepthPrepass() {
      GlStateManager._depthMask(true);
      GlStateManager._clearDepth(1.0);
      GL11C.glClear(256);
      GlStateManager._enableDepthTest();
      GlStateManager._depthFunc(519);
      GlStateManager._colorMask(false, false, false, false);
   }

   public static void resetDepthState() {
      GlStateManager._clearDepth(1.0);
      GL11C.glClear(256);
      GlStateManager._depthFunc(515);
      GlStateManager._depthMask(false);
   }

   public static void setDepthFuncLequal() {
      GL11C.glDepthFunc(515);
   }

   public static void setDepthFuncGreater() {
      GL11C.glDepthFunc(517);
   }

   public static void setDepthFuncAlways() {
      GL11C.glDepthFunc(514);
   }
}
