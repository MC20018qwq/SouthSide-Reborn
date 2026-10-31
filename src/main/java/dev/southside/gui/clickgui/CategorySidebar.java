package dev.southside.gui.clickgui;

import dev.southside.config.ClientPreferences;
import dev.southside.data.ColorPalette;
import dev.southside.gui.ScreenManager;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutExpoAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import dev.southside.hud.HudEditorScreen;
import dev.southside.util.render.SvgIcons;
import java.util.ArrayList;
import java.util.List;

public class CategorySidebar {
   public final List<IconButton> tabs = new CategorySidebar.SidebarTabList();
   public final IconButton editHudButton = new IconButton(192, 36, "Edit HUD", SvgIcons.editHudIcon, null, 0, ColorPalette.outline);
   public final IconButton closeButton = new IconButton(192, 36, "Close", SvgIcons.closeIcon, null, 0, ColorPalette.dangerTertiary);
   public int selectedIndex = 1;
   public Animation selectionAnimation = null;
   public Animation selectionSizeAnimation = null;
   public int panelY;
   public int layoutCursor;
   public static String[] categoryNames = null;

   public void selectCategory(IconButton iconButton, boolean flag) {
      if (!iconButton.equals(this.tabs.get(this.selectedIndex))) {
         this.tabs.get(this.selectedIndex).setPalette(ColorPalette.outline);
         if (flag) {
            this.selectionAnimation = new InstantAnimation(121613485929193L, iconButton.drawY - (float)this.panelY);
         } else {
            this.selectionAnimation = new EaseOutExpoAnimation(
               300, this.tabs.get(this.selectedIndex).drawY - (float)this.panelY, iconButton.drawY - (float)this.panelY, false
            );
         }

         this.selectionSizeAnimation = new InstantAnimation(121613485929193L, 36.0F);
         this.selectedIndex = this.tabs.indexOf(iconButton);
      }
   }

   public int nextLayoutY(int n) {
      this.layoutCursor = n + 36;
      return this.layoutCursor;
   }

   public void selectCategoryByName(String str) {
      this.selectCategoryByName(str, false);
   }

   public CategorySidebar() {
      this.tabs.get(0).setTargetPage(new CreditsPage());

      for (int iconButtonIterator = 1; iconButtonIterator <= 7; iconButtonIterator++) {
         int n = iconButtonIterator - 1;
         this.tabs.get(iconButtonIterator).setTargetPage(new ModuleCategoryPage(n));
      }

      this.tabs.get(8).setTargetPage(new CategoryPage(61433940928630L, ClientPreferences.isSmartResetEnabled(57435922473901L).descriptor.settings, true));
      this.editHudButton.setClickAction(CategorySidebar::openHudEditor);
      this.closeButton.setClickAction(ScreenManager::closeCurrentScreen);

      for (IconButton iconButton : this.tabs) {
         if (!iconButton.hasAction()) {
            iconButton.setDisabled2(true);
         }
      }
   }

   public void selectCategoryByName(String str, boolean flag) {
      for (IconButton iconButton : this.tabs) {
         if (iconButton.getText().equalsIgnoreCase(str)) {
            this.selectCategory(iconButton, flag);
            return;
         }
      }
   }

   public void selectCategoryImmediate(IconButton iconButton) {
      this.selectCategory(iconButton, false);
   }

   public static void openHudEditor() {
      ScreenManager.openScreen(new HudEditorScreen());
   }

   public void renderSidebar(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.panelY = n2;

      for (IconButton iconButton : this.tabs) {
         if (iconButton.wasClicked()) {
            this.selectCategory(iconButton, false);
            break;
         }
      }

      if (this.selectionAnimation != null) {
         float f = (float)(n + 16);
         float f2 = (float)n2 + this.selectionAnimation.getCurrentValue() - (this.selectionSizeAnimation.getCurrentValue() - 36.0F) / 2.0F;
         float f3 = 0.0F;
         instance.drawRoundedRect(l, f, f2, 192.0F, 51467338689617L, this.selectionSizeAnimation.advance(f3), -15445300, 12.0F);
         if (this.selectionAnimation.isFinished() && this.selectionSizeAnimation.isFinished()) {
            this.selectionAnimation = null;
            this.selectionSizeAnimation = null;
            this.tabs.get(this.selectedIndex).setPalette(ColorPalette.primary);
         }
      }

      this.layoutCursor = n2 + 44;
      this.tabs.get(0).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      instance.drawTextLeftTop(
         l, "MOD CONFIG", (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor + 26), Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold
      );
      this.layoutCursor -= 26;
      this.tabs.get(1).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(2).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(3).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(4).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(5).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(6).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.tabs.get(7).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      instance.drawTextLeftTop(
         l, "PERSONALIZATION", (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor + 26), Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold
      );
      this.layoutCursor -= 26;
      this.tabs.get(8).draw(l, 4616839855180L, (float)(n + 16), (float)this.nextLayoutY(this.layoutCursor), renderContext);
      this.layoutCursor = 0;
      this.editHudButton.draw(l, 4616839855180L, (float)(n + 16), (float)(n2 + 704), renderContext);
      this.closeButton.draw(l, 4616839855180L, (float)(n + 16), (float)(n2 + 748), renderContext);
   }

   public static String[] getCategoryNames() {
      return categoryNames;
   }

   public class SidebarTabList extends ArrayList<IconButton> {
      SidebarTabList() {
         this.add(new IconButton(192, 36, "Credits", SvgIcons.creditsIcon, null, 0, ColorPalette.outline));
         this.add(new IconButton(192, 36, "Client", SvgIcons.clientCategoryIcon, null, 0, ColorPalette.primary));
         this.add(new IconButton(192, 36, "Combat", SvgIcons.combatCategoryIcon, null, 0, ColorPalette.outline));
         this.add(new IconButton(192, 36, "Misc", SvgIcons.miscCategoryIcon, null, 0, ColorPalette.outline));
         this.add(new IconButton(192, 36, "Movement", SvgIcons.movementCategoryIcon, null, 0, ColorPalette.outline));
         this.add(new IconButton(192, 36, "Player", SvgIcons.playerCategoryIcon, null, 0, ColorPalette.outline));
         this.add(new IconButton(192, 36, "Render", SvgIcons.renderCategoryIcon, null, 0, ColorPalette.outline));
         this.add(new IconButton(192, 36, "World", SvgIcons.worldCategoryIcon, null, 0, ColorPalette.outline));
         this.add(new IconButton(192, 36, "Preferences", SvgIcons.preferencesIcon, null, 0, ColorPalette.outline));
      }
   }
}
