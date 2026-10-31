package dev.southside.util.player;

import dev.southside.module.impl.world.Scaffold;
import dev.southside.util.EnchantmentUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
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
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.registry.RegistryKey;
import net.minecraft.screen.slot.Slot;

public class StealerItemUtil {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();

   public static boolean isThrowableProjectile(Slot slot) {
      if (!slot.getStack().isEmpty() && (slot.getStack().getItem() == Items.EGG || slot.getStack().getItem() == Items.SNOWBALL)) {
         boolean flag;
         label48: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label48;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label48;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isInOtherInventory3(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isAxe(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof AxeItem && !isSharpnessTieredAxe(slot.getStack())) {
         boolean flag;
         label48: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label48;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label48;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static int getCrossbowSortKey(Slot slot) {
      return -((int)(getCrossbowScore(slot.getStack()) * 100.0F));
   }

   public static boolean isValidBowSlot(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isPlaceableBlock(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof BlockItem blockItem && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
         boolean flag;
         label48: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label48;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label48;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isUsableAxeSlot(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof AxeItem && !isSharpnessTieredAxe(slot.getStack())) {
         boolean flag;
         label48: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label48;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label48;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label48;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isPickaxe(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof PickaxeItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isOneShotAxe(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof AxeItem && isSharpnessTieredAxe(slot.getStack())) {
         boolean flag;
         label73: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label73;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label73;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label73;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label73;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label73;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label73;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label73;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label73;
               }
            }

            flag = true;
         }

         if (flag) {
            ItemStack stack2 = slot.getStack();
            ItemStack itemStack2 = stack2;
            boolean flag2;
            if (itemStack2.isEmpty()) {
               flag2 = false;
            } else {
               String string2 = itemStack2.getName().getString();
               if (string2.contains("一刀")) {
                  flag2 = true;
               } else if (!itemStack2.getComponents().isEmpty() && itemStack2.getComponents().toString().contains("一刀")) {
                  flag2 = true;
               } else if (itemStack2.getItem() != Items.GOLDEN_AXE) {
                  flag2 = false;
               } else if (EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }
            }

            if (!flag2) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean isInOtherInventory16(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isInOtherInventory10(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isCrossbow(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof CrossbowItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isInOtherInventory4(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float getBestShovelScore() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isValidShovelSlot2)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedMiningToolScoreForPickaxe))
         .filter(StealerItemUtil::isInOtherInventory9)
         .map(StealerItemUtil::getShovelSlotScore)
         .findFirst()
         .orElse(0.0F);
   }

   public static boolean isSword(Slot slot) {
      boolean flag;
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof SwordItem) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float getBestPickaxeScore() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isValidPickaxeSlot)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedPickaxeScore))
         .filter(StealerItemUtil::isInOtherInventory14)
         .map(StealerItemUtil::getPickaxeSlotScore)
         .findFirst()
         .orElse(0.0F);
   }

   public static float getBestAxeScore() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isUsableAxeSlot)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedMiningToolScoreForAxe))
         .filter(StealerItemUtil::isInOtherInventory12)
         .map(StealerItemUtil::getAxeSlotScore)
         .findFirst()
         .orElse(0.0F);
   }

   public static boolean isInOtherInventory9(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float getBestCrossbowScore() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isValidCrossbowSlot)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedCrossbowScore))
         .filter(StealerItemUtil::isInOtherInventory7)
         .map(StealerItemUtil::getCrossbowSlotScore)
         .findFirst()
         .orElse(0.0F);
   }

   public static boolean isInOtherInventory12(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isValidShovelSlot(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof ShovelItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static float getBowScore(ItemStack itemStack) {
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else if (itemStack.getItem() instanceof BowItem) {
         float f = 10.0F;
         f += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack) / 10.0F;
         f += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
         f += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
         f += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack);
         return f + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
      } else {
         return 0.0F;
      }
   }

   public static Float getCrossbowSlotScore(Slot slot) {
      return getCrossbowScore(slot.getStack());
   }

   public static boolean isValuableSpecialItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else if (itemStack.getItem() instanceof AxeItem && itemStack.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack) > 100) {
         return true;
      } else if (itemStack.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack) > 1) {
         return true;
      } else {
         boolean flag;
         if (itemStack.getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else if (itemStack.getItem() == Items.END_CRYSTAL) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public static float getBowScoreWithPunchWeight(ItemStack itemStack) {
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else if (itemStack.getItem() instanceof BowItem) {
         float f = 10.0F;
         f += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack);
         f += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
         f += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
         f += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack) / 10.0F;
         return f + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
      } else {
         return 0.0F;
      }
   }

   public static boolean isInOtherInventory7(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isSharpnessTieredAxe(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else if (!(itemStack.getItem() instanceof AxeItem)) {
         return false;
      } else {
         int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
         boolean flag;
         if (level >= 8 && level < 50) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public static boolean isInOtherInventory2(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isBow(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isSwordSlot(Slot slot) {
      boolean flag;
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof SwordItem) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isInOtherInventory6(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float getBestBowScore() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isValidBowSlot2)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedBowScore))
         .filter(StealerItemUtil::isInOtherInventory3)
         .map(StealerItemUtil::getBowSlotScore)
         .findFirst()
         .orElse(0.0F);
   }

   public static boolean isInOtherInventory5(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isInOtherInventory19(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float getCrossbowScore(ItemStack itemStack) {
      int n = 0;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else {
         if (itemStack.getItem() instanceof CrossbowItem) {
            n = 0 + EnchantmentUtil.getLevel(Enchantments.QUICK_CHARGE, itemStack);
            n += EnchantmentUtil.getLevel(Enchantments.MULTISHOT, itemStack);
            n += EnchantmentUtil.getLevel(Enchantments.PIERCING, itemStack);
         }

         return (float)n;
      }
   }

   public static ItemStack getSlotStack4(Slot slot) {
      return slot.getStack();
   }

   public static int getStackCount(Slot slot) {
      return slot.getStack().getCount();
   }

   public static boolean isInOtherInventory(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isInOtherInventory18(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float getBestSwordScore() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isSword)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getSwordScoreAsDouble))
         .filter(StealerItemUtil::isInOtherInventory19)
         .map(StealerItemUtil::getSwordSlotScore)
         .findFirst()
         .orElse(0.0F);
   }

   public static float getArmorScoreByEquipmentSlot(EquipmentSlot equipmentSlot) {
      if (equipmentSlot == EquipmentSlot.HEAD) {
         return getArmorScore(minecraftClient.player.getInventory().armor.get(3));
      } else if (equipmentSlot == EquipmentSlot.CHEST) {
         return getArmorScore(minecraftClient.player.getInventory().armor.get(2));
      } else if (equipmentSlot == EquipmentSlot.LEGS) {
         return getArmorScore(minecraftClient.player.getInventory().armor.get(1));
      } else {
         float f;
         if (equipmentSlot == EquipmentSlot.FEET) {
            f = getArmorScore(minecraftClient.player.getInventory().armor.get(0));
         } else {
            f = 0.0F;
         }

         return f;
      }
   }

   public static boolean isJunkItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return true;
      } else {
         Item item = itemStack.getItem();
         if (item instanceof BlockItem blockItem) {
            if (blockItem.getBlock() == Blocks.ENCHANTING_TABLE) {
               return false;
            }

            if (blockItem.getBlock() == Blocks.COBWEB) {
               return false;
            }
         } else {
            if (item instanceof WrittenBookItem) {
               return false;
            }

            if (item instanceof WritableBookItem) {
               return false;
            }

            if (item instanceof ExperienceBottleItem) {
               return false;
            }

            if (item instanceof FireworkRocketItem) {
               return false;
            }

            if (item == Items.WHEAT_SEEDS || item == Items.BEETROOT_SEEDS || item == Items.MELON_SEEDS || item == Items.PUMPKIN_SEEDS) {
               return false;
            }

            if (item == Items.FLINT_AND_STEEL) {
               return false;
            }
         }

         return true;
      }
   }

   public static float getAxeScore(ItemStack itemStack) {
      float f = 0.0F;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else {
         if (itemStack.getItem() instanceof AxeItem && isSharpnessTieredAxe(itemStack)) {
            AxeItem item = (AxeItem)itemStack.getItem();
            if (item == Items.WOODEN_AXE) {
               f += 4.0F;
            } else if (item == Items.STONE_AXE) {
               f += 5.0F;
            } else if (item == Items.IRON_AXE) {
               f += 6.0F;
            } else if (item == Items.GOLDEN_AXE) {
               f += 4.0F;
            } else if (item == Items.DIAMOND_AXE) {
               f += 7.0F;
            }
         }

         int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
         if (level > 0) {
            f += 1.0F + (float)(level - 1) * 0.5F;
         }

         return f;
      }
   }

   public static ItemStack findBestBowStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isValidBowSlot3)
         .sorted(Comparator.comparingInt(StealerItemUtil::getBowSortKey))
         .filter(StealerItemUtil::isInOtherInventory4)
         .map(StealerItemUtil::getSlotStack2)
         .findFirst()
         .orElse(null);
   }

   public static double getNegatedBowScoreWithPunchWeight(Slot slot) {
      return (double)(-getBowScoreWithPunchWeight(slot.getStack()));
   }

   public static float getBestBowAlternateScore() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isBow)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedBowScoreWithPunchWeight))
         .filter(StealerItemUtil::isInOtherInventory5)
         .map(StealerItemUtil::getBowSlotPunchScore)
         .findFirst()
         .orElse(0.0F);
   }

   public static float isCrossbow(ItemStack itemStack) {
      float f = 0.0F;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else if (isValuableSpecialItem(itemStack)) {
         return 0.0F;
      } else if (isSharpnessTieredAxe(itemStack)) {
         return 0.0F;
      } else {
         if (itemStack.getItem() instanceof PickaxeItem) {
            f += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
         } else if (itemStack.getItem() instanceof AxeItem) {
            f += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
         } else {
            if (!(itemStack.getItem() instanceof ShovelItem)) {
               return 0.0F;
            }

            f += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
         }

         int level = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
         if (level > 0) {
            f += (float)level * 0.0075F;
         }

         return f;
      }
   }

   public static boolean isInOtherInventory15(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int getOneShotAxeSortKey(Slot slot) {
      return -((int)(getAxeScore(slot.getStack()) * 100.0F));
   }

   public static int getSwordSortKey(Slot slot) {
      return (int)(getSwordScore(slot.getStack()) * 100.0F);
   }

   public static int getBowSortKey(Slot slot) {
      return -((int)(getBowScoreWithPunchWeight(slot.getStack()) * 100.0F));
   }

   public static ItemStack findBestOneShotAxeStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isOneShotAxe)
         .sorted(Comparator.comparingInt(StealerItemUtil::getOneShotAxeSortKey))
         .filter(StealerItemUtil::isInOtherInventory10)
         .map(StealerItemUtil::getSlotStack5)
         .findFirst()
         .orElse(null);
   }

   public static ItemStack getSlotStack5(Slot slot) {
      return slot.getStack();
   }

   public static Float getBowSlotScore(Slot slot) {
      return getBowScore(slot.getStack());
   }

   public static boolean isInOtherInventory11(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int getBowSortKeyByStackScore(Slot slot) {
      return -((int)(getBowScore(slot.getStack()) * 100.0F));
   }

   public static ItemStack getSlotStack(Slot slot) {
      return slot.getStack();
   }

   public static List<Slot> getAllSlots() {
      ArrayList<Slot> slots = new ArrayList<>(40);

      for (Slot slot : minecraftClient.player.currentScreenHandler.slots) {
         slots.add(slot);
      }

      return slots;
   }

   public static ItemStack findFishingRodStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isFishingRod)
         .filter(StealerItemUtil::isInOtherInventory16)
         .map(Slot::getStack)
         .findFirst()
         .orElse(null);
   }

   public static ItemStack findBestCrossbowStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isCrossbow)
         .sorted(Comparator.comparingInt(StealerItemUtil::getCrossbowSortKey))
         .filter(StealerItemUtil::isInOtherInventory6)
         .map(StealerItemUtil::getSlotStack3)
         .findFirst()
         .orElse(null);
   }

   public static boolean isInOtherInventory17(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isValidBowSlot3(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean slotHasItem(Item item, Slot slot) {
      boolean flag;
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() == item) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isInOtherInventory8(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isValidPickaxeSlot(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof PickaxeItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static Float getShovelSlotScore(Slot slot) {
      return isCrossbow(slot.getStack());
   }

   public static int getShovelSortKey(Slot slot) {
      return -((int)(getAxeScore(slot.getStack()) * 100.0F));
   }

   public static double getNegatedMiningToolScore(Slot slot) {
      return (double)(-isCrossbow(slot.getStack()));
   }

   public static ItemStack findBestShovelStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isValidShovelSlot)
         .sorted(Comparator.comparingInt(StealerItemUtil::getShovelSortKey))
         .filter(StealerItemUtil::isInOtherInventory8)
         .map(StealerItemUtil::getSlotStack4)
         .findFirst()
         .orElse(null);
   }

   public static double getNegatedBowScore(Slot slot) {
      return (double)(-getBowScore(slot.getStack()));
   }

   public static double getNegatedCrossbowScore(Slot slot) {
      return (double)(-getCrossbowScore(slot.getStack()));
   }

   public static double getNegatedStackCount(Slot slot) {
      return (double)(-slot.getStack().getCount());
   }

   public static Float getAxeSlotScore(Slot slot) {
      return isCrossbow(slot.getStack());
   }

   public static ItemStack isCrossbow() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isValidBowSlot)
         .sorted(Comparator.comparingInt(StealerItemUtil::getBowSortKeyByStackScore))
         .filter(StealerItemUtil::isInOtherInventory2)
         .map(StealerItemUtil::getSlotStack)
         .findFirst()
         .orElse(null);
   }

   public static ItemStack findBestBlockStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isPlaceableBlock)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedStackCount))
         .filter(StealerItemUtil::isInOtherInventory15)
         .map(Slot::getStack)
         .findFirst()
         .orElse(null);
   }

   public static boolean isInOtherInventory13(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static double getNegatedMiningToolScoreForPickaxe(Slot slot) {
      return (double)(-isCrossbow(slot.getStack()));
   }

   public static boolean isValidBowSlot2(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static ItemStack findBestAxeStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isAxe)
         .sorted(Comparator.comparingInt(StealerItemUtil::getAxeSortKey))
         .filter(StealerItemUtil::isInOtherInventory11)
         .map(Slot::getStack)
         .findFirst()
         .orElse(null);
   }

   public static double getNegatedStackCount2(Slot slot) {
      return (double)(-slot.getStack().getCount());
   }

   public static int getAxeSortKey(Slot slot) {
      return -((int)(isCrossbow(slot.getStack()) * 100.0F));
   }

   public static Float getSwordSlotScore(Slot slot) {
      return getSwordScore(slot.getStack());
   }

   public static int findHotbarSlotOfItem(Item item) {
      for (int i = 0; i < minecraftClient.player.getInventory().main.size(); i++) {
         ItemStack itemStack = minecraftClient.player.getInventory().main.get(i);
         if (itemStack.getItem() == item) {
            return i;
         }
      }

      return -1;
   }

   public static ItemStack getSlotStack2(Slot slot) {
      return slot.getStack();
   }

   public static Float getBowSlotPunchScore(Slot slot) {
      return getBowScoreWithPunchWeight(slot.getStack());
   }

   public static Float getPickaxeSlotScore(Slot slot) {
      return isCrossbow(slot.getStack());
   }

   public static double getNegatedPickaxeScore(Slot slot) {
      return (double)(-isCrossbow(slot.getStack()));
   }

   public static float getSwordScore(ItemStack itemStack) {
      float f = 0.0F;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else {
         if (itemStack.getItem() instanceof SwordItem) {
            f += (float)itemStack.getDamage() + 1.0F;
         }

         int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
         if (level > 0) {
            f += 1.0F + (float)(level - 1) * 0.5F;
         }

         return f;
      }
   }

   public static ItemStack getSlotStack3(Slot slot) {
      return slot.getStack();
   }

   public static boolean isFishingRod(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof FishingRodItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static double getNegatedMiningToolScoreForAxe(Slot slot) {
      return (double)(-isCrossbow(slot.getStack()));
   }

   public static ItemStack findBestPickaxeStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isPickaxe)
         .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedMiningToolScore))
         .filter(StealerItemUtil::isInOtherInventory13)
         .map(Slot::getStack)
         .findFirst()
         .orElse(null);
   }

   public static float getArmorScore(ItemStack itemStack) {
      int n = 0;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else {
         Item item = itemStack.getItem();
         if (item instanceof ArmorItem) {
            ItemStack itemStack2 = itemStack;
            EquippableComponent equippableComponent = itemStack2.get(DataComponentTypes.EQUIPPABLE);
            RegistryKey registryKey;
            if (equippableComponent != null) {
               registryKey = equippableComponent.assetId().orElse(null);
            } else {
               registryKey = null;
            }

            if (registryKey != null) {
               if (EquipmentAssetKeys.LEATHER.equals(registryKey)) {
                  n += 100;
               } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey)) {
                  n += 200;
               } else if (EquipmentAssetKeys.IRON.equals(registryKey)) {
                  n += 400;
               } else if (EquipmentAssetKeys.GOLD.equals(registryKey)) {
                  n += 300;
               } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey)) {
                  n += 500;
               } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey)) {
                  n += 600;
               }
            }
         }

         n += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack);
         return (float)n;
      }
   }

   public static double getSwordScoreAsDouble(Slot slot) {
      return (double)getSwordScore(slot.getStack());
   }

   public static ItemStack findBestSwordStack() {
      return getAllSlots()
         .stream()
         .filter(StealerItemUtil::isSwordSlot)
         .sorted(Comparator.comparingInt(StealerItemUtil::getSwordSortKey))
         .filter(StealerItemUtil::isInOtherInventory18)
         .map(Slot::getStack)
         .findFirst()
         .orElse(null);
   }

   public static boolean isValidShovelSlot2(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof ShovelItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isValidCrossbowSlot(Slot slot) {
      if (!slot.getStack().isEmpty() && slot.getStack().getItem() instanceof CrossbowItem) {
         boolean flag;
         label47: {
            ItemStack stack = slot.getStack();
            ItemStack itemStack = stack;
            if (!itemStack.isEmpty()) {
               if (itemStack.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack.getName().getString();
               if (string.contains("Click")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Right")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("点击")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("Teleport")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("使用")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("传送")) {
                  flag = false;
                  break label47;
               }

               if (string.contains("再来")) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static boolean isInOtherInventory14(Slot slot) {
      boolean flag;
      if (slot.inventory != minecraftClient.player.getInventory()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
