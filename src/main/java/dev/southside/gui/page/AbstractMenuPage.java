package dev.southside.gui.page;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutQuadAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;

public abstract class AbstractMenuPage {
   public static final float FLOAT_VALUE = 1056.0F;
   public static final float FLOAT_VALUE2 = 728.0F;
   public final String title;
   public Animation scrollAnimation;
   public final AnimatedPalette thumbPalette = new AnimatedPalette(new ColorPalette(0, -1724433595, 54580139647328L, -1724433595), 200);
   public float scrollTarget;
   public long lastDragTime;
   public boolean mousePressed;
   public boolean draggingThumb;
   public float dragAnchorY;
   public float scrollCurrent;
   public final ArrayList<AbstractMenuPage> pageStack = new ArrayList<>();
   public String unusedText = "";
   public static String footerText;
   public static Map CRYPTO_CONSTANTS;
   public static long LONG_VALUE;

   public boolean requiresConnection() {
      return false;
   }

   public void onMouseReleased(double d, double d2, int n) {
   }

   public void renderPage$p(long l, int n, int n2, RenderContext renderContext) {
      ScissorStack instance = ScissorStack.instance;
      getFooterText();
      int contentHeight = this.getContentHeight();
      int headerHeight = this.getHeaderHeight();
      float f;
      if (this.scrollAnimation != null) {
         f = this.scrollAnimation.getCurrentValue();
      } else {
         f = this.scrollTarget;
      }

      this.scrollCurrent = f;
      float f2 = 728.0F / (float)contentHeight * 728.0F;
      Rect rect = instance.pushScissor(l, (float)n, 123779087867067L, (float)(n2 + headerHeight), 1056.0F, (float)(728 - headerHeight));
      Rect rect2 = renderContext.pushRegion((float)n, (float)n2, 1056.0F, (float)headerHeight);
      if (contentHeight <= 728) {
         this.renderPage2(l, n, n2, renderContext);
         instance.removeScissor(l, rect);
         renderContext.popRegion(rect2);
      } else {
         this.renderPage2(l, n, (int)((float)n2 + this.scrollCurrent), renderContext);
         if (this.draggingThumb && renderContext.canClick(true)) {
            this.draggingThumb = false;
         }

         instance.removeScissor(l, rect);
         renderContext.popRegion(rect2);
         float scrollDelta = (float)renderContext.getScrollDelta();
         if (scrollDelta != 0.0F) {
            this.scrollTarget += scrollDelta;
            if (this.scrollTarget > 0.0F) {
               this.scrollTarget = 0.0F;
            } else if (this.scrollTarget < (float)(-contentHeight + 728)) {
               this.scrollTarget = (float)(-contentHeight + 728);
            }

            this.scrollAnimation = new EaseOutQuadAnimation(150, this.scrollCurrent, 1063699738154L, this.scrollTarget, false);
            this.lastDragTime = System.currentTimeMillis();
         } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
            this.scrollAnimation = null;
         }

         if (!(f2 > 727.0F)) {
            float f3 = this.scrollCurrent / (float)contentHeight * 720.0F;
            boolean flag = ClientPlatform.getMouseInput().isLeftButtonDown();
            boolean flag2 = renderContext.isMouseOverDirect((float)(n + 1042), (float)((int)((float)n2 - f3)), 19324751501460L, 12.0F, (float)((int)f2));
            boolean flag3;
            if (System.currentTimeMillis() - this.lastDragTime < 1000L) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            if (flag2 && flag && !this.mousePressed) {
               this.dragAnchorY = renderContext.getMouseY();
               this.draggingThumb = true;
            }

            this.mousePressed = flag;
            if (this.draggingThumb) {
               this.scrollTarget = -(renderContext.getMouseY() - this.dragAnchorY) * (float)contentHeight / 728.0F;
               if (this.scrollTarget > 0.0F) {
                  this.scrollTarget = 0.0F;
               } else if (this.scrollTarget < (float)(-contentHeight + 728)) {
                  this.scrollTarget = (float)(-contentHeight + 728);
               }

               this.scrollAnimation = new EaseOutQuadAnimation(150, this.scrollCurrent, 1063699738154L, this.scrollTarget, false);
            }

            NanoVGRenderer nanoVGRenderer;
            long l2;
            float f4;
            float f5;
            float f6;
            float f7;
            AnimatedPalette animatedPalette;
            boolean flag4;
            label66: {
               float f8 = (float)(n + 1048);
               float f9 = (float)n2 - f3;
               NanoVGRenderer nanoVGRenderer2;
               long l3;
               float f10;
               float f11;
               float f12;
               float f13;
               AnimatedPalette animatedPalette2;
               if (flag2) {
                  animatedPalette2 = this.thumbPalette;
                  f13 = f2;
                  f12 = 4.0F;
                  f11 = f9;
                  f10 = f8;
                  l3 = l;
                  nanoVGRenderer2 = NanoVGRenderer.instance;
               } else {
                  if (!flag3) {
                     AnimatedPalette thumbPalette = this.thumbPalette;
                     float f14 = 4.0F;
                     float f15 = f9;
                     float f16 = f8;
                     NanoVGRenderer instance2 = NanoVGRenderer.instance;
                     flag4 = false;
                     animatedPalette = thumbPalette;
                     f7 = f2;
                     f6 = f14;
                     f5 = f15;
                     f4 = f16;
                     l2 = l;
                     nanoVGRenderer = instance2;
                     break label66;
                  }

                  animatedPalette2 = this.thumbPalette;
                  f13 = f2;
                  f12 = 4.0F;
                  f11 = f9;
                  f10 = f8;
                  l3 = l;
                  nanoVGRenderer2 = NanoVGRenderer.instance;
               }

               flag4 = true;
               animatedPalette = animatedPalette2;
               f7 = f13;
               f6 = f12;
               f5 = f11;
               f4 = f10;
               l2 = l3;
               nanoVGRenderer = nanoVGRenderer2;
            }

            int stateColor = animatedPalette.getStateColor(flag4, this.draggingThumb);
            float f17 = 4.0F;
            int n3 = stateColor;
            nanoVGRenderer.drawRoundedRect(l2, f4, f5, f6, 51467338689617L, f7, n3, f17);
         }
      }
   }

   public void onCharTyped(int n) {
   }

   public void onKeyPressed(int n) {
   }

   public int getHeaderHeight() {
      return 0;
   }

   public int getContentHeight() {
      return 728;
   }

   public void resetScroll() {
      this.scrollCurrent = 0.0F;
      this.scrollTarget = 0.0F;
      this.lastDragTime = 0L;
      this.scrollAnimation = null;
   }

   static {
      clinit$body();
   }

   public static String getFooterText() {
      return footerText;
   }

   public void onMouseClicked(double d, double d2, int n) {
   }

   public void onOpen() {
   }

   public abstract void renderPage2(long l, int n, int n2, RenderContext renderContext);

   public String getTitle() {
      return this.title;
   }

   public AbstractMenuPage(String str) {
      this.title = str;
   }

   public static void setFooterText(String str) {
      footerText = str;
   }

   public boolean isRootPage() {
      return false;
   }

   @SneakyThrows
   private static void clinit$body() {
      CRYPTO_CONSTANTS = new HashMap(13);
      setFooterText("lWZvsb");
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(49975538366163L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      byte b2 = -1;
      long l = 3774669624112836125L;
      byte[] bs3 = instance.doFinal(new byte[]{52, 98, 82, 6, 41, -77, -18, 29});
      long l2 = ((long)bs3[0] & 255L) << 56
         | ((long)bs3[1] & 255L) << 48
         | ((long)bs3[2] & 255L) << 40
         | ((long)bs3[3] & 255L) << 32
         | ((long)bs3[4] & 255L) << 24
         | ((long)bs3[5] & 255L) << 16
         | ((long)bs3[6] & 255L) << 8
         | (long)bs3[7] & 255L;
      LONG_VALUE = l2;
   }
}
