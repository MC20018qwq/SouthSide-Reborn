package dev.southside.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.Render3DEvent;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL2;

public class EntityTextureCache {
   public static LivingEntity cachedEntity;
   public static LivingEntity targetEntity;
   public static int textureHandle = -1;

   public static void drawEntityTexture(long l, Identifier identifier, float f, float f2, float f3, float f4, float f5) {
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      if (identifier != null && minecraftClient.getTextureManager().getTexture(identifier) != null) {
         int glId = minecraftClient.getTextureManager().getTexture(identifier).getGlId();
         if (textureHandle == -1) {
            textureHandle = NanoVGGL2.nvglCreateImageFromHandle(l, glId, (int)f3, -((int)f4), 0);
         } else {
            float f6 = f5 - 1.0F;
            int n = textureHandle;
            NanoVG.nvgImageSize(l, n, new int[]{(int)f3}, new int[]{-((int)f4)});
            NVGPaint nvgPaint = NVGPaint.calloc();
            float f7 = 8.0F;
            float f8 = f2 - f4 / 4.0F * f7 / 2.0F + 0.1F;
            float f9 = f3 * f7;
            float f10 = f4 * f7;
            NanoVG.nvgImagePattern(l, f - f3 / 4.0F * f7 / 2.0F, f8, f9, f10, 0.0F, n, 1.0F, nvgPaint);
            NanoVG.nvgBeginPath(l);
            NanoVG.nvgRoundedRect(l, f, f2, f3, f4, f6);
            NanoVG.nvgFillPaint(l, nvgPaint);
            NanoVG.nvgFill(l);
            NanoVG.nvgClosePath(l);
            NanoVG.nvgImagePattern(l, f - f3 * 3.25F * f7 / 2.0F, f8, f9, f10, 0.0F, n, 1.0F, nvgPaint);
            NanoVG.nvgBeginPath(l);
            NanoVG.nvgRoundedRect(l, f, f2 - 0.1F, f3, f4, f6);
            NanoVG.nvgFillPaint(l, nvgPaint);
            NanoVG.nvgFill(l);
            NanoVG.nvgClosePath(l);
            nvgPaint.free();
         }
      }
   }

   @Generated
   public static void setTargetEntity(LivingEntity livingEntity) {
      targetEntity = livingEntity;
   }

   @Generated
   public static LivingEntity drawEntityTexture() {
      return cachedEntity;
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (targetEntity != null) {
         if (cachedEntity != targetEntity) {
            textureHandle = -1;
            cachedEntity = targetEntity;
         }
      } else {
         textureHandle = -1;
      }
   }

   @Generated
   public static LivingEntity setTargetEntity() {
      return targetEntity;
   }
}
