package dev.southside.hud;

import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.ContainerSlotMapper;
import dev.southside.util.render.MatrixStackWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCounterHudElement extends HudElement {
   public final BooleanSetting diamond = new BooleanSetting("Diamond", true);
   public final BooleanSetting emerald = new BooleanSetting("Emerald", true);
   public final BooleanSetting ironIngot = new BooleanSetting("Iron Ingot", true);
   public final BooleanSetting goldIngot = new BooleanSetting("Gold Ingot", true);
   public final BooleanSetting mushroomStew = new BooleanSetting("Mushroom Stew", true);
   public final BooleanSetting scaffoldBlocks = new BooleanSetting("Scaffold Blocks", true);
   public final BooleanSetting godItems = new BooleanSetting("God Items", false);
   public final BooleanSetting hideZeroCount = new BooleanSetting("Hide Zero Count", false);
   public static Map entryFactoryMap;

   public List<ItemCounterHudElement.ItemCountEntry> buildEntryList(boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ArrayList<ItemCounterHudElement.ItemCountEntry> itemCountEntries = new ArrayList<>();
      if (!this.isFullyConfigured()) {
         return this.buildCompactEntryList(flag);
      } else {
         if (this.diamond.getValue()) {
            this.drawEntry(itemCountEntries, new ItemStack(Items.DIAMOND), "Diamond", this.countItem(Items.DIAMOND, flag), flag);
         }

         if (this.emerald.getValue()) {
            this.drawEntry(itemCountEntries, new ItemStack(Items.EMERALD), "Emerald", this.countItem(Items.EMERALD, flag), flag);
         }

         if (this.ironIngot.getValue()) {
            this.drawEntry(itemCountEntries, new ItemStack(Items.IRON_INGOT), "Iron", this.countItem(Items.IRON_INGOT, flag), flag);
         }

         if (this.goldIngot.getValue()) {
            this.drawEntry(itemCountEntries, new ItemStack(Items.GOLD_INGOT), "Gold", this.countItem(Items.GOLD_INGOT, flag), flag);
         }

         if (this.mushroomStew.getValue()) {
            this.drawEntry(itemCountEntries, new ItemStack(Items.MUSHROOM_STEW), "Stew", this.countItem(Items.MUSHROOM_STEW, flag), flag);
         }

         if (this.scaffoldBlocks.getValue()) {
            this.drawEntry(itemCountEntries, this.getScaffoldBlockStack(flag), "Blocks", this.countTrackedBlocks(flag), flag);
         }

         if (this.godItems.getValue()) {
            this.drawEntry(itemCountEntries, new ItemStack(Items.GOLDEN_AXE), "God Axe", this.countGodAxes(flag), flag);
            this.drawEntry(itemCountEntries, new ItemStack(Items.MACE), "Mace", this.countItem(Items.MACE, flag), flag);
            this.drawEntry(itemCountEntries, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), "E-GApple", this.countItem(Items.ENCHANTED_GOLDEN_APPLE, flag), flag);
            this.drawEntry(itemCountEntries, new ItemStack(Items.END_CRYSTAL), "Crystal", this.countItem(Items.END_CRYSTAL, flag), flag);
         }

         return itemCountEntries;
      }
   }

   public int getMaxTextWidth(List<ItemCounterHudElement.ItemCountEntry> itemCountEntries) {
      if (client.textRenderer == null) {
         return 20;
      } else {
         int n = 0;

         for (ItemCounterHudElement.ItemCountEntry itemCountEntry : itemCountEntries) {
            n = Math.max(n, client.textRenderer.getWidth(itemCountEntry.getCountText()));
         }

         return n;
      }
   }

   public ItemStack getScaffoldBlockStack(boolean flag) {
      if (!flag && client.player != null) {
         ItemStack mainHandStack = client.player.getMainHandStack();
         if (this.isTrackedItem(mainHandStack)) {
            return mainHandStack;
         } else {
            ItemStack offHandStack = client.player.getOffHandStack();
            if (this.isTrackedItem(offHandStack)) {
               return offHandStack;
            } else {
               for (int i = 0; i <= 35; i++) {
                  ItemStack stack = client.player.getInventory().getStack(i);
                  if (this.isTrackedItem(stack)) {
                     return stack;
                  }
               }

               return new ItemStack(Items.STONE);
            }
         }
      } else {
         return new ItemStack(Items.STONE);
      }
   }

   public int countItem(Item item, boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      if (!flag && client.player != null) {
         int n = 0;

         for (int i = 0; i <= 35; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
               n += stack.getCount();
            }
         }

         ItemStack offHandStack = client.player.getOffHandStack();
         if (!offHandStack.isEmpty() && offHandStack.getItem() == item) {
            n += offHandStack.getCount();
         }

         return n;
      } else {
         return 64;
      }
   }

   public ItemCounterHudElement(float f, float f2, float f3) {
      super(f, f2, 1, f3);
   }

   public void drawEntry(List<ItemCounterHudElement.ItemCountEntry> itemCountEntries, ItemStack itemStack, String str, int n, boolean flag) {
      if (flag || !this.hideZeroCount.getValue() || n > 0) {
         itemCountEntries.add(new ItemCounterHudElement.ItemCountEntry(itemStack, str, n));
      }
   }

   public int countTrackedBlocks(boolean flag) {
      if (!flag && client.player != null) {
         int n = 0;

         for (int i = 0; i <= 35; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (this.isTrackedItem(stack)) {
               n += stack.getCount();
            }
         }

         ItemStack offHandStack = client.player.getOffHandStack();
         if (this.isTrackedItem(offHandStack)) {
            n += offHandStack.getCount();
         }

         return n;
      } else {
         return 128;
      }
   }

   public boolean isGodAxe(ItemStack itemStack) {
      if (itemStack != null && !itemStack.isEmpty()) {
         if (!itemStack.getItem().equals(Items.GOLDEN_AXE)) {
            return false;
         } else {
            boolean flag;
            if (itemStack.getComponents() != null && itemStack.getComponents().toString().contains("一刀999!")) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }
      } else {
         return false;
      }
   }

   public int getMaxNameWidth(List<ItemCounterHudElement.ItemCountEntry> itemCountEntries) {
      if (client.textRenderer == null) {
         return 40;
      } else {
         int n = 0;

         for (ItemCounterHudElement.ItemCountEntry itemCountEntry : itemCountEntries) {
            n = Math.max(n, client.textRenderer.getWidth(itemCountEntry.getName()));
         }

         return n;
      }
   }

   public float getPanelWidth(List<ItemCounterHudElement.ItemCountEntry> itemCountEntries) {
      if (itemCountEntries.isEmpty()) {
         return 0.0F;
      } else {
         int maxNameWidth = this.getMaxNameWidth(itemCountEntries);
         int maxTextWidth = this.getMaxTextWidth(itemCountEntries);
         return (float)(27 + maxNameWidth + 10 + maxTextWidth + 5);
      }
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      if (client.textRenderer == null) {
         return 140.0F * f;
      } else {
         return !this.isFullyConfigured() ? 180.0F * f : this.getPanelWidth(this.buildEntryList(flag)) * f;
      }
   }

   public List<ItemCounterHudElement.ItemCountEntry> buildCompactEntryList(boolean flag) {
      ArrayList<ItemCounterHudElement.ItemCountEntry> itemCountEntries = new ArrayList<>();
      this.drawEntry(itemCountEntries, new ItemStack(Items.DIAMOND), "Diamond", this.countItem(Items.DIAMOND, flag), flag);
      this.drawEntry(itemCountEntries, new ItemStack(Items.EMERALD), "Emerald", this.countItem(Items.EMERALD, flag), flag);
      this.drawEntry(itemCountEntries, this.getScaffoldBlockStack(flag), "Blocks", this.countTrackedBlocks(flag), flag);
      return itemCountEntries;
   }

   public int countGodAxes(boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      if (!flag && client.player != null) {
         int n = 0;

         for (int i = 0; i <= 35; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (this.isGodAxe(stack)) {
               n += stack.getCount();
            }
         }

         ItemStack offHandStack = client.player.getOffHandStack();
         if (this.isGodAxe(offHandStack)) {
            n += offHandStack.getCount();
         }

         return n;
      } else {
         return 1;
      }
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      if (client.textRenderer == null) {
         return 20.0F * f;
      } else {
         return !this.isFullyConfigured() ? 70.0F * f : this.getRowListHeight(this.buildEntryList(flag)) * f;
      }
   }

   public boolean isTrackedItem(ItemStack itemStack) {
      if (itemStack != null && !itemStack.isEmpty()) {
         if (!(itemStack.getItem() instanceof BlockItem blockItem)) {
            return false;
         } else {
            boolean flag;
            if (!Scaffold.excludedBlocks.contains(blockItem.getBlock()) && ContainerSlotMapper.isFullCubeBlockItem(itemStack.getItem())) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }
      } else {
         return false;
      }
   }

   public boolean isFullyConfigured() {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      boolean flag;
      if (this.diamond != null
         && this.emerald != null
         && this.ironIngot != null
         && this.goldIngot != null
         && this.mushroomStew != null
         && this.scaffoldBlocks != null
         && this.godItems != null
         && this.hideZeroCount != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      if (client.textRenderer != null) {
         if (this.isFullyConfigured()) {
            List<ItemCounterHudElement.ItemCountEntry> itemCountEntries = this.buildEntryList(flag);
            if (!itemCountEntries.isEmpty()) {
               float panelWidth = this.getPanelWidth(itemCountEntries);
               float rowListHeight = this.getRowListHeight(itemCountEntries);
               MatrixStack matrices = drawContext.getMatrices();
               matrices.push();
               matrices.translate(f, f2, 0.0F);
               matrices.scale(f3, f3, 1.0F);
               drawContext.fill(0, 0, Math.round(panelWidth), Math.round(rowListHeight), 1711276032);
               int maxTextWidth = this.getMaxTextWidth(itemCountEntries);
               int n = Math.round(panelWidth) - 5 - maxTextWidth;

               for (int i = 0; i < itemCountEntries.size(); i++) {
                  ItemCounterHudElement.ItemCountEntry itemCountEntry = itemCountEntries.get(i);
                  int n2 = 5 + i * 20;
                  int n3 = n2 + 2;
                  int n4 = n2 + 11 / 2;
                  drawContext.drawItem(itemCountEntry.getStack(), 5, n3);
                  drawContext.drawText(client.textRenderer, itemCountEntry.getName(), 27, n4, -1, false);
                  int n5 = client.textRenderer.getWidth(itemCountEntry.getCountText());
                  int n6 = n + (maxTextWidth - n5);
                  drawContext.drawText(client.textRenderer, itemCountEntry.getCountText(), n6, n4, -8064, false);
               }

               matrices.pop();
            }
         }
      }
   }

   static {
      clinit$body();
   }

   public float getRowListHeight(List<ItemCounterHudElement.ItemCountEntry> itemCountEntries) {
      return itemCountEntries.isEmpty() ? 0.0F : 10.0F + (float)(20 * itemCountEntries.size());
   }

   private static void clinit$body() {
      entryFactoryMap = new HashMap(13);
   }

   public static record ItemCountEntry(ItemStack itemStack, String displayName, int count) {

      public String getCountText() {
         return String.valueOf(this.count);
      }

      public String getName() {
         return this.displayName;
      }

      public ItemStack getStack() {
         return this.itemStack;
      }

      public int getCount() {
         return this.count;
      }
   }
}
