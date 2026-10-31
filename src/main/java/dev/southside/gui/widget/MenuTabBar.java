package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutExpoAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.page.AbstractMenuPage;
import dev.southside.gui.page.AccountListPage;
import dev.southside.gui.page.FreeCookiePage;
import dev.southside.gui.page.InterceptorsPage;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuTabBar {
   public final List<MenuTab> tabs = new MenuTabBar.MenuTabList();
   public int selectedIndex = 0;
   public Animation slideAnim = null;
   public Animation highlightAnim = null;
   public int panelY;
   public int cursorY;
   public static Map cipherCache;

   public MenuTabBar() {
      this.tabs.get(0).setPage(new AccountListPage());
      this.tabs.get(1).setPage(new InterceptorsPage());
      this.tabs.get(2).setPage(new FreeCookiePage());
      this.setSelectedTab(40326739342625L, this.tabs.get(0), true);
   }

   public int advanceCursorY(int n) {
      this.cursorY = n + 36;
      return this.cursorY;
   }

   public void renderTabs(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.panelY = n2;

      for (MenuTab menuTab : this.tabs) {
         if (menuTab.wasClicked()) {
            this.setSelectedTab(40326739342625L, menuTab, false);
            break;
         }
      }

      if (this.slideAnim != null) {
         float f = (float)(n + 16);
         float f2 = (float)n2 + this.slideAnim.getCurrentValue() - (this.highlightAnim.getCurrentValue() - 36.0F) / 2.0F;
         float f3 = 0.0F;
         instance.drawRoundedRect(l, f, f2, 192.0F, 51467338689617L, this.highlightAnim.advance(f3), -15445300, 12.0F);
         if (this.slideAnim.isFinished() && this.highlightAnim.isFinished()) {
            this.slideAnim = null;
            this.highlightAnim = null;
            this.tabs.get(this.selectedIndex).setPalette(ColorPalette.primary);
         }
      }

      this.cursorY = n2 + 44;
      instance.drawTextLeftTop(
         l, "NETEASE", (float)(n + 16), (float)this.advanceCursorY(this.cursorY + 26), Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold
      );
      this.cursorY -= 26;
      this.tabs.get(0).draw(l, 4616839855180L, (float)(n + 16), (float)this.advanceCursorY(this.cursorY), renderContext);
      this.tabs.get(1).draw(l, 4616839855180L, (float)(n + 16), (float)this.advanceCursorY(this.cursorY), renderContext);
      instance.drawTextLeftTop(
         l, "COOKIES", (float)(n + 16), (float)this.advanceCursorY(this.cursorY + 26), Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold
      );
      this.cursorY -= 26;
      this.tabs.get(2).draw(l, 4616839855180L, (float)(n + 16), (float)this.advanceCursorY(this.cursorY), renderContext);
      this.cursorY = 0;
   }

   public void selectTab(MenuTab menuTab) {
      this.setSelectedTab(139864393042566L, menuTab, false);
   }

   public void setSelectedTab(long l, MenuTab menuTab, boolean flag) {
      if (!menuTab.equals(this.tabs.get(this.selectedIndex))) {
         this.tabs.get(this.selectedIndex).setPalette(ColorPalette.outline);
         if (flag) {
            this.slideAnim = new InstantAnimation(81596130117576L, menuTab.hoverY - (float)this.panelY);
         } else {
            this.slideAnim = new EaseOutExpoAnimation(
               300, this.tabs.get(this.selectedIndex).hoverY - (float)this.panelY, menuTab.hoverY - (float)this.panelY, false
            );
         }

         this.highlightAnim = new InstantAnimation(81596130117576L, 36.0F);
         this.selectedIndex = this.tabs.indexOf(menuTab);
      }
   }

   public void selectByName(String str) {
      this.selectByNameInternal(str, false);
   }

   public void selectByNameInternal(String str, boolean flag) {
      AbstractMenuPage.getFooterText();

      for (MenuTab menuTab : this.tabs) {
         if (menuTab.getText().equalsIgnoreCase(str)) {
            this.setSelectedTab(19695049938656L, menuTab, flag);
            return;
         }
      }
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      cipherCache = new HashMap(13);
   }

   public class MenuTabList extends ArrayList<MenuTab> {
      public static Map cipherCache;

      static {
         clinit$body();
      }

      MenuTabList() {
         this.add(new MenuTab(192, 36, "Accounts", ColorPalette.outline));
         this.add(new MenuTab(192, 36, "Interceptors", ColorPalette.outline));
         this.add(new MenuTab(192, 36, "FreeCookie", ColorPalette.outline));
      }

      private static void clinit$body() {
         cipherCache = new HashMap(13);
      }
   }
}
