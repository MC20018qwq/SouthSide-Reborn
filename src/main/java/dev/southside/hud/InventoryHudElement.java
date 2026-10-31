package dev.southside.hud;

import dev.southside.module.impl.render.InventoryHUD;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.MatrixStackWrapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public class InventoryHudElement extends HudElement {
   public final BooleanSetting background = new BooleanSetting("Background", true);
   public final NumberSetting backgroundAlpha = new NumberSetting("Background Alpha", 120, 0, 255, 1);
   public final BooleanSetting showTitle = new BooleanSetting("Show Title", true);
   public final BooleanSetting bindToTab = new BooleanSetting("Bind to Tab", false);
   public static final int INT_VALUE = 16;
   public static final int INT_VALUE2 = 2;
   public static final int INT_VALUE3 = 4;
   public static final int INT_VALUE4 = 12;
   public static final int INT_VALUE5 = 9;
   public static final int INT_VALUE6 = 3;

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      float f4 = f;
      float f5 = f2;
      if (client.player != null) {
         if (!flag && this.bindToTab != null && this.bindToTab.getValue()) {
            if (!client.options.playerListKey.isPressed()) {
               return;
            }

            if (this.showTitle != null && this.showTitle.getValue()) {
               byte b = 12;
            } else {
               boolean flag2 = false;
            }

            int n = (int)((float)168 * f3);
            int scaledWidth = client.getWindow().getScaledWidth();
            int scaledHeight = client.getWindow().getScaledHeight();
            f4 = (float)(scaledWidth - n) / 2.0F;
            f5 = (float)scaledHeight / 2.0F + 10.0F;
         }

         this.drawInventoryGrid(drawContext, f4, f5, f3);
      }
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ModeSetting modeSetting = InventoryHUD.modeSetting;
      (new Object[1])[0] = "Simple";
      ModeSetting modeSetting2 = modeSetting;
      String str = "Simple";
      boolean flag2 = modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str);
      byte b;
      if (!flag2 && this.showTitle != null && this.showTitle.getValue()) {
         b = 12;
      } else {
         b = 0;
      }

      int n = 8 + b + 54 - 2;
      return (float)n * f;
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return (float)168 * f;
   }

   public void drawInventoryGrid(DrawContext drawContext, float f, float f2, float f3) {
      PlayerInventory inventory = client.player.getInventory();
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ModeSetting modeSetting = InventoryHUD.modeSetting;
      (new Object[1])[0] = "Simple";
      ModeSetting modeSetting2 = modeSetting;
      String str = "Simple";
      boolean flag = modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str);
      byte b;
      if (!flag && this.showTitle != null && this.showTitle.getValue()) {
         b = 12;
      } else {
         b = 0;
      }

      int n = 8 + b + 54 - 2;
      MatrixStack matrices = drawContext.getMatrices();
      matrices.push();
      matrices.translate(f, f2, 0.0F);
      matrices.scale(f3, f3, 1.0F);
      if (flag) {
         drawContext.fill(0, 0, 168, n, -1275068416);
      } else {
         if (this.background != null && this.background.getValue()) {
            int n2;
            if (this.backgroundAlpha != null) {
               n2 = this.backgroundAlpha.getValue().intValue();
            } else {
               n2 = 120;
            }

            int n3 = n2 << 24 | 1315860;
            drawContext.fill(0, 0, 168, n, n3);
            if (this.showTitle != null && this.showTitle.getValue()) {
               int n4 = Math.min(n2 + 30, 255);
               int n5 = n4 << 24 | 1973790;
               drawContext.fill(0, 0, 168, 12, n5);
            }
         }

         if (this.showTitle != null && this.showTitle.getValue()) {
            drawContext.drawText(client.textRenderer, "Inventory", 4, 2, -1, false);
         }
      }

      float f4 = 4.0F;
      float f5 = (float)(4 + b);

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            int n6 = 9 + i * 9 + j;
            ItemStack stack = inventory.getStack(n6);
            int n7 = (int)(f4 + (float)(j * 18));
            int n8 = (int)(f5 + (float)(i * 18));
            drawContext.fill(n7, n8, n7 + 16, n8 + 16, 1073741824);
            if (!stack.isEmpty()) {
               drawContext.drawItem(stack, n7, n8);
               drawContext.drawStackOverlay(client.textRenderer, stack, n7, n8);
            }
         }
      }

      matrices.pop();
   }
}
