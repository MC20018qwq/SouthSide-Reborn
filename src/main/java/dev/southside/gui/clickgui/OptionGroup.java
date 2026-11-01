package dev.southside.gui.clickgui;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.search.FuzzySearch;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OptionGroup {
   public final String title;
   public ArrayList<BasicOption> options = new ArrayList<>();
   public ArrayList<ObjectSettingEntry> topEntries = new ArrayList<>();
   public ArrayList<ObjectSettingEntry> bottomEntries = new ArrayList<>();
   public List<BasicOption> visibleOptions = new ArrayList<>();
   public int overlayCursorY;
   public final String subcategoryName;

   public static boolean matchesEntryByDescription(boolean groupMatches, String query, ObjectSettingEntry entry) {
      if (!entry.isHidden()) {
         if (groupMatches) {
            return true;
         }

         String displayName = entry.displayName;
         if (FuzzySearch.matches(displayName, query)) {
            return true;
         }

         String description = entry.description;
         if (FuzzySearch.matches(description, query)) {
            return true;
         }
      }

      return false;
   }

   public int renderOptions(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      String searchText = ClickGuiScreen.instance == null ? "" : ClickGuiScreen.instance.getSearchText().toLowerCase().trim();

      String query;
      boolean groupMatches;
      checkGroupSearch: {
         query = searchText;
         if (!query.equals("")) {
            String groupSubcategory = this.subcategoryName;
            if (!FuzzySearch.matches(groupSubcategory, query)) {
               String groupTitle = this.title;
               if (!FuzzySearch.matches(groupTitle, query)) {
                  groupMatches = false;
                  break checkGroupSearch;
               }
            }
         }

         groupMatches = true;
      }

      boolean includeWholeGroup = groupMatches;
      this.visibleOptions = this.options.stream().filter(candidate -> matchesOptionBySearch(includeWholeGroup, query, candidate)).collect(Collectors.toList());
      List<ObjectSettingEntry> visibleTopEntries = this.topEntries
         .stream()
         .filter(candidate -> matchesEntryByDescription(includeWholeGroup, query, candidate))
         .collect(Collectors.toList());
      List<ObjectSettingEntry> visibleBottomEntries = this.bottomEntries
         .stream()
         .filter(candidate -> matchesEntryBySearch(includeWholeGroup, query, candidate))
         .collect(Collectors.toList());
      if (this.visibleOptions.size() == 0 && visibleTopEntries.size() == 0 && visibleBottomEntries.size() == 0) {
         return 0;
      } else {
         int cursorY = y;
         if (!this.title.equals("")) {
            renderer.drawTextLeftTop(nvgContext, this.title, (float)x, (float)(y + 12), -436207617, 24.0F, FontRegistry.defaultFont);
            cursorY = y + 36;
         }

         for (ObjectSettingEntry topEntry : visibleTopEntries) {
            topEntry.renderWidget(nvgContext, x, cursorY, renderContext);
            cursorY += topEntry.getHeight() + 16;
         }

         if (this.visibleOptions.size() > 0) {
            int optionsHeight = 16;

            for (int measureIndex = 0; measureIndex < this.visibleOptions.size(); measureIndex++) {
               BasicOption measuredOption = this.visibleOptions.get(measureIndex);
               if (measureIndex + 1 < this.visibleOptions.size()) {
                  BasicOption measuredNextOption = this.visibleOptions.get(measureIndex + 1);
                  if (measuredOption.layoutColumn == 1 && measuredNextOption.layoutColumn == 1) {
                     optionsHeight += Math.max(measuredOption.getHeight(), measuredNextOption.getHeight()) + 16;
                     measureIndex++;
                     continue;
                  }
               }

               optionsHeight += measuredOption.getHeight() + 16;
            }

            renderer.drawRoundedRect(nvgContext, (float)(x - 16), (float)cursorY, 1024.0F, (float)optionsHeight, -15921649, 20.0F);
            cursorY += 16;
         }

         this.overlayCursorY = cursorY;
         if (this.visibleOptions.size() > 0) {
            for (int optionIndex = 0; optionIndex < this.visibleOptions.size(); optionIndex++) {
               BasicOption currentOption = this.visibleOptions.get(optionIndex);
               currentOption.renderWidget(nvgContext, x, cursorY, renderContext);
               if (optionIndex + 1 < this.visibleOptions.size()) {
                  BasicOption nextOption = this.visibleOptions.get(optionIndex + 1);
                  if (currentOption.layoutColumn == 1 && nextOption.layoutColumn == 1) {
                     nextOption.renderWidget(nvgContext, x + 512, cursorY, renderContext);
                     cursorY += Math.max(currentOption.getHeight(), nextOption.getHeight()) + 16;
                     optionIndex++;
                     continue;
                  }
               }

               cursorY += currentOption.getHeight() + 16;
            }

            cursorY += 16;
         }

         for (ObjectSettingEntry bottomEntry : visibleBottomEntries) {
            bottomEntry.renderWidget(nvgContext, x, cursorY, renderContext);
            cursorY += bottomEntry.getHeight() + 16;
         }

         return cursorY - y;
      }
   }

   public void renderOptionOverlays(long nvgContext, int x, RenderContext renderContext) {
      for (int optionIndex = 0; optionIndex < this.visibleOptions.size(); optionIndex++) {
         BasicOption currentOption = this.visibleOptions.get(optionIndex);
         currentOption.renderOverlay(nvgContext, x, this.overlayCursorY, renderContext);
         if (optionIndex + 1 < this.visibleOptions.size()) {
            BasicOption nextOption = this.visibleOptions.get(optionIndex + 1);
            if (currentOption.layoutColumn == 1 && nextOption.layoutColumn == 1) {
               int rightColumnX = x + 512;
               int rowY = this.overlayCursorY;
               int overlayX = rightColumnX;
               nextOption.renderOverlay(nvgContext, overlayX, rowY, renderContext);
               this.overlayCursorY = this.overlayCursorY + Math.max(currentOption.getHeight(), nextOption.getHeight()) + 16;
               optionIndex++;
               continue;
            }
         }

         this.overlayCursorY = this.overlayCursorY + currentOption.getHeight() + 16;
      }
   }

   public OptionGroup(String title, String subcategoryName) {
      this.title = title;
      this.subcategoryName = subcategoryName;
   }

   public static boolean matchesOptionBySearch(boolean groupMatches, String query, BasicOption option) {
      if (!option.isHidden()) {
         if (groupMatches) {
            return true;
         }

         String displayName = option.displayName;
         if (FuzzySearch.matches(displayName, query)) {
            return true;
         }
      }

      return false;
   }

   public String getTitle() {
      return this.title;
   }

   public static boolean matchesEntryBySearch(boolean groupMatches, String query, ObjectSettingEntry entry) {
      if (!entry.isHidden()) {
         if (groupMatches) {
            return true;
         }

         String displayName = entry.displayName;
         if (FuzzySearch.matches(displayName, query)) {
            return true;
         }

         String description = entry.description;
         if (FuzzySearch.matches(description, query)) {
            return true;
         }
      }

      return false;
   }
}
