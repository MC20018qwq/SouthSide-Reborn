package dev.southside.hud;

import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.impl.render.TargetHUD;
import dev.southside.util.Stopwatch;
import dev.southside.util.render.MatrixStackWrapper;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;

public class TargetHudWideElement extends HudElement {
   public final TargetHUD targetHUD;

   public TargetHudWideElement(float f, float f2, int n, float f3, TargetHUD targetHUD) {
      super(f, f2, n, f3);
      this.targetHUD = targetHUD;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 160.0F * f;
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 40.0F * f;
   }

   public static class OutlinedTargetRenderer {
      public final Stopwatch timer = new Stopwatch();
      public final AnimatedFloat offsetAnimation = new AnimatedFloat(3.0F, 0.0F);
      public final AnimatedFloat healthAnimation = new AnimatedFloat(3.0F, 1.0F);
      public static final float FLOAT_VALUE = 160.0F;
      public static final float FLOAT_VALUE2 = 40.0F;
      public AbstractClientPlayerEntity abstractClientPlayerEntity;

      public OutlinedTargetRenderer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      public void render(long l, float f, float f2, float f3) {
         if (!(this.offsetAnimation.getValue() < -(40.0F * f))) {
            float f4 = this.offsetAnimation.getValue() + f3;
            float f5 = 160.0F * f;
            float f6 = 40.0F * f;
            float f7 = 8.0F * f;
            float f8 = 1.0F * f;
            NanoVGRenderer instance = NanoVGRenderer.instance;
            instance.drawRoundedRect(l, f2, f4, f5, 51467338689617L, f6, new Color(255, 255, 255, 50).getRGB(), f7);
            instance.drawRoundedRect(
               l,
               f2 + f8,
               f4 + f8,
               f5 - f8 * 2.0F,
               51467338689617L,
               f6 - f8 * 2.0F,
               new Color(20, 20, 20, 100).getRGB(),
               f7 - f8
            );
            instance.drawTextCenteredTop(
               l,
               this.abstractClientPlayerEntity.getDisplayName().getString(),
               f2 + 44.0F * f,
               f4 + 11.0F * f,
               -1,
               10.0F * f,
               FontRegistry.interRegular
            );
            float f9 = f2 + 44.0F * f;
            float f10 = f4 + 25.0F * f;
            float f11 = f5 - 54.0F * f;
            float f12 = 6.0F * f;
            instance.drawRoundedRect(l, f9, f10, f11, 51467338689617L, f12, new Color(0, 0, 0, 80).getRGB(), 3.0F * f);
            float maxHealth = this.abstractClientPlayerEntity.getHealth() / this.abstractClientPlayerEntity.getMaxHealth();
            this.healthAnimation.setTarget(maxHealth);
            float healthAnimation = f11 * this.healthAnimation.getValue();
            int n = Color.HSBtoRGB(Math.max(0.0F, maxHealth) / 3.0F, 1.0F, 1.0F);
            instance.drawRoundedRect(l, f9, f10, healthAnimation, 51467338689617L, f12, n, 3.0F * f);
         }
      }

      public void drawHead(DrawContext drawContext, float f, float f2, float f3) {
         MatrixStack matrices = drawContext.getMatrices();
         matrices.push();
         matrices.translate(f2, f3 + this.offsetAnimation.getValue(), 0.0F);
         float f4 = 28.0F * f;
         float f5 = 8.0F * f;
         float f6 = (40.0F * f - f4) / 2.0F;
         PlayerSkinDrawer.draw(drawContext, this.abstractClientPlayerEntity.getSkinTextures(), (int)f5, (int)f6, (int)f4);
         matrices.pop();
      }
   }
}
