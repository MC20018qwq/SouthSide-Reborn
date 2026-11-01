package dev.southside.utils.player;

import dev.southside.module.impl.world.Scaffold;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.ItemUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.screen.slot.Slot;

public class StealerItemUtil {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();

   private static boolean isUsableItem(ItemStack stack) {
      return ItemUtil.isUsableItem(stack);
   }

   public static boolean isThrowableProjectile(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && (stack.getItem() == Items.EGG || stack.getItem() == Items.SNOWBALL)
         && isUsableItem(stack);
   }

   public static boolean isBow(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof BowItem && isUsableItem(stack);
   }

   public static boolean isCrossbow(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof CrossbowItem && isUsableItem(stack);
   }

   public static boolean isSword(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof SwordItem;
   }

   public static boolean isAxe(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof AxeItem
         && !isSharpness8To49Axe(stack) && isUsableItem(stack);
   }

   public static boolean isPickaxe(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof PickaxeItem && isUsableItem(stack);
   }

   public static boolean isShovel(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof ShovelItem && isUsableItem(stack);
   }

   public static boolean isFishingRod(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof FishingRodItem && isUsableItem(stack);
   }

   public static boolean isPlaceableBlock(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof BlockItem block
         && !Scaffold.invalidBlocks.contains(block.getBlock()) && isUsableItem(stack);
   }

   public static boolean isUsableSharpnessAxe(Slot slot) {
      ItemStack stack = slot.getStack();
      return !stack.isEmpty() && stack.getItem() instanceof AxeItem && isSharpness8To49Axe(stack)
         && isUsableItem(stack) && !hasOneShotMarker(stack);
   }

   private static boolean hasOneShotMarker(ItemStack stack) {
      return stack.getName().getString().contains("一刀")
         || !stack.getComponents().isEmpty() && stack.getComponents().toString().contains("一刀")
         || stack.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack) > 100;
   }

   public static boolean isSharpness8To49Axe(ItemStack stack) {
      return ItemUtil.isSharpness8To49Axe(stack);
   }

   public static boolean isValuableSpecialItem(ItemStack stack) {
      return ItemUtil.isValuableSpecialItem(stack);
   }

   public static boolean isJunkItem(ItemStack stack) {
      if (stack.isEmpty()) {
         return true;
      }
      Item item = stack.getItem();
      if (item instanceof BlockItem block) {
         return block.getBlock() != Blocks.ENCHANTING_TABLE && block.getBlock() != Blocks.COBWEB;
      }
      return !(item instanceof WrittenBookItem) && !(item instanceof WritableBookItem)
         && !(item instanceof ExperienceBottleItem) && !(item instanceof FireworkRocketItem)
         && item != Items.WHEAT_SEEDS && item != Items.BEETROOT_SEEDS
         && item != Items.MELON_SEEDS && item != Items.PUMPKIN_SEEDS && item != Items.FLINT_AND_STEEL;
   }

   public static float getBowScore(ItemStack stack) {
      return ItemUtil.getBowPowerScore(stack);
   }

   public static float getBowScoreWithPunchWeight(ItemStack stack) {
      return ItemUtil.getBowPunchScore(stack);
   }

   public static float getCrossbowScore(ItemStack stack) {
      return ItemUtil.getCrossbowScore(stack);
   }

   public static float getAxeScore(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0.0F;
      }
      float score = 0.0F;
      if (stack.getItem() instanceof AxeItem && isSharpness8To49Axe(stack)) {
         Item item = stack.getItem();
         if (item == Items.WOODEN_AXE || item == Items.GOLDEN_AXE) {
            score += 4.0F;
         } else if (item == Items.STONE_AXE) {
            score += 5.0F;
         } else if (item == Items.IRON_AXE) {
            score += 6.0F;
         } else if (item == Items.DIAMOND_AXE) {
            score += 7.0F;
         }
      }
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      if (sharpness > 0) {
         score += 1.0F + (float) (sharpness - 1) * 0.5F;
      }
      return score;
   }

   public static float getSwordScore(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0.0F;
      }
      float score = 0.0F;
      if (stack.getItem() instanceof SwordItem) {
         // The legacy score uses durability damage here.
         score += (float) stack.getDamage() + 1.0F;
      }
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      if (sharpness > 0) {
         score += 1.0F + (float) (sharpness - 1) * 0.5F;
      }
      return score;
   }

   public static float getMiningToolScore(ItemStack stack) {
      return ItemUtil.getToolMiningSpeed(stack);
   }

   public static float getArmorScore(ItemStack stack) {
      return ItemUtil.getArmorScore(stack);
   }

   public static float getArmorScoreByEquipmentSlot(EquipmentSlot slot) {
      if (slot == null) {
         return 0.0F;
      }
      return switch (slot) {
         case HEAD -> getArmorScore(minecraftClient.player.getInventory().armor.get(3));
         case CHEST -> getArmorScore(minecraftClient.player.getInventory().armor.get(2));
         case LEGS -> getArmorScore(minecraftClient.player.getInventory().armor.get(1));
         case FEET -> getArmorScore(minecraftClient.player.getInventory().armor.get(0));
         default -> 0.0F;
      };
   }

   public static List<Slot> getAllSlots() {
      return new ArrayList<>(minecraftClient.player.currentScreenHandler.slots);
   }

   public static boolean isInOtherInventory(Slot slot) {
      return slot.inventory != minecraftClient.player.getInventory();
   }

   private static Optional<Slot> findFirstMatchingSlot(Predicate<Slot> predicate, Comparator<Slot> order) {
      return getAllSlots().stream().filter(predicate).sorted(order)
         .filter(StealerItemUtil::isInOtherInventory).findFirst();
   }

   private static int descendingScoreKey(float score) {
      return -((int) (score * 100.0F));
   }

   public static double getNegatedStackCount(Slot slot) {
      return (double) (-slot.getStack().getCount());
   }

   public static ItemStack findBestBlockStack() {
      return findFirstMatchingSlot(StealerItemUtil::isPlaceableBlock,
         Comparator.comparingDouble(StealerItemUtil::getNegatedStackCount)).map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestSwordStack() {
      // Preserve the original ascending integer key.
      return findFirstMatchingSlot(StealerItemUtil::isSword,
         Comparator.comparingInt(slot -> (int) (getSwordScore(slot.getStack()) * 100.0F)))
         .map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestSharpnessAxeStack() {
      return findFirstMatchingSlot(StealerItemUtil::isUsableSharpnessAxe,
         Comparator.comparingInt(slot -> descendingScoreKey(getAxeScore(slot.getStack()))))
         .map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestAxeStack() {
      return findFirstMatchingSlot(StealerItemUtil::isAxe,
         Comparator.comparingInt(slot -> descendingScoreKey(getMiningToolScore(slot.getStack()))))
         .map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestPickaxeStack() {
      return findFirstMatchingSlot(StealerItemUtil::isPickaxe,
         Comparator.comparingDouble(slot -> -getMiningToolScore(slot.getStack()))).map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestShovelStack() {
      // This legacy finder ranks shovels by the axe/sharpness score.
      return findFirstMatchingSlot(StealerItemUtil::isShovel,
         Comparator.comparingInt(slot -> descendingScoreKey(getAxeScore(slot.getStack()))))
         .map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestCrossbowStack() {
      return findFirstMatchingSlot(StealerItemUtil::isCrossbow,
         Comparator.comparingInt(slot -> descendingScoreKey(getCrossbowScore(slot.getStack()))))
         .map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestPowerBowStack() {
      return findFirstMatchingSlot(StealerItemUtil::isBow,
         Comparator.comparingInt(slot -> descendingScoreKey(getBowScore(slot.getStack()))))
         .map(Slot::getStack).orElse(null);
   }

   public static ItemStack findBestPunchBowStack() {
      return findFirstMatchingSlot(StealerItemUtil::isBow,
         Comparator.comparingInt(slot -> descendingScoreKey(getBowScoreWithPunchWeight(slot.getStack()))))
         .map(Slot::getStack).orElse(null);
   }

   public static ItemStack findFishingRodStack() {
      return getAllSlots().stream().filter(StealerItemUtil::isFishingRod)
         .filter(StealerItemUtil::isInOtherInventory).map(Slot::getStack).findFirst().orElse(null);
   }

   public static float getBestSwordScore() {
      return findFirstMatchingSlot(StealerItemUtil::isSword,
         Comparator.comparingDouble(slot -> getSwordScore(slot.getStack())))
         .map(slot -> getSwordScore(slot.getStack())).orElse(0.0F);
   }

   public static float getBestAxeScore() {
      return findFirstMatchingSlot(StealerItemUtil::isAxe,
         Comparator.comparingDouble(slot -> -getMiningToolScore(slot.getStack())))
         .map(slot -> getMiningToolScore(slot.getStack())).orElse(0.0F);
   }

   public static float getBestPickaxeScore() {
      return findFirstMatchingSlot(StealerItemUtil::isPickaxe,
         Comparator.comparingDouble(slot -> -getMiningToolScore(slot.getStack())))
         .map(slot -> getMiningToolScore(slot.getStack())).orElse(0.0F);
   }

   public static float getBestShovelScore() {
      return findFirstMatchingSlot(StealerItemUtil::isShovel,
         Comparator.comparingDouble(slot -> -getMiningToolScore(slot.getStack())))
         .map(slot -> getMiningToolScore(slot.getStack())).orElse(0.0F);
   }

   public static float getBestCrossbowScore() {
      return findFirstMatchingSlot(StealerItemUtil::isCrossbow,
         Comparator.comparingDouble(slot -> -getCrossbowScore(slot.getStack())))
         .map(slot -> getCrossbowScore(slot.getStack())).orElse(0.0F);
   }

   public static float getBestBowScore() {
      return findFirstMatchingSlot(StealerItemUtil::isBow,
         Comparator.comparingDouble(slot -> -getBowScore(slot.getStack())))
         .map(slot -> getBowScore(slot.getStack())).orElse(0.0F);
   }

   public static float getBestPunchBowScore() {
      return findFirstMatchingSlot(StealerItemUtil::isBow,
         Comparator.comparingDouble(slot -> -getBowScoreWithPunchWeight(slot.getStack())))
         .map(slot -> getBowScoreWithPunchWeight(slot.getStack())).orElse(0.0F);
   }

   public static int findInventorySlotOfItem(Item item) {
      List<ItemStack> inventory = minecraftClient.player.getInventory().main;
      for (int index = 0; index < inventory.size(); index++) {
         if (inventory.get(index).getItem() == item) {
            return index;
         }
      }
      return -1;
   }
}
