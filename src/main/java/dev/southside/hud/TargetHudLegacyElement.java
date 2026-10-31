package dev.southside.hud;

import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.Font;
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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;

public class TargetHudLegacyElement extends HudElement {
   public final TargetHUD targetHUD;

   public TargetHudLegacyElement(float f, float f2, int n, float f3, TargetHUD targetHUD) {
      super(f, f2, n, f3);
      this.targetHUD = targetHUD;
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 120.0F * f;
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 42.0F * f;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
   }

   public static class BlockRateTargetRenderer {
      public static final float FLOAT_VALUE = 120.0F;
      public static final float FLOAT_VALUE2 = 50.0F;
      public static final float FLOAT_VALUE3 = 28.0F;
      public static final float FLOAT_VALUE4 = 12.0F;
      public static final float FLOAT_VALUE5 = 2.0F;
      public static final float FLOAT_VALUE6 = 42.0F;
      public static final float FLOAT_VALUE7 = 6.0F;
      public static final float FLOAT_VALUE8 = 24.0F;
      public static final float FLOAT_VALUE9 = 5.0F;
      public static final float FLOAT_VALUE10 = 2.0F;
      public static final int INT_VALUE = 20;
      public static final float FLOAT_VALUE11 = -5.5F;
      public final Stopwatch timer = new Stopwatch();
      public final AnimatedFloat offsetAnimation = new AnimatedFloat(3.0F, 0.0F);
      public final AnimatedFloat healthAnimation = new AnimatedFloat(3.0F, 1.0F);
      public long blockHistory = 0L;
      public AbstractClientPlayerEntity abstractClientPlayerEntity;

      public boolean isBlockingItem(ItemStack itemStack) {
         if (itemStack != null && !itemStack.isEmpty()) {
            boolean flag;
            if (!(itemStack.getItem() instanceof SwordItem) && !itemStack.isOf(Items.SHIELD)) {
               flag = false;
            } else {
               flag = true;
            }

            return flag;
         } else {
            return false;
         }
      }

      public void drawHead(DrawContext drawContext, float f, float f2, float f3) {
         TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
         float offsetAnimation = this.offsetAnimation.getValue();
         if (!(offsetAnimation < -(50.0F * f))) {
            float f4 = f3 + offsetAnimation;
            MatrixStack matrices = drawContext.getMatrices();
            matrices.push();
            matrices.translate(f2 + 5.0F * f, f4 + 2.0F * f, 0.0F);
            int n = Math.max(1, Math.round(24.0F * f));
            PlayerSkinDrawer.draw(drawContext, this.abstractClientPlayerEntity.getSkinTextures(), 0, 0, n);
            matrices.pop();
         }
      }

      public void updateBlockHistory() {
         boolean flag;
         if (this.abstractClientPlayerEntity.isUsingItem() && this.isBlockingItem(this.abstractClientPlayerEntity.getActiveItem())) {
            flag = true;
         } else {
            flag = false;
         }

         long l = this.blockHistory << 1;
         long l2;
         long l3;
         if (!flag) {
            long l4 = l;
            l3 = 0L;
            l2 = l4;
         } else {
            l3 = 1L;
            l2 = l;
         }

         this.blockHistory = (l2 | l3) & 1048575L;
      }

      public static String truncateToWidth(NanoVGRenderer nanoVGRenderer, long l, String str, float f, float f2, Font font) {
         if (str == null) {
            return "";
         } else if (nanoVGRenderer.getTextWidth(l, str, f2, font) <= f) {
            return str;
         } else {
            float textWidth = nanoVGRenderer.getTextWidth(l, "...", f2, font);
            if (textWidth > f) {
               return "";
            } else {
               int n = 0;
               int n2 = str.length();

               while (n < n2) {
                  int n3 = n + n2 + 1 >>> 1;
                  String str2 = str.substring(0, n3) + "...";
                  if (nanoVGRenderer.getTextWidth(l, str2, f2, font) <= f) {
                     n = n3;
                  } else {
                     n2 = n3 - 1;
                  }
               }

               return str.substring(0, n) + "...";
            }
         }
      }

      public void render(long l, float f, float f2, float f3) {
         TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
         float offsetAnimation = this.offsetAnimation.getValue();
         if (!(offsetAnimation < -(50.0F * f))) {
            NanoVGRenderer instance = NanoVGRenderer.instance;
            float f4 = f3 + offsetAnimation;
            float f5 = 120.0F * f;
            float f6 = 28.0F * f;
            float f7 = 2.0F * f;
            float f8 = 12.0F * f;
            float f9 = f4 + f6 + f7;
            this.updateBlockHistory();
            int n = new Color(0, 0, 0, 150).getRGB();
            float f10 = 3.0F * f;
            instance.drawRoundedRect(l, f2, f4, f5, 51467338689617L, f6, n, f10);
            instance.drawRoundedRect(l, f2, f9, f5, 51467338689617L, f8, n, f10);
            float f11 = 6.0F * f;
            float f12 = f2 + 5.0F * f;
            float f13 = f12 + 24.0F * f + f11;
            String string = this.abstractClientPlayerEntity.getDisplayName().getString();
            float f14 = 9.0F * f;
            float f15 = f2 + f5 - f13 - f11;
            string = truncateToWidth(instance, l, string, f15, f14, FontRegistry.interSemiBold);
            float f16 = f4 + 4.0F * f - -5.5F * f;
            instance.drawTextLeftTop(l, string, f13, f16, Color.WHITE.getRGB(), f14, FontRegistry.interSemiBold);
            float f17 = Math.max(this.abstractClientPlayerEntity.getMaxHealth(), 1.0F);
            float f18 = this.abstractClientPlayerEntity.getHealth() / f17;
            float f19 = 1.0F;
            float f20 = 0.0F;
            float f21 = f18;
            float f22;
            if (f21 < f20) {
               f22 = f20;
            } else {
               f22 = Math.min(f21, f19);
            }

            this.healthAnimation.setTarget(f22);
            float healthAnimation = this.healthAnimation.getValue();
            float f23 = 2.5F * f;
            float f24 = f4 + 19.0F * f;
            float f25 = f2 + f5 - f13 - f11;
            f25 = Math.max(1.0F, f25);
            int n2 = new Color(40, 40, 40, 200).getRGB();
            float f26 = f23 / 2.0F;
            int n3 = n2;
            instance.drawRoundedRect(l, f13, f24, f25, 51467338689617L, f23, n3, f26);
            if (healthAnimation > 0.02F) {
               float f27 = f25 * healthAnimation;
               n2 = Color.WHITE.getRGB();
               f26 = f23 / 2.0F;
               n3 = n2;
               instance.drawRoundedRect(l, f13, f24, f27, 51467338689617L, f23, n3, f26);
            }

            String str = String.format("Health: %.1f  Block Rate: %d%%", this.abstractClientPlayerEntity.getHealth(), this.getBlockRate());
            float f28 = 8.0F * f;
            float f29 = f2 + f11;
            float f30 = f9 + (f8 - f28) / 2.0F - -5.0F * f;
            instance.drawTextLeftTop(l, str, f29, f30, new Color(220, 220, 220).getRGB(), f28, FontRegistry.interRegular);
         }
      }

      public BlockRateTargetRenderer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      public int getBlockRate() {
         int n = Long.bitCount(this.blockHistory);
         return Math.min(100, Math.round((float)n / 20.0F * 100.0F));
      }
   }
}
