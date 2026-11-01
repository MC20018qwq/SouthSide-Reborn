package dev.southside.gui.clickgui;

import cc.polyfrost.oneconfig.gui.pages.ModConfigPage;
import dev.southside.config.ClientPreferences;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import dev.southside.gui.ScreenManager;
import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.EaseOutExpo;
import cc.polyfrost.oneconfig.gui.animations.DummyAnimation;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import dev.southside.hud.HudEditorScreen;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import java.util.ArrayList;
import java.util.List;

public class CategorySidebar {
   public final List<IconButton> tabs = new CategorySidebar.SidebarTabList();
   public final IconButton editHudButton = new IconButton(192, 36, "Edit HUD", SVGs.LAYOUT_ALT, null, 0, ColorPalette.TERTIARY);
   public final IconButton closeButton = new IconButton(192, 36, "Close", SVGs.X_CLOSE, null, 0, ColorPalette.TERTIARY_DESTRUCTIVE);
   public int selectedIndex = 1;
   public Animation selectionAnimation = null;
   public Animation selectionSizeAnimation = null;
   public int panelY;
   public int layoutCursor;

   public void selectCategory(IconButton tab, boolean immediate) {
      if (!tab.equals(this.tabs.get(this.selectedIndex))) {
         this.tabs.get(this.selectedIndex).setPalette(ColorPalette.TERTIARY);
         if (immediate) {
            this.selectionAnimation = new DummyAnimation(tab.drawY - (float)this.panelY);
         } else {
            this.selectionAnimation = new EaseOutExpo(
               300, this.tabs.get(this.selectedIndex).drawY - (float)this.panelY, tab.drawY - (float)this.panelY, false
            );
         }

         this.selectionSizeAnimation = new DummyAnimation(36.0F);
         this.selectedIndex = this.tabs.indexOf(tab);
      }
   }

   public int nextLayoutY(int previousY) {
      this.layoutCursor = previousY + 36;
      return this.layoutCursor;
   }

   public void selectCategoryByName(String categoryName) {
      this.selectCategoryByName(categoryName, false);
   }

   public CategorySidebar() {
      this.tabs.get(0).setTargetPage(new CreditsPage());

      for (int tabIndex = 1; tabIndex <= 7; tabIndex++) {
         int categoryIndex = tabIndex - 1;
         this.tabs.get(tabIndex).setTargetPage(new ModuleCategoryPage(categoryIndex));
      }

      this.tabs.get(8).setTargetPage(new ModConfigPage(ClientPreferences.getInstance().descriptor.settings, true));
      this.editHudButton.setClickAction(CategorySidebar::openHudEditor);
      this.closeButton.setClickAction(ScreenManager::closeCurrentScreen);

      for (IconButton tab : this.tabs) {
         if (!tab.hasAction()) {
            tab.setWidgetDisabled(true);
         }
      }
   }

   public void selectCategoryByName(String categoryName, boolean immediate) {
      for (IconButton tab : this.tabs) {
         if (tab.getText().equalsIgnoreCase(categoryName)) {
            this.selectCategory(tab, immediate);
            return;
         }
      }
   }

   public void selectCategoryAnimated(IconButton tab) {
      this.selectCategory(tab, false);
   }

   public static void openHudEditor() {
      ScreenManager.openScreen(new HudEditorScreen());
   }

   public void renderSidebar(long nvgContext, int panelX, int panelY, RenderContext renderContext) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      this.panelY = panelY;

      for (IconButton tab : this.tabs) {
         if (tab.wasClicked()) {
            this.selectCategory(tab, false);
            break;
         }
      }

      if (this.selectionAnimation != null) {
         float selectionX = (float)(panelX + 16);
         float selectionY = (float)panelY + this.selectionAnimation.getCurrentValue() - (this.selectionSizeAnimation.getCurrentValue() - 36.0F) / 2.0F;
         float elapsedIncrement = 0.0F;
         renderer.drawRoundedRect(nvgContext, selectionX, selectionY, 192.0F, this.selectionSizeAnimation.advance(elapsedIncrement), -15445300, 12.0F);
         if (this.selectionAnimation.isFinished() && this.selectionSizeAnimation.isFinished()) {
            this.selectionAnimation = null;
            this.selectionSizeAnimation = null;
            this.tabs.get(this.selectedIndex).setPalette(ColorPalette.PRIMARY);
         }
      }

      this.layoutCursor = panelY + 44;
      this.tabs.get(0).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      renderer.drawTextLeftTop(
         nvgContext, "MOD CONFIG", (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor + 26), Integer.MAX_VALUE, 12.0F, Fonts.SEMIBOLD
      );
      this.layoutCursor -= 26;
      this.tabs.get(1).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(2).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(3).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(4).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(5).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(6).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(7).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      renderer.drawTextLeftTop(
         nvgContext, "PERSONALIZATION", (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor + 26), Integer.MAX_VALUE, 12.0F, Fonts.SEMIBOLD
      );
      this.layoutCursor -= 26;
      this.tabs.get(8).draw(nvgContext, (float)(panelX + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.layoutCursor = 0;
      this.editHudButton.draw(nvgContext, (float)(panelX + 16), (float)(panelY + 704), renderContext);
      this.closeButton.draw(nvgContext, (float)(panelX + 16), (float)(panelY + 748), renderContext);
   }

   public class SidebarTabList extends ArrayList<IconButton> {
      SidebarTabList() {
         this.add(new IconButton(192, 36, "Credits", SVGs.COPYRIGHT_FILL, null, 0, ColorPalette.TERTIARY));
         this.add(new IconButton(192, 36, "Client", SVGs.CLIENT, null, 0, ColorPalette.PRIMARY));
         this.add(new IconButton(192, 36, "Combat", SVGs.COMBAT, null, 0, ColorPalette.TERTIARY));
         this.add(new IconButton(192, 36, "Misc", SVGs.MISC, null, 0, ColorPalette.TERTIARY));
         this.add(new IconButton(192, 36, "Movement", SVGs.MOVEMENT, null, 0, ColorPalette.TERTIARY));
         this.add(new IconButton(192, 36, "Player", SVGs.PLAYER, null, 0, ColorPalette.TERTIARY));
         this.add(new IconButton(192, 36, "Render", SVGs.RENDER, null, 0, ColorPalette.TERTIARY));
         this.add(new IconButton(192, 36, "World", SVGs.WORLD, null, 0, ColorPalette.TERTIARY));
         this.add(new IconButton(192, 36, "Preferences", SVGs.SETTINGS_02, null, 0, ColorPalette.TERTIARY));
      }
   }
}
