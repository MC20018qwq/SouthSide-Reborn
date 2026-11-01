package dev.southside.gui.clickgui;

import cc.polyfrost.oneconfig.gui.pages.ModConfigPage;
import cc.polyfrost.oneconfig.gui.animations.ColorAnimation;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.utils.color.ColorUtils;
import dev.southside.config.ConfigProfile;
import dev.southside.config.ConfigReloadScheduler;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.gui.widget.IconButton;
import dev.southside.manager.ModuleGeneratorRegistry;
import dev.southside.module.ModuleDescriptor;
import dev.southside.utils.ClientPlatform;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import org.jetbrains.annotations.NotNull;

public class ModuleCard extends GuiWidget {
   public final ModuleDescriptor module;
   public final IconButton favoriteButton = new IconButton(32, 32, SVGs.HEART_OUTLINE, ColorPalette.TERTIARY);
   public final ColorAnimation topPalette = new ColorAnimation(ColorPalette.SECONDARY);
   public final ColorAnimation bottomPalette;
   public final ModuleCategoryPage parentCategoryPage;
   public boolean enabled;
   public boolean disabled;
   public boolean favorite;
   private boolean headerHovered;

   public ModuleCard(@NotNull ModuleDescriptor module, boolean enabled, boolean disabled, boolean favorite, ModuleCategoryPage parentCategoryPage) {
      super(244, 119, false);
      this.module = module;
      this.enabled = enabled;
      this.selected = enabled;
      this.bottomPalette = new ColorAnimation(enabled ? ColorPalette.PRIMARY : ColorPalette.SECONDARY);
      this.disabled = disabled;
      this.favorite = favorite;
      this.favoriteButton.setSelected(favorite);
      this.parentCategoryPage = parentCategoryPage;
   }

   public void setDisabled(boolean disabled) {
      this.disabled = disabled;
   }

   @Override
   public boolean isDisabled() {
      return this.disabled;
   }

   public void drawIcon(NanoVGHelper renderer, long context, float x, float y, String displayName) {
      int iconWidth = this.module.iconWidth == -1 ? 56 : this.module.iconWidth;
      int iconHeight = this.module.iconHeight == -1 ? iconWidth : this.module.iconHeight;
      if (this.module.iconPath != null) {
         float iconX = x + 122.0F - iconWidth / 2.0F;
         float iconY = y + 43.0F - iconHeight / 2.0F;
         if (this.module.iconPath.toLowerCase().endsWith(".svg")) {
            renderer.drawSvg(context, this.module.iconPath, iconX, iconY, iconWidth, iconHeight);
         } else {
            renderer.drawImageRounded(context, this.module.iconPath, iconX, iconY, iconWidth, iconHeight, 12.0F);
         }
      } else {
         renderer.drawTextLeftTop(
            context,
            displayName,
            x + Math.max(0.0F, 244.0F - renderer.getTextWidth(context, displayName, 16.0F, Fonts.minecraftBold)) / 2.0F,
            y + 44.0F,
            ColorUtils.packAlphaRgb(-1, (int)(this.topPalette.getAlpha() * 255.0F)),
            16.0F,
            Fonts.minecraftBold
         );
      }
   }

   @Override
   public void draw(long context, float x, float y, RenderContext renderContext) {
      super.updateMouseState(x, y, renderContext);
      ScissorHelper scissors = ScissorHelper.INSTANCE;
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      String displayName = this.module.name.replaceAll("§.", "");
      Scissor cardScissor = scissors.scissor(context, x, y, this.width, this.height);
      this.headerHovered = renderContext.isMouseOverDirect(x, y, this.width, 87.0F);
      boolean toggleHovered = renderContext.isMouseOverDirect(x, y + 87.0F, this.width - 32, 32.0F) && !this.disabled;

      if (this.disabled) {
         renderer.setAlpha(context, 0.5F);
      }
      renderer.drawRoundedRectVarying(
         context, x, y, this.width, 87.0F,
         this.topPalette.getColor(this.headerHovered, this.headerHovered && ClientPlatform.getMouseInput().isLeftButtonDown()),
         12.0F, 12.0F, 0.0F, 0.0F
      );
      renderer.drawRoundedRectVarying(
         context, x, y + 87.0F, this.width, 32.0F,
         this.bottomPalette.getColor(toggleHovered, toggleHovered && ClientPlatform.getMouseInput().isLeftButtonDown()),
         0.0F, 0.0F, 12.0F, 12.0F
      );
      renderer.drawLine(context, x, y + 86.0F, x + this.width, y + 86.0F, 2.0F, Colors.GRAY_300);
      this.drawIcon(renderer, context, x, y, displayName);

      this.favoriteButton.draw(context, x + 212.0F, y + 87.0F, renderContext);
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

      Scissor nameScissor = scissors.scissor(context, x, y + 87.0F, this.width - 32, 32.0F);
      renderer.drawTextLeftTop(
         context, displayName, x + 12.0F, y + 103.0F,
         ColorUtils.packAlphaRgb(-1, (int)(this.bottomPalette.getAlpha() * 255.0F)), 14.0F, Fonts.defaultFont
      );
      scissors.resetScissor(context, nameScissor);
      this.favoriteButton.setLeftIcon(this.favorite ? SVGs.HEART_FILL : SVGs.HEART_OUTLINE);

      if (this.clicked && this.headerHovered && !this.enabled) {
         this.selected = false;
      }
      if (this.clicked && this.favoriteButton.hovered) {
         this.selected = false;
      }
      if (this.clicked && !toggleHovered && this.enabled) {
         this.selected = true;
      }
      if (!this.enabled && this.disabled) {
         this.selected = false;
      }

      if (this.enabled != this.selected) {
         this.enabled = this.selected;
         if (this.module.configurable.canToggle) {
            this.bottomPalette.setPalette(this.enabled ? ColorPalette.PRIMARY : ColorPalette.SECONDARY);
            this.module.configurable.setEnabled(this.enabled);
            this.module.configurable.save();
         } else {
            this.selected = this.enabled = true;
         }
      }

      renderer.setAlpha(context, 1.0F);
      scissors.resetScissor(context, cardScissor);
   }

   public ModuleDescriptor getModule() {
      return this.module;
   }

   @Override
   public void onClick() {
      if (this.headerHovered) {
         if (this.module instanceof ModuleGeneratorRegistry.ActionModuleDescriptor) {
            Runnable action = ModuleGeneratorRegistry.factories.get(this.module);
            if (action != null) {
               action.run();
               return;
            }
         }
         ClickGuiScreen.instance.openPage(new ModConfigPage(this.module.settings));
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isFavorite() {
      return this.favorite;
   }
}
