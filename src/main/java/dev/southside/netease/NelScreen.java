package dev.southside.netease;

import dev.southside.config.ClientPreferences;
import dev.southside.data.ColorPalette;
import dev.southside.event.EventManager;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent;
import dev.southside.gui.ComponentScreen;
import dev.southside.gui.ScreenManager;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.BackOverShootAnimation;
import dev.southside.gui.animation.EaseOutExpoAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.page.AbstractMenuPage;
import dev.southside.gui.page.AccountListPage;
import dev.southside.gui.page.ServiceUnavailablePage;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.LoadingSpinner;
import dev.southside.gui.widget.MenuButton;
import dev.southside.gui.widget.MenuTabBar;
import dev.southside.hud.NotificationToastManager;
import dev.southside.util.ClientPlatform;
import dev.southside.util.WindowUtil;
import dev.southside.util.math.InterpolationUtil;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.render.SvgIcons;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lombok.Generated;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import wtf.southside.WebsocketClient;

public class NelScreen extends ComponentScreen {
   public static final RenderContext renderContext = new RenderContext();
   public static final Logger logger = NelServerLauncher.logger;
   public static NelScreen instance;
   public Animation openAnimation = new InstantAnimation(121613485929193L, 0.0F);
   public boolean pendingOpenAnimation = true;
   public boolean closing = false;
   public float alpha = 0.0F;
   public float scaleFactor = 0.0F;
   public MenuButton restartButton = new MenuButton(100, 35, "Restart NEL", ColorPalette.secondary, 88569440906121L);
   public final LoadingSpinner notifications = new LoadingSpinner(300, 50, ColorPalette.primary);
   public boolean rendering;
   public AbstractMenuPage currentPage;
   public AbstractMenuPage previousPage;
   public Animation pageTransition;
   public final MenuTabBar tabBar = new MenuTabBar();
   public static final Map cipherCache = new HashMap(13);

   @Override
   public void onKeyPressed(int n, int n2, int n3) {
      try {
         super.onKeyPressed(n, n2, n3);
         this.currentPage.onKeyPressed(n);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public void onInit(int n, int n2) {
      AbstractMenuPage.getFooterText();
      super.onInit(0, 0);
      if (this.currentPage == null) {
         if (NelServerLauncher.bfv2().bfw3()) {
            this.currentPage = new AccountListPage();
         } else {
            this.currentPage = new ServiceUnavailablePage(10029917383562L, new AccountListPage());
         }

         this.currentPage.pageStack.add(this.currentPage);
      }

      this.currentPage.onOpen();
      if (ClientPreferences.instance.openingAnimation.getValue()) {
         this.closing = false;
      }
   }

   public void restartNelServer() {
      WebsocketClient.P.requestCrcData();
      CompletableFuture completableFuture = NelServerLauncher.bfv2().bfw();
      this.notifications.setPendingTask(completableFuture, "Restarting..");
   }

   public void navigateToPage(@NotNull AbstractMenuPage abstractMenuPage, boolean flag, long l) {
      l = 60074041789911L ^ l;
      long l2 = l ^ 39724735062358L;
      long l3 = l ^ 127880744053827L;
      if (flag) {
         this.switchPageInstant(abstractMenuPage, l3);
      } else {
         this.switchPage(abstractMenuPage, l2);
      }
   }

   public static float getNotificationScale() {
      float f;
      if (ClientPreferences.instance.useCustomNotificationScale.getValue()) {
         f = ClientPreferences.instance.customNotificationScale.getValue().floatValue();
      } else {
         f = Math.min((float)WindowUtil.getFramebufferWidth() / 1920.0F, (float)WindowUtil.getFramebufferHeight() / 1080.0F);
      }

      float f2 = f;
      if (f < 1.0F && !ClientPreferences.instance.useCustomNotificationScale.getValue()) {
         f2 = Math.min(Math.min(1.0F, (float)WindowUtil.getFramebufferWidth() / 1280.0F), Math.min(1.0F, (float)WindowUtil.getFramebufferHeight() / 800.0F));
      }

      return (float)(Math.floor((double)(f2 / 0.05F)) * 0.05F);
   }

   public void switchPageInstant(@NotNull AbstractMenuPage abstractMenuPage, long l) {
      l = 60074041789911L ^ l;
      long l2 = l ^ 120281553025919L;
      long l3 = l ^ 139835638613651L;
      this.setPage(abstractMenuPage, new InstantAnimation(l2, 2128.0F), l3);
   }

   @Override
   public void onCharTyped(int n, int n2) {
      try {
         super.onCharTyped(n, n2);
         this.currentPage.onCharTyped(n);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @EventTarget
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (this.closing && clientRenderEvent.fqf$0 != EventPhase.PRE) {
         if (ClientPlatform.getScreenManager().getScreen() != this) {
            NanoVGRenderer.instance.renderFrame(var2 -> this.renderFrame(clientRenderEvent, var2));
            if ((double)this.alpha <= 0.01) {
               this.closing = false;
            }
         }
      }
   }

   public static boolean isCurrentScreen() {
      return ClientPlatform.getScreenManager().getScreen() instanceof NelScreen;
   }

   public NelScreen() {
      if (instance != null) {
         EventManager.instance.postDirect(instance);
      }

      instance = this;
      EventManager.instance.postArray(instance);
      this.restartButton.setAction(this::restartNelServer);
   }

   public static float getGuiScale() {
      float f;
      if (ClientPreferences.instance.useCustomGUIScale.getValue()) {
         f = ClientPreferences.instance.customGUIScale.getValue().floatValue();
      } else {
         f = Math.min((float)WindowUtil.getFramebufferWidth() / 1920.0F, (float)WindowUtil.getFramebufferHeight() / 1080.0F);
      }

      float f2 = f;
      if (f < 1.0F && !ClientPreferences.instance.useCustomGUIScale.getValue()) {
         f2 = Math.min(Math.min(1.0F, (float)WindowUtil.getFramebufferWidth() / 1280.0F), Math.min(1.0F, (float)WindowUtil.getFramebufferHeight() / 800.0F));
      }

      return (float)(Math.floor((double)(f2 / 0.05F)) * 0.05F);
   }

   public static NelScreen getInstance() {
      return instance == null ? new NelScreen() : instance;
   }

   public void switchPage(@NotNull AbstractMenuPage abstractMenuPage, long l) {
      l = 60074041789911L ^ l;
      long l2 = l ^ 51959062809478L;
      this.setPage(
         abstractMenuPage,
         new EaseOutExpoAnimation((int)(ClientPreferences.instance.pageAnimationDuration.getValue().floatValue() * 1000.0F), 224.0F, 2128.0F, false),
         l2
      );
   }

   @Override
   public void onClosed() {
      this.pendingOpenAnimation = true;
      if (ClientPreferences.instance.openingAnimation.getValue()) {
         if (ClientPreferences.instance.closingAnimation.getValue()) {
            this.closing = true;
         } else {
            this.scaleFactor = this.alpha = 0.0F;
         }
      }

      super.onClosed();
   }

   public void renderFrame(ClientRenderEvent clientRenderEvent, long l) {
      this.renderComponents(l, null);
   }

   @Override
   public void renderComponents(long l, RenderContext renderContext2) {
      RenderContext renderContext3 = renderContext2;
      this.rendering = true;
      NanoVGRenderer instance = NanoVGRenderer.instance;
      ScissorStack instance2 = ScissorStack.instance;
      boolean flag;
      if (renderContext2 == null) {
         flag = true;
      } else {
         flag = false;
      }

      if (ClientPreferences.instance.openingAnimation.getValue()) {
         int n = (int)(ClientPreferences.instance.openingTime.getValue().floatValue() * 1000.0F);
         if (flag && ClientPreferences.instance.closingAnimation.getValue() && this.closing) {
            if (this.openAnimation.getEndValue() != 0.0F) {
               switch (ClientPreferences.instance.openingType.getValue()) {
                  case 0:
                     float f = this.scaleFactor - 0.9F;
                     long l2 = 1486185357L;
                     float f2 = 0.1F;
                     float f3 = 0.0F;
                     float f4 = f;
                     this.openAnimation = new EaseOutExpoAnimation(n, InterpolationUtil.clamp(f4, f3, f2), 0.0F, false);
                     break;
                  case 1:
                     long l3 = 1486185357L;
                     float f5 = 1.0F;
                     float f6 = 0.0F;
                     float scaleFactor = this.scaleFactor;
                     this.openAnimation = new BackOverShootAnimation(n, 4759237874173L, InterpolationUtil.clamp(scaleFactor, f6, f5), 0.0F, false);
               }
            }
         } else if (!flag && this.pendingOpenAnimation) {
            boolean flag2;
            if (this.openAnimation.isFinished() && this.openAnimation.getEndValue() != 0.0F) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            switch (ClientPreferences.instance.openingType.getValue()) {
               case 0:
                  int n2;
                  float f7;
                  if (!flag2) {
                     f7 = this.scaleFactor - 0.9F;
                     n2 = n;
                  } else {
                     f7 = 0.1F;
                     n2 = n;
                  }

                  float f8 = 0.1F;
                  float f9 = 0.0F;
                  float f10 = InterpolationUtil.clamp(f7, f9, f8);
                  boolean flag3 = false;
                  float f11 = 0.1F;
                  float f12 = f10;
                  this.openAnimation = new EaseOutExpoAnimation(n2, f12, f11, flag3);
                  break;
               case 1:
                  int n3;
                  float f13;
                  if (!flag2) {
                     f13 = this.scaleFactor;
                     n3 = n;
                  } else {
                     f13 = 1.0F;
                     n3 = n;
                  }

                  float f14 = 1.0F;
                  float f15 = 0.0F;
                  float f16 = InterpolationUtil.clamp(f13, f15, f14);
                  boolean flag4 = false;
                  float f17 = 1.0F;
                  float f18 = f16;
                  this.openAnimation = new EaseOutExpoAnimation(n3, f18, f17, flag4);
            }

            this.pendingOpenAnimation = false;
         }
      }

      float f19;
      float f20;
      if (!ClientPreferences.instance.openingAnimation.getValue()) {
         float f21 = 0.0F;
         f20 = 1.0F;
         f19 = f21;
      } else {
         f20 = this.openAnimation.getCurrentValue();
         f19 = 0.0F;
      }

      float f22 = Math.max(f19, f20);
      switch (ClientPreferences.instance.openingType.getValue()) {
         case 0:
            float f23 = 0.9F + f22;
            long l4 = 1486185357L;
            float f24 = 1.0F;
            float f25 = 0.9F;
            float f26 = f23;
            this.scaleFactor = InterpolationUtil.clamp(f26, f25, f24);
            f23 = f22 * 10.0F;
            l4 = 1486185357L;
            float f27 = 1.0F;
            float f28 = 0.0F;
            float f29 = f23;
            this.alpha = InterpolationUtil.clamp(f29, f28, f27);
            break;
         case 1:
            this.scaleFactor = this.alpha = f22;
      }

      long l5 = 100978207465174L;
      float alpha = this.alpha;
      instance.setAlpha(l, alpha);
      if (renderContext2 == null) {
         renderContext3 = renderContext;
      }

      float scaleFactor2 = getGuiScale() * this.scaleFactor;
      int n4 = (int)(((float)WindowUtil.getFramebufferWidth() - 1280.0F * scaleFactor2) / 2.0F / scaleFactor2);
      int n5 = (int)(((float)WindowUtil.getFramebufferHeight() - 800.0F * scaleFactor2) / 2.0F / scaleFactor2);
      instance.scale(l, scaleFactor2, scaleFactor2);
      renderContext3.setScale((double)scaleFactor2, (double)scaleFactor2);
      instance.drawGlowShadow(l, (float)n4, (float)n5, 1280.0F, 800.0F, 64.0F, 0.0F, 20.0F);
      Rect rect = instance2.pushScissor(l, (float)n4, 123779087867067L, (float)n5, 224.0F, 800.0F);
      instance.drawRoundedRect(l, (float)n4, (float)n5, 244.0F, 51467338689617L, 800.0F, -233499113, 20.0F);
      instance2.removeScissor(l, rect);
      Rect rect2 = instance2.pushScissor(l, (float)(n4 + 224), 123779087867067L, (float)n5, 1056.0F, 800.0F);
      instance.drawRoundedRect(l, (float)(n4 + 224 - 20), (float)n5, 1076.0F, 51467338689617L, 800.0F, -15395305, 20.0F);
      instance2.removeScissor(l, rect2);
      instance.drawLine(l, (float)(n4 + 224), (float)(n5 + 72), (float)(n4 + 1280), (float)(n5 + 72), 78467745110131L, 1.0F, -14539994);
      instance.drawLine(l, (float)(n4 + 224), (float)n5, (float)(n4 + 222), (float)(n5 + 800), 78467745110131L, 1.0F, -14539994);
      instance.drawSvgIcon(l, SvgIcons.brandLogoIcon, (float)n4 + 27.0F, (float)n5 + 18.0F, 40.0F, 40.0F);
      instance.drawTextLeftTop(l, "SOUTHSIDE", (float)n4 + 67.0F, (float)n5 + 34.0F, -1, 16.0F, FontRegistry.interBold);
      instance.drawTextLeftTop(l, "Open NEL", (float)n4 + 67.0F, (float)n5 + 50.0F, Integer.MAX_VALUE, 12.0F, FontRegistry.interRegular);
      this.restartButton.draw(l, 4616839855180L, (float)(n4 + 1280 - this.restartButton.getWidth()) - 10.0F, (float)n5 + 20.0F, renderContext3);
      this.tabBar.renderTabs(l, n4, n5, renderContext3);
      this.notifications
         .draw(
            l,
            4616839855180L,
            ((float)WindowUtil.getFramebufferWidth() - (float)this.notifications.getWidth() * scaleFactor2) / 2.0F / scaleFactor2,
            (float)n5 + 10.0F,
            renderContext3
         );
      if (this.currentPage != null) {
         instance2.pushScissor(l, (float)(n4 + 224), 123779087867067L, (float)(n5 + 72), 1056.0F, 728.0F);
         Rect rect3 = renderContext3.pushRegion((float)n4, (float)n5, 224.0F, 728.0F);
         if (this.previousPage != null && this.pageTransition != null) {
            float f30 = this.pageTransition.advance(ScreenManager.getFrameDelta());
            if (!this.pageTransition.isReversed()) {
               int n6 = (int)((float)n4 + f30);
               l5 = 79285982030502L;
               int n7 = n5 + 72;
               int n8 = n6;
               this.previousPage.renderPage$p(l, n8, n7, renderContext3);
               n6 = (int)((float)(n4 - 1904) + f30);
               l5 = 79285982030502L;
               int n9 = n5 + 72;
               int n10 = n6;
               this.currentPage.renderPage$p(l, n10, n9, renderContext3);
            } else {
               int n11 = (int)((float)(n4 - 1904) + f30);
               l5 = 79285982030502L;
               int n12 = n5 + 72;
               int n13 = n11;
               this.previousPage.renderPage$p(l, n13, n12, renderContext3);
               n11 = (int)((float)n4 + f30);
               l5 = 79285982030502L;
               int n14 = n5 + 72;
               int n15 = n11;
               this.currentPage.renderPage$p(l, n15, n14, renderContext3);
            }

            if (this.pageTransition.isFinished()) {
               this.previousPage = null;
            }
         } else {
            int n16 = n4 + 224;
            l5 = 79285982030502L;
            int n17 = n5 + 72;
            int n18 = n16;
            this.currentPage.renderPage$p(l, n18, n17, renderContext3);
         }

         instance2.reset(l);
         renderContext3.popRegion(rect3);
      }

      NotificationToastManager.instance.render(l, n4 + 224 + 528, n5 + 720 + 72, renderContext3);
      instance.resetTransform(l);
      this.rendering = false;
   }

   @Override
   public boolean shouldBlur() {
      return ClientPreferences.instance.enableBlur.getValue();
   }

   @Override
   public void onMouseClicked(double d, double d2, int n) {
      try {
         super.onMouseClicked(d, d2, n);
         this.currentPage.onMouseClicked(d, d2, n);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Generated
   public boolean isRendering() {
      return this.rendering;
   }

   public void setPage(@NotNull AbstractMenuPage abstractMenuPage, Animation animation, long l) {
      l = 60074041789911L ^ l;
      long l2 = l ^ 139876975124755L;
      long l3 = l ^ 74131945957720L;
      long l4 = l ^ 40579610669115L;
      AbstractMenuPage.getFooterText();
      if (((AbstractMenuPage)abstractMenuPage).requiresConnection() && !NelServerLauncher.bfv2().bfw3()) {
         abstractMenuPage = new ServiceUnavailablePage(l3, (AbstractMenuPage)abstractMenuPage);
      }

      if (!ClientPreferences.instance.showPageAnimations.getValue()) {
         animation = new InstantAnimation(l4, ((Animation)animation).getEndValue());
      }

      if (abstractMenuPage != this.currentPage) {
         this.currentPage.resetScroll();
         if (((AbstractMenuPage)abstractMenuPage).pageStack.isEmpty()) {
            ((AbstractMenuPage)abstractMenuPage).pageStack.addAll(this.currentPage.pageStack);
            if (!((AbstractMenuPage)abstractMenuPage).isRootPage()) {
               boolean flag = false;

               for (int i = 0; i < ((AbstractMenuPage)abstractMenuPage).pageStack.size(); i++) {
                  AbstractMenuPage abstractMenuPage2 = ((AbstractMenuPage)abstractMenuPage).pageStack.get(i);
                  if (abstractMenuPage2 == abstractMenuPage) {
                     flag = true;
                     ((AbstractMenuPage)abstractMenuPage).pageStack.subList(i + 1, ((AbstractMenuPage)abstractMenuPage).pageStack.size()).clear();
                     break;
                  }
               }

               if (!flag) {
                  ((AbstractMenuPage)abstractMenuPage).pageStack.add((AbstractMenuPage)abstractMenuPage);
               }
            } else {
               ((AbstractMenuPage)abstractMenuPage).pageStack.clear();
               ((AbstractMenuPage)abstractMenuPage).pageStack.add((AbstractMenuPage)abstractMenuPage);
            }
         }

         ((AbstractMenuPage)abstractMenuPage).onOpen();
         MenuTabBar tabBar = this.tabBar;
         String title = ((AbstractMenuPage)abstractMenuPage).pageStack.get(0).getTitle();
         boolean flag2 = animation instanceof InstantAnimation;
         String str = title;
         tabBar.selectByNameInternal(str, flag2);
         if (this.previousPage == null) {
            this.previousPage = this.currentPage;
         }

         this.currentPage = (AbstractMenuPage)abstractMenuPage;
         this.pageTransition = (Animation)animation;
      }
   }

   @Override
   public void onMouseReleased(double d, double d2, int n) {
      try {
         super.onMouseReleased(d, d2, n);
         this.currentPage.onMouseReleased(d, d2, n);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public boolean isEnabled() {
      return false;
   }
}
