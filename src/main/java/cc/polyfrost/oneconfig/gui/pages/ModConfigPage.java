package cc.polyfrost.oneconfig.gui.pages;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.config.elements.OptionCategory;
import cc.polyfrost.oneconfig.config.elements.OptionPage;
import cc.polyfrost.oneconfig.config.elements.OptionSubcategory;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.clickgui.GuiPage;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import dev.southside.utils.search.FuzzySearch;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ModConfigPage extends GuiPage {
   private final OptionPage page;
   private final List<IconButton> categoryTabs = new ArrayList<>();
   private String selectedCategory;
   private int contentHeight = 724;
   private final boolean visibleInNavigation;
   private int tabRowOffset;

   public ModConfigPage(OptionPage page) {
      this(page, false);
   }

   public ModConfigPage(OptionPage page, boolean visibleInNavigation) {
      super(page.name);
      this.page = page;
      this.visibleInNavigation = visibleInNavigation;
      if (page.categories.isEmpty()) {
         return;
      }
      this.selectedCategory = page.categories.keySet().iterator().next();
      if (page.categories.size() < 2) {
         return;
      }
      for (String category : page.categories.keySet()) {
         IconButton button = new IconButton(0, 32, category, ColorPalette.SECONDARY);
         button.setClickAction(() -> this.switchCategory(category));
         button.setHighlightSelection(true);
         if (category.equals(this.selectedCategory)) {
            button.setSelected(true);
         }
         this.categoryTabs.add(button);
      }
   }

   public OptionPage getPage() {
      return this.page;
   }

   public String getSelectedCategory() {
      return this.selectedCategory;
   }

   @Override
   public int getContentHeight() {
      return this.contentHeight;
   }

   @Override
   public boolean showInNavigation() {
      return this.visibleInNavigation;
   }

   private void switchCategory(String category) {
      if (this.page.categories.containsKey(category)) {
         this.selectedCategory = category;
         for (IconButton button : this.categoryTabs) {
            if (!button.getText().equals(category)) {
               button.setSelected(false);
               this.scrollOffset = 0.0F;
               this.scrollAnimation = null;
            }
         }
         ClickGuiScreen.instance.closeAndGetColor();
      }
   }

   private List<OptionSubcategory> getSubcategories() {
      String query = ClickGuiScreen.instance.getSearchText();
      if (query.isEmpty()) {
         return this.page.categories.isEmpty() ? List.of() : this.page.categories.get(this.selectedCategory).subcategories;
      }

      List<OptionSubcategory> matches = new ArrayList<>();
      for (Map.Entry<String, OptionCategory> entry : this.page.categories.entrySet()) {
         if (FuzzySearch.matches(entry.getKey(), query)) {
            matches.addAll(entry.getValue().subcategories);
            continue;
         }
         for (OptionSubcategory subcategory : entry.getValue().subcategories) {
            if (FuzzySearch.matches(subcategory.getName(), query)) {
               matches.add(subcategory);
            } else {
               for (BasicOption option : subcategory.options) {
                  if (FuzzySearch.matches(option.displayName, query)) {
                     matches.add(subcategory);
                     break;
                  }
               }
            }
         }
      }
      return matches;
   }

   @Override
   public void renderPage(long context, int x, int y, RenderContext input) {
      if (this.page.categories.isEmpty()) {
         return;
      }
      ScissorHelper scissors = ScissorHelper.INSTANCE;
      int cursorY = y + (this.page.categories.size() != 1 ? 64 : 16) + this.tabRowOffset;
      List<OptionSubcategory> subcategories = this.getSubcategories();
      for (OptionSubcategory subcategory : subcategories) {
         cursorY += subcategory.renderOptions(context, x + 30, cursorY, input);
      }
      scissors.push();
      scissors.reset(context);
      for (OptionSubcategory subcategory : subcategories) {
         subcategory.renderOptionOverlays(context, x + 30, input);
      }
      scissors.pop(context);
      this.contentHeight = cursorY - y;
   }

   @Override
   public int renderHeader(long context, int x, int y, RenderContext input) {
      this.tabRowOffset = 0;
      if (this.categoryTabs.size() <= 1) {
         return 0;
      }
      int buttonX = x + 16;
      int additionalHeight = 0;
      boolean searching = !ClickGuiScreen.instance.getSearchText().trim().isEmpty();
      for (IconButton button : this.categoryTabs) {
         if (button.getWidth() == 0) {
            button.setWidth(
               (int)(Math.ceil((double)(NanoVGHelper.INSTANCE.getTextWidth(context, button.getText(), 12.0F, Fonts.defaultFont) / 8.0F)) * 8.0 + 16.0)
            );
         }
         if (buttonX + button.getWidth() >= x + 1024 - 16) {
            buttonX = x + 16;
            additionalHeight += 48;
            this.tabRowOffset += 48;
         }
         if (searching) {
            boolean match = FuzzySearch.matches(button.getText(), ClickGuiScreen.instance.getSearchText());
            boolean selected = button.isSelected();
            button.setSelected(match);
            button.draw(context, (float)buttonX, (float)(y + 16 + additionalHeight), input);
            buttonX += button.getWidth() + 16;
            button.setSelected(selected);
         } else {
            button.draw(context, (float)buttonX, (float)(y + 16 + additionalHeight), input);
            buttonX += button.getWidth() + 16;
         }
      }
      return 60 + additionalHeight;
   }

   private void forEachOption(Consumer<BasicOption> action) {
      if (!this.page.categories.isEmpty()) {
         for (OptionSubcategory subcategory : this.getSubcategories()) {
            for (BasicOption option : subcategory.options) {
               action.accept(option);
            }
         }
      }
   }

   @Override
   public void onMouseClicked(double mouseX, double mouseY, int button) {
      this.forEachOption(option -> option.onMouseClicked(mouseX, mouseY, button));
   }

   @Override
   public void onMouseReleased(double mouseX, double mouseY, int button) {
      this.forEachOption(option -> option.onMouseReleased(mouseX, mouseY, button));
   }

   @Override
   public void onKeyPressed(int keyCode) {
      this.forEachOption(option -> option.onKeyPressed(keyCode));
   }

   @Override
   public void onCharTyped(int character) {
      this.forEachOption(option -> option.onCharTyped(character));
   }

   @Override
   public void resetScroll() {
      this.page.owner.configurable.save();
      ClickGuiScreen.instance.closeAndGetColor();
      for (OptionSubcategory subcategory : this.getSubcategories()) {
         for (BasicOption option : subcategory.options) {
            option.onFocusLost();
         }
      }
   }
}
