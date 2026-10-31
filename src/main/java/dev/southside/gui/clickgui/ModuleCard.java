package dev.southside.gui.clickgui;

import dev.southside.config.ConfigProfile;
import dev.southside.config.ConfigReloadScheduler;
import dev.southside.data.ColorPalette;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.gui.widget.IconButton;
import dev.southside.manager.ModuleGeneratorRegistry;
import dev.southside.module.ModuleDescriptor;
import dev.southside.util.ClientPlatform;
import dev.southside.util.ColorUtil;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.render.SvgIcons;
import org.jetbrains.annotations.NotNull;

public class ModuleCard extends GuiWidget {
   public final ModuleDescriptor module;
   public final IconButton favoriteButton = new IconButton(32, 32, SvgIcons.favoritedIcon, ColorPalette.outline);
   public final AnimatedPalette topPalette = new AnimatedPalette(61111935540575L, ColorPalette.secondary);
   public final AnimatedPalette bottomPalette;
   public boolean enabled;
   public boolean disabled;
   public boolean favorite;
   public boolean hovered = false;
   public final ModuleCategoryPage parentCategoryPage;

   public void setDisabled(boolean flag) {
      this.disabled = flag;
   }

   public ModuleCard(@NotNull ModuleDescriptor moduleDescriptor, boolean flag, boolean flag2, boolean flag3, ModuleCategoryPage moduleCategoryPage) {
      super(244, 11270873087232L, 119, false);
      this.module = moduleDescriptor;
      this.enabled = flag;
      this.selected = flag;
      ColorPalette colorPalette;
      if (!flag) {
         colorPalette = ColorPalette.secondary;
      } else {
         colorPalette = ColorPalette.primary;
      }

      long l = 61111935540575L;
      this.bottomPalette = new AnimatedPalette(l, colorPalette);
      this.disabled = flag2;
      this.favorite = flag3;
      this.favoriteButton.setSelected(flag3);
      this.selected = flag;
      this.parentCategoryPage = moduleCategoryPage;
   }

   @Override
   public boolean isDisabled() {
      return this.disabled;
   }

   public void drawIcon(NanoVGRenderer nanoVGRenderer, long l, float f, float f2, String str) {
      int n;
      if (this.module.sortIndex == -1) {
         n = 56;
      } else {
         n = this.module.sortIndex;
      }

      int n2;
      if (this.module.orderIndex == -1) {
         n2 = n;
      } else {
         n2 = this.module.orderIndex;
      }

      if (this.module.description != null) {
         if (this.module.description.toLowerCase().endsWith(".svg")) {
            long l2 = 121322589265564L;
            float f3 = f + 122.0F - (float)n / 2.0F;
            float f4 = f2 + 43.0F - (float)n2 / 2.0F;
            float f5 = (float)n;
            float f6 = (float)n2;
            float f7 = f5;
            float f8 = f4;
            float f9 = f3;
            String description = this.module.description;
            nanoVGRenderer.drawSvg(l, description, f9, f8, f7, f6);
         } else {
            nanoVGRenderer.drawImageRounded(
               l, this.module.description, f + 122.0F - (float)n / 2.0F, f2 + 43.0F - (float)n2 / 2.0F, (float)n, (float)n2, 12.0F
            );
         }
      } else {
         nanoVGRenderer.drawTextLeftTop(
            l,
            str,
            f + Math.max(0.0F, 244.0F - nanoVGRenderer.getTextWidth(l, str, 16.0F, FontRegistry.minecraftBold)) / 2.0F,
            f2 + 44.0F,
            ColorUtil.packAlphaRgb(-1, (int)(this.topPalette.getAlpha() * 255.0F)),
            16.0F,
            FontRegistry.minecraftBold
         );
      }
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      super.updateMouseState(f, 35760205524711L, f2, renderContext);
      ScissorStack instance = ScissorStack.instance;
      NanoVGRenderer instance2 = NanoVGRenderer.instance;
      String str = this.module.name.replaceAll("§.", "");
      Rect rect = instance.pushScissor(l, f, 123779087867067L, f2, (float)this.width, (float)this.height);
      this.hovered = renderContext.isMouseOverDirect(f, f2, 19324751501460L, (float)this.width, 87.0F);
      boolean flag;
      if (renderContext.isMouseOverDirect(f, f2 + 87.0F, 19324751501460L, (float)(this.width - 32), 32.0F) && !this.disabled) {
         flag = true;
      } else {
         flag = false;
      }

      if (this.disabled) {
         instance2.setAlpha(l, 0.5F);
      }

      NanoVGRenderer nanoVGRenderer;
      long l3;
      float f3;
      float f4;
      float f5;
      float f6;
      AnimatedPalette animatedPalette;
      boolean flag2;
      boolean flag3;
      label92: {
         float width = (float)this.width;
         AnimatedPalette topPalette = this.topPalette;
         boolean hovered = this.hovered;
         NanoVGRenderer nanoVGRenderer2;
         long l4;
         float f7;
         float f8;
         float f9;
         float f10;
         AnimatedPalette animatedPalette2;
         boolean flag4;
         if (!this.hovered) {
            flag4 = this.hovered;
            animatedPalette2 = this.topPalette;
            f10 = 87.0F;
            f9 = width;
            f8 = f2;
            f7 = f;
            l4 = l;
            nanoVGRenderer2 = instance2;
         } else {
            if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
               flag3 = true;
               flag2 = hovered;
               animatedPalette = topPalette;
               f6 = 87.0F;
               f5 = width;
               f4 = f2;
               f3 = f;
               l3 = l;
               nanoVGRenderer = instance2;
               break label92;
            }

            flag4 = hovered;
            animatedPalette2 = topPalette;
            f10 = 87.0F;
            f9 = width;
            f8 = f2;
            f7 = f;
            l4 = l;
            nanoVGRenderer2 = instance2;
         }

         flag3 = false;
         flag2 = flag4;
         animatedPalette = animatedPalette2;
         f6 = f10;
         f5 = f9;
         f4 = f8;
         f3 = f7;
         l3 = l4;
         nanoVGRenderer = nanoVGRenderer2;
      }

      NanoVGRenderer nanoVGRenderer3;
      long l5;
      float f11;
      float f12;
      float f13;
      float f14;
      AnimatedPalette animatedPalette3;
      boolean flag5;
      boolean flag6;
      label86: {
         nanoVGRenderer.drawRoundedRectVarying(l3, f3, f4, f5, f6, animatedPalette.getStateColor(flag2, flag3), 12.0F, 12.0F, 0.0F, 0.0F);
         float f15 = f2 + 87.0F;
         float width2 = (float)this.width;
         AnimatedPalette bottomPalette = this.bottomPalette;
         NanoVGRenderer nanoVGRenderer4;
         long l6;
         float f16;
         float f17;
         float f18;
         float f19;
         AnimatedPalette animatedPalette4;
         boolean flag7;
         if (!flag) {
            flag7 = flag;
            animatedPalette4 = this.bottomPalette;
            f19 = 32.0F;
            f18 = width2;
            f17 = f15;
            f16 = f;
            l6 = l;
            nanoVGRenderer4 = instance2;
         } else {
            if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
               flag6 = true;
               flag5 = flag;
               animatedPalette3 = bottomPalette;
               f14 = 32.0F;
               f13 = width2;
               f12 = f15;
               f11 = f;
               l5 = l;
               nanoVGRenderer3 = instance2;
               break label86;
            }

            flag7 = flag;
            animatedPalette4 = bottomPalette;
            f19 = 32.0F;
            f18 = width2;
            f17 = f15;
            f16 = f;
            l6 = l;
            nanoVGRenderer4 = instance2;
         }

         flag6 = false;
         flag5 = flag7;
         animatedPalette3 = animatedPalette4;
         f14 = f19;
         f13 = f18;
         f12 = f17;
         f11 = f16;
         l5 = l6;
         nanoVGRenderer3 = nanoVGRenderer4;
      }

      nanoVGRenderer3.drawRoundedRectVarying(l5, f11, f12, f13, f14, animatedPalette3.getStateColor(flag5, flag6), 0.0F, 0.0F, 12.0F, 12.0F);
      instance2.drawLine(l, f, f2 + 86.0F, f + (float)this.width, f2 + 86.0F, 78467745110131L, 2.0F, -11972772);
      this.drawIcon(instance2, l, f, f2, str);
      this.favoriteButton.draw(l, 4616839855180L, f + 212.0F, f2 + 87.0F, renderContext);
      this.favorite = this.favoriteButton.isSelected();
      if (this.favoriteButton.wasClicked()) {
         if (this.favorite) {
            ConfigProfile.favoriteModuleNames.add(this.module.name);
         } else {
            ConfigProfile.favoriteModuleNames.remove(this.module.name);
         }

         ConfigReloadScheduler.reorderConfigs();
         this.parentCategoryPage.refreshModules();
      }

      Rect rect2 = instance.pushScissor(l, f, 123779087867067L, f2 + 87.0F, (float)(this.width - 32), 32.0F);
      instance2.drawTextLeftTop(
         l, str, f + 12.0F, f2 + 103.0F, ColorUtil.packAlphaRgb(-1, (int)(this.bottomPalette.getAlpha() * 255.0F)), 14.0F, FontRegistry.defaultFont
      );
      instance.removeScissor(l, rect2);
      if (this.favorite) {
         this.favoriteButton.setLeftIcon(SvgIcons.favoriteIcon);
      } else {
         this.favoriteButton.setLeftIcon(SvgIcons.favoritedIcon);
      }

      if (this.hovered && this.hovered && !this.enabled) {
         this.selected = false;
      }

      if (this.hovered && this.favoriteButton.hovered) {
         this.selected = false;
      }

      if (this.hovered && !flag && this.enabled) {
         this.selected = true;
      }

      boolean flag8;
      if (!this.enabled) {
         flag8 = true;
      } else {
         flag8 = false;
      }

      if (flag8 & this.disabled) {
         this.selected = false;
      }

      if (this.enabled != this.selected) {
         this.enabled = this.selected;
         if (this.module.configurable.flag) {
            AnimatedPalette animatedPalette5;
            ColorPalette colorPalette;
            if (!this.enabled) {
               AnimatedPalette bottomPalette2 = this.bottomPalette;
               colorPalette = ColorPalette.secondary;
               animatedPalette5 = bottomPalette2;
            } else {
               colorPalette = ColorPalette.primary;
               animatedPalette5 = this.bottomPalette;
            }

            animatedPalette5.setPalette(colorPalette);
            this.module.configurable.setEnabledSilently(this.enabled);
            this.module.configurable.save();
         } else {
            this.selected = this.enabled = true;
         }
      }

      instance2.setAlpha(l, 1.0F);
      instance.removeScissor(l, rect);
   }

   public ModuleDescriptor getModule() {
      return this.module;
   }

   @Override
   public void onClick(long l) {
      long l2 = l ^ 55796936122023L;
      if (this.hovered) {
         if (this.module instanceof ModuleGeneratorRegistry.ActionModuleDescriptor) {
            Runnable runnable = ModuleGeneratorRegistry.factories.get(this.module);
            if (runnable != null) {
               runnable.run();
               return;
            }
         }

         ClickGuiScreen.instance.openPage(l2, new CategoryPage(this.module.settings));
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isFavorite() {
      return this.favorite;
   }
}
