package dev.southside.gui.clickgui;

import dev.southside.config.ConfigProfile;
import dev.southside.config.ConfigReloadScheduler;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.module.Category;
import dev.southside.module.ModuleDescriptor;
import dev.southside.utils.search.FuzzySearch;
import java.util.ArrayList;

public class ModuleCategoryPage extends GuiPage {
   public final ArrayList<ModuleCard> moduleCards = new ArrayList<>();
   public int contentHeight;
   public int categoryIndex;

   @Override
   public void renderPage(long context, int x, int y, RenderContext renderContext) {
      String searchText = ClickGuiScreen.instance == null ? "" : ClickGuiScreen.instance.getSearchText().toLowerCase().trim();

      int cardX = x + 16;
      int cardY = y + 16;

      for (ModuleCard moduleCard : new ArrayList<>(this.moduleCards)) {
         if (this.matchesCategory(moduleCard)) {
            if (!searchText.isEmpty()) {
               if (!FuzzySearch.matches(moduleCard.getModule().name, searchText)) {
                  continue;
               }
            }

            if (cardY + 135 >= y - this.animatedScroll && cardY <= y + 728 - this.animatedScroll) {
               moduleCard.draw(context, cardX, cardY, renderContext);
            }

            cardX += 260;
            if (cardX > x + 796) {
               cardX = x + 16;
               cardY += 135;
            }
         }
      }

      this.contentHeight = cardY - y + 135;
      if (cardX == x + 16 && cardY == y + 72) {
         NanoVGHelper.INSTANCE
            .drawTextLeftTop(
               context,
               "Looks like there is nothing here. Try another category?",
               x + 16,
               y + 72,
               -1711276033,
               14.0F,
               Fonts.defaultFont
            );
      }
   }

   public static Category getCategoryByIndex(int categoryIndex) {
      return switch (categoryIndex) {
         case 1 -> Category.Combat;
         case 2 -> Category.Misc;
         case 3 -> Category.Movement;
         case 4 -> Category.Player;
         case 5 -> Category.Render;
         case 6 -> Category.World;
         default -> Category.Client;
      };
   }

   @Override
   public int renderHeader(long context, int x, int y, RenderContext renderContext) {
      return 0;
   }

   public ModuleCategoryPage(int categoryIndex) {
      super(getCategoryByIndex(categoryIndex).name());
      this.refreshModules();
      this.categoryIndex = categoryIndex;
   }

   public void refreshModules() {
      this.moduleCards.clear();

      for (ModuleDescriptor module : ConfigReloadScheduler.trackedModules) {
         boolean enabled = module.configurable == null || module.configurable.isEnabled();
         boolean favorite = ConfigProfile.favoriteModuleNames.contains(module.name);
         ModuleCard moduleCard = new ModuleCard(module, enabled, false, favorite, this);
         module.configurable.addEnabledListener(moduleCard::setSelected);
         this.moduleCards.add(moduleCard);
      }
   }

   public boolean matchesCategory(ModuleCard moduleCard) {
      return this.categoryIndex >= 0 && this.categoryIndex <= 6
         && moduleCard.getModule().category == getCategoryByIndex(this.categoryIndex);
   }

   @Override
   public int getContentHeight() {
      return this.contentHeight;
   }

   @Override
   public boolean showInNavigation() {
      return true;
   }
}
