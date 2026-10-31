package dev.southside.hud;

import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.util.Stopwatch;
import dev.southside.util.render.MatrixStackWrapper;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;

public class TargetHudThemeCardElement extends HudElement {
   public static final float FLOAT_VALUE = 170.0F;
   public static final float FLOAT_VALUE2 = 44.0F;
   public static final float FLOAT_VALUE3 = 6.0F;
   public static final float FLOAT_VALUE4 = 32.0F;
   public static final float FLOAT_VALUE5 = 44.0F;
   public static final Color backgroundColor = new Color(0, 0, 0, 180);
   public static final Color trackColor = new Color(255, 255, 255, 30);
   public static final Color fillColor = new Color(255, 255, 255, 220);
   public static final Color textColor = new Color(180, 180, 180);

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 170.0F * f;
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 44.0F * f;
   }

   public static class ThemeCardTargetRenderer {
      public final Stopwatch timer = new Stopwatch();
      public final AnimatedFloat offsetAnimation = new AnimatedFloat(3.0F, 0.0F);
      public final AnimatedFloat healthAnimation = new AnimatedFloat(3.0F, 1.0F);
      public AbstractClientPlayerEntity abstractClientPlayerEntity;
      public static int[] intValueArray = null;

      public ThemeCardTargetRenderer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      public void drawHead(DrawContext drawContext, float f, float f2, float f3) {
         MatrixStack matrices = drawContext.getMatrices();
         matrices.push();
         matrices.translate(f2, f3 + this.offsetAnimation.getValue(), 0.0F);
         float f4 = 32.0F * f;
         float f5 = 44.0F * f;
         float f6 = (44.0F * f - f4) / 2.0F;
         float f7 = (f5 - f4) / 2.0F;
         PlayerSkinDrawer.draw(drawContext, this.abstractClientPlayerEntity.getSkinTextures(), (int)f6, (int)f7, (int)f4);
         matrices.pop();
      }

      public static void setSharedIntArray(int[] ns) {
         intValueArray = ns;
      }

      public static int[] getSharedIntArray() {
         return intValueArray;
      }

      public void render(long l, float f, float f2, float f3) {
         if (!(this.offsetAnimation.getValue() < -(44.0F * f))) {
            float f4 = this.offsetAnimation.getValue() + f3;
            float f5 = 170.0F * f;
            float f6 = 44.0F * f;
            float f7 = 32.0F * f;
            float f8 = f4 + (f6 - f7) / 2.0F;
            float f9 = f8 + f7;
            float f10 = f2 + 44.0F * f;
            float f11 = f5 - 6.0F * f - 44.0F * f;
            NanoVGRenderer instance = NanoVGRenderer.instance;
            instance.drawRect(l, f2, 47859392016180L, f4, f5, f6, TargetHudThemeCardElement.backgroundColor.getRGB());
            float f12 = 3.0F * f;
            float f13 = f9 - f12 - 1.0F * f;
            float f14 = 10.0F * f;
            float lineHeight = instance.getLineHeight(l, f14, FontRegistry.interSemiBold);
            float f15 = f8 + lineHeight / 2.0F;
            String string = this.abstractClientPlayerEntity.getDisplayName().getString();
            int rgb = Color.WHITE.getRGB();
            long l2 = 3853538482880L;
            Font interSemiBold = FontRegistry.interSemiBold;
            int n = rgb;
            String str = string;
            instance.drawTextCenteredTop(l, str, f10, f15, n, f14, interSemiBold);
            float maxHealth = this.abstractClientPlayerEntity.getHealth() / this.abstractClientPlayerEntity.getMaxHealth();
            this.healthAnimation.setTarget(maxHealth);
            String str2 = String.format("%.1f HP", this.abstractClientPlayerEntity.getHealth());
            float f16 = 8.0F * f;
            float f17 = f8 + f7 * 0.5F;
            instance.drawTextLeftTop(l, str2, f10, f17, TargetHudThemeCardElement.textColor.getRGB(), f16, FontRegistry.interRegular);
            instance.drawRect(l, f10, 47859392016180L, f13, f11, f12, TargetHudThemeCardElement.trackColor.getRGB());
            float healthAnimation = f11 * this.healthAnimation.getValue();
            if (healthAnimation > 0.5F) {
               instance.drawRect(l, f10, 47859392016180L, f13, healthAnimation, f12, TargetHudThemeCardElement.fillColor.getRGB());
            }
         }
      }
   }
}
