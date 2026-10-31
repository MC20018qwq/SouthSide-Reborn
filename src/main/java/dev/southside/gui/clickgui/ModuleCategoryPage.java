package dev.southside.gui.clickgui;

import dev.southside.config.ConfigProfile;
import java.util.function.Consumer;
import dev.southside.config.ConfigReloadScheduler;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.module.Category;
import dev.southside.module.ModuleDescriptor;
import dev.southside.util.search.FuzzySearch;
import java.util.ArrayList;

public class ModuleCategoryPage extends GuiPage {
   public final ArrayList<ModuleCard> moduleCards = new ArrayList<>();
   public int contentHeight;
   public int categoryIndex;

   @Override
   public void renderPage(long l, int n, int n2, RenderContext renderContext) {
      String str;
      if (ClickGuiScreen.instance == null) {
         str = "";
      } else {
         str = ClickGuiScreen.instance.getSearchText().toLowerCase().trim();
      }

      String str2 = str;
      int n3 = n + 16;
      int n4 = n2 + 16;

      for (ModuleCard moduleCard : new ArrayList<>(this.moduleCards)) {
         if (this.matchesCategory(moduleCard)) {
            if (!str2.isEmpty()) {
               long l2 = 105222901458716L;
               String str3 = moduleCard.getModule().name;
               if (!FuzzySearch.if_(str3, str2)) {
                  continue;
               }
            }

            if ((float)(n4 + 135) >= (float)n2 - this.animatedScroll && (float)n4 <= (float)(n2 + 728) - this.animatedScroll) {
               moduleCard.draw(l, 4616839855180L, (float)n3, (float)n4, renderContext);
            }

            n3 += 260;
            if (n3 > n + 796) {
               n3 = n + 16;
               n4 += 135;
            }
         }
      }

      this.contentHeight = n4 - n2 + 135;
      if (n3 == n + 16 && n4 == n2 + 72) {
         NanoVGRenderer.instance
            .drawTextLeftTop(
               l,
               "Looks like there is nothing here. Try another category?",
               (float)(n + 16),
               (float)(n2 + 72),
               -1711276033,
               14.0F,
               FontRegistry.defaultFont
            );
      }
   }

   public static Category getCategoryByIndex(int n) {
      return switch (n) {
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
   public int renderHeader(long l, int n, int n2, RenderContext renderContext) {
      return 0;
   }

   public ModuleCategoryPage(int n) {
      super(9454, 'ꎲ', getCategoryByIndex(n).name(), 61237);
      this.refreshModules();
      this.categoryIndex = n;
   }

   public void refreshModules() {
      this.moduleCards.clear();

      for (ModuleDescriptor moduleDescriptor : ConfigReloadScheduler.trackedModules) {
         ModuleDescriptor moduleDescriptor2;
         boolean flag;
         label21: {
            ModuleDescriptor moduleDescriptor3;
            if (moduleDescriptor.configurable == null) {
               moduleDescriptor3 = moduleDescriptor;
            } else {
               if (!moduleDescriptor.configurable.isEnabled()) {
                  flag = false;
                  moduleDescriptor2 = moduleDescriptor;
                  break label21;
               }

               moduleDescriptor3 = moduleDescriptor;
            }

            flag = true;
            moduleDescriptor2 = moduleDescriptor3;
         }

         boolean flag2 = ConfigProfile.favoriteModuleNames.contains(moduleDescriptor.name);
         boolean flag3 = false;
         ModuleCard moduleCard = new ModuleCard(moduleDescriptor2, flag, flag3, flag2, this);
         moduleDescriptor.configurable.addEnabledListener((Consumer<Boolean>)moduleCard::setSelected);
         this.moduleCards.add(moduleCard);
      }
   }

   public boolean matchesCategory(ModuleCard moduleCard) {
      boolean flag;
      if ((this.categoryIndex != 0 || moduleCard.getModule().category != Category.Client)
         && (this.categoryIndex != 1 || moduleCard.getModule().category != Category.Combat)
         && (this.categoryIndex != 2 || moduleCard.getModule().category != Category.Misc)
         && (this.categoryIndex != 3 || moduleCard.getModule().category != Category.Movement)
         && (this.categoryIndex != 4 || moduleCard.getModule().category != Category.Player)
         && (this.categoryIndex != 5 || moduleCard.getModule().category != Category.Render)
         && (this.categoryIndex != 6 || moduleCard.getModule().category != Category.World)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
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
