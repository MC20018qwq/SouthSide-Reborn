package dev.southside.hud;

import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.impl.client.Theme;
import dev.southside.module.impl.render.TargetHUD;
import dev.southside.util.Stopwatch;
import dev.southside.util.render.MatrixStackWrapper;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;

public class TargetHudBarTextElement extends HudElement {
   public final TargetHUD targetHUD;

   public TargetHudBarTextElement(float f, float f2, int n, float f3, TargetHUD targetHUD) {
      super(f, f2, n, f3);
      this.targetHUD = targetHUD;
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 40.0F * f;
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 200.0F * f;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
   }

   public static class BarTextTargetRenderer {
      public final Stopwatch timer = new Stopwatch();
      public final AnimatedFloat offsetAnimation = new AnimatedFloat(3.0F, 0.0F);
      public final AnimatedFloat healthAnimation = new AnimatedFloat(3.0F, 1.0F);
      public static final float FLOAT_VALUE = 200.0F;
      public static final float FLOAT_VALUE2 = 40.0F;
      public AbstractClientPlayerEntity abstractClientPlayerEntity;

      public BarTextTargetRenderer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      public void drawHead(DrawContext drawContext, float f, float f2, float f3) {
         MatrixStack matrices = drawContext.getMatrices();
         matrices.push();
         matrices.translate(f2, f3 + this.offsetAnimation.getValue(), 0.0F);
         float f4 = 32.0F * f;
         float f5 = 8.0F * f;
         float f6 = (40.0F * f - f4) / 2.0F;
         PlayerSkinDrawer.draw(drawContext, this.abstractClientPlayerEntity.getSkinTextures(), (int)f5, (int)f6, (int)f4);
         matrices.pop();
      }

      public void render(long l, float f, float f2, float f3) {
         if (!(this.offsetAnimation.getValue() < -(40.0F * f))) {
            float f4 = this.offsetAnimation.getValue() + f3;
            NanoVGRenderer instance = NanoVGRenderer.instance;
            float f5 = 20.0F * f;
            float f6 = 6.0F * f;
            double health = (double)this.abstractClientPlayerEntity.getHealth();
            String string = this.abstractClientPlayerEntity.getDisplayName().getString();
            BigDecimal bigDecimal = new BigDecimal(health);
            bigDecimal = bigDecimal.setScale(1, RoundingMode.HALF_UP);
            Double doubleValue = bigDecimal.doubleValue();
            String str = string + " " + doubleValue + " HP";
            float textWidth = instance.getTextWidth(l, str, f5, FontRegistry.interSemiBold);
            float lineHeight = instance.getLineHeight(l, f5, FontRegistry.interSemiBold);
            float f7 = f6 * 2.0F + textWidth + 40.0F * f;
            float f8 = 40.0F * f;
            instance.drawRoundedRect(l, f2, f4, f7, 51467338689617L, f8, new Color(0, 0, 0, 100).getRGB(), 8.0F * f);
            instance.drawRoundedGlowShadow(l, f2, f4, f7, f8, 10.0F, 0.01F, 8.0F * f, new Color(0, 0, 0, 80));
            float f9 = f2 + f6 + 40.0F * f;
            float f10 = f4 + f6 + lineHeight / 2.0F;
            new Object[]{null, 0}[0] = 100853705404629L;
            Float floatValue = f10;
            Float floatValue2 = f9;
            Long longValue = l;
            String currentValue = Theme.modeSetting.getCurrentValue();
            byte b = -1;
            switch (currentValue.hashCode()) {
               case 83201:
                  if (currentValue.equals("Sky")) {
                     b = 0;
                  }
               default:
                  instance.drawTextLeftTop(longValue, str, floatValue2, floatValue, (switch (b) {
                     case 0 -> {
                        int n = Theme.numberSetting.getValue().intValue();
                        boolean flag = false;
                        long l2 = 76251396676858L;
                        int n2 = n;
                        int n3 = (int)((System.currentTimeMillis() / (long)n2 + 0L) % 360L);
                        n3 %= 360;
                        float f11;
                        if ((double)((float)((double)n3 / 360.0)) < 0.5) {
                           f11 = -((float)((double)n3 / 360.0));
                        } else {
                           f11 = (float)((double)n3 / 360.0);
                        }

                        yield Color.getHSBColor(f11, 0.5F, 1.0F);
                     }
                     default -> Color.WHITE;
                  }).getRGB(), f5, FontRegistry.interSemiBold);
                  float f12 = f2 + f6 + 40.0F * f;
                  float f13 = f4 + f8 - f6 - 6.0F * f;
                  float f14 = 6.0F * f;
                  instance.drawRoundedRect(l, f12, f13, textWidth, 51467338689617L, f14, new Color(0, 0, 0, 80).getRGB(), 3.0F * f);
                  float maxHealth = this.abstractClientPlayerEntity.getHealth() / this.abstractClientPlayerEntity.getMaxHealth();
                  this.healthAnimation.setTarget(maxHealth);
                  float healthAnimation = textWidth * this.healthAnimation.getValue();
                  int n4 = Color.HSBtoRGB(Math.max(0.0F, maxHealth) / 3.0F, 1.0F, 1.0F);
                  instance.drawRoundedRect(l, f12, f13, healthAnimation, 51467338689617L, f14, n4, 3.0F * f);
            }
         }
      }
   }
}
