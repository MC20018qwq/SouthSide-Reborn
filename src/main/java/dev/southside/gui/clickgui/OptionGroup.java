package dev.southside.gui.clickgui;

import dev.southside.config.Option;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.search.FuzzySearch;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OptionGroup {
   public final String title;
   public ArrayList<Option> options = new ArrayList<>();
   public ArrayList<ObjectSettingEntry> topEntries = new ArrayList<>();
   public ArrayList<ObjectSettingEntry> bottomEntries = new ArrayList<>();
   public List<Option> visibleOptions = new ArrayList<>();
   public int contentHeight;
   public final String subcategoryName;

   public static boolean matchesEntryByDescription(boolean flag, String str, ObjectSettingEntry objectSettingEntry) {
      if (!objectSettingEntry.isHidden()) {
         if (flag) {
            return true;
         }

         long l = 105222901458716L;
         String description = objectSettingEntry.description;
         if (FuzzySearch.if_(description, str)) {
            return true;
         }

         l = 105222901458716L;
         String description2 = objectSettingEntry.description;
         if (FuzzySearch.if_(description2, str)) {
            return true;
         }
      }

      return false;
   }

   public int renderOptions(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      String str;
      if (ClickGuiScreen.instance == null) {
         str = "";
      } else {
         str = ClickGuiScreen.instance.getSearchText().toLowerCase().trim();
      }

      String str2;
      boolean flag;
      label98: {
         str2 = str;
         if (!str2.equals("")) {
            long l2 = 105222901458716L;
            String subcategoryName = this.subcategoryName;
            if (!FuzzySearch.if_(subcategoryName, str2)) {
               l2 = 105222901458716L;
               String title = this.title;
               if (!FuzzySearch.if_(title, str2)) {
                  flag = false;
                  break label98;
               }
            }
         }

         flag = true;
      }

      boolean flag2 = flag;
      this.visibleOptions = this.options.stream().filter(var2 -> matchesOptionBySearch(flag2, str2, var2)).collect(Collectors.toList());
      List<ObjectSettingEntry> objectSettingEntries = this.topEntries
         .stream()
         .filter(var2 -> matchesEntryByDescription(flag2, str2, var2))
         .collect(Collectors.toList());
      List<ObjectSettingEntry> objectSettingEntries2 = this.bottomEntries
         .stream()
         .filter(var2 -> matchesEntryBySearch(flag2, str2, var2))
         .collect(Collectors.toList());
      if (this.visibleOptions.size() == 0 && objectSettingEntries.size() == 0 && objectSettingEntries2.size() == 0) {
         return 0;
      } else {
         int n3 = n2;
         if (!this.title.equals("")) {
            instance.drawTextLeftTop(l, this.title, (float)n, (float)(n2 + 12), -436207617, 24.0F, FontRegistry.defaultFont);
            n3 = n2 + 36;
         }

         for (ObjectSettingEntry objectSettingEntry : objectSettingEntries) {
            objectSettingEntry.renderWidget(l, n, n3, renderContext);
            n3 += objectSettingEntry.getHeight() + 16;
         }

         if (this.visibleOptions.size() > 0) {
            int n4 = 16;

            for (int i = 0; i < this.visibleOptions.size(); i++) {
               Option option = this.visibleOptions.get(i);
               if (i + 1 < this.visibleOptions.size()) {
                  Option option2 = this.visibleOptions.get(i + 1);
                  if (option.layoutColumn == 1 && option2.layoutColumn == 1) {
                     n4 += Math.max(option.getHeight(), option2.getHeight()) + 16;
                     i++;
                     continue;
                  }
               }

               n4 += option.getHeight() + 16;
            }

            instance.drawRoundedRect(l, (float)(n - 16), (float)n3, 1024.0F, 51467338689617L, (float)n4, -15921649, 20.0F);
            n3 += 16;
         }

         this.contentHeight = n3;
         if (this.visibleOptions.size() > 0) {
            for (int j = 0; j < this.visibleOptions.size(); j++) {
               Option option3 = this.visibleOptions.get(j);
               option3.renderWidget(l, n, n3, renderContext);
               if (j + 1 < this.visibleOptions.size()) {
                  Option option4 = this.visibleOptions.get(j + 1);
                  if (option3.layoutColumn == 1 && option4.layoutColumn == 1) {
                     option4.renderWidget(l, n + 512, n3, renderContext);
                     n3 += Math.max(option3.getHeight(), option4.getHeight()) + 16;
                     j++;
                     continue;
                  }
               }

               n3 += option3.getHeight() + 16;
            }

            n3 += 16;
         }

         for (ObjectSettingEntry objectSettingEntry2 : objectSettingEntries2) {
            objectSettingEntry2.renderWidget(l, n, n3, renderContext);
            n3 += objectSettingEntry2.getHeight() + 16;
         }

         return n3 - n2;
      }
   }

   public void updateVisibleEntryBounds(long l, int n, RenderContext renderContext) {
      for (int i = 0; i < this.visibleOptions.size(); i++) {
         Option option = this.visibleOptions.get(i);
         option.renderOverlay(l, n, this.contentHeight, renderContext);
         if (i + 1 < this.visibleOptions.size()) {
            Option option2 = this.visibleOptions.get(i + 1);
            if (option.layoutColumn == 1 && option2.layoutColumn == 1) {
               int n2 = n + 512;
               long l2 = 80814858762160L;
               int contentHeight = this.contentHeight;
               int n3 = n2;
               option2.renderOverlay(l, n3, contentHeight, renderContext);
               this.contentHeight = this.contentHeight + Math.max(option.getHeight(), option2.getHeight()) + 16;
               i++;
               continue;
            }
         }

         this.contentHeight = this.contentHeight + option.getHeight() + 16;
      }
   }

   public OptionGroup(String str, String str2) {
      this.title = str;
      this.subcategoryName = str2;
   }

   public static boolean matchesOptionBySearch(boolean flag, String str, Option option) {
      if (!option.isHidden()) {
         if (flag) {
            return true;
         }

         long l = 105222901458716L;
         String displayName = option.displayName;
         if (FuzzySearch.if_(displayName, str)) {
            return true;
         }
      }

      return false;
   }

   public String getTitle() {
      return this.title;
   }

   public static boolean matchesEntryBySearch(boolean flag, String str, ObjectSettingEntry objectSettingEntry) {
      if (!objectSettingEntry.isHidden()) {
         if (flag) {
            return true;
         }

         long l = 105222901458716L;
         String description = objectSettingEntry.description;
         if (FuzzySearch.if_(description, str)) {
            return true;
         }

         l = 105222901458716L;
         String description2 = objectSettingEntry.description;
         if (FuzzySearch.if_(description2, str)) {
            return true;
         }
      }

      return false;
   }
}
