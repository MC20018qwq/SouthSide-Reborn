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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL2;

public class TargetHudListElement extends HudElement {
   public final TargetHUD targetHUD;

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      NanoVGRenderer instance = NanoVGRenderer.instance;
      ScissorStack instance2 = ScissorStack.instance;
      instance.beginFrame(74081765030516L, true, var5x -> this.updateEntries(instance2, f, f2, f3, var5x));
      drawContext.getMatrices().push();
      drawContext.enableScissor((int)(f - 5.0F * f3), (int)f2, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight());

      for (TargetHudListElement.TargetHudEntry targetHudEntry : new ArrayList<>(this.targetHUD.simpleTargets.values())) {
         targetHudEntry.renderEntry(f3, f, f2);
      }

      drawContext.disableScissor();
      drawContext.getMatrices().pop();
   }

   public TargetHudListElement(float f, float f2, int n, float f3, TargetHUD targetHUD) {
      super(f, f2, n, f3);
      this.targetHUD = targetHUD;
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 40.0F;
   }

   public void updateEntries(ScissorStack scissorStack, float f, float f2, float f3, long l) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      Rect rect = scissorStack.pushScissor(l, f - 5.0F, 123779087867067L, f2, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight());
      float f4 = 0.0F;
      ArrayList arrayList = new ArrayList<>(this.targetHUD.simpleTargets.values());

      for (int i = 0; i < arrayList.size(); i++) {
         TargetHudListElement.TargetHudEntry targetHudEntry = (TargetHudListElement.TargetHudEntry)arrayList.get(i);
         if (targetHudEntry.lifeTimer.hasElapsed(10000.0)) {
            arrayList.remove(i);
            i--;
         } else {
            if (targetHudEntry.lifeTimer.hasElapsed(1000.0)) {
               targetHudEntry.slideOffset.setTarget(-50.0F * f3);
            } else {
               targetHudEntry.slideOffset.setTarget(f4);
               f4 += 57.5F * f3;
            }

            targetHudEntry.drawPanel(l, f3, f, f2);
         }
      }

      scissorStack.removeScissor(l, rect);
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 160.0F;
   }

   public static class TargetHudEntry {
      public final Stopwatch lifeTimer = new Stopwatch();
      public AnimatedFloat slideOffset = new AnimatedFloat(3.0F, 0.0F);
      public AnimatedFloat healthAnim = new AnimatedFloat(3.0F, 1.0F);
      public static final float FLOAT_VALUE = 30.0F;
      public AbstractClientPlayerEntity abstractClientPlayerEntity;
      public AnimatedFloat highlightAnim = new AnimatedFloat(10.0F, 0.0F);
      public int imageHandle = -1;
      public int lastSkinGlId = -1;
      public int lastHeadSize = -1;

      public TargetHudEntry(AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      public void drawHeadClipped(ScissorStack scissorStack, float f, float f2, float f3, float f4, float f5, float f6, float f7, long l) {
         Rect rect = scissorStack.pushScissor(
            l, f - 5.0F * f2, 123779087867067L, f3, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight()
         );
         this.drawHead(l, f4, f5, f6, f7);
         scissorStack.removeScissor(l, rect);
      }

      public void drawPanel(long l, float f, float f2, float f3) {
         if (!(this.slideOffset.getValue() < -30.0F * f)) {
            float f4 = this.slideOffset.getValue() + f3;
            double health = (double)this.abstractClientPlayerEntity.getHealth();
            BigDecimal bigDecimal = new BigDecimal(health);
            bigDecimal = bigDecimal.setScale(1, RoundingMode.HALF_UP);
            String str = "Health: " + bigDecimal.doubleValue();
            NanoVGRenderer instance = NanoVGRenderer.instance;
            ScissorStack instance2 = ScissorStack.instance;
            float f5 = 7.5F * f;
            instance.drawRoundedRect(l, f2, f4, 197.5F * f, 51467338689617L, 52.5F * f, new Color(34, 35, 38, 191).getRGB(), f5);
            Rect rect = instance2.pushScissor(l, f2, 123779087867067L, f4, 4.0F * f, 52.5F * f);
            if (this.abstractClientPlayerEntity == KillAura.entity) {
               this.highlightAnim.setTarget(1.0F);
               this.highlightAnim.setValue(1.0F);
               instance.drawRoundedRect(l, f2, f4, 197.5F * f, 51467338689617L, 52.5F * f, Color.WHITE.getRGB(), f5);
               instance2.removeScissor(l, rect);
               instance.drawRoundedGlowShadow(l, f2 + 3.0F * f, f4, 1.0F * f, 52.5F * f, 8.5F, 0.01F, f5, new Color(255, 255, 255, 150));
            } else {
               this.highlightAnim.setTarget(0.0F);
               instance.drawRoundedRect(
                  l,
                  f2,
                  f4,
                  197.5F * f,
                  51467338689617L,
                  52.5F * f,
                  new Color(255, 255, 255, (int)ColorUtil.lerpFloat(0.0F, 150.0F, (double)this.highlightAnim.getValue())).getRGB(),
                  f5
               );
               instance2.removeScissor(l, rect);
               instance.drawRoundedGlowShadow(
                  l,
                  f2 + 3.0F * f,
                  f4,
                  1.0F * f,
                  52.5F * f,
                  8.5F,
                  0.01F,
                  f5,
                  new Color(255, 255, 255, (int)ColorUtil.lerpFloat(0.0F, 150.0F, (double)this.highlightAnim.getValue()))
               );
            }

            int n = new Color(255, 255, 255, 255).getRGB();
            float f6 = 30.0F * f;
            float lineHeight = instance.getLineHeight(l, 13.0F * f, FontRegistry.interSemiBold);
            float f7 = (52.5F * f - f6) / 2.0F + lineHeight / 2.0F;
            instance.drawTextCenteredTop(
               l,
               this.abstractClientPlayerEntity.getDisplayName().getString(),
               (float)((int)(f2 + 58.0F * f)),
               f4 + f7,
               n,
               13.0F * f,
               FontRegistry.interSemiBold
            );
            instance.drawTextCenteredTop(l, str, f2 + 58.0F * f, f4 + f7 + lineHeight + 4.5F * f, n, 8.0F * f, FontRegistry.interRegular);
            float maxHealth = this.abstractClientPlayerEntity.getHealth() / this.abstractClientPlayerEntity.getMaxHealth();
            this.healthAnim.setTarget(maxHealth);
            float healthAnim = 197.5F * f * this.healthAnim.getValue();
            Rect rect2 = instance2.pushScissor(l, f2, 123779087867067L, f4, healthAnim, 52.5F * f);
            instance.drawRoundedRect(l, f2, f4, 197.5F * f, 51467338689617L, 52.5F * f, new Color(255, 255, 255, 30).getRGB(), f5);
            instance2.removeScissor(l, rect2);
         }
      }

      public void drawHead(long l, float f, float f2, float f3, float f4) {
         Identifier identifier = this.abstractClientPlayerEntity.getSkinTextures().texture();
         if (identifier != null) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            AbstractTexture texture = minecraftClient.getTextureManager().getTexture(identifier);
            if (texture != null) {
               int glId = texture.getGlId();
               int n = Math.max(1, Math.round(f3));
               if (this.imageHandle == -1 || this.lastSkinGlId != glId || this.lastHeadSize != n) {
                  this.imageHandle = NanoVGGL2.nvglCreateImageFromHandle(l, glId, n, -n, 0);
                  this.lastSkinGlId = glId;
                  this.lastHeadSize = n;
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

      public void renderEntry(float f, float f2, float f3) {
         float f4 = 30.0F * f;
         float f5 = f2 + 16.0F * f;
         float f6 = f3 + this.slideOffset.getValue() + (52.5F * f - f4) / 2.0F;
         float f7 = 6.0F * f;
         ScissorStack instance = ScissorStack.instance;
         NanoVGRenderer.instance.beginFrame(74081765030516L, true, var9 -> this.drawHeadClipped(instance, f2, f, f3, f5, f6, f4, f7, var9));
      }
   }
}
