package dev.southside.gui.clickgui;

import dev.southside.config.ModuleSettings;
import dev.southside.config.Option;
import dev.southside.config.OptionGroupList;
import dev.southside.data.ColorPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.search.FuzzySearch;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;

public class CategoryPage extends GuiPage {
   public final ModuleSettings category;
   public final List<IconButton> subcategoryTabs = new ArrayList<>();
   public String selectedSubcategory;
   public int contentHeight = 724;
   public final boolean visibleInNavigation;
   public int tabRowOffset = 0;
   public final ArrayList<OptionGroup> optionGroups = new ArrayList<>();

   public void selectSubcategory(String str) {
      this.biv$p(str);
   }

   @Override
   public int getContentHeight() {
      return this.contentHeight;
   }

   public String getSelectedSubcategory() {
      return this.selectedSubcategory;
   }

   public List<OptionGroup> biv() {
      if (ClickGuiScreen.instance.getSearchText().isEmpty()) {
         return this.category.groups.isEmpty() ? this.optionGroups : this.category.groups.get(this.selectedSubcategory).groups;
      } else {
         ArrayList<OptionGroup> optionGroups = new ArrayList<>();

         for (Entry entry : this.category.groups.entrySet()) {
            if (FuzzySearch.if_((String)entry.getKey(), ClickGuiScreen.instance.getSearchText())) {
               optionGroups.addAll(((OptionGroupList)entry.getValue()).groups);
            } else {
               for (OptionGroup optionGroup : ((OptionGroupList)entry.getValue()).groups) {
                  String title = optionGroup.getTitle();
                  long l = 24921869800387L;
                  String searchText = ClickGuiScreen.instance.getSearchText();
                  String str = title;
                  if (FuzzySearch.if_(str, searchText)) {
                     optionGroups.add(optionGroup);
                  } else {
                     for (Option option : optionGroup.options) {
                        title = option.displayName;
                        l = 24921869800387L;
                        String searchText2 = ClickGuiScreen.instance.getSearchText();
                        String str2 = title;
                        if (FuzzySearch.if_(str2, searchText2)) {
                           optionGroups.add(optionGroup);
                           break;
                        }
                     }
                  }
               }
            }
         }

         return optionGroups;
      }
   }

   public void biv$p(String str) {
      if (this.category.groups.containsKey(str)) {
         this.selectedSubcategory = str;

         for (IconButton iconButton : this.subcategoryTabs) {
            if (!iconButton.getText().equals(str)) {
               iconButton.setSelected(false);
               this.scrollOffset = 0.0F;
               this.scrollAnimation = null;
            }
         }

         ClickGuiScreen.instance.closeAndGetColor();
      }
   }

   @Override
   public void onMouseReleased(double d, double d2, int n) {
      if (!this.category.groups.isEmpty()) {
         for (OptionGroup optionGroup : this.biv()) {
            for (Option option : optionGroup.options) {
               option.onMouseDragged(d, d2, n);
            }
         }
      }
   }

   public CategoryPage(ModuleSettings moduleSettings) {
      this(61220794762260L, moduleSettings, false);
   }

   @Override
   public void renderPage(long l, int n, int n2, RenderContext renderContext) {
      if (this.category.groups.size() != 0) {
         ScissorStack instance = ScissorStack.instance;
         int n3;
         byte b;
         if (this.category.groups.size() != 1) {
            b = 64;
            n3 = n2;
         } else {
            b = 16;
            n3 = n2;
         }

         int tabRowOffset = n3 + b + this.tabRowOffset;
         List<OptionGroup> optionGroups = this.biv();

         for (OptionGroup optionGroup : optionGroups) {
            tabRowOffset += optionGroup.renderOptions(l, n + 30, tabRowOffset, renderContext);
         }

         instance.push();
         instance.reset(l);

         for (OptionGroup optionGroup2 : optionGroups) {
            optionGroup2.updateVisibleEntryBounds(l, n + 30, renderContext);
         }

         instance.pop(l);
         this.contentHeight = tabRowOffset - n2;
      }
   }

   @Override
   public void onKeyPressed(int n) {
      if (!this.category.groups.isEmpty()) {
         for (OptionGroup optionGroup : this.biv()) {
            for (Option option : optionGroup.options) {
               option.onKeyPressed(n);
            }
         }
      }
   }

   @Override
   public int renderHeader(long l, int n, int n2, RenderContext renderContext) {
      this.tabRowOffset = 0;
      if (this.subcategoryTabs.size() <= 1) {
         return 0;
      } else {
         int n3 = n + 16;
         byte b = 0;
         boolean flag;
         if (!ClickGuiScreen.instance.getSearchText().trim().isEmpty()) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag2 = flag;

         for (IconButton iconButton : this.subcategoryTabs) {
            if (iconButton.getWidth() == 0) {
               iconButton.setWidth(
                  (int)(Math.ceil((double)(NanoVGRenderer.instance.getTextWidth(l, iconButton.getText(), 12.0F, FontRegistry.defaultFont) / 8.0F)) * 8.0 + 16.0)
               );
            }

            if (n3 + iconButton.getWidth() >= n + 1024 - 16) {
               n3 = n + 16;
               b += 48;
               this.tabRowOffset += 48;
            }

            if (flag2) {
               String text = iconButton.getText();
               long l2 = 105222901458716L;
               String searchText = ClickGuiScreen.instance.getSearchText();
               String str = text;
               boolean flag3 = FuzzySearch.if_(str, searchText);
               boolean selected = iconButton.isSelected();
               iconButton.setSelected(flag3);
               iconButton.draw(l, 4616839855180L, (float)n3, (float)(n2 + 16 + b), renderContext);
               n3 += iconButton.getWidth() + 16;
               iconButton.setSelected(selected);
            } else {
               iconButton.draw(l, 4616839855180L, (float)n3, (float)(n2 + 16 + b), renderContext);
               n3 += iconButton.getWidth() + 16;
            }
         }

         return 60 + b;
      }
   }

   @Override
   public void onMouseClicked(double d, double d2, int n) {
      if (!this.category.groups.isEmpty()) {
         for (OptionGroup optionGroup : this.biv()) {
            for (Option option : optionGroup.options) {
               option.onMouseReleased(d, d2, n);
            }
         }
      }
   }

   @Override
   public void onCharTyped(int n) {
      if (!this.category.groups.isEmpty()) {
         for (OptionGroup optionGroup : this.biv()) {
            for (Option option : optionGroup.options) {
               option.onCharTyped(n);
            }
         }
      }
   }

   @Override
   public void resetScroll() {
      this.category.owner.configurable.save();
      ClickGuiScreen.instance.closeAndGetColor();

      for (OptionGroup optionGroup : this.biv()) {
         for (Option option : optionGroup.options) {
            option.onFocusLost();
         }
      }
   }

   public ModuleSettings getCategory() {
      return this.category;
   }

   @Override
   public boolean showInNavigation() {
      return this.visibleInNavigation;
   }

   public CategoryPage(long l, ModuleSettings moduleSettings, boolean flag) {
      super(9454, 'ꎲ', moduleSettings.name, 61237);
      this.category = moduleSettings;
      this.visibleInNavigation = flag;
      if (moduleSettings.groups.size() != 0) {
         Iterator<String> stringIterator = moduleSettings.groups.keySet().iterator();
         if (stringIterator.hasNext()) {
            String str = stringIterator.next();
            this.selectedSubcategory = str;
         }

         if (moduleSettings.groups.size() >= 2) {
            for (String str2 : moduleSettings.groups.keySet()) {
               IconButton iconButton = new IconButton(0, 32, str2, ColorPalette.secondary);
               iconButton.setClickAction(() -> this.selectSubcategory(str2));
               iconButton.setActive(true);
               if (str2.equals(this.selectedSubcategory)) {
                  iconButton.setSelected(true);
               }

               this.subcategoryTabs.add(iconButton);
            }
         }
      }
   }
}
