package dev.southside.gui.clickgui;

import dev.southside.config.ClientPreferences;
import dev.southside.config.FocusableOption;
import dev.southside.config.ModuleSettings;
import dev.southside.config.Option;
import dev.southside.config.OptionGroupList;
import dev.southside.data.ColorPalette;
import dev.southside.data.OneColor;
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
import dev.southside.gui.component.ColorPickerPopup;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.hud.NotificationToastManager;
import dev.southside.util.ClientPlatform;
import dev.southside.util.WindowUtil;
import dev.southside.util.math.InterpolationUtil;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.render.SvgIcons;
import java.util.ArrayList;
import org.jetbrains.annotations.NotNull;

public class ClickGuiScreen extends ComponentScreen {
   public static final RenderContext screenRenderContext = new RenderContext();
   public static ClickGuiScreen instance;
   public final CategorySidebar sidebar = new CategorySidebar();
   public final TextInputWidget searchField = new TextInputWidget(248, 40, "Search...", false, false, SvgIcons.searchIcon, 12.0F);
   public final ArrayList<GuiPage> backHistory = new ArrayList<>();
   public final ArrayList<GuiPage> forwardHistory = new ArrayList<>();
   public final GuiWidget backButton = new GuiWidget(40, 40, ColorPalette.outline, true);
   public final GuiWidget forwardButton = new GuiWidget(40, 40, ColorPalette.outline, true);
   public ColorPickerPopup activeColorPicker;
   public boolean guiKeysEnabled = true;
   public GuiPage currentPage;
   public GuiPage previousPage;
   public Animation pageTransitionAnimation;
   public long lastOpenTime = -1L;
   public Animation openingAnimation = new InstantAnimation(121613485929193L, 0.0F);
   public boolean pendingOpening = true;
   public boolean closing = false;
   public float currentAlpha = 0.0F;
   public float currentScale = 0.0F;
   public boolean rendering;

   public void navigateTo(@NotNull GuiPage guiPage, boolean flag, boolean flag2) {
      if (flag2) {
         this.openPageInstant(guiPage, flag);
      } else {
         this.pushPageAnimated(guiPage, flag);
      }
   }

   @Override
   public void onClosed() {
      CategorySidebar.getCategoryNames();
      this.currentPage.resetScroll();
      this.lastOpenTime = System.currentTimeMillis();
      this.pendingOpening = true;
      if (ClientPreferences.instance.openingAnimation.getValue()) {
         if (ClientPreferences.instance.closingAnimation.getValue()) {
            this.closing = true;
         } else {
            this.currentScale = this.currentAlpha = 0.0F;
         }
      }

      super.onClosed();
   }

   public boolean isRendering() {
      return this.rendering;
   }

   public void openPageInstant(@NotNull GuiPage guiPage, boolean flag) {
      this.switchPage(guiPage, new InstantAnimation(121613485929193L, 2128.0F), flag);
   }

   public static boolean isOpen() {
      return ClientPlatform.getScreenManager().getScreen() instanceof ClickGuiScreen;
   }

   public void onRenderTick(ClientRenderEvent clientRenderEvent, long l) {
      this.renderComponents(l, null);
   }

   public void pushPageAnimated(@NotNull GuiPage guiPage, boolean flag) {
      this.switchPage(
         guiPage,
         new EaseOutExpoAnimation((int)(ClientPreferences.instance.pageAnimationDuration.getValue().floatValue() * 1000.0F), 224.0F, 2128.0F, false),
         flag
      );
   }

   @Override
   public void renderComponents(long l, RenderContext renderContext) {
      RenderContext renderContext2 = renderContext;
      this.rendering = true;
      NanoVGRenderer instance = NanoVGRenderer.instance;
      ScissorStack instance2 = ScissorStack.instance;
      boolean flag;
      if (renderContext == null) {
         flag = true;
      } else {
         flag = false;
      }

      if (ClientPreferences.instance.openingAnimation.getValue()) {
         int n = (int)(ClientPreferences.instance.openingTime.getValue().floatValue() * 1000.0F);
         if (flag && ClientPreferences.instance.closingAnimation.getValue() && this.closing) {
            if (this.openingAnimation.getEndValue() != 0.0F) {
               switch (ClientPreferences.instance.openingType.getValue()) {
                  case 0:
                     float f = this.currentScale - 0.9F;
                     long l2 = 1486185357L;
                     float f2 = 0.1F;
                     float f3 = 0.0F;
                     float f4 = f;
                     this.openingAnimation = new EaseOutExpoAnimation(n, InterpolationUtil.clamp(f4, f3, f2), 0.0F, false);
                     break;
                  case 1:
                     long l3 = 1486185357L;
                     float f5 = 1.0F;
                     float f6 = 0.0F;
                     float currentScale = this.currentScale;
                     this.openingAnimation = new BackOverShootAnimation(n, 4759237874173L, InterpolationUtil.clamp(currentScale, f6, f5), 0.0F, false);
               }
            }
         } else if (!flag && this.pendingOpening) {
            boolean flag2;
            if (this.openingAnimation.isFinished() && this.openingAnimation.getEndValue() != 0.0F) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            switch (ClientPreferences.instance.openingType.getValue()) {
               case 0:
                  int n2;
                  float f7;
                  if (!flag2) {
                     f7 = this.currentScale - 0.9F;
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
                  this.openingAnimation = new EaseOutExpoAnimation(n2, f12, f11, flag3);
                  break;
               case 1:
                  int n3;
                  float f13;
                  if (!flag2) {
                     f13 = this.currentScale;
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
                  this.openingAnimation = new EaseOutExpoAnimation(n3, f18, f17, flag4);
            }

            this.pendingOpening = false;
         }
      }

      float f19;
      float f20;
      if (!ClientPreferences.instance.openingAnimation.getValue()) {
         float f21 = 0.0F;
         f20 = 1.0F;
         f19 = f21;
      } else {
         f20 = this.openingAnimation.getCurrentValue();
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
            this.currentScale = InterpolationUtil.clamp(f26, f25, f24);
            f23 = f22 * 10.0F;
            l4 = 1486185357L;
            float f27 = 1.0F;
            float f28 = 0.0F;
            float f29 = f23;
            this.currentAlpha = InterpolationUtil.clamp(f29, f28, f27);
            break;
         case 1:
            this.currentScale = this.currentAlpha = f22;
      }

      long l5 = 100978207465174L;
      float currentAlpha = this.currentAlpha;
      instance.setAlpha(l, currentAlpha);
      if (renderContext == null) {
         renderContext2 = screenRenderContext;
      }

      float currentScale2 = getGuiScale() * this.currentScale;
      int n4 = (int)(((float)WindowUtil.getFramebufferWidth() - 1280.0F * currentScale2) / 2.0F / currentScale2);
      int n5 = (int)(((float)WindowUtil.getFramebufferHeight() - 800.0F * currentScale2) / 2.0F / currentScale2);
      instance.scale(l, currentScale2, currentScale2);
      renderContext2.setScale((double)currentScale2, (double)currentScale2);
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
      instance.drawTextLeftTop(l, "SOUTHSIDE", (float)n4 + 67.0F, (float)n5 + 40.0F, -1, 15.0F, FontRegistry.interBold);
      this.searchField.draw(l, 4616839855180L, (float)(n4 + 1020), (float)(n5 + 16), renderContext2);
      this.sidebar.renderSidebar(l, n4, n5, renderContext2);
      this.backButton.updateMouseState((float)(n4 + 240), 35760205524711L, (float)(n5 + 16), renderContext2);
      this.forwardButton.updateMouseState((float)(n4 + 280), 35760205524711L, (float)(n5 + 16), renderContext2);
      if (this.backHistory.isEmpty()) {
         this.backButton.setDisabled2(true);
         instance.setAlpha(l, 0.5F);
      } else {
         this.backButton.setDisabled2(false);
         if (!this.backButton.isHovered() || ClientPlatform.getMouseInput().isLeftButtonDown()) {
            instance.setAlpha(l, 0.8F);
         }
      }

      instance.drawSvgIconTinted(l, SvgIcons.backArrowIcon, (float)(n4 + 250), (float)(n5 + 26), 20.0F, 20.0F, this.backButton.fillColor);
      instance.setAlpha(l, 1.0F);
      if (this.forwardHistory.isEmpty()) {
         this.forwardButton.setDisabled2(true);
         instance.setAlpha(l, 0.5F);
      } else {
         this.forwardButton.setDisabled2(false);
         if (!this.forwardButton.isHovered() || ClientPlatform.getMouseInput().isLeftButtonDown()) {
            instance.setAlpha(l, 0.8F);
         }
      }

      instance.drawSvgIconTinted(l, SvgIcons.forwardArrowIcon, (float)(n4 + 290), (float)(n5 + 26), 20.0F, 20.0F, this.forwardButton.fillColor);
      instance.setAlpha(l, 1.0F);
      this.handleHistoryNavigation(this.backButton.wasClicked(), this.forwardButton.wasClicked());
      instance2.pushScissor(l, (float)(n4 + 224), 123779087867067L, (float)(n5 + 72), 1056.0F, 728.0F);
      Rect rect3 = renderContext2.pushRegion((float)n4, (float)n5, 224.0F, 728.0F);
      if (this.previousPage != null && this.pageTransitionAnimation != null) {
         float f30 = this.pageTransitionAnimation.advance(ScreenManager.getFrameDelta());
         if (!this.pageTransitionAnimation.isReversed()) {
            int n6 = (int)((float)n4 + f30);
            l5 = 12239575156178L;
            int n7 = n5 + 72;
            int n8 = n6;
            this.previousPage.renderPage$p(l, n8, n7, renderContext2);
            n6 = (int)((float)(n4 - 1904) + f30);
            l5 = 12239575156178L;
            int n9 = n5 + 72;
            int n10 = n6;
            this.currentPage.renderPage$p(l, n10, n9, renderContext2);
         } else {
            int n11 = (int)((float)(n4 - 1904) + f30);
            l5 = 12239575156178L;
            int n12 = n5 + 72;
            int n13 = n11;
            this.previousPage.renderPage$p(l, n13, n12, renderContext2);
            n11 = (int)((float)n4 + f30);
            l5 = 12239575156178L;
            int n14 = n5 + 72;
            int n15 = n11;
            this.currentPage.renderPage$p(l, n15, n14, renderContext2);
         }

         if (this.pageTransitionAnimation.isFinished()) {
            this.previousPage = null;
         }
      } else {
         int n16 = n4 + 224;
         l5 = 12239575156178L;
         int n17 = n5 + 72;
         int n18 = n16;
         this.currentPage.renderPage$p(l, n18, n17, renderContext2);
      }

      instance2.reset(l);
      renderContext2.popRegion(rect3);
      float f31 = (float)(n4 + 336);

      for (int i = 0; i < this.currentPage.history.size(); i++) {
         String title = this.currentPage.history.get(i).getTitle();
         float textWidth = instance.getTextWidth(l, title, 24.0F, FontRegistry.interSemiBold);
         boolean flag5 = renderContext2.isMouseOverDirect((float)((int)f31), (float)(n5 + 24), 19324751501460L, (float)((int)textWidth), 36.0F);
         int n19 = -1711276033;
         if (i == this.currentPage.history.size() - 1) {
            n19 = -1;
         } else if (flag5 && !ClientPlatform.getMouseInput().isLeftButtonDown()) {
            n19 = -855638017;
         }

         instance.drawTextLeftTop(l, title, f31, (float)(n5 + 38), n19, 24.0F, FontRegistry.interSemiBold);
         if (i != 0) {
            instance.drawSvgIconTinted(l, SvgIcons.settingsIcon, f31 - 28.0F, (float)(n5 + 25), 24.0F, 24.0F, n19);
         }

         if (flag5 && renderContext2.isClickReady()) {
            this.openPage(22158873383514L, this.currentPage.history.get(i));
         }

         f31 += textWidth + 32.0F;
      }

      if (this.activeColorPicker != null) {
         this.activeColorPicker.render(l);
      }

      NotificationToastManager.instance.render(l, n4 + 224 + 528, n5 + 720 + 72, renderContext2);
      instance.resetTransform(l);
      this.rendering = false;
   }

   public static ClickGuiScreen getInstance() {
      return instance == null ? new ClickGuiScreen() : instance;
   }

   public void openPage(@NotNull long l, @NotNull GuiPage guiPage) {
      this.pushPageAnimated(guiPage, true);
   }

   public String getSearchText() {
      return this.searchField.getText();
   }

   @Override
   public void onCharTyped(int n, int n2) {
      try {
         if (this.guiKeysEnabled) {
            super.onCharTyped(n, n2);
         }

         this.searchField.charTyped(n);
         if (this.activeColorPicker != null) {
            this.activeColorPicker.charTyped(n);
         }

         this.currentPage.onCharTyped(n);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public OneColor closeAndGetColor() {
      if (this.activeColorPicker == null) {
         return null;
      } else {
         this.activeColorPicker.commitPalette();
         OneColor color = this.activeColorPicker.getColor();
         this.activeColorPicker = null;
         return color;
      }
   }

   public void switchPage(@NotNull GuiPage guiPage, Animation animation, boolean flag) {
      long l = 0L ^ 131167336569627L;
      CategorySidebar.getCategoryNames();
      if (!ClientPreferences.instance.showPageAnimations.getValue()) {
         animation = new InstantAnimation(l, ((Animation)animation).getEndValue());
      }

      if (guiPage != this.currentPage) {
         this.currentPage.resetScroll();
         this.searchField.setText("");
         if (guiPage.history.isEmpty()) {
            guiPage.history.addAll(this.currentPage.history);
            if (!guiPage.showInNavigation()) {
               boolean flag2 = false;

               for (int i = 0; i < guiPage.history.size(); i++) {
                  GuiPage guiPage2 = guiPage.history.get(i);
                  if (guiPage2 == guiPage) {
                     flag2 = true;
                     guiPage.history.subList(i + 1, guiPage.history.size()).clear();
                     break;
                  }
               }

               if (!flag2) {
                  guiPage.history.add(guiPage);
               }
            } else {
               guiPage.history.clear();
               guiPage.history.add(guiPage);
            }
         }

         this.sidebar.selectCategoryByName(guiPage.history.get(0).getTitle(), animation instanceof InstantAnimation);
         if (flag) {
            this.backHistory.add(0, this.currentPage);
            this.forwardHistory.clear();
         }

         if (this.previousPage == null) {
            this.previousPage = this.currentPage;
         }

         this.currentPage = guiPage;
         this.pageTransitionAnimation = (Animation)animation;
      }
   }

   @Override
   public boolean isEnabled() {
      return false;
   }

   public void openColorPicker(ColorPickerPopup colorPickerPopup) {
      if (this.activeColorPicker != null) {
         this.closeAndGetColor();
      }

      this.activeColorPicker = colorPickerPopup;
   }

   static {
      screenRenderContext.pushFullScreenRegion();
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

   public OneColor getPickerColor() {
      return this.activeColorPicker == null ? null : this.activeColorPicker.getColor();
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

   @EventTarget
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (this.closing && clientRenderEvent.fqf$0 != EventPhase.PRE) {
         if (ClientPlatform.getScreenManager().getScreen() != this) {
            NanoVGRenderer.instance.renderFrame(var2 -> this.onRenderTick(clientRenderEvent, var2));
            if ((double)this.currentAlpha <= 0.01) {
               this.closing = false;
            }
         }
      }
   }

   public ClickGuiScreen() {
      if (instance != null) {
         EventManager.instance.postDirect(instance);
      }

      instance = this;
      EventManager.instance.postArray(instance);
   }

   public void handleHistoryNavigation(boolean flag, boolean flag2) {
      if (!flag || !flag2) {
         try {
            if (flag) {
               boolean empty = this.backHistory.isEmpty();
               if (!empty) {
                  this.forwardHistory.add(0, this.currentPage);
                  this.pushPageAnimated(this.backHistory.get(0), false);
                  this.backHistory.remove(0);
               }
            }

            if (flag2) {
               ArrayList forwardHistory = this.forwardHistory;
               boolean empty2 = forwardHistory.isEmpty();
               if (!empty2) {
                  this.backHistory.add(0, this.currentPage);
                  this.switchPage(
                     this.forwardHistory.get(0),
                     new EaseOutExpoAnimation((int)(ClientPreferences.instance.pageAnimationDuration.getValue().floatValue() * 1000.0F), 224.0F, 2128.0F, true),
                     false
                  );
                  Object obj = this.forwardHistory.remove(0);
               }
            }
         } catch (Throwable throwable) {
         }
      }
   }

   @Override
   public void onKeyPressed(int n, int n2, int n3) {
      try {
         if (this.guiKeysEnabled) {
            super.onKeyPressed(n, n2, n3);
         }

         this.searchField.keyPressed(n);
         if (this.activeColorPicker != null) {
            this.activeColorPicker.keyPressed(n);
         }

         this.currentPage.onKeyPressed(n);
         if (this.searchField.isSelected()) {
            return;
         }

         if (this.currentPage instanceof CategoryPage categoryPage) {
            OptionGroupList optionGroupList = categoryPage.getCategory().groups.get(categoryPage.getSelectedSubcategory());
            if (optionGroupList != null) {
               for (OptionGroup optionGroup : optionGroupList.groups) {
                  for (Option option : optionGroup.options) {
                     if (option.isConditionMet()) {
                        boolean flag = option instanceof FocusableOption;
                        if (flag) {
                           boolean flag2 = ((FocusableOption)option).hasActiveInput();
                           if (flag2) {
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (!TextInputWidget.hasFocusedInput()) {
            boolean flag3;
            if (n != 263) {
               flag3 = false;
            } else {
               boolean flag4 = true;
               flag3 = flag4;
            }

            boolean flag5;
            boolean flag6;
            if (n != 262) {
               flag6 = false;
               flag5 = flag3;
            } else {
               boolean flag7 = true;
               flag6 = flag7;
               flag5 = flag3;
            }

            this.handleHistoryNavigation(flag5, flag6);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public void applyOpeningBehavior() {
      boolean flag;
      if (!ClientPreferences.instance.showOpeningPageAnimation.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      switch (ClientPreferences.instance.openingBehavior.getValue()) {
         case 0:
            if (!(this.currentPage instanceof ModuleCategoryPage)) {
               this.backHistory.clear();
               this.navigateTo(new ModuleCategoryPage(0), false, flag);
            }
            break;
         case 1:
            ModuleSettings settings = ClientPreferences.isSmartResetEnabled(57435922473901L).descriptor.settings;
            if (!(this.currentPage instanceof CategoryPage categoryPage) || categoryPage.getCategory() != settings) {
               this.backHistory.clear();
               this.navigateTo(
                  new CategoryPage(61433940928630L, ClientPreferences.isSmartResetEnabled(57435922473901L).descriptor.settings, true), false, flag
               );
            }
         case 2:
         default:
            break;
         case 3:
            if (!(this.currentPage instanceof ModuleCategoryPage)) {
               long l = System.currentTimeMillis();
               long lastOpenTime = l - this.lastOpenTime;
               if (this.lastOpenTime != -1L && lastOpenTime > ClientPreferences.instance.timeBeforeReset.getValue().longValue() * 1000L) {
                  this.backHistory.clear();
                  this.navigateTo(new ModuleCategoryPage(0), false, flag);
               }
            }
      }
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
   public void onInit(int n, int n2) {
      CategorySidebar.getCategoryNames();
      super.onInit(0, 0);
      if (this.currentPage == null) {
         this.currentPage = new ModuleCategoryPage(0);
         this.currentPage.history.add(this.currentPage);
      }

      this.applyOpeningBehavior();
      if (ClientPreferences.instance.openingAnimation.getValue()) {
         this.closing = false;
      }
   }

   public ClickGuiScreen(GuiPage guiPage) {
      this();
      this.currentPage = guiPage;
   }

   @Override
   public boolean shouldBlur() {
      return ClientPreferences.instance.enableBlur.getValue();
   }
}
