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
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   @Override
   public void resetPositionToDefault() {
      NumberSetting xPadding = this.xPadding;
      Float defaultXPad = this.defaultXPad;
      long l = 36882173571760L;
      Float floatValue = defaultXPad;
      xPadding.setValue(floatValue);
      xPadding = this.yPadding;
      defaultXPad = this.defaultYPadding;
      l = 36882173571760L;
      Float floatValue2 = defaultXPad;
      xPadding.setValue(floatValue2);
      super.resetPositionToDefault();
   }

   public void drawBackground(float f, float f2, float f3, float f4, float f5) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var7 -> this.drawBackground(instance, f, f2, f3, f4, f5, var7));
   }

   public static int decryptInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 29700;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/fV", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   @Override
   public void applyScaleAndResize(float f, boolean flag) {
      NumberSetting scale = this.scale;
      Float floatValue = f;
      long l = 36882173571760L;
      Float floatValue2 = floatValue;
      scale.setValue(floatValue2);
      ((HudPosition)this.positionSetting.getValue())
         .setContentSize(
            this.getContentWidth(f, flag) + this.xPadding.getValue().floatValue() * f * 2.0F,
            this.getContentHeight(f, flag) + this.yPadding.getValue().floatValue() * f * 2.0F
         );
   }

   public void drawBackground(NanoVGRenderer nanoVGRenderer, float f, float f2, float f3, float f4, float f5, long l) {
      if (this.roundedCorners.getValue()) {
         nanoVGRenderer.drawRoundedRect(
            l, f, f2, f3, 51467338689617L, f4, this.backgroundColor.getValue().getArgb(), this.cornerRadius.getValue().floatValue() * f5
         );
         if (this.outlineBorder.getValue()) {
            nanoVGRenderer.drawRoundedOutline(
               l,
               f - this.borderThickness.getValue().floatValue() * f5,
               f2 - this.borderThickness.getValue().floatValue() * f5,
               f3 + this.borderThickness.getValue().floatValue() * f5,
               82259409755868L,
               f4 + this.borderThickness.getValue().floatValue() * f5,
               this.borderColor.getValue().getArgb(),
               this.cornerRadius.getValue().floatValue() * f5,
               this.borderThickness.getValue().floatValue() * f5
            );
         }
      } else {
         int argb = this.backgroundColor.getValue().getArgb();
         nanoVGRenderer.drawRect(l, f, 47859392016180L, f2, f3, f4, argb);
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
            nanoVGRenderer.drawRoundedOutline(l, f6, f7, f8, 82259409755868L, f12, n, f11, f10);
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
            (char)((int)((16811548224233L ^ l ^ 100282163162886L) >>> 48)),
            0,
            0,
            decryptInt(13253, 8623584838237571417L ^ 16811548224233L ^ l),
            (16811548224233L ^ l ^ 100282163162886L) << 16 >>> 16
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
      int n = (int)((16811548224233L ^ l ^ 10620364393708L) >>> 48);
      int n2 = (int)((16811548224233L ^ l ^ 10620364393708L) << 16 >>> 48);
      int n3 = (int)((16811548224233L ^ l ^ 10620364393708L) << 32 >>> 32);
      long l2 = 16811548224233L ^ l ^ 4671840864382L;
      HudElement.getStaticString();
      this.background = new BooleanSetting("Background", "If the background of the HUD is enabled.", false);
      this.roundedCorners = new BooleanSetting("Rounded corners", "If the background has rounded corners.", false);
      this.outlineBorder = new BooleanSetting("Outline/border", "If the hud has an outline.", false);
      this.backgroundColor = new ColorSetting("Background color:", "The color of the background.", new OneColor(l2, "#00000000"));
      this.borderColor = new ColorSetting("Border color:", "The color of the border.", new OneColor(l2, "#00000000"));
      this.cornerRadius = new NumberSetting((char)n, "Corner radius:", (char)n2, 0.0F, 10.0F, "The corner radius of the background.", false, n3, 0);
      this.borderThickness = new NumberSetting((char)n, "Border thickness:", (char)n2, 0.0F, 10.0F, "The thickness of the outline.", false, n3, 0);
      this.xPadding = new NumberSetting((char)n, "X-Padding", (char)n2, 0.0F, 10.0F, "The horizontal padding of the HUD.", false, n3, 0);
      this.yPadding = new NumberSetting((char)n, "Y-Padding", (char)n2, 0.0F, 10.0F, "The vertical padding of the HUD.", false, n3, 0);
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
      LONG_VALUE_ARRAY = new long[]{-690315000766616563L, -6895360735852118705L};
      INTEGER_ARRAY = new Integer[2];
   }
}
