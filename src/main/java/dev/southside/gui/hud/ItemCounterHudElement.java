package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.utils.player.SlotUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCounterHudElement extends Hud {
   private static final int INVENTORY_SLOTS = 36;
   private static final int PADDING = 5;
   private static final int ROW_HEIGHT = 20;
   private static final int NAME_X = 27;
   private static final int COUNT_GAP = 10;

   public final Switch diamond = new Switch("Diamond", true);
   public final Switch emerald = new Switch("Emerald", true);
   public final Switch ironIngot = new Switch("Iron Ingot", true);
   public final Switch goldIngot = new Switch("Gold Ingot", true);
   public final Switch mushroomStew = new Switch("Mushroom Stew", true);
   public final Switch scaffoldBlocks = new Switch("Scaffold Blocks", true);
   public final Switch godItems = new Switch("God Items", false);
   public final Switch hideZeroCount = new Switch("Hide Zero Count", false);

   public ItemCounterHudElement(float x, float y, float scale) {
      super(x, y, 1, scale);
   }

   @Override
   public float getWidth(float scale, boolean preview) {
      if (client.textRenderer == null) {
         return 140.0F * scale;
      }
      return isFullyConfigured() ? getPanelWidth(buildEntryList(preview)) * scale : 180.0F * scale;
   }

   @Override
   public float getHeight(float scale, boolean preview) {
      if (client.textRenderer == null) {
         return 20.0F * scale;
      }
      return isFullyConfigured() ? getPanelHeight(buildEntryList(preview)) * scale : 70.0F * scale;
   }

   @Override
   public void draw(DrawContext context, UMatrixStack matrixStack, float x, float y, float scale, boolean preview) {
      if (client.textRenderer == null || !isFullyConfigured()) {
         return;
      }

      List<ItemCountEntry> entries = buildEntryList(preview);
      if (entries.isEmpty()) {
         return;
      }

      float panelWidth = getPanelWidth(entries);
      float panelHeight = getPanelHeight(entries);
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      matrices.translate(x, y, 0.0F);
      matrices.scale(scale, scale, 1.0F);
      context.fill(0, 0, Math.round(panelWidth), Math.round(panelHeight), 0x66000000);

      int countColumnWidth = getMaxCountWidth(entries);
      int countColumnX = Math.round(panelWidth) - PADDING - countColumnWidth;
      for (int row = 0; row < entries.size(); row++) {
         ItemCountEntry entry = entries.get(row);
         int rowY = PADDING + row * ROW_HEIGHT;
         int textY = rowY + 5;
         context.drawItem(entry.stack(), PADDING, rowY + 2);
         context.drawText(client.textRenderer, entry.name(), NAME_X, textY, -1, false);
         int countWidth = client.textRenderer.getWidth(entry.countText());
         int countX = countColumnX + (countColumnWidth - countWidth);
         context.drawText(client.textRenderer, entry.countText(), countX, textY, -8064, false);
      }

      matrices.pop();
   }

   private boolean isFullyConfigured() {
      // Hud requests dimensions before this class's option fields are initialized.
      return diamond != null
         && emerald != null
         && ironIngot != null
         && goldIngot != null
         && mushroomStew != null
         && scaffoldBlocks != null
         && godItems != null
         && hideZeroCount != null;
   }

   private List<ItemCountEntry> buildEntryList(boolean preview) {
      List<ItemCountEntry> entries = new ArrayList<>();
      if (diamond.getValue()) {
         addEntry(entries, new ItemStack(Items.DIAMOND), "Diamond", countItem(Items.DIAMOND, preview), preview);
      }
      if (emerald.getValue()) {
         addEntry(entries, new ItemStack(Items.EMERALD), "Emerald", countItem(Items.EMERALD, preview), preview);
      }
      if (ironIngot.getValue()) {
         addEntry(entries, new ItemStack(Items.IRON_INGOT), "Iron", countItem(Items.IRON_INGOT, preview), preview);
      }
      if (goldIngot.getValue()) {
         addEntry(entries, new ItemStack(Items.GOLD_INGOT), "Gold", countItem(Items.GOLD_INGOT, preview), preview);
      }
      if (mushroomStew.getValue()) {
         addEntry(entries, new ItemStack(Items.MUSHROOM_STEW), "Stew", countItem(Items.MUSHROOM_STEW, preview), preview);
      }
      if (scaffoldBlocks.getValue()) {
         addEntry(entries, getScaffoldBlockStack(preview), "Blocks", countTrackedBlocks(preview), preview);
      }
      if (godItems.getValue()) {
         addEntry(entries, new ItemStack(Items.GOLDEN_AXE), "God Axe", countGodAxes(preview), preview);
         addEntry(entries, new ItemStack(Items.MACE), "Mace", countItem(Items.MACE, preview), preview);
         addEntry(entries, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), "E-GApple", countItem(Items.ENCHANTED_GOLDEN_APPLE, preview), preview);
         addEntry(entries, new ItemStack(Items.END_CRYSTAL), "Crystal", countItem(Items.END_CRYSTAL, preview), preview);
      }
      return entries;
   }

   private void addEntry(List<ItemCountEntry> entries, ItemStack stack, String name, int count, boolean preview) {
      if (preview || !hideZeroCount.getValue() || count > 0) {
         entries.add(new ItemCountEntry(stack, name, count));
      }
   }

   private ItemStack getScaffoldBlockStack(boolean preview) {
      if (preview || client.player == null) {
         return new ItemStack(Items.STONE);
      }

      ItemStack mainHand = client.player.getMainHandStack();
      if (isTrackedItem(mainHand)) {
         return mainHand;
      }
      ItemStack offHand = client.player.getOffHandStack();
      if (isTrackedItem(offHand)) {
         return offHand;
      }

      for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
         ItemStack stack = client.player.getInventory().getStack(slot);
         if (isTrackedItem(stack)) {
            return stack;
         }
      }
      return new ItemStack(Items.STONE);
   }

   private int countItem(Item item, boolean preview) {
      return preview || client.player == null ? 64 : countInventory(stack -> !stack.isEmpty() && stack.getItem() == item);
   }

   private int countTrackedBlocks(boolean preview) {
      return preview || client.player == null ? 128 : countInventory(this::isTrackedItem);
   }

   private int countGodAxes(boolean preview) {
      return preview || client.player == null ? 1 : countInventory(this::isGodAxe);
   }

   private int countInventory(Predicate<ItemStack> matches) {
      int count = 0;
      for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
         ItemStack stack = client.player.getInventory().getStack(slot);
         if (matches.test(stack)) {
            count += stack.getCount();
         }
      }

      ItemStack offHand = client.player.getOffHandStack();
      if (matches.test(offHand)) {
         count += offHand.getCount();
      }
      return count;
   }

   private boolean isTrackedItem(ItemStack stack) {
      return stack != null
         && !stack.isEmpty()
         && stack.getItem() instanceof BlockItem block
         && !Scaffold.invalidBlocks.contains(block.getBlock())
         && SlotUtils.isGoodForBridging(stack.getItem());
   }

   private boolean isGodAxe(ItemStack stack) {
      return stack != null
         && !stack.isEmpty()
         && stack.getItem().equals(Items.GOLDEN_AXE)
         && stack.getComponents() != null
         && stack.getComponents().toString().contains("一刀999!");
   }

   private int getMaxNameWidth(List<ItemCountEntry> entries) {
      if (client.textRenderer == null) {
         return 40;
      }

      int width = 0;
      for (ItemCountEntry entry : entries) {
         width = Math.max(width, client.textRenderer.getWidth(entry.name()));
      }
      return width;
   }

   private int getMaxCountWidth(List<ItemCountEntry> entries) {
      if (client.textRenderer == null) {
         return 20;
      }

      int width = 0;
      for (ItemCountEntry entry : entries) {
         width = Math.max(width, client.textRenderer.getWidth(entry.countText()));
      }
      return width;
   }

   private float getPanelWidth(List<ItemCountEntry> entries) {
      if (entries.isEmpty()) {
         return 0.0F;
      }

      int nameWidth = getMaxNameWidth(entries);
      int countWidth = getMaxCountWidth(entries);
      return (float)(NAME_X + nameWidth + COUNT_GAP + countWidth + PADDING);
   }

   private float getPanelHeight(List<ItemCountEntry> entries) {
      return entries.isEmpty() ? 0.0F : PADDING * 2.0F + (float)(ROW_HEIGHT * entries.size());
   }

   private record ItemCountEntry(ItemStack stack, String name, int count) {
      private String countText() {
         return String.valueOf(count);
      }
   }
}
