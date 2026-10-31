package dev.southside.util;

import dev.southside.module.impl.world.Scaffold;
import dev.southside.util.player.StealerItemUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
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
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;

public class ItemUtil {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static final long[] LONG_VALUE_ARRAY = new long[]{
      6649838363215848791L,
      574506005507881068L,
      2494035454749076780L,
      -4305566932841280994L,
      7431677920903012036L,
      -2543687768351179712L,
      -1605203080732340915L
   };
   public static final Integer[] INTEGER_ARRAY = new Integer[7];
   public static final Map<Object, Object[]> cipherContextCache = new HashMap<>(13);

   public static float getArmorScore(ItemStack itemStack) {
      int n = 0;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else {
         if (itemStack.getItem() instanceof ArmorItem) {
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

   public static int getToolMiningScore(ItemStack itemStack) {
      float f = 0.0F;
      float f2;
      if (itemStack == null) {
         f2 = 0.0F;
      } else if (itemStack.isEmpty()) {
         f2 = 0.0F;
      } else {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2.isEmpty()) {
            flag = false;
         } else if (itemStack2.getItem() instanceof AxeItem && itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
            flag = true;
         } else if (itemStack2.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack2) > 1) {
            flag = true;
         } else if (itemStack2.getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else if (itemStack2.getItem() == Items.END_CRYSTAL) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag) {
            f2 = 0.0F;
         } else if (afp$p(itemStack)) {
            f2 = 0.0F;
         } else {
            if (itemStack.getItem() instanceof PickaxeItem) {
               f += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
            } else if (itemStack.getItem() instanceof AxeItem) {
               f += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
            } else {
               if (!(itemStack.getItem() instanceof ShovelItem)) {
                  f2 = 0.0F;
                  return (int)(f2 * 100.0F);
               }

               f += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
            }

            int level = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
            if (level > 0) {
               f += (float)level * 0.0075F;
            }

            f2 = f;
         }
      }

      return (int)(f2 * 100.0F);
   }

   public static boolean isUsableBow(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isKnockbackStick(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         boolean flag;
         if (itemStack.getItem() != Items.STICK) {
            flag = false;
         } else if (EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack) > 1) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public static boolean isItemStackOf(Item item, ItemStack itemStack) {
      boolean flag;
      if (!itemStack.isEmpty() && itemStack.getItem() == item) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isUsableShovel(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof ShovelItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isArmorForSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof ArmorItem) {
         ItemStack itemStack2 = itemStack;
         if (Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot() == equipmentSlot) {
            return true;
         }
      }

      return false;
   }

   public static boolean isGuiButtonItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         String string = itemStack.getName().getString();
         boolean flag;
         if (!string.contains("长按点击") && !string.contains("点击使用") && !string.contains("离开游戏") && !string.contains("选择一个队伍") && !string.contains("再来一局")) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   public static boolean isUsablePickaxe(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof PickaxeItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static int getCrossbowScore(ItemStack itemStack) {
      return (int)(StealerItemUtil.getCrossbowScore(itemStack) * 100.0F);
   }

   public static boolean isValidPlacementBlock(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BlockItem) {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2 != null && !itemStack2.isEmpty()) {
            if (itemStack2.getItem() instanceof BlockItem blockItem) {
               BlockState defaultState = blockItem.getBlock().getDefaultState();
               ClientWorld clientWorld = MinecraftClient.getInstance().world;
               Object obj;
               if (clientWorld != null) {
                  obj = clientWorld;
               } else {
                  obj = EmptyBlockView.INSTANCE;
               }

               boolean flag2;
               if (defaultState.isFullCube((BlockView)obj, BlockPos.ORIGIN) && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
                  flag2 = false;
               } else {
                  flag2 = true;
               }

               flag = flag2;
            } else {
               flag = false;
            }
         } else {
            flag = false;
         }

         if (!flag) {
            boolean flag3;
            label62: {
               itemStack2 = itemStack;
               if (!itemStack2.isEmpty()) {
                  if (itemStack2.getItem() instanceof PlayerHeadItem) {
                     flag3 = false;
                     break label62;
                  }

                  String string = itemStack2.getName().getString();
                  if (string.contains("Click")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("Right")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("点击")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("Teleport")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("使用")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("传送")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("再来")) {
                     flag3 = false;
                     break label62;
                  }
               }

               flag3 = true;
            }

            if (flag3) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean isUsableFishingRod(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof FishingRodItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isUsableArrow(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof ArrowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isUsableThrowable(ItemStack itemStack) {
      if (!itemStack.isEmpty() && (itemStack.getItem() == Items.EGG || itemStack.getItem() == Items.SNOWBALL)) {
         boolean flag;
         label48: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label48;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isUsableBowHitbox(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static int getToolScoreInt(ItemStack itemStack) {
      float f = 0.0F;
      float f2;
      if (itemStack == null) {
         f2 = 0.0F;
      } else if (itemStack.isEmpty()) {
         f2 = 0.0F;
      } else {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2.isEmpty()) {
            flag = false;
         } else if (itemStack2.getItem() instanceof AxeItem && itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
            flag = true;
         } else if (itemStack2.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack2) > 1) {
            flag = true;
         } else if (itemStack2.getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else if (itemStack2.getItem() == Items.END_CRYSTAL) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag) {
            f2 = 0.0F;
         } else if (afp$p(itemStack)) {
            f2 = 0.0F;
         } else {
            if (itemStack.getItem() instanceof PickaxeItem) {
               f += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
            } else if (itemStack.getItem() instanceof AxeItem) {
               f += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
            } else {
               if (!(itemStack.getItem() instanceof ShovelItem)) {
                  f2 = 0.0F;
                  return (int)(f2 * 100.0F);
               }

               f += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
            }

            int level = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
            if (level > 0) {
               f += (float)level * 0.0075F;
            }

            f2 = f;
         }
      }

      return (int)(f2 * 100.0F);
   }

   public static float getCrossbowEnchantScore(ItemStack itemStack) {
      return StealerItemUtil.getCrossbowScore(itemStack);
   }

   public static boolean isUsableCrossbow(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof CrossbowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isThrowableItem(ItemStack itemStack) {
      boolean flag;
      if (itemStack.isEmpty() || itemStack.getItem() != Items.EGG && itemStack.getItem() != Items.SNOWBALL) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static boolean isPlaceableBlockItem(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BlockItem) {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2 != null && !itemStack2.isEmpty()) {
            if (itemStack2.getItem() instanceof BlockItem blockItem) {
               BlockState defaultState = blockItem.getBlock().getDefaultState();
               ClientWorld clientWorld = MinecraftClient.getInstance().world;
               Object obj;
               if (clientWorld != null) {
                  obj = clientWorld;
               } else {
                  obj = EmptyBlockView.INSTANCE;
               }

               boolean flag2;
               if (defaultState.isFullCube((BlockView)obj, BlockPos.ORIGIN) && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
                  flag2 = false;
               } else {
                  flag2 = true;
               }

               flag = flag2;
            } else {
               flag = false;
            }
         } else {
            flag = false;
         }

         if (!flag) {
            boolean flag3;
            label62: {
               itemStack2 = itemStack;
               if (!itemStack2.isEmpty()) {
                  if (itemStack2.getItem() instanceof PlayerHeadItem) {
                     flag3 = false;
                     break label62;
                  }

                  String string = itemStack2.getName().getString();
                  if (string.contains("Click")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("Right")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("点击")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("Teleport")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("使用")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("传送")) {
                     flag3 = false;
                     break label62;
                  }

                  if (string.contains("再来")) {
                     flag3 = false;
                     break label62;
                  }
               }

               flag3 = true;
            }

            if (flag3) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean isUsablePickaxeStone(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof PickaxeItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isUsableBowVariant(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isUsableBowNonGui(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isSwordItem(ItemStack itemStack) {
      boolean flag;
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof SwordItem) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int getBowEnchantScoreInt(ItemStack itemStack) {
      float f;
      if (itemStack == null) {
         f = 0.0F;
      } else if (itemStack.isEmpty()) {
         f = 0.0F;
      } else if (itemStack.getItem() instanceof BowItem) {
         float f2 = 10.0F;
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack) / 10.0F;
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack);
         f = f2 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
      } else {
         f = 0.0F;
      }

      return (int)(f * 100.0F);
   }

   public static int getBowScoreFlame(ItemStack itemStack) {
      float f;
      if (itemStack == null) {
         f = 0.0F;
      } else if (itemStack.isEmpty()) {
         f = 0.0F;
      } else if (itemStack.getItem() instanceof BowItem) {
         float f2 = 10.0F;
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack) * 2.0F;
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack) / 10.0F;
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack) / 10.0F;
         f = f2 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
      } else {
         f = 0.0F;
      }

      return (int)(f * 100.0F);
   }

   public static int findItemInSlots(int n, int n2, Item item) {
      if (minecraftClient.player == null) {
         return -1;
      } else {
         for (int i = n; i < n2; i++) {
            ItemStack stack = minecraftClient.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
               return i;
            }
         }

         return -1;
      }
   }

   public static int getSwordAttackScore(ItemStack itemStack) {
      float f = 0.0F;
      float f2;
      if (itemStack == null) {
         f2 = 0.0F;
      } else if (itemStack.isEmpty()) {
         f2 = 0.0F;
      } else {
         if (itemStack.getItem() instanceof SwordItem) {
            Hand hand = Hand.MAIN_HAND;
            RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
            Float floatValue = f;
            ItemStack itemStack2 = itemStack;
            RegistryEntry registryEntry2 = registryEntry;
            Hand hand2 = hand;
            EquipmentSlot equipmentSlot;
            if (hand2.equals(Hand.MAIN_HAND)) {
               equipmentSlot = EquipmentSlot.MAINHAND;
            } else {
               equipmentSlot = EquipmentSlot.OFFHAND;
            }

            double d;
            if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
               d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
            } else {
               d = 0.0;
            }

            AttributeModifiersComponent orDefault = itemStack2.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
            Double doubleValue = orDefault.applyOperations(d, equipmentSlot);
            f = floatValue + (float)doubleValue.doubleValue();
         }

         int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
         if (level > 0) {
            f += 1.25F * (float)level;
         }

         f2 = f;
      }

      return (int)(f2 * 100.0F);
   }

   public static float getBowAimScore(ItemStack itemStack) {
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

   public static float getSwordAttackDamage(ItemStack itemStack) {
      float f = 0.0F;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else {
         if (itemStack.getItem() instanceof SwordItem) {
            Hand hand = Hand.MAIN_HAND;
            RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
            Float floatValue = f;
            ItemStack itemStack2 = itemStack;
            RegistryEntry registryEntry2 = registryEntry;
            Hand hand2 = hand;
            EquipmentSlot equipmentSlot;
            if (hand2.equals(Hand.MAIN_HAND)) {
               equipmentSlot = EquipmentSlot.MAINHAND;
            } else {
               equipmentSlot = EquipmentSlot.OFFHAND;
            }

            double d;
            if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
               d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
            } else {
               d = 0.0;
            }

            AttributeModifiersComponent orDefault = itemStack2.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
            Double doubleValue = orDefault.applyOperations(d, equipmentSlot);
            f = floatValue + (float)doubleValue.doubleValue();
         }

         int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
         if (level > 0) {
            f += 1.25F * (float)level;
         }

         return f;
      }
   }

   public static boolean isStackOfItem(Item item, ItemStack itemStack) {
      boolean flag;
      if (!itemStack.isEmpty() && itemStack.getItem() == item) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isUsableShovelVariant(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof ShovelItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static int getBowScorePunch(ItemStack itemStack) {
      float f;
      if (itemStack == null) {
         f = 0.0F;
      } else if (itemStack.isEmpty()) {
         f = 0.0F;
      } else if (itemStack.getItem() instanceof BowItem) {
         float f2 = 10.0F;
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack);
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
         f2 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack) / 10.0F;
         f = f2 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
      } else {
         f = 0.0F;
      }

      return (int)(f * 100.0F);
   }

   public static int afq$k(ItemStack itemStack) {
      return EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack);
   }

   public static int getGoldenAxeAttackScore(ItemStack itemStack) {
      ItemStack itemStack2 = itemStack;
      float f = 0.0F;
      float f2;
      if (itemStack2 == null) {
         f2 = 0.0F;
      } else if (itemStack2.isEmpty()) {
         f2 = 0.0F;
      } else {
         if (itemStack2.getItem() instanceof AxeItem && afp$p(itemStack2)) {
            Hand hand = Hand.MAIN_HAND;
            RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
            Float floatValue = f;
            ItemStack itemStack3 = itemStack2;
            RegistryEntry registryEntry2 = registryEntry;
            Hand hand2 = hand;
            EquipmentSlot equipmentSlot;
            if (hand2.equals(Hand.MAIN_HAND)) {
               equipmentSlot = EquipmentSlot.MAINHAND;
            } else {
               equipmentSlot = EquipmentSlot.OFFHAND;
            }

            double d;
            if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
               d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
            } else {
               d = 0.0;
            }

            AttributeModifiersComponent orDefault = itemStack3.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
            Double doubleValue = orDefault.applyOperations(d, equipmentSlot);
            f = floatValue + (float)doubleValue.doubleValue();
         }

         int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2);
         if (level > 0) {
            f += 1.25F * (float)level;
         }

         f2 = f;
      }

      return (int)(f2 * 100.0F);
   }

   public static float getToolMiningSpeed(ItemStack itemStack) {
      float f = 0.0F;
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2.isEmpty()) {
            flag = false;
         } else if (itemStack2.getItem() instanceof AxeItem && itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
            flag = true;
         } else if (itemStack2.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack2) > 1) {
            flag = true;
         } else if (itemStack2.getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else if (itemStack2.getItem() == Items.END_CRYSTAL) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag) {
            return 0.0F;
         } else if (afp$p(itemStack)) {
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
   }

   public static float getBowScoreFlameFloat(ItemStack itemStack) {
      if (itemStack == null) {
         return 0.0F;
      } else if (itemStack.isEmpty()) {
         return 0.0F;
      } else if (itemStack.getItem() instanceof BowItem) {
         float f = 10.0F;
         f += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack) * 2.0F;
         f += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
         f += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack) / 10.0F;
         f += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack) / 10.0F;
         return f + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
      } else {
         return 0.0F;
      }
   }

   public static boolean isUsableBowAmmo(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isUsableBowFiltered(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean isUsableAxeClean(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof AxeItem && !afp$p(itemStack)) {
         boolean flag;
         label48: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label48;
               }

               String string = itemStack2.getName().getString();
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

   public static int getToolDigScore(ItemStack itemStack) {
      float f = 0.0F;
      float f2;
      if (itemStack == null) {
         f2 = 0.0F;
      } else if (itemStack.isEmpty()) {
         f2 = 0.0F;
      } else {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2.isEmpty()) {
            flag = false;
         } else if (itemStack2.getItem() instanceof AxeItem && itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
            flag = true;
         } else if (itemStack2.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack2) > 1) {
            flag = true;
         } else if (itemStack2.getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else if (itemStack2.getItem() == Items.END_CRYSTAL) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag) {
            f2 = 0.0F;
         } else if (afp$p(itemStack)) {
            f2 = 0.0F;
         } else {
            if (itemStack.getItem() instanceof PickaxeItem) {
               f += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
            } else if (itemStack.getItem() instanceof AxeItem) {
               f += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
            } else {
               if (!(itemStack.getItem() instanceof ShovelItem)) {
                  f2 = 0.0F;
                  return (int)(f2 * 100.0F);
               }

               f += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
            }

            int level = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
            if (level > 0) {
               f += (float)level * 0.0075F;
            }

            f2 = f;
         }
      }

      return (int)(f2 * 100.0F);
   }

   public static boolean afo$k(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         if (itemStack.getItem() instanceof BlockItem) {
            BlockItem item = (BlockItem)itemStack.getItem();
            if (item.getBlock() instanceof SkullBlock) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean isNormalAxe(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof AxeItem && afp$p(itemStack)) {
         boolean flag;
         label73: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label73;
               }

               String string = itemStack2.getName().getString();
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
            ItemStack itemStack3 = itemStack;
            boolean flag2;
            if (itemStack3.isEmpty()) {
               flag2 = false;
            } else {
               String string2 = itemStack3.getName().getString();
               if (string2.contains("一刀")) {
                  flag2 = true;
               } else if (itemStack3.getComponents() != null && itemStack3.getComponents().toString().contains("一刀")) {
                  flag2 = true;
               } else if (itemStack3.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack3) > 100) {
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

   public static boolean isSword(ItemStack itemStack) {
      boolean flag;
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof SwordItem) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isUsableCrossbowVariant(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof CrossbowItem) {
         boolean flag;
         label47: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label47;
               }

               String string = itemStack2.getName().getString();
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

   public static int afr$k(ItemStack itemStack) {
      return EnchantmentUtil.getLevel(Enchantments.POWER, itemStack);
   }

   public static float getBowCombatScore(ItemStack itemStack) {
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

   public static boolean isUsableAxe(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof AxeItem && !afp$p(itemStack)) {
         boolean flag;
         label48: {
            ItemStack itemStack2 = itemStack;
            if (!itemStack2.isEmpty()) {
               if (itemStack2.getItem() instanceof PlayerHeadItem) {
                  flag = false;
                  break label48;
               }

               String string = itemStack2.getName().getString();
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

   public static boolean afp$p(ItemStack itemStack) {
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

   static {
      String[] strs = new String[]{"Right", "一刀", "长按点击", "Click", "选择一个队伍", "点击", "一刀", "点击使用", "再来", "再来一局", "传送", "Teleport", "使用", "离开游戏"};
   }

   public static boolean isValidScaffoldBlock(ItemStack itemStack) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BlockItem && !itemStack.getItem().equals(Items.TNT)) {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2 != null && !itemStack2.isEmpty()) {
            if (itemStack2.getItem() instanceof BlockItem blockItem) {
               BlockState defaultState = blockItem.getBlock().getDefaultState();
               ClientWorld clientWorld = MinecraftClient.getInstance().world;
               Object obj;
               if (clientWorld != null) {
                  obj = clientWorld;
               } else {
                  obj = EmptyBlockView.INSTANCE;
               }

               boolean flag2;
               if (defaultState.isFullCube((BlockView)obj, BlockPos.ORIGIN) && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
                  flag2 = false;
               } else {
                  flag2 = true;
               }

               flag = flag2;
            } else {
               flag = false;
            }
         } else {
            flag = false;
         }

         if (!flag) {
            boolean flag3;
            label63: {
               itemStack2 = itemStack;
               if (!itemStack2.isEmpty()) {
                  if (itemStack2.getItem() instanceof PlayerHeadItem) {
                     flag3 = false;
                     break label63;
                  }

                  String string = itemStack2.getName().getString();
                  if (string.contains("Click")) {
                     flag3 = false;
                     break label63;
                  }

                  if (string.contains("Right")) {
                     flag3 = false;
                     break label63;
                  }

                  if (string.contains("点击")) {
                     flag3 = false;
                     break label63;
                  }

                  if (string.contains("Teleport")) {
                     flag3 = false;
                     break label63;
                  }

                  if (string.contains("使用")) {
                     flag3 = false;
                     break label63;
                  }

                  if (string.contains("传送")) {
                     flag3 = false;
                     break label63;
                  }

                  if (string.contains("再来")) {
                     flag3 = false;
                     break label63;
                  }
               }

               flag3 = true;
            }

            if (flag3) {
               return true;
            }
         }
      }

      return false;
   }
}
