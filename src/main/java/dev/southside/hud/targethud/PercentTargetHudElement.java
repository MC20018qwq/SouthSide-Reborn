package dev.southside.hud.targethud;

import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.hud.HudElement;
import dev.southside.module.impl.render.TargetHUD;
import dev.southside.util.Stopwatch;
import dev.southside.util.render.MatrixStackWrapper;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class PercentTargetHudElement extends HudElement {
   public final TargetHUD targetHUD;

   public PercentTargetHudElement(float f, float f2, int n, float f3, TargetHUD targetHUD) {
      super(f, f2, n, f3);
      this.targetHUD = targetHUD;
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 88.0F * f;
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 280.0F * f;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
   }

   public static class PercentTargetRenderer {
      public static final float FLOAT_VALUE = 280.0F;
      public static final float FLOAT_VALUE2 = 88.0F;
      public final Stopwatch timer = new Stopwatch();
      public final AnimatedFloat offsetAnimation = new AnimatedFloat(3.0F, 0.0F);
      public final AnimatedFloat healthAnimation = new AnimatedFloat(4.0F, 1.0F);
      public AbstractClientPlayerEntity abstractClientPlayerEntity;

      public PercentTargetRenderer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      public void render(long l, float f, float f2, float f3) {
         if (!(this.offsetAnimation.getValue() < -(88.0F * f))) {
            float offsetAnimation = f3 + this.offsetAnimation.getValue();
            float f4 = 280.0F * f;
            float f5 = 88.0F * f;
            float f6 = 16.0F * f;
            float f7 = 18.0F * f;
            NanoVGRenderer instance = NanoVGRenderer.instance;
            int n = Math.round(51.0F);
            instance.drawRoundedRect(l, f2, offsetAnimation, f4, 51467338689617L, f5, new Color(0, 0, 0, n).getRGB(), f6);
            instance.drawRoundedRect(
               l,
               f2 + 1.0F * f,
               offsetAnimation + 1.0F * f,
               f4 - 2.0F * f,
               51467338689617L,
               f5 - 2.0F * f,
               new Color(8, 9, 14, (int)((float)n * 0.9F)).getRGB(),
               f6 - 1.0F * f
            );
            float f8 = Math.max(this.abstractClientPlayerEntity.getMaxHealth(), 1.0F);
            float f9 = Math.max(0.0F, Math.min(this.abstractClientPlayerEntity.getHealth() / f8, 1.0F));
            this.healthAnimation.setTarget(f9);
            float healthAnimation = this.healthAnimation.getValue();
            int n2 = Math.round(healthAnimation * 100.0F);
            String string = this.abstractClientPlayerEntity.getDisplayName().getString();
            float f10 = 18.0F * f;
            float f11 = 15.0F * f;
            float lineHeight = instance.getLineHeight(l, f10, FontRegistry.interSemiBold);
            float f12 = offsetAnimation + f7 + lineHeight / 2.0F;
            instance.drawTextLeftTop(l, string, f2 + f7, f12, Color.WHITE.getRGB(), f10, FontRegistry.interSemiBold);
            String str = n2 + "%";
            float textWidth = instance.getTextWidth(l, str, f11, FontRegistry.interSemiBold);
            instance.drawTextLeftTop(l, str, f2 + f4 - f7 - textWidth, f12, Color.WHITE.getRGB(), f11, FontRegistry.interSemiBold);
            float f13 = f4 - f7 * 2.0F;
            float f14 = 8.0F * f;
            float f15 = f2 + f7;
            float f16 = offsetAnimation + f5 - f7 - f14;
            instance.drawRoundedRect(l, f15, f16, f13, 51467338689617L, f14, new Color(18, 20, 28, 180).getRGB(), f14 / 2.0F);
            instance.drawRoundedRect(l, f15, f16, f13 * healthAnimation, 51467338689617L, f14, new Color(112, 148, 255).getRGB(), f14 / 2.0F);
            instance.drawRoundedRect(l, f15, f16, f13, 51467338689617L, f14 / 2.0F, new Color(255, 255, 255, 25).getRGB(), f14 / 2.0F);
         }
      }
   }
}
