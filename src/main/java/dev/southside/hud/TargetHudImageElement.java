package dev.southside.hud;

import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.render.TargetHUD;
import dev.southside.util.Stopwatch;
import dev.southside.util.WindowUtil;
import dev.southside.util.color.ColorUtil;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL2;

public class TargetHudImageElement extends HudElement {
   public final TargetHUD targetHUD;

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 160.0F;
   }

   public TargetHudImageElement(float f, float f2, int n, float f3, TargetHUD targetHUD) {
      super(f, f2, n, f3);
      this.targetHUD = targetHUD;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 52.5F;
   }

   public static class ImageTargetRenderer {
      public final Stopwatch timer = new Stopwatch();
      public AnimatedFloat offsetAnimation = new AnimatedFloat(3.0F, 0.0F);
      public AnimatedFloat healthAnimation = new AnimatedFloat(3.0F, 1.0F);
      public static final float FLOAT_VALUE = 30.0F;
      public AbstractClientPlayerEntity abstractClientPlayerEntity;
      public AnimatedFloat highlightAnimation = new AnimatedFloat(10.0F, 0.0F);
      public int imageHandle = -1;
      public int cachedTextureId = -1;
      public int cachedImageSize = -1;

      public ImageTargetRenderer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      public void drawHeadClipped(ScissorStack scissorStack, float f, float f2, float f3, float f4, float f5, float f6, float f7, long l) {
         Rect rect = scissorStack.pushScissor(
            l, f - 5.0F * f2, 123779087867067L, f3 + 1.0F, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight()
         );
         this.drawHeadImage(l, f4, f5, f6, f7);
         scissorStack.removeScissor(l, rect);
      }

      public void render(long l, float f, float f2, float f3) {
         if (!(this.offsetAnimation.getValue() < -30.0F * f)) {
            float f4 = this.offsetAnimation.getValue() + f3;
            String str = String.format("Health: %.1f /  %.1f", this.abstractClientPlayerEntity.getHealth(), this.abstractClientPlayerEntity.getMaxHealth());
            NanoVGRenderer instance = NanoVGRenderer.instance;
            ScissorStack instance2 = ScissorStack.instance;
            float f5 = Math.max(
               Math.max(
                  instance.getTextWidth(l, str, 14.0F * f, FontRegistry.interRegular) + 80.0F * f,
                  instance.getTextWidth(l, this.abstractClientPlayerEntity.getDisplayName().getString(), 18.0F * f, FontRegistry.interSemiBold)
                     + 80.0F * f
               ),
               197.5F * f
            );
            float f6 = 9.0F * f;
            float healthAnimation = f5 * this.healthAnimation.getValue();
            int rgb = Color.WHITE.getRGB();
            int rgb2 = Color.BLACK.getRGB();
            float f7 = 30.0F * f;
            float lineHeight = instance.getLineHeight(l, 13.0F * f, FontRegistry.interSemiBold);
            float f8 = (62.5F * f - f7) / 2.0F + lineHeight / 2.0F;
            if (this.abstractClientPlayerEntity == KillAura.entity) {
               this.highlightAnimation.setTarget(1.0F);
               this.highlightAnimation.setValue(1.0F);
               Rect rect = instance2.pushScissor(l, f2 + healthAnimation, 123779087867067L, f4, f5 - healthAnimation, 62.5F * f);
               instance.drawRoundedRect(l, f2, f4, f5, 51467338689617L, 62.5F * f, new Color(34, 35, 38, 191).getRGB(), f6);
               instance.drawTextCenteredTop(
                  l,
                  this.abstractClientPlayerEntity.getDisplayName().getString(),
                  (float)((int)(f2 + 60.0F * f)),
                  f4 + f8,
                  rgb,
                  18.0F * f,
                  FontRegistry.interSemiBold
               );
               instance.drawTextCenteredTop(l, str, f2 + 60.0F * f, f4 + f8 + lineHeight + 7.5F * f, rgb, 14.0F * f, FontRegistry.interRegular);
               instance2.removeScissor(l, rect);
               Rect rect2 = instance2.pushScissor(l, f2, 123779087867067L, f4, healthAnimation, 62.5F * f);
               instance.drawRoundedRect(l, f2, f4, f5, 51467338689617L, 62.5F * f, new Color(255, 255, 255, 200).getRGB(), f6);
               instance.drawTextCenteredTop(
                  l,
                  this.abstractClientPlayerEntity.getDisplayName().getString(),
                  (float)((int)(f2 + 60.0F * f)),
                  f4 + f8,
                  rgb2,
                  18.0F * f,
                  FontRegistry.interSemiBold
               );
               instance.drawTextCenteredTop(l, str, f2 + 60.0F * f, f4 + f8 + lineHeight + 7.5F * f, rgb2, 14.0F * f, FontRegistry.interRegular);
               instance2.removeScissor(l, rect2);
            } else {
               this.highlightAnimation.setTarget(0.0F);
               Rect rect3 = instance2.pushScissor(l, f2 + healthAnimation, 123779087867067L, f4, f5 - healthAnimation, 62.5F * f);
               instance.drawRoundedRect(l, f2, f4, f5, 51467338689617L, 62.5F * f, new Color(34, 35, 38, 191).getRGB(), f6);
               instance.drawTextCenteredTop(
                  l,
                  this.abstractClientPlayerEntity.getDisplayName().getString(),
                  (float)((int)(f2 + 60.0F * f)),
                  f4 + f8,
                  rgb,
                  18.0F * f,
                  FontRegistry.interSemiBold
               );
               instance.drawTextCenteredTop(l, str, f2 + 60.0F * f, f4 + f8 + lineHeight + 7.5F * f, rgb, 14.0F * f, FontRegistry.interRegular);
               instance2.removeScissor(l, rect3);
               Rect rect4 = instance2.pushScissor(l, f2, 123779087867067L, f4, healthAnimation, 62.5F * f);
               instance.drawRoundedRect(
                  l,
                  f2,
                  f4,
                  f5,
                  51467338689617L,
                  62.5F * f,
                  new Color(255, 255, 255, (int)ColorUtil.lerpFloat(140.0F, 200.0F, (double)this.highlightAnimation.getValue())).getRGB(),
                  f6
               );
               instance.drawTextCenteredTop(
                  l,
                  this.abstractClientPlayerEntity.getDisplayName().getString(),
                  (float)((int)(f2 + 60.0F * f)),
                  f4 + f8,
                  rgb2,
                  18.0F * f,
                  FontRegistry.interSemiBold
               );
               instance.drawTextCenteredTop(l, str, f2 + 60.0F * f, f4 + f8 + lineHeight + 7.5F * f, rgb2, 14.0F * f, FontRegistry.interRegular);
               instance2.removeScissor(l, rect4);
            }

            float maxHealth = this.abstractClientPlayerEntity.getHealth() / this.abstractClientPlayerEntity.getMaxHealth();
            this.healthAnimation.setTarget(maxHealth);
         }
      }

      public void drawHeadImage(long l, float f, float f2, float f3, float f4) {
         Identifier identifier = this.abstractClientPlayerEntity.getSkinTextures().texture();
         if (identifier != null) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            AbstractTexture texture = minecraftClient.getTextureManager().getTexture(identifier);
            if (texture != null) {
               int glId = texture.getGlId();
               int n = Math.max(1, Math.round(f3));
               if (this.imageHandle == -1 || this.cachedTextureId != glId || this.cachedImageSize != n) {
                  this.imageHandle = NanoVGGL2.nvglCreateImageFromHandle(l, glId, n, -n, 0);
                  this.cachedTextureId = glId;
                  this.cachedImageSize = n;
               }

               if (this.imageHandle != -1) {
                  NVGPaint nvgPaint = NVGPaint.calloc();
                  float f5 = 8.0F;
                  float f6 = f2 - f3 / 4.0F * f5 / 2.0F + 0.1F;
                  float f7 = f3 * f5;
                  float f8 = f3 * f5;
                  NanoVG.nvgImagePattern(l, f - f3 / 4.0F * f5 / 2.0F, f6, f7, f8, 0.0F, this.imageHandle, 1.0F, nvgPaint);
                  NanoVG.nvgBeginPath(l);
                  NanoVG.nvgRoundedRect(l, f, f2, f3, f3, f4);
                  NanoVG.nvgFillPaint(l, nvgPaint);
                  NanoVG.nvgFill(l);
                  NanoVG.nvgClosePath(l);
                  NanoVG.nvgImagePattern(l, f - f3 * 3.25F * f5 / 2.0F, f6, f7, f8, 0.0F, this.imageHandle, 1.0F, nvgPaint);
                  NanoVG.nvgBeginPath(l);
                  NanoVG.nvgRoundedRect(l, f, f2 - 0.1F, f3, f3, f4);
                  NanoVG.nvgFillPaint(l, nvgPaint);
                  NanoVG.nvgFill(l);
                  NanoVG.nvgClosePath(l);
                  nvgPaint.free();
               }
            }
         }
      }

      public void renderHead(float f, float f2, float f3) {
         float f4 = 40.0F * f;
         float f5 = f2 + 12.0F * f;
         float f6 = f3 + this.offsetAnimation.getValue() + (61.25F * f - f4) / 2.0F;
         float f7 = 3.0F * f;
         ScissorStack instance = ScissorStack.instance;
         NanoVGRenderer.instance.beginFrame(74081765030516L, true, var9 -> this.drawHeadClipped(instance, f2, f, f3, f5, f6, f4, f7, var9));
      }
   }
}
