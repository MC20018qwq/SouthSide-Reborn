package cc.polyfrost.oneconfig.config.elements;

import cc.polyfrost.oneconfig.gui.elements.config.ConfigPageButton;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.gui.clickgui.ClickGuiScreen;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.utils.search.FuzzySearch;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OptionSubcategory {
   private final String name;
   private final String categoryName;
   public ArrayList<BasicOption> options = new ArrayList<>();
   public ArrayList<ConfigPageButton> topButtons = new ArrayList<>();
   public ArrayList<ConfigPageButton> bottomButtons = new ArrayList<>();
   private List<BasicOption> filteredOptions = new ArrayList<>();
   private int overlayCursorY;

   public OptionSubcategory(String name, String categoryName) {
      this.name = name;
      this.categoryName = categoryName;
   }

   public String getName() {
      return this.name;
   }

   public int renderOptions(long context, int x, int y, RenderContext input) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      String query = ClickGuiScreen.instance == null ? "" : ClickGuiScreen.instance.getSearchText().toLowerCase().trim();
      boolean includeWholeGroup = query.isEmpty()
         || FuzzySearch.matches(this.categoryName, query)
         || FuzzySearch.matches(this.name, query);
      this.filteredOptions = this.options.stream()
         .filter(option -> !option.isHidden() && (includeWholeGroup || FuzzySearch.matches(option.displayName, query)))
         .collect(Collectors.toList());
      List<ConfigPageButton> visibleTop = this.topButtons.stream()
         .filter(button -> matchesPageButton(includeWholeGroup, query, button))
         .collect(Collectors.toList());
      List<ConfigPageButton> visibleBottom = this.bottomButtons.stream()
         .filter(button -> matchesPageButton(includeWholeGroup, query, button))
         .collect(Collectors.toList());
      if (this.filteredOptions.isEmpty() && visibleTop.isEmpty() && visibleBottom.isEmpty()) {
         return 0;
      }

      int cursorY = y;
      if (!this.name.isEmpty()) {
         renderer.drawTextLeftTop(context, this.name, (float)x, (float)(y + 12), Colors.WHITE_90, 24.0F, Fonts.defaultFont);
         cursorY = y + 36;
      }
      for (ConfigPageButton button : visibleTop) {
         button.renderWidget(context, x, cursorY, input);
         cursorY += button.getHeight() + 16;
      }
      if (!this.filteredOptions.isEmpty()) {
         int height = this.measureOptionsHeight();
         renderer.drawRoundedRect(context, (float)(x - 16), (float)cursorY, 1024.0F, (float)height, Colors.GRAY_900, 20.0F);
         cursorY += 16;
      }

      this.overlayCursorY = cursorY;
      if (!this.filteredOptions.isEmpty()) {
         for (int index = 0; index < this.filteredOptions.size(); index++) {
            BasicOption option = this.filteredOptions.get(index);
            option.renderWidget(context, x, cursorY, input);
            if (index + 1 < this.filteredOptions.size()) {
               BasicOption next = this.filteredOptions.get(index + 1);
               if (option.layoutColumn == 1 && next.layoutColumn == 1) {
                  next.renderWidget(context, x + 512, cursorY, input);
                  cursorY += Math.max(option.getHeight(), next.getHeight()) + 16;
                  index++;
                  continue;
               }
            }
            cursorY += option.getHeight() + 16;
         }
         cursorY += 16;
      }
      for (ConfigPageButton button : visibleBottom) {
         button.renderWidget(context, x, cursorY, input);
         cursorY += button.getHeight() + 16;
      }
      return cursorY - y;
   }

   private int measureOptionsHeight() {
      int height = 16;
      for (int index = 0; index < this.filteredOptions.size(); index++) {
         BasicOption option = this.filteredOptions.get(index);
         if (index + 1 < this.filteredOptions.size()) {
            BasicOption next = this.filteredOptions.get(index + 1);
            if (option.layoutColumn == 1 && next.layoutColumn == 1) {
               height += Math.max(option.getHeight(), next.getHeight()) + 16;
               index++;
               continue;
            }
         }
         height += option.getHeight() + 16;
      }
      return height;
   }

   public void renderOptionOverlays(long context, int x, RenderContext input) {
      for (int index = 0; index < this.filteredOptions.size(); index++) {
         BasicOption option = this.filteredOptions.get(index);
         option.renderOverlay(context, x, this.overlayCursorY, input);
         if (index + 1 < this.filteredOptions.size()) {
            BasicOption next = this.filteredOptions.get(index + 1);
            if (option.layoutColumn == 1 && next.layoutColumn == 1) {
               next.renderOverlay(context, x + 512, this.overlayCursorY, input);
               this.overlayCursorY += Math.max(option.getHeight(), next.getHeight()) + 16;
               index++;
               continue;
            }
         }
         this.overlayCursorY += option.getHeight() + 16;
      }
   }

   private static boolean matchesPageButton(boolean includeWholeGroup, String query, ConfigPageButton button) {
      return !button.isHidden()
         && (includeWholeGroup || FuzzySearch.matches(button.displayName, query) || FuzzySearch.matches(button.description, query));
   }
}
