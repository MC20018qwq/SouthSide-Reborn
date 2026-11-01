package dev.southside.hud;

import dev.southside.data.OneColor;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.MatrixStackWrapper;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.client.gui.DrawContext;

public abstract class BackgroundHudElement extends HudElement {
   public BooleanSetting background;
   public BooleanSetting roundedCorners;
   public BooleanSetting outlineBorder;
   public ColorSetting backgroundColor;
   public ColorSetting borderColor;
   public NumberSetting cornerRadius;
   public NumberSetting borderThickness;
   public NumberSetting xPadding;
   public NumberSetting yPadding;
   public float defaultXPad;
   public float defaultYPadding;
   public boolean defaultsCaptured;
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;

   @Override
   public void resetPositionToDefault() {
      NumberSetting xPadding = this.xPadding;
      Float defaultXPad = this.defaultXPad;
      Float floatValue = defaultXPad;
      xPadding.setValue(floatValue);
      xPadding = this.yPadding;
      defaultXPad = this.defaultYPadding;
      Float floatValue2 = defaultXPad;
      xPadding.setValue(floatValue2);
      super.resetPositionToDefault();
   }

   public void drawBackground(float f, float f2, float f3, float f4, float f5) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(true, var7 -> this.drawBackground(instance, f, f2, f3, f4, f5, var7));
   }

   public static int decryptInt(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 29700;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/fV", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   @Override
   public void applyScaleAndResize(float f, boolean flag) {
      NumberSetting scale = this.scale;
      Float floatValue = f;
      scale.setValue(floatValue);
      ((HudPosition)this.positionSetting.getValue())
         .setContentSize(
            this.getContentWidth(f, flag) + this.xPadding.getValue().floatValue() * f * 2.0F,
            this.getContentHeight(f, flag) + this.yPadding.getValue().floatValue() * f * 2.0F
         );
   }

   public void drawBackground(NanoVGRenderer nanoVGRenderer, float f, float f2, float f3, float f4, float f5, long l) {
      if (this.roundedCorners.getValue()) {
         nanoVGRenderer.drawRoundedRect(
            l, f, f2, f3, f4, this.backgroundColor.getValue().getArgb(), this.cornerRadius.getValue().floatValue() * f5
         );
         if (this.outlineBorder.getValue()) {
            nanoVGRenderer.drawRoundedOutline(
               l,
               f - this.borderThickness.getValue().floatValue() * f5,
               f2 - this.borderThickness.getValue().floatValue() * f5,
               f3 + this.borderThickness.getValue().floatValue() * f5,
               f4 + this.borderThickness.getValue().floatValue() * f5,
               this.borderColor.getValue().getArgb(),
               this.cornerRadius.getValue().floatValue() * f5,
               this.borderThickness.getValue().floatValue() * f5
            );
         }
      } else {
         int argb = this.backgroundColor.getValue().getArgb();
         nanoVGRenderer.drawRect(l, f, f2, f3, f4, argb);
         if (this.outlineBorder.getValue()) {
            float f6 = f - this.borderThickness.getValue().floatValue() * f5;
            float f7 = f2 - this.borderThickness.getValue().floatValue() * f5;
            float f8 = f3 + this.borderThickness.getValue().floatValue() * f5;
            float f9 = f4 + this.borderThickness.getValue().floatValue() * f5;
            int argb2 = this.borderColor.getValue().getArgb();
            float f10 = this.borderThickness.getValue().floatValue() * f5;
            float f11 = 0.0F;
            int n = argb2;
            float f12 = f9;
            nanoVGRenderer.drawRoundedOutline(l, f6, f7, f8, f12, n, f11, f10);
         }
      }
   }

   static {
      clinit$body();
   }

   public BackgroundHudElement(long l, float f, float f2) {
      this(
         f,
         f2,
         1.0F,
         true,
         false,
         2.0F,
         5.0F,
         16811548224233L ^ l ^ 62647069328361L,
         5.0F,
         new OneColor(
            0,
            0,
            0,
            decryptInt(13253, 8623584838237571417L ^ 16811548224233L ^ l)
         ),
         false,
         2.0F,
         new OneColor(0, 0, 0)
      );
   }

   @Override
   public void renderHudElement(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, boolean flag) {
      if (flag || this.shouldRender()) {
         this.refreshContent(flag);
         ((HudPosition)this.positionSetting.getValue())
            .setSize(
               this.getContentWidth(this.scale.getValue().floatValue(), flag)
                  + this.xPadding.getValue().floatValue() * this.scale.getValue().floatValue() * 2.0F,
               this.getContentHeight(this.scale.getValue().floatValue(), flag)
                  + this.yPadding.getValue().floatValue() * this.scale.getValue().floatValue() * 2.0F
            );
         if (this.canRenderBgLayer() && this.background.getValue()) {
            this.drawBackground(
               ((HudPosition)this.positionSetting.getValue()).getX(),
               ((HudPosition)this.positionSetting.getValue()).getY(),
               ((HudPosition)this.positionSetting.getValue()).getWidth(),
               ((HudPosition)this.positionSetting.getValue()).getHeight(),
               this.scale.getValue().floatValue()
            );
         }

         this.renderContent(
            drawContext,
            matrixStackWrapper,
            ((HudPosition)this.positionSetting.getValue()).getX() + this.xPadding.getValue().floatValue() * this.scale.getValue().floatValue(),
            ((HudPosition)this.positionSetting.getValue()).getY() + this.yPadding.getValue().floatValue() * this.scale.getValue().floatValue(),
            this.scale.getValue().floatValue(),
            flag
         );
      }
   }

   public boolean canRenderBgLayer() {
      return true;
   }

   public BackgroundHudElement(
      float f,
      float f2,
      float f3,
      boolean flag,
      boolean flag2,
      float f4,
      float f5,
      long l,
      float f6,
      OneColor oneColor,
      boolean flag3,
      float f7,
      OneColor oneColor2
   ) {
      super(f, f2, f3);
      long l2 = 16811548224233L ^ l ^ 4671840864382L;
      HudElement.getStaticString();
      this.background = new BooleanSetting("Background", "If the background of the HUD is enabled.", false);
      this.roundedCorners = new BooleanSetting("Rounded corners", "If the background has rounded corners.", false);
      this.outlineBorder = new BooleanSetting("Outline/border", "If the hud has an outline.", false);
      this.backgroundColor = new ColorSetting("Background color:", "The color of the background.", new OneColor(l2, "#00000000"));
      this.borderColor = new ColorSetting("Border color:", "The color of the border.", new OneColor(l2, "#00000000"));
      this.cornerRadius = new NumberSetting("Corner radius:", 0.0F, 10.0F, "The corner radius of the background.", false, 0);
      this.borderThickness = new NumberSetting("Border thickness:", 0.0F, 10.0F, "The thickness of the outline.", false, 0);
      this.xPadding = new NumberSetting("X-Padding", 0.0F, 10.0F, "The horizontal padding of the HUD.", false, 0);
      this.yPadding = new NumberSetting("Y-Padding", 0.0F, 10.0F, "The vertical padding of the HUD.", false, 0);
      this.defaultsCaptured = false;
      this.background.setValue(Boolean.valueOf(flag));
      this.roundedCorners.setValue(Boolean.valueOf(flag2));
      this.cornerRadius.setValue(Float.valueOf(f4));
      this.xPadding.setValue(Float.valueOf(f5));
      this.yPadding.setValue(Float.valueOf(f6));
      this.backgroundColor.setValue(oneColor);
      this.outlineBorder.setValue(Boolean.valueOf(flag3));
      this.borderThickness.setValue(Float.valueOf(f7));
      this.borderColor.setValue(oneColor2);
      ((HudPosition)this.positionSetting.getValue())
         .setSize(this.getContentWidth(f3, true) + f5 * f3 * 2.0F, this.getContentHeight(f3, true) + f6 * f3 * 2.0F);
      if (!this.defaultsCaptured) {
         this.defaultXPad = f5;
         this.defaultYPadding = f6;
         this.defaultsCaptured = true;
      }
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{-690315000766616563L, -6895360735852118705L};
      decodedIntConstants = new Integer[2];
   }
}
