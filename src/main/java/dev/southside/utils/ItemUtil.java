package dev.southside.utils;

import dev.southside.module.impl.world.Scaffold;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;

public class ItemUtil {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();

   public static boolean isUsableItem(ItemStack stack) {
      if (stack.isEmpty() || stack.getItem() instanceof PlayerHeadItem) {
         return false;
      }
      String name = stack.getName().getString();
      return !name.contains("Click") && !name.contains("Right") && !name.contains("点击")
         && !name.contains("Teleport") && !name.contains("使用") && !name.contains("传送") && !name.contains("再来");
   }

   public static boolean isGuiButtonItem(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }
      String name = stack.getName().getString();
      return name.contains("长按点击") || name.contains("点击使用") || name.contains("离开游戏")
         || name.contains("选择一个队伍") || name.contains("再来一局");
   }

   public static boolean isItemStackOf(Item item, ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() == item;
   }

   public static boolean isSword(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof SwordItem;
   }

   public static boolean isUsableBow(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof BowItem && isUsableItem(stack);
   }

   public static boolean isUsableCrossbow(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof CrossbowItem && isUsableItem(stack);
   }

   public static boolean isUsablePickaxe(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof PickaxeItem && isUsableItem(stack);
   }

   public static boolean isUsableShovel(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof ShovelItem && isUsableItem(stack);
   }

   public static boolean isUsableAxe(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof AxeItem
         && !isSharpness8To49Axe(stack) && isUsableItem(stack);
   }

   public static boolean isUsableSharpnessAxe(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof AxeItem && isSharpness8To49Axe(stack)
         && isUsableItem(stack) && !hasOneShotMarker(stack);
   }

   public static boolean isUsableFishingRod(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof FishingRodItem && isUsableItem(stack);
   }

   public static boolean isUsableArrow(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof ArrowItem && isUsableItem(stack);
   }

   public static boolean isThrowableItem(ItemStack stack) {
      return !stack.isEmpty() && (stack.getItem() == Items.EGG || stack.getItem() == Items.SNOWBALL);
   }

   public static boolean isUsableThrowable(ItemStack stack) {
      return isThrowableItem(stack) && isUsableItem(stack);
   }

   public static boolean isKnockbackStick(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() == Items.STICK
         && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, stack) > 1;
   }

   public static boolean isArmorForSlot(EquipmentSlot slot, ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof ArmorItem
         && Objects.requireNonNull(stack.get(DataComponentTypes.EQUIPPABLE)).slot() == slot;
   }

   public static boolean isSkullBlockItem(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof BlockItem block && block.getBlock() instanceof SkullBlock;
   }

   public static boolean isValidPlacementBlock(ItemStack stack) {
      if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem block)) {
         return false;
      }
      BlockState state = block.getBlock().getDefaultState();
      BlockView view = minecraftClient.world;
      if (view == null) {
         view = EmptyBlockView.INSTANCE;
      }
      return state.isFullCube(view, BlockPos.ORIGIN)
         && !Scaffold.invalidBlocks.contains(block.getBlock()) && isUsableItem(stack);
   }

   public static boolean isValidScaffoldBlock(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof BlockItem
         && !stack.getItem().equals(Items.TNT) && isValidPlacementBlock(stack);
   }

   public static boolean isSharpness8To49Axe(ItemStack stack) {
      if (stack.isEmpty() || !(stack.getItem() instanceof AxeItem)) {
         return false;
      }
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      return sharpness >= 8 && sharpness < 50;
   }

   public static boolean hasOneShotMarker(ItemStack stack) {
      return stack.getName().getString().contains("一刀")
         || stack.getComponents() != null && stack.getComponents().toString().contains("一刀")
         || stack.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack) > 100;
   }

   public static boolean isValuableSpecialItem(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }
      Item item = stack.getItem();
      return item instanceof AxeItem && item == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack) > 100
         || item == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, stack) > 1
         || item == Items.TOTEM_OF_UNDYING || item == Items.END_CRYSTAL;
   }

   public static int findItemInSlots(int startInclusive, int endExclusive, Item item) {
      if (minecraftClient.player == null) {
         return -1;
      }
      for (int slot = startInclusive; slot < endExclusive; slot++) {
         if (isItemStackOf(item, minecraftClient.player.getInventory().getStack(slot))) {
            return slot;
         }
      }
      return -1;
   }

   public static float getArmorScore(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0.0F;
      }
      int score = 0;
      if (stack.getItem() instanceof ArmorItem) {
         EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
         RegistryKey<?> asset = equippable == null ? null : equippable.assetId().orElse(null);
         if (EquipmentAssetKeys.LEATHER.equals(asset)) {
            score += 100;
         } else if (EquipmentAssetKeys.CHAINMAIL.equals(asset)) {
            score += 200;
         } else if (EquipmentAssetKeys.IRON.equals(asset)) {
            score += 400;
         } else if (EquipmentAssetKeys.GOLD.equals(asset)) {
            score += 300;
         } else if (EquipmentAssetKeys.DIAMOND.equals(asset)) {
            score += 500;
         } else if (EquipmentAssetKeys.NETHERITE.equals(asset)) {
            score += 600;
         }
      }
      score += EnchantmentUtil.getLevel(Enchantments.PROTECTION, stack);
      return (float) score;
   }

   public static float getToolMiningSpeed(ItemStack stack) {
      if (stack == null || stack.isEmpty() || isValuableSpecialItem(stack) || isSharpness8To49Axe(stack)) {
         return 0.0F;
      }
      float score = 0.0F;
      if (stack.getItem() instanceof PickaxeItem) {
         score += stack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
      } else if (stack.getItem() instanceof AxeItem) {
         score += stack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
      } else if (stack.getItem() instanceof ShovelItem) {
         score += stack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
      } else {
         return 0.0F;
      }
      int efficiency = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, stack);
      if (efficiency > 0) {
         score += (float) efficiency * 0.0075F;
      }
      return score;
   }

   public static int getToolMiningScore(ItemStack stack) {
      return (int) (getToolMiningSpeed(stack) * 100.0F);
   }

   private static float getMainHandAttackDamage(ItemStack stack) {
      var attackDamage = EntityAttributes.ATTACK_DAMAGE;
      double base = MinecraftInstance.client.player.getAttributes().hasAttribute(attackDamage)
         ? MinecraftInstance.client.player.getAttributeBaseValue(attackDamage) : 0.0;
      AttributeModifiersComponent modifiers = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
      return (float) modifiers.applyOperations(base, EquipmentSlot.MAINHAND);
   }

   public static float getSwordAttackDamage(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0.0F;
      }
      float score = 0.0F;
      if (stack.getItem() instanceof SwordItem) {
         score += getMainHandAttackDamage(stack);
      }
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      if (sharpness > 0) {
         score += 1.25F * (float) sharpness;
      }
      return score;
   }

   public static int getSwordAttackScore(ItemStack stack) {
      return (int) (getSwordAttackDamage(stack) * 100.0F);
   }

   public static int getSharpnessAxeAttackScore(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0;
      }
      float score = 0.0F;
      if (stack.getItem() instanceof AxeItem && isSharpness8To49Axe(stack)) {
         score += getMainHandAttackDamage(stack);
      }
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      if (sharpness > 0) {
         score += 1.25F * (float) sharpness;
      }
      return (int) (score * 100.0F);
   }

   public static float getCrossbowScore(ItemStack stack) {
      if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof CrossbowItem)) {
         return 0.0F;
      }
      int score = EnchantmentUtil.getLevel(Enchantments.QUICK_CHARGE, stack);
      score += EnchantmentUtil.getLevel(Enchantments.MULTISHOT, stack);
      score += EnchantmentUtil.getLevel(Enchantments.PIERCING, stack);
      return (float) score;
   }

   public static int getCrossbowScoreInt(ItemStack stack) {
      return (int) (getCrossbowScore(stack) * 100.0F);
   }

   public static float getBowPowerScore(ItemStack stack) {
      if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof BowItem)) {
         return 0.0F;
      }
      float score = 10.0F;
      score += (float) EnchantmentUtil.getLevel(Enchantments.PUNCH, stack) / 10.0F;
      score += (float) EnchantmentUtil.getLevel(Enchantments.INFINITY, stack);
      score += (float) EnchantmentUtil.getLevel(Enchantments.FLAME, stack);
      score += (float) EnchantmentUtil.getLevel(Enchantments.POWER, stack);
      return score + (float) stack.getDamage() / (float) stack.getMaxDamage();
   }

   public static int getBowPowerScoreInt(ItemStack stack) {
      return (int) (getBowPowerScore(stack) * 100.0F);
   }

   public static float getBowPunchScore(ItemStack stack) {
      if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof BowItem)) {
         return 0.0F;
      }
      float score = 10.0F;
      score += (float) EnchantmentUtil.getLevel(Enchantments.PUNCH, stack);
      score += (float) EnchantmentUtil.getLevel(Enchantments.INFINITY, stack);
      score += (float) EnchantmentUtil.getLevel(Enchantments.FLAME, stack);
      score += (float) EnchantmentUtil.getLevel(Enchantments.POWER, stack) / 10.0F;
      return score + (float) stack.getDamage() / (float) stack.getMaxDamage();
   }

   public static int getBowPunchScoreInt(ItemStack stack) {
      return (int) (getBowPunchScore(stack) * 100.0F);
   }

   public static float getBowFlameScore(ItemStack stack) {
      if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof BowItem)) {
         return 0.0F;
      }
      float score = 10.0F;
      score += (float) EnchantmentUtil.getLevel(Enchantments.FLAME, stack) * 2.0F;
      score += (float) EnchantmentUtil.getLevel(Enchantments.INFINITY, stack);
      score += (float) EnchantmentUtil.getLevel(Enchantments.POWER, stack) / 10.0F;
      score += (float) EnchantmentUtil.getLevel(Enchantments.PUNCH, stack) / 10.0F;
      return score + (float) stack.getDamage() / (float) stack.getMaxDamage();
   }

   public static int getBowFlameScoreInt(ItemStack stack) {
      return (int) (getBowFlameScore(stack) * 100.0F);
   }

   public static int getPunchLevel(ItemStack stack) {
      return EnchantmentUtil.getLevel(Enchantments.PUNCH, stack);
   }

   public static int getPowerLevel(ItemStack stack) {
      return EnchantmentUtil.getLevel(Enchantments.POWER, stack);
   }
}
