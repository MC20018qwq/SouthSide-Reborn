package dev.southside.hud;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.AnimationChain;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.ThemeColors;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.WindowUtil;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import dev.southside.util.math.InterpolationUtil;
import dev.southside.util.render.DrawableTexture;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.util.concurrent.Callable;
import lombok.SneakyThrows;
import org.jetbrains.annotations.Nullable;

public final class NotificationPopup {
   public final String title;
   public final String description;
   public final DrawableTexture popupIcon;
   public final Animation progressAnimation;
   public final Callable<Float> progress;
   public final Runnable clickAction;
   public final RenderContext bounds = new RenderContext();
   public final AnimatedPalette backgroundPaint = new AnimatedPalette(61111935540575L, new ColorPalette(-15395305, -14539994, 30997326182528L, -15921649));
   public final AnimatedPalette accentPaint = new AnimatedPalette(61111935540575L, new ColorPalette(-855638017, -1, 30997326182528L, -1));
   public final AnimatedPalette subtitlePaint = new AnimatedPalette(61111935540575L, new ColorPalette(-1711276033, -436207617, 30997326182528L, -436207617));
   public boolean hovered = false;

   public float drawNotification(long l, float f, float f2, float f3) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.scale(l, f2, f2);
      this.bounds.setScale((double)f2, (double)f2);
      float f4 = (float)WindowUtil.getFramebufferWidth() / f2 - this.progressAnimation.advance(f3);
      float f5;
      if (this.popupIcon == null) {
         f5 = f4 + 16.0F;
      } else {
         f5 = f4 + 64.0F;
      }

      float f6;
      if (this.popupIcon == null) {
         f6 = 268.0F;
      } else {
         f6 = 220.0F;
      }

      float textBoxHeight = instance.getTextBoxHeight(l, this.description, f6, 12.0F, 1.0F, FontRegistry.interRegular);
      float popupHeight = this.getPopupHeight(textBoxHeight);
      float f7 = f - popupHeight;
      this.hovered = this.bounds.isMouseOverDirect(f4, f7, 19324751501460L, 314.0F, popupHeight);
      if (this.hovered && this.bounds.isClickReady() && this.clickAction != null) {
         this.clickAction.run();
      }

      AnimatedPalette animatedPalette;
      boolean flag;
      boolean flag2;
      label123: {
         AnimatedPalette backgroundPaint = this.backgroundPaint;
         boolean hovered = this.hovered;
         AnimatedPalette animatedPalette2;
         boolean flag3;
         if (!this.hovered) {
            flag3 = this.hovered;
            animatedPalette2 = this.backgroundPaint;
         } else {
            if (this.bounds.isLeftButtonDown()) {
               flag2 = true;
               flag = hovered;
               animatedPalette = backgroundPaint;
               break label123;
            }

            flag3 = hovered;
            animatedPalette2 = backgroundPaint;
         }

         flag2 = false;
         flag = flag3;
         animatedPalette = animatedPalette2;
      }

      int n;
      AnimatedPalette animatedPalette3;
      boolean flag4;
      boolean flag5;
      label117: {
         n = animatedPalette.getStateColor(flag, flag2);
         AnimatedPalette accentPaint = this.accentPaint;
         boolean hovered2 = this.hovered;
         AnimatedPalette animatedPalette4;
         boolean flag6;
         if (!this.hovered) {
            flag6 = this.hovered;
            animatedPalette4 = this.accentPaint;
         } else {
            if (this.bounds.isLeftButtonDown()) {
               flag5 = true;
               flag4 = hovered2;
               animatedPalette3 = accentPaint;
               break label117;
            }

            flag6 = hovered2;
            animatedPalette4 = accentPaint;
         }

         flag5 = false;
         flag4 = flag6;
         animatedPalette3 = animatedPalette4;
      }

      int n2;
      AnimatedPalette animatedPalette5;
      boolean flag7;
      boolean flag8;
      label111: {
         n2 = animatedPalette3.getStateColor(flag4, flag5);
         AnimatedPalette subtitlePaint = this.subtitlePaint;
         boolean hovered3 = this.hovered;
         AnimatedPalette animatedPalette6;
         boolean flag9;
         if (!this.hovered) {
            flag9 = this.hovered;
            animatedPalette6 = this.subtitlePaint;
         } else {
            if (this.bounds.isLeftButtonDown()) {
               flag8 = true;
               flag7 = hovered3;
               animatedPalette5 = subtitlePaint;
               break label111;
            }

            flag9 = hovered3;
            animatedPalette6 = subtitlePaint;
         }

         flag8 = false;
         flag7 = flag9;
         animatedPalette5 = animatedPalette6;
      }

      int stateColor = animatedPalette5.getStateColor(flag7, flag8);
      instance.drawRoundedRect(l, f4, f7, 314.0F, 51467338689617L, popupHeight, n, 8.0F);
      if (this.popupIcon != null) {
         float f8 = f4 + 16.0F;
         DrawableTexture drawableTexture;
         long l2;
         float f9;
         float f10;
         float f11;
         float f12;
         if (this.progress != null) {
            float f13 = f8;
            DrawableTexture popupIcon = this.popupIcon;
            f12 = 5.0F;
            f11 = popupHeight;
            f10 = f7;
            f9 = f13;
            l2 = l;
            drawableTexture = popupIcon;
         } else {
            f12 = 0.0F;
            f11 = popupHeight;
            f10 = f7;
            f9 = f8;
            l2 = l;
            drawableTexture = this.popupIcon;
         }

         drawableTexture.drawScaled(l2, f9, f10 + (f11 - f12) / 2.0F - 16.0F, 32.0F, 32.0F, n2, f2);
      }

      instance.drawTextLeftTop(l, this.title, f5, f7 + 30.0F, n2, 16.0F, FontRegistry.interSemiBold);
      instance.drawText(l, this.description, f5, f7 + 46.0F, f6, stateColor, 12.0F, 1.0F, FontRegistry.interRegular);
      if (this.progress != null) {
         try {
            ScissorStack instance2 = ScissorStack.instance;
            float f14 = InterpolationUtil.clamp01(this.progress.call());
            Rect rect = instance2.pushScissor(l, f4 + 314.0F * f14, 123779087867067L, f7 + popupHeight - 5.0F, 314.0F * (1.0F - f14), 5.0F);
            NanoVGRenderer nanoVGRenderer;
            long l3;
            float f15;
            float f16;
            float f17;
            float f18;
            int n3;
            if (MinecraftInstance.client.world != null) {
               float f19 = 314.0F;
               n3 = ThemeColors.INT_VALUE12;
               f18 = popupHeight;
               f17 = f19;
               f16 = f7;
               f15 = f4;
               l3 = l;
               nanoVGRenderer = instance;
            } else {
               n3 = -15912064;
               f18 = popupHeight;
               f17 = 314.0F;
               f16 = f7;
               f15 = f4;
               l3 = l;
               nanoVGRenderer = instance;
            }

            ScissorStack scissorStack;
            long l4;
            float f20;
            float f21;
            float f22;
            float f23;
            label128: {
               float f24 = 8.0F;
               nanoVGRenderer.drawRoundedRect(l3, f15, f16, f17, 51467338689617L, f18, n3, f24);
               instance2.removeScissor(l, rect);
               float f25 = f7 + popupHeight - 5.0F;
               float f26 = 314.0F * f14;
               ScissorStack scissorStack2;
               long l5;
               float f27;
               float f28;
               float f29;
               if (314.0F * f14 < 2.5F) {
                  f29 = f26;
                  f28 = f25;
                  f27 = f4;
                  l5 = l;
                  scissorStack2 = instance2;
               } else {
                  float f30 = f26;
                  float f31 = f25;
                  float f32 = 311.5F * f14;
                  if (!(f32 > 2.5F)) {
                     f23 = 2.5F;
                     f22 = f30;
                     f21 = f31;
                     f20 = f4;
                     l4 = l;
                     scissorStack = instance2;
                     break label128;
                  }

                  f29 = f30;
                  f28 = f31;
                  f27 = f4;
                  l5 = l;
                  scissorStack2 = instance2;
               }

               float f33 = 0.0F;
               f23 = f33;
               f22 = f29;
               f21 = f28;
               f20 = f27;
               l4 = l5;
               scissorStack = scissorStack2;
            }

            float f34 = f22 - f23;
            float f35 = 5.0F;
            float f36 = f34;
            Rect rect2 = scissorStack.pushScissor(l4, f20, 123779087867067L, f21, f36, f35);
            NanoVGRenderer nanoVGRenderer2;
            long l6;
            float f37;
            float f38;
            float f39;
            float f40;
            int n4;
            if (MinecraftInstance.client.world != null) {
               float f41 = 314.0F;
               n4 = ThemeColors.INT_VALUE29;
               f40 = popupHeight;
               f39 = f41;
               f38 = f7;
               f37 = f4;
               l6 = l;
               nanoVGRenderer2 = instance;
            } else {
               n4 = -15112193;
               f40 = popupHeight;
               f39 = 314.0F;
               f38 = f7;
               f37 = f4;
               l6 = l;
               nanoVGRenderer2 = instance;
            }

            f35 = 8.0F;
            nanoVGRenderer2.drawRoundedRect(l6, f37, f38, f39, 51467338689617L, f40, n4, f35);
            instance2.removeScissor(l, rect2);
            if (314.0F * f14 >= 2.5F) {
               float f42;
               int n5 = (f42 = 311.5F * f14 - 2.5F) == 0.0F ? 0 : (f42 < 0.0F ? -1 : 1);
               if (n5 <= 0) {
                  instance.drawRoundedRect(l, f4 + 2.5F, f7 + popupHeight - 5.0F, Math.max(0.0F, 314.0F * f14 - 5.0F), 51467338689617L, 5.0F, -15112193, 2.5F);
               }
            }
         } catch (Exception exception) {
         }
      }

      instance.resetTransform(l);
      return popupHeight;
   }

   public float getPopupHeight(float f) {
      float f2 = 68.0F + f;
      if (this.progress != null) {
         f2 += 5.0F;
      }

      return f2;
   }

   public boolean isFinished() {
      return this.progressAnimation.isFinished();
   }

   @SneakyThrows
   public static Boolean isProgressComplete(Callable callable) throws Exception {
      boolean flag;
      if ((Float)callable.call() >= 1.0F) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public NotificationPopup(String str, String str2, @Nullable DrawableTexture drawableTexture, float f, @Nullable Callable callable, @Nullable Runnable runnable) {
      this.title = str;
      this.description = str2;
      this.popupIcon = drawableTexture;
      Animation[] animations = new Animation[]{new EaseInOutQuadAnimation(133128760139964L, 250, 0.0F, 330.0F, false), null, null};
      Animation[] animations2;
      Animation[] animations3;
      byte b;
      InstantAnimation instantAnimation;
      if (callable != null) {
         byte b2 = 1;
         Animation[] animations4 = animations;
         Animation[] animations5 = animations;
         instantAnimation = new InstantAnimation(330.0F, () -> isProgressComplete(callable));
         b = b2;
         animations3 = animations4;
         animations2 = animations5;
      } else {
         instantAnimation = new InstantAnimation(330.0F, f);
         b = 1;
         animations3 = animations;
         animations2 = animations;
      }

      animations3[b] = instantAnimation;
      animations2[2] = new EaseInOutQuadAnimation(133128760139964L, 250, 330.0F, 0.0F, false);
      long l = 38235336048345L;
      this.progressAnimation = new AnimationChain(l, animations2);
      this.progress = callable;
      this.clickAction = runnable;
   }
}
