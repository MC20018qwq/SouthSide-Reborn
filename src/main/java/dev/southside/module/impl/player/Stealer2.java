package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.InventoryUtil;
import dev.southside.util.ItemUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.TimerUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.player.StealerItemUtil;
import dev.southside.util.world.BlockRaycastUtil;
import dev.southside.world.ChestTracker;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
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
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;

public class Stealer2 extends Module {
   public static TimerUtil saveIntervalTimer;
   public static TimerUtil multiStackTimer;
   public static TimerUtil closeDelayTimer;
   public final BooleanSetting useSwap = new BooleanSetting("Use Swap", false);
   public final BooleanSetting silentlyStealing = new BooleanSetting("Silently Stealing", false);
   public final BooleanSetting instant = new BooleanSetting("Instant", false);
   public final BooleanSetting smart = new BooleanSetting("Smart", false);
   public final BooleanSetting doubleClick = new BooleanSetting("DoubleClick", false);
   public final BooleanSetting doubleClickHalf = new BooleanSetting("DoubleClickHalf", false);
   public final BooleanSetting invManage = new BooleanSetting("InvManage", false);
   public final BooleanSetting invManagerBoost = new BooleanSetting("InvManager Boost", false);
   public final NumberSetting startDelay = new NumberSetting("Start Delay", 350, 0, 600, 1);
   public final NumberSetting closeDelay = new NumberSetting("Close Delay", 350, 0, 600, 1);
   public final NumberSetting minDelay = new NumberSetting("Min Delay", 80, 0, 200, 1);
   public final NumberSetting maxDelay = new NumberSetting("Max Delay", 100, 0, 200, 1);
   public final NumberSetting multiStackDelay = new NumberSetting("Multi Stack Delay", 130, 0, 200, 1);
   public final BooleanSetting enderChest = new BooleanSetting("Ender Chest", false);
   public final BooleanSetting autoDisable = new BooleanSetting("Auto Disable", false);
   public long nextClickDelay = 0L;
   public Screen screen;
   public static final double DOUBLE_VALUE = 4.5;
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = 1;
   public static final int INT_VALUE3 = 2;
   public static final int INT_VALUE4 = 3;
   public static final int INT_VALUE5 = 4;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;
   public static long LONG_VALUE;

   public boolean isBetterSwordInSlot(int n, ItemStack itemStack) {
      if (!this.isSwordOrSharpAxe(itemStack)) {
         return false;
      } else {
         ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         boolean flag;
         if (this.getMeleeAttackDamage(itemStack) > this.getMeleeAttackDamage(itemStack2)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public boolean hasMoreInSlot(int n, ItemStack itemStack) {
      ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
      if (itemStack2.isEmpty()) {
         return true;
      } else if (itemStack2.getItem() != itemStack.getItem()) {
         return true;
      } else {
         boolean flag;
         if (itemStack.getCount() > itemStack2.getCount()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public boolean isSwordOrSharpAxe(ItemStack itemStack) {
      boolean flag;
      if (!(itemStack.getItem() instanceof SwordItem) && !ItemUtil.afp$p(itemStack)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public float getBowScore(InvManager invManager, ItemStack itemStack) {
      if (itemStack == null || itemStack.isEmpty()) {
         return 0.0F;
      } else if (itemStack.getItem() instanceof CrossbowItem) {
         return StealerItemUtil.getCrossbowScore(itemStack);
      } else if (itemStack.getItem() instanceof BowItem) {
         ModeSetting bowPriority = invManager.bowPriority;
         (new Object[1])[0] = "Power Bow";
         ModeSetting modeSetting = bowPriority;
         String str = "Power Bow";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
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

            return f;
         } else {
            bowPriority = invManager.bowPriority;
            (new Object[1])[0] = "Punch Bow";
            modeSetting = bowPriority;
            str = "Punch Bow";
            if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
               float f3;
               if (itemStack == null) {
                  f3 = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f3 = 0.0F;
               } else if (itemStack.getItem() instanceof BowItem) {
                  float f4 = 10.0F;
                  f4 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack);
                  f4 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
                  f4 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
                  f4 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack) / 10.0F;
                  f3 = f4 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
               } else {
                  f3 = 0.0F;
               }

               return f3;
            } else {
               float f5;
               if (itemStack == null) {
                  f5 = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f5 = 0.0F;
               } else if (itemStack.getItem() instanceof BowItem) {
                  float f6 = 10.0F;
                  f6 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack) / 10.0F;
                  f6 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
                  f6 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
                  f6 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack);
                  f5 = f6 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
               } else {
                  f5 = 0.0F;
               }

               Float floatValue = f5;
               float f7;
               if (itemStack == null) {
                  f7 = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f7 = 0.0F;
               } else if (itemStack.getItem() instanceof BowItem) {
                  float f8 = 10.0F;
                  f8 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack);
                  f8 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
                  f8 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
                  f8 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack) / 10.0F;
                  f7 = f8 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
               } else {
                  f7 = 0.0F;
               }

               Float floatValue2 = f7;
               return Math.max(floatValue, floatValue2);
            }
         }
      } else {
         return 0.0F;
      }
   }

   public OptionalInt findOffhandSwitchSlotForItem(InvManager invManager, ItemStack itemStack) {
      if (!this.invManagerBoost.getValue() || itemStack == null || itemStack.isEmpty() || Module.minecraftClient.player == null) {
         return OptionalInt.empty();
      } else if (!invManager.areHotbarSlotsUnique()) {
         return OptionalInt.empty();
      } else {
         if (invManager.switchGoldenApple.getValue()) {
            ModeSetting offhandItems = invManager.offhandItems;
            (new Object[1])[0] = "Golden Apple";
            ModeSetting modeSetting = offhandItems;
            String str = "Golden Apple";
            if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) && itemStack.getItem() == Items.GOLDEN_APPLE) {
               int settingInt = this.getSettingInt(invManager.goldenAppleSlot);
               if (settingInt != -1 && this.hasMoreInSlot(settingInt, itemStack)) {
                  return OptionalInt.of(settingInt);
               }
            }
         }

         if (invManager.switchBlock.getValue()) {
            ModeSetting offhandItems2 = invManager.offhandItems;
            (new Object[1])[0] = "Block";
            ModeSetting modeSetting2 = offhandItems2;
            String str2 = "Block";
            if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)
               && itemStack.getItem() instanceof BlockItem blockItem
               && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
               int settingInt2 = this.getSettingInt(invManager.blockSlot);
               if (settingInt2 != -1 && this.isBetterBlockInSlot(settingInt2, itemStack)) {
                  return OptionalInt.of(settingInt2);
               }
            }
         }

         if (invManager.switchSword.getValue()) {
            int settingInt3 = this.getSettingInt(invManager.swordSlot);
            if (settingInt3 != -1 && this.isBetterSwordInSlot(settingInt3, itemStack)) {
               return OptionalInt.of(settingInt3);
            }
         }

         if (invManager.switchPickaxe.getValue() && itemStack.getItem() instanceof PickaxeItem) {
            int settingInt4 = this.getSettingInt(invManager.pickaxeSlot);
            if (settingInt4 != -1 && this.isBetterPickaxeInSlot(settingInt4, itemStack)) {
               return OptionalInt.of(settingInt4);
            }
         }

         if (invManager.switchAxe.getValue() && itemStack.getItem() instanceof AxeItem && !ItemUtil.afp$p(itemStack)) {
            int settingInt5 = this.getSettingInt(invManager.axeSlot);
            if (settingInt5 != -1 && this.isBetterAxeInSlot(settingInt5, itemStack)) {
               return OptionalInt.of(settingInt5);
            }
         }

         if (invManager.switchRod.getValue()) {
            ModeSetting offhandItems3 = invManager.offhandItems;
            (new Object[1])[0] = "Fishing Rod";
            ModeSetting modeSetting3 = offhandItems3;
            String str3 = "Fishing Rod";
            if (!modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str3) && itemStack.getItem() instanceof FishingRodItem) {
               int settingInt6 = this.getSettingInt(invManager.rodSlot);
               if (settingInt6 != -1 && this.isBetterRodInSlot(settingInt6, itemStack)) {
                  return OptionalInt.of(settingInt6);
               }
            }
         }

         if (invManager.switchBowOrCrossbow.getValue() && (itemStack.getItem() instanceof BowItem || itemStack.getItem() instanceof CrossbowItem)) {
            int settingInt7 = this.getSettingInt(invManager.bowSlot);
            if (settingInt7 != -1 && this.isBetterBowInSlot(invManager, settingInt7, itemStack)) {
               return OptionalInt.of(settingInt7);
            }
         }

         if (invManager.switchEnderPearl.getValue() && itemStack.getItem() == Items.ENDER_PEARL) {
            int settingInt8 = this.getSettingInt(invManager.enderPearlSlot);
            if (settingInt8 != -1 && this.hasMoreInSlot(settingInt8, itemStack)) {
               return OptionalInt.of(settingInt8);
            }
         }

         if (invManager.switchWaterBucket.getValue() && itemStack.getItem() == Items.WATER_BUCKET) {
            int settingInt9 = this.getSettingInt(invManager.waterBucketSlot);
            if (settingInt9 != -1 && this.hasMoreInSlot(settingInt9, itemStack)) {
               return OptionalInt.of(settingInt9);
            }
         }

         if (invManager.switchFireball.getValue() && itemStack.getItem() == Items.FIRE_CHARGE) {
            int settingInt10 = this.getSettingInt(invManager.fireballSlot);
            if (settingInt10 != -1 && this.hasMoreInSlot(settingInt10, itemStack)) {
               return OptionalInt.of(settingInt10);
            }
         }

         if (InvManager.booleanSetting.getValue() && invManager.switchEggsSnowballs.getValue()) {
            ModeSetting offhandItems4 = invManager.offhandItems;
            (new Object[1])[0] = "Projectile";
            ModeSetting modeSetting4 = offhandItems4;
            String str4 = "Projectile";
            if (!modeSetting4.options[modeSetting4.getValue()].equalsIgnoreCase(str4) && (itemStack.getItem() == Items.EGG || itemStack.getItem() == Items.SNOWBALL)) {
               int settingInt11 = this.getSettingInt(invManager.eggsSnowballsSlot);
               if (settingInt11 != -1 && this.isBetterProjectileInSlot(settingInt11, itemStack)) {
                  return OptionalInt.of(settingInt11);
               }
            }
         }

         return OptionalInt.empty();
      }
   }

   public int findContainerSlotByItem(Item item) {
      if (item != null) {
         for (Slot slot : Module.minecraftClient.player.currentScreenHandler.slots) {
            if (slot.inventory != Module.minecraftClient.player.getInventory() && !slot.getStack().isEmpty() && slot.getStack().getItem().equals(item)) {
               return slot.id;
            }
         }
      }

      return -1;
   }

   static {
      clinit$body();
   }

   public boolean isBetterAxeInSlot(int n, ItemStack itemStack) {
      if (itemStack.getItem() instanceof AxeItem && !ItemUtil.afp$p(itemStack)) {
         ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         float f = 0.0F;
         float f2;
         if (itemStack == null) {
            f2 = 0.0F;
         } else if (itemStack.isEmpty()) {
            f2 = 0.0F;
         } else {
            ItemStack itemStack3 = itemStack;
            boolean flag;
            if (itemStack3.isEmpty()) {
               flag = false;
            } else if (itemStack3.getItem() instanceof AxeItem
               && itemStack3.getItem() == Items.GOLDEN_AXE
               && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack3) > 100) {
               flag = true;
            } else if (itemStack3.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack3) > 1) {
               flag = true;
            } else if (itemStack3.getItem() == Items.TOTEM_OF_UNDYING) {
               flag = true;
            } else if (itemStack3.getItem() == Items.END_CRYSTAL) {
               flag = true;
            } else {
               flag = false;
            }

            if (flag) {
               f2 = 0.0F;
            } else if (ItemUtil.afp$p(itemStack)) {
               f2 = 0.0F;
            } else {
               label147: {
                  if (itemStack.getItem() instanceof PickaxeItem) {
                     f += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                  } else if (itemStack.getItem() instanceof AxeItem) {
                     f += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                  } else {
                     if (!(itemStack.getItem() instanceof ShovelItem)) {
                        f2 = 0.0F;
                        break label147;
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
         }

         float f3;
         if (itemStack2.getItem() instanceof AxeItem && !ItemUtil.afp$p(itemStack2)) {
            f = 0.0F;
            float f4;
            if (itemStack2 == null) {
               f4 = 0.0F;
            } else if (itemStack2.isEmpty()) {
               f4 = 0.0F;
            } else {
               ItemStack itemStack4 = itemStack2;
               boolean flag2;
               if (itemStack4.isEmpty()) {
                  flag2 = false;
               } else if (itemStack4.getItem() instanceof AxeItem
                  && itemStack4.getItem() == Items.GOLDEN_AXE
                  && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack4) > 100) {
                  flag2 = true;
               } else if (itemStack4.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack4) > 1) {
                  flag2 = true;
               } else if (itemStack4.getItem() == Items.TOTEM_OF_UNDYING) {
                  flag2 = true;
               } else if (itemStack4.getItem() == Items.END_CRYSTAL) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               if (flag2) {
                  f4 = 0.0F;
               } else if (ItemUtil.afp$p(itemStack2)) {
                  f4 = 0.0F;
               } else {
                  label154: {
                     if (itemStack2.getItem() instanceof PickaxeItem) {
                        f += itemStack2.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                     } else if (itemStack2.getItem() instanceof AxeItem) {
                        f += itemStack2.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                     } else {
                        if (!(itemStack2.getItem() instanceof ShovelItem)) {
                           f4 = 0.0F;
                           break label154;
                        }

                        f += itemStack2.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                     }

                     int level2 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack2);
                     if (level2 > 0) {
                        f += (float)level2 * 0.0075F;
                     }

                     f4 = f;
                  }
               }
            }

            f3 = f4;
         } else {
            f3 = 0.0F;
         }

         boolean flag3;
         if (f2 > f3) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         return flag3;
      } else {
         return false;
      }
   }

   public static boolean isOperationSourceSlot(Slot slot, Stealer2.SlotOperation slotOperation) {
      boolean flag;
      if (slotOperation.targetSlotId == slot.id) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public int getSettingInt(NumberSetting numberSetting) {
      if (numberSetting == null) {
         return -1;
      } else {
         int n = Math.round(numberSetting.getValue().floatValue());
         n = Math.max(1, Math.min(9, n));
         return n - 1;
      }
   }

   public boolean hasPendingInvManagerOperations(List list) {
      if (this.invManage.getValue() && this.instant.getValue()) {
         if (Module.minecraftClient.currentScreen instanceof GenericContainerScreen genericContainerScreen) {
            genericContainerScreen.getScreenHandler();
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<InvManager> clazz = InvManager.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            InvManager invManager = (InvManager)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
            if (!invManager.areHotbarSlotsUnique()) {
               this.sendChatInfo(60676290860426L, "Inv 配置错误..", new Object[0]);
               return false;
            }

            if (invManager.switchGoldenApple.getValue()) {
               ModeSetting offhandItems = invManager.offhandItems;
               (new Object[1])[0] = "Golden Apple";
               ModeSetting modeSetting = offhandItems;
               String str = "Golden Apple";
               if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                  this.addSwapOperationForItem(list, (int)(invManager.goldenAppleSlot.getValue().floatValue() - 1.0F), Items.GOLDEN_APPLE);
               }
            }

            if (invManager.switchBlock.getValue()) {
               int n = (int)(invManager.blockSlot.getValue().floatValue() - 1.0F);
               ItemStack itemStack = Module.minecraftClient.player.getInventory().main.get(n);
               ItemStack bestBlockStack = StealerItemUtil.findBestBlockStack();
               label127:
               if (bestBlockStack != null) {
                  if (bestBlockStack.getCount() <= itemStack.getCount()) {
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
                        break label127;
                     }
                  }

                  ModeSetting offhandItems2 = invManager.offhandItems;
                  (new Object[1])[0] = "Block";
                  ModeSetting modeSetting2 = offhandItems2;
                  String str2 = "Block";
                  if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
                     this.addSwapOperationForStack(list, n, bestBlockStack);
                  }
               }
            }

            if (invManager.switchSword.getValue()) {
               int n2 = (int)(invManager.swordSlot.getValue().floatValue() - 1.0F);
               ItemStack itemStack3 = Module.minecraftClient.player.getInventory().main.get(n2);
               ItemStack bestSwordStack = StealerItemUtil.findBestSwordStack();
               ItemStack bestOneShotAxeStack = StealerItemUtil.findBestOneShotAxeStack();
               if (StealerItemUtil.getAxeScore(bestOneShotAxeStack) > StealerItemUtil.getSwordScore(bestSwordStack)) {
                  bestSwordStack = bestOneShotAxeStack;
               }

               if (bestSwordStack != null) {
                  float f;
                  if (itemStack3.getItem() instanceof SwordItem) {
                     f = StealerItemUtil.getSwordScore(itemStack3);
                  } else {
                     f = StealerItemUtil.getAxeScore(itemStack3);
                  }

                  float f2;
                  if (bestSwordStack.getItem() instanceof SwordItem) {
                     f2 = StealerItemUtil.getSwordScore(bestSwordStack);
                  } else {
                     f2 = StealerItemUtil.getAxeScore(bestSwordStack);
                  }

                  if (f2 > f) {
                     this.addSwapOperationForStack(list, n2, bestSwordStack);
                  }
               }
            }

            if (invManager.switchPickaxe.getValue()) {
               int n3 = (int)(invManager.pickaxeSlot.getValue().floatValue() - 1.0F);
               ItemStack bestPickaxeStack = StealerItemUtil.findBestPickaxeStack();
               ItemStack itemStack4 = Module.minecraftClient.player.getInventory().main.get(n3);
               if (bestPickaxeStack != null
                  && bestPickaxeStack.getItem() instanceof PickaxeItem
                  && (StealerItemUtil.isCrossbow(bestPickaxeStack) > StealerItemUtil.isCrossbow(itemStack4) || !(itemStack4.getItem() instanceof PickaxeItem))) {
                  this.addSwapOperationForStack(list, n3, bestPickaxeStack);
               }
            }

            if (invManager.switchAxe.getValue()) {
               int n4 = (int)(invManager.axeSlot.getValue().floatValue() - 1.0F);
               ItemStack bestAxeStack = StealerItemUtil.findBestAxeStack();
               ItemStack itemStack5 = Module.minecraftClient.player.getInventory().main.get(n4);
               if (bestAxeStack != null
                  && bestAxeStack.getItem() instanceof AxeItem
                  && (StealerItemUtil.isCrossbow(bestAxeStack) > StealerItemUtil.isCrossbow(itemStack5) || !(itemStack5.getItem() instanceof AxeItem))) {
                  this.addSwapOperationForStack(list, n4, bestAxeStack);
               }
            }

            if (invManager.switchRod.getValue()) {
               ModeSetting offhandItems3 = invManager.offhandItems;
               (new Object[1])[0] = "Fishing Rod";
               ModeSetting modeSetting3 = offhandItems3;
               String str3 = "Fishing Rod";
               if (!modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str3)) {
                  int n5 = (int)(invManager.rodSlot.getValue().floatValue() - 1.0F);
                  ItemStack fishingRodStack = StealerItemUtil.findFishingRodStack();
                  ItemStack itemStack6 = Module.minecraftClient.player.getInventory().main.get(n5);
                  if (!(itemStack6.getItem() instanceof FishingRodItem)) {
                     this.addSwapOperationForStack(list, n5, fishingRodStack);
                  }
               }
            }

            if (invManager.switchEnderPearl.getValue()) {
               this.addSwapOperationForItem(list, (int)(invManager.enderPearlSlot.getValue().floatValue() - 1.0F), Items.ENDER_PEARL);
            }

            if (invManager.switchWaterBucket.getValue()) {
               this.addSwapOperationForItem(list, (int)(invManager.waterBucketSlot.getValue().floatValue() - 1.0F), Items.WATER_BUCKET);
            }

            if (invManager.switchFireball.getValue()) {
               this.addSwapOperationForItem(list, (int)(invManager.fireballSlot.getValue().floatValue() - 1.0F), Items.FIRE_CHARGE);
            }

            if (InvManager.booleanSetting.getValue() && invManager.switchEggsSnowballs.getValue()) {
               ModeSetting offhandItems4 = invManager.offhandItems;
               (new Object[1])[0] = "Projectile";
               ModeSetting modeSetting4 = offhandItems4;
               String str4 = "Projectile";
               if (!modeSetting4.options[modeSetting4.getValue()].equalsIgnoreCase(str4)) {
                  int n6 = (int)(invManager.eggsSnowballsSlot.getValue().floatValue() - 1.0F);
                  Item item = Items.EGG;
                  Item item2 = item;
                  if (StealerItemUtil.getAllSlots()
                        .stream()
                        .filter(StealerItemUtil::isInOtherInventory)
                        .filter(var1x -> StealerItemUtil.slotHasItem(item2, var1x))
                        .mapToInt(StealerItemUtil::getStackCount)
                        .sum()
                     > 0) {
                     this.addSwapOperationForItem(list, n6, Items.EGG);
                  } else {
                     Item item3 = Items.SNOWBALL;
                     Item item4 = item3;
                     if (StealerItemUtil.getAllSlots()
                           .stream()
                           .filter(StealerItemUtil::isInOtherInventory)
                           .filter(var1x -> StealerItemUtil.slotHasItem(item4, var1x))
                           .mapToInt(StealerItemUtil::getStackCount)
                           .sum()
                        > 0) {
                        this.addSwapOperationForItem(list, n6, Items.SNOWBALL);
                     }
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public int findContainerSlotByStack(ItemStack itemStack) {
      if (itemStack != null) {
         for (Slot slot : Module.minecraftClient.player.currentScreenHandler.slots) {
            if (slot.inventory != Module.minecraftClient.player.getInventory() && !slot.getStack().isEmpty() && slot.getStack().equals(itemStack)) {
               return slot.id;
            }
         }
      }

      return -1;
   }

   public boolean isVecInsideBlockBox(BlockPos blockPos, Vec3d vec3d) {
      StealerB.getObfuscatedState();

      try {
         double d = (double)blockPos.getX() + 0.1;
         double d2 = (double)blockPos.getY() + 0.1;
         double d3 = (double)blockPos.getZ() + 0.1;
         double d4 = (double)blockPos.getX() + 0.9;
         double d5 = (double)blockPos.getY() + 0.9;
         double d6 = (double)blockPos.getZ() + 0.9;
         if (vec3d.x >= d) {
            double d7;
            int n = (d7 = vec3d.x - d4) == 0.0 ? 0 : (d7 < 0.0 ? -1 : 1);
            if (n <= 0) {
               double d8;
               int n2 = (d8 = vec3d.y - d2) == 0.0 ? 0 : (d8 < 0.0 ? -1 : 1);
               if (n2 >= 0) {
                  double d9;
                  int n3 = (d9 = vec3d.y - d5) == 0.0 ? 0 : (d9 < 0.0 ? -1 : 1);
                  if (n3 <= 0) {
                     double d10;
                     int n4 = (d10 = vec3d.z - d3) == 0.0 ? 0 : (d10 < 0.0 ? -1 : 1);
                     if (n4 >= 0) {
                        double d11;
                        int n5 = (d11 = vec3d.z - d6) == 0.0 ? 0 : (d11 < 0.0 ? -1 : 1);
                        if (n5 <= 0) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      } catch (Exception exception) {
         return false;
      }
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      this.linkMinMax(this.minDelay, this.maxDelay);
   }

   public boolean isContainerEmptyForStealer(GenericContainerScreenHandler genericContainerScreenHandler) {
      for (int i = 0; i < genericContainerScreenHandler.getRows() * 9; i++) {
         ItemStack stack = genericContainerScreenHandler.getSlot(i).getStack();
         if (!stack.isEmpty() && shouldConsiderItem(stack) && this.shouldStealItem(genericContainerScreenHandler, stack)) {
            return false;
         }
      }

      return true;
   }

   public boolean isBetterBlockInSlot(int n, ItemStack itemStack) {
      if (itemStack.getItem() instanceof BlockItem blockItem && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
         ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         if (itemStack2.getItem() instanceof BlockItem blockItem2 && !Scaffold.excludedBlocks.contains(blockItem2.getBlock())) {
            boolean flag;
            if (itemStack.getCount() > itemStack2.getCount()) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }

         return true;
      }

      return false;
   }

   public static boolean isOperationTargetSlot2(Slot slot, Stealer2.SlotOperation slotOperation) {
      boolean flag;
      if (slotOperation.targetSlotId == slot.id) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public int toScreenHandlerSlot(int n) {
      int n2 = Module.minecraftClient.player.currentScreenHandler.slots.size();
      return n < 9 ? n2 - 9 + n : n2 - 45 + n;
   }

   public boolean swapAndQuickMoveSlot(int n, int n2, int n3) {
      if (Module.minecraftClient.interactionManager == null || Module.minecraftClient.player == null) {
         return false;
      } else if (n3 >= 0 && n3 <= 8) {
         Module.minecraftClient.interactionManager.clickSlot(n, n2, n3, SlotActionType.SWAP, Module.minecraftClient.player);
         if (Module.minecraftClient.player.currentScreenHandler == null) {
            return false;
         } else {
            Slot slot = Module.minecraftClient.player.currentScreenHandler.getSlot(n2);
            if (slot != null && !slot.getStack().isEmpty()) {
               Module.minecraftClient.interactionManager.clickSlot(n, n2, 0, SlotActionType.QUICK_MOVE, Module.minecraftClient.player);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean isOperationSourceSlotId(Integer integer, Stealer2.SlotOperation slotOperation) {
      boolean flag;
      if (slotOperation.slotId == integer) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isChestScreen(Screen screen) {
      if (!(screen instanceof GenericContainerScreen genericContainerScreen)) {
         return false;
      } else {
         String string = genericContainerScreen.getTitle().getString();
         String string2 = Text.translatable("container.chest").getString();
         String string3 = Text.translatable("container.chestDouble").getString();
         boolean flag;
         if (!string.equals(string2) && !string.equals(string3) && !string.equals("Chest")) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   public boolean isBetterRodInSlot(int n, ItemStack itemStack) {
      if (!(itemStack.getItem() instanceof FishingRodItem)) {
         return false;
      } else {
         ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         boolean flag;
         if (!(itemStack2.getItem() instanceof FishingRodItem)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public void addQuickMoveOperation(List list, ItemStack itemStack) {
      boolean flag;
      label64: {
         ItemStack itemStack2 = itemStack;
         if (!itemStack2.isEmpty()) {
            if (itemStack2.getItem() instanceof PlayerHeadItem) {
               flag = false;
               break label64;
            }

            String string = itemStack2.getName().getString();
            if (string.contains("Click")) {
               flag = false;
               break label64;
            }

            if (string.contains("Right")) {
               flag = false;
               break label64;
            }

            if (string.contains("点击")) {
               flag = false;
               break label64;
            }

            if (string.contains("Teleport")) {
               flag = false;
               break label64;
            }

            if (string.contains("使用")) {
               flag = false;
               break label64;
            }

            if (string.contains("传送")) {
               flag = false;
               break label64;
            }

            if (string.contains("再来")) {
               flag = false;
               break label64;
            }
         }

         flag = true;
      }

      if (flag) {
         ItemStack itemStack3 = itemStack;
         int n;
         if (itemStack3 == null) {
            n = -1;
         } else {
            int n2 = 0;

            while (true) {
               if (n2 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                  n = -1;
                  break;
               }

               if (ItemUtil.minecraftClient.player.getInventory().main.get(n2) == itemStack3) {
                  n = n2;
                  break;
               }

               n2++;
            }
         }

         if (n != -1) {
            list.add(new Stealer2.SlotOperation(this.toScreenHandlerSlot(n), -1, 0, null));
         }
      }
   }

   public boolean isChestLikeBlock(BlockState blockState) {
      boolean flag;
      if (!(blockState.getBlock() instanceof ChestBlock) && !(blockState.getBlock() instanceof EnderChestBlock) && !(blockState.getBlock() instanceof ShulkerBoxBlock)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void addSwapOperationForStack(List list, int n, ItemStack itemStack) {
      ItemStack itemStack2;
      boolean flag;
      label48: {
         itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         ItemStack itemStack3 = itemStack2;
         if (!itemStack3.isEmpty()) {
            if (itemStack3.getItem() instanceof PlayerHeadItem) {
               flag = false;
               break label48;
            }

            String string = itemStack3.getName().getString();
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

      if (flag && itemStack != itemStack2) {
         int n2 = this.findContainerSlotByStack(itemStack);
         if (n2 != -1) {
            list.add(new Stealer2.SlotOperation(n2, this.toScreenHandlerSlot(n), 1, itemStack));
         }
      }
   }

   public void addSwapOperationForItem(List list, int n, Item item) {
      ItemStack itemStack;
      boolean flag;
      label52: {
         itemStack = Module.minecraftClient.player.getInventory().main.get(n);
         ItemStack itemStack2 = itemStack;
         if (!itemStack2.isEmpty()) {
            if (itemStack2.getItem() instanceof PlayerHeadItem) {
               flag = false;
               break label52;
            }

            String string = itemStack2.getName().getString();
            if (string.contains("Click")) {
               flag = false;
               break label52;
            }

            if (string.contains("Right")) {
               flag = false;
               break label52;
            }

            if (string.contains("点击")) {
               flag = false;
               break label52;
            }

            if (string.contains("Teleport")) {
               flag = false;
               break label52;
            }

            if (string.contains("使用")) {
               flag = false;
               break label52;
            }

            if (string.contains("传送")) {
               flag = false;
               break label52;
            }

            if (string.contains("再来")) {
               flag = false;
               break label52;
            }
         }

         flag = true;
      }

      if (flag) {
         int n2 = this.findContainerSlotByItem(item);
         if (n2 != -1) {
            ItemStack stack = Module.minecraftClient.player.currentScreenHandler.getSlot(n2).getStack();
            if (itemStack.getItem() != item || itemStack.getCount() < stack.getCount()) {
               list.add(new Stealer2.SlotOperation(n2, this.toScreenHandlerSlot(n), 1, stack));
            }
         }
      }
   }

   public Stealer2() {
      super(Category.Player, "Stealer", "打不过zen");
   }

   public boolean isBetterBowInSlot(InvManager invManager, int n, ItemStack itemStack) {
      StealerB.getObfuscatedState();
      float bowScore = this.getBowScore(invManager, itemStack);
      if (bowScore <= 0.0F) {
         return false;
      } else {
         ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         float bowScore2 = this.getBowScore(invManager, itemStack2);
         boolean flag;
         if (bowScore > bowScore2) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   @EventTarget(
      priority = 1
   )
   public void onMotion(MotionEvent motionEvent) {
      if (!motionEvent.getPhase().equals(EventPhase.POST)) {
         if (this.autoDisable.getValue() && Module.minecraftClient.world != null) {
            if (!Module.minecraftClient.player.isAlive()) {
               this.setEnabledSilently(false);
               return;
            }

            if (Module.minecraftClient.player.age <= 1) {
               this.setEnabledSilently(false);
            }
         }

         ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();
         Screen currentScreen = Module.minecraftClient.currentScreen;
         if (currentScreen instanceof GenericContainerScreen genericContainerScreen) {
            GenericContainerScreenHandler screenHandler = genericContainerScreen.getScreenHandler();
            if (currentScreen != this.screen) {
               saveIntervalTimer.reset();
               this.nextClickDelay = (long)this.startDelay.getValue().floatValue();
            } else {
               String string = genericContainerScreen.getTitle().getString();
               String string2 = Text.translatable("container.chest").getString();
               String string3 = Text.translatable("container.chestDouble").getString();
               String string4 = Text.translatable("container.enderchest").getString();
               if (string.equals(string2) || string.equals(string3) || string.equals("Chest") || this.enderChest.getValue() && string.equals(string4)) {
                  if (!this.instant.getValue() && this.isContainerEmptyForStealer(screenHandler) && saveIntervalTimer.hasElapsed(this.nextClickDelay)) {
                     if (closeDelayTimer.hasElapsed((long)this.closeDelay.getValue().intValue())) {
                        chestTracker.flushOpenedChests();
                        Module.minecraftClient.player.closeHandledScreen();
                        closeDelayTimer.reset();
                     }
                  } else if (this.instant.getValue() && saveIntervalTimer.hasElapsed(this.nextClickDelay)) {
                     boolean flag = true;
                     CopyOnWriteArrayList<Stealer2.SlotOperation> slotOperations = new CopyOnWriteArrayList<>();
                     this.buildStealOperations(slotOperations, screenHandler);
                     if (slotOperations.isEmpty()) {
                        if (saveIntervalTimer.hasElapsed(this.nextClickDelay)) {
                           if (this.instant.getValue() && InventoryUtil.isInventoryFull(Module.minecraftClient.player.getInventory())) {
                              Module.minecraftClient.player.closeHandledScreen();
                              this.sendChatCaution(104986827456796L, "The inventory is full while instant stealing.", new Object[0]);
                              this.sendChatCaution(104986827456796L, "Please clean your inventory and reopen the chest", new Object[0]);
                              return;
                           }

                           if (closeDelayTimer.hasElapsed((long)this.closeDelay.getValue().intValue())) {
                              chestTracker.flushOpenedChests();
                              Module.minecraftClient.player.closeHandledScreen();
                              closeDelayTimer.reset();
                           }
                        }

                        return;
                     }

                     for (Stealer2.SlotOperation slotOperation : slotOperations) {
                        switch (slotOperation.operationType) {
                           case 0:
                              int emptyContainerSlot = this.findEmptyContainerSlot();
                              if (emptyContainerSlot == -1) {
                                 continue;
                              }

                              Module.minecraftClient
                                 .interactionManager
                                 .clickSlot(
                                    Module.minecraftClient.player.currentScreenHandler.syncId,
                                    slotOperation.slotId,
                                    40,
                                    SlotActionType.SWAP,
                                    Module.minecraftClient.player
                                 );
                              Module.minecraftClient
                                 .interactionManager
                                 .clickSlot(
                                    Module.minecraftClient.player.currentScreenHandler.syncId, emptyContainerSlot, 40, SlotActionType.SWAP, Module.minecraftClient.player
                                 );
                              break;
                           case 1:
                              Module.minecraftClient
                                 .interactionManager
                                 .clickSlot(
                                    Module.minecraftClient.player.currentScreenHandler.syncId,
                                    slotOperation.slotId,
                                    40,
                                    SlotActionType.SWAP,
                                    Module.minecraftClient.player
                                 );
                              if (!Module.minecraftClient.player.getInventory().offHand.get(0).isEmpty()) {
                                 Module.minecraftClient
                                    .interactionManager
                                    .clickSlot(
                                       Module.minecraftClient.player.currentScreenHandler.syncId,
                                       slotOperation.targetSlotId,
                                       40,
                                       SlotActionType.SWAP,
                                       Module.minecraftClient.player
                                    );
                                 if (this.doubleClick.getValue() && slotOperation.itemStack != null) {
                                    boolean flag2;
                                    if (!slotOperation.itemStack.isEmpty() && slotOperation.itemStack.getCount() < slotOperation.itemStack.getMaxCount()) {
                                       flag2 = true;
                                    } else {
                                       flag2 = false;
                                    }

                                    if (flag2) {
                                       Module.minecraftClient
                                          .interactionManager
                                          .clickSlot(
                                             Module.minecraftClient.player.currentScreenHandler.syncId,
                                             slotOperation.targetSlotId,
                                             0,
                                             SlotActionType.PICKUP,
                                             Module.minecraftClient.player
                                          );
                                       Module.minecraftClient
                                          .interactionManager
                                          .clickSlot(
                                             Module.minecraftClient.player.currentScreenHandler.syncId,
                                             slotOperation.targetSlotId,
                                             0,
                                             SlotActionType.PICKUP_ALL,
                                             Module.minecraftClient.player
                                          );
                                       if (this.doubleClickHalf.getValue()) {
                                          Module.minecraftClient
                                             .interactionManager
                                             .clickSlot(
                                                Module.minecraftClient.player.currentScreenHandler.syncId,
                                                slotOperation.targetSlotId,
                                                0,
                                                SlotActionType.PICKUP,
                                                Module.minecraftClient.player
                                             );
                                       }
                                    }
                                 }
                              }
                              break;
                           case 2:
                              Module.minecraftClient
                                 .interactionManager
                                 .clickSlot(
                                    Module.minecraftClient.player.currentScreenHandler.syncId,
                                    slotOperation.slotId,
                                    40,
                                    SlotActionType.SWAP,
                                    Module.minecraftClient.player
                                 );
                              break;
                           case 3:
                              Module.minecraftClient
                                 .interactionManager
                                 .clickSlot(
                                    Module.minecraftClient.player.currentScreenHandler.syncId,
                                    slotOperation.slotId,
                                    0,
                                    SlotActionType.QUICK_MOVE,
                                    Module.minecraftClient.player
                                 );
                              if (this.smart.getValue()) {
                                 saveIntervalTimer.reset();
                                 this.randomizeNextClickDelay();
                                 return;
                              }
                              break;
                           case 4:
                              this.swapAndQuickMoveSlot(Module.minecraftClient.player.currentScreenHandler.syncId, slotOperation.slotId, slotOperation.targetSlotId);
                        }

                        this.buildStealOperations(slotOperations, screenHandler);
                        if (slotOperations.isEmpty()) {
                           if (saveIntervalTimer.hasElapsed(this.nextClickDelay)) {
                              if (this.instant.getValue() && InventoryUtil.isInventoryFull(Module.minecraftClient.player.getInventory())) {
                                 Module.minecraftClient.player.closeHandledScreen();
                                 this.sendChatCaution(104986827456796L, "The inventory is full while instant stealing.", new Object[0]);
                                 this.sendChatCaution(104986827456796L, "Please clean your inventory and reopen the chest", new Object[0]);
                                 break;
                              }

                              if (closeDelayTimer.hasElapsed((long)this.closeDelay.getValue().intValue())) {
                                 chestTracker.flushOpenedChests();
                                 Module.minecraftClient.player.closeHandledScreen();
                                 closeDelayTimer.reset();
                              }
                           }

                           flag = false;
                           break;
                        }
                     }

                     if (flag) {
                        saveIntervalTimer.reset();
                        this.randomizeNextClickDelay();
                     }
                  } else {
                     List<Integer> integers = IntStream.range(0, screenHandler.getRows() * 9).boxed().collect(Collectors.toList());
                     Collections.shuffle(integers);

                     for (Integer slotOperationIterator : integers) {
                        ItemStack stack = screenHandler.getSlot(slotOperationIterator).getStack();
                        if (shouldConsiderItem(stack) && this.shouldStealItem(screenHandler, stack) && saveIntervalTimer.hasElapsed(this.nextClickDelay)) {
                           if (this.invManagerBoost.getValue() && this.tryInvManagerSwap(screenHandler, slotOperationIterator, stack)) {
                              saveIntervalTimer.reset();
                              this.randomizeNextClickDelay();
                              break;
                           }

                           boolean flag3;
                           if (!this.instant.getValue()) {
                              flag3 = true;
                           } else {
                              flag3 = false;
                           }

                           if (this.useSwap.getValue()) {
                              int n = findEmptyHotbarSlot();
                              if (n == -1 || n + 18 >= 54) {
                                 Module.minecraftClient.player.closeHandledScreen();
                              } else if (stack.getMaxCount() <= 1) {
                                 if (n < 9) {
                                    Module.minecraftClient
                                       .interactionManager
                                       .clickSlot(screenHandler.syncId, slotOperationIterator, n, SlotActionType.SWAP, Module.minecraftClient.player);
                                 } else {
                                    Module.minecraftClient
                                       .interactionManager
                                       .clickSlot(screenHandler.syncId, n + 18, 8, SlotActionType.SWAP, Module.minecraftClient.player);
                                    Module.minecraftClient
                                       .interactionManager
                                       .clickSlot(screenHandler.syncId, slotOperationIterator, 8, SlotActionType.SWAP, Module.minecraftClient.player);
                                 }
                              } else if (multiStackTimer.hasElapsed(this.multiStackDelay.getValue().longValue())) {
                                 Module.minecraftClient
                                    .interactionManager
                                    .clickSlot(screenHandler.syncId, slotOperationIterator, 0, SlotActionType.QUICK_MOVE, Module.minecraftClient.player);
                                 multiStackTimer.reset();
                              }
                           } else {
                              Module.minecraftClient
                                 .interactionManager
                                 .clickSlot(screenHandler.syncId, slotOperationIterator, 0, SlotActionType.QUICK_MOVE, Module.minecraftClient.player);
                           }

                           if (flag3) {
                              saveIntervalTimer.reset();
                              this.randomizeNextClickDelay();
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }

         this.screen = currentScreen;
      }
   }

   public static boolean isOperationTargetSlot(Slot slot, Stealer2.SlotOperation slotOperation) {
      boolean flag;
      if (slotOperation.targetSlotId == slot.id) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void buildStealOperations(List list, GenericContainerScreenHandler genericContainerScreenHandler) {
      list.clear();
      List<Integer> integers = IntStream.range(0, genericContainerScreenHandler.getRows() * 9).boxed().collect(Collectors.toList());
      Collections.shuffle(integers);
      boolean flag;
      if (this.invManage.getValue()) {
         boolean flag2;
         if (!this.hasPendingInvManagerOperations(list)) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         flag = flag2;
         ArrayList<Stealer2.SlotOperation> slotOperations = new ArrayList<>();
         if (!flag2) {
            this.addOffhandItemOperation(slotOperations);
         }

         for (Integer integer : integers) {
            Stealer2.SlotOperation slotIterator = slotOperations.stream().filter(var1x -> isOperationSourceSlotId2(integer, var1x)).findFirst().orElse(null);
            Stealer2.SlotOperation slotOperation = ((List<Stealer2.SlotOperation>) list).stream().filter(var1x -> isOperationSourceSlotId(integer, var1x)).findFirst().orElse(slotIterator);
            if (slotOperation == null) {
               ItemStack stack = genericContainerScreenHandler.getSlot(integer).getStack();
               if (shouldConsiderItem(stack)
                  && this.shouldStealItem(genericContainerScreenHandler, stack)
                  && (!this.invManagerBoost.getValue() || !this.addOffhandSwitchOperation(list, integer, stack))) {
                  for (Slot slot : Module.minecraftClient.player.currentScreenHandler.slots) {
                     if (slot.inventory == Module.minecraftClient.player.getInventory() && slot.getStack().isEmpty()) {
                        Stealer2.SlotOperation slotOperation2 = slotOperations.stream().filter(var1x -> isOperationTargetSlot2(slot, var1x)).findFirst().orElse(null);
                        Stealer2.SlotOperation slotOperation3 = ((List<Stealer2.SlotOperation>) list).stream().filter(var1x -> isOperationSourceSlot(slot, var1x)).findFirst().orElse(slotOperation2);
                        if (slotOperation3 == null) {
                           list.add(new Stealer2.SlotOperation(integer, 0, 3, stack));
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (!flag2) {
            this.addOffhandItemOperation(list);
         }
      } else {
         flag = true;
      }

      if (flag) {
         for (Integer integer2 : integers) {
            ItemStack stack2 = genericContainerScreenHandler.getSlot(integer2).getStack();
            if (shouldConsiderItem(stack2)
               && this.shouldStealItem(genericContainerScreenHandler, stack2)
               && (!this.invManagerBoost.getValue() || !this.addOffhandSwitchOperation(list, integer2, stack2))) {
               for (Slot slot2 : Module.minecraftClient.player.currentScreenHandler.slots) {
                  if (slot2.inventory == Module.minecraftClient.player.getInventory() && slot2.getStack().isEmpty()) {
                     Stealer2.SlotOperation slotOperation4 = ((List<Stealer2.SlotOperation>) list).stream().filter(var1x -> isOperationTargetSlot(slot2, var1x)).findFirst().orElse(null);
                     if (slotOperation4 == null) {
                        boolean flag3;
                        if (!stack2.isEmpty() && stack2.getCount() < stack2.getMaxCount()) {
                           flag3 = true;
                        } else {
                           flag3 = false;
                        }

                        if (flag3 && this.smart.getValue()) {
                           list.add(new Stealer2.SlotOperation(integer2, -1, 3, stack2));
                        } else {
                           list.add(new Stealer2.SlotOperation(integer2, 0, 3, stack2));
                        }
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   public void randomizeNextClickDelay() {
      long l = Math.min(this.minDelay.getValue().longValue(), this.maxDelay.getValue().longValue());
      long l2 = Math.max(this.minDelay.getValue().longValue(), this.maxDelay.getValue().longValue());
      if (l2 < 0L) {
         l2 = 0L;
      }

      if (l < 0L) {
         l = 0L;
      }

      if (l2 < l) {
         long l3 = l;
         l = l2;
         l2 = l3;
      }

      this.nextClickDelay = ThreadLocalRandom.current().nextLong(l, l2 + 1L);
   }

   public boolean addOffhandSwitchOperation(List list, int n, ItemStack itemStack) {
      StealerB.getObfuscatedState();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<InvManager> clazz = InvManager.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      InvManager invManager = (InvManager)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (invManager == null) {
         return false;
      } else {
         OptionalInt optionalInt = this.findOffhandSwitchSlotForItem(invManager, itemStack);
         if (optionalInt.isEmpty()) {
            return false;
         } else {
            list.add(new Stealer2.SlotOperation(n, optionalInt.getAsInt(), 4, itemStack));
            return true;
         }
      }
   }

   public static boolean isOperationSourceSlotId2(Integer integer, Stealer2.SlotOperation slotOperation) {
      boolean flag;
      if (slotOperation.slotId == integer) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean hasClickedRecently() {
      boolean flag;
      if (!saveIntervalTimer.hasElapsed(150L)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public float getMeleeAttackDamage(ItemStack itemStack) {
      if (itemStack == null || itemStack.isEmpty()) {
         return 0.0F;
      } else if (itemStack.getItem() instanceof SwordItem) {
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

         return f2;
      } else if (ItemUtil.afp$p(itemStack)) {
         ItemStack itemStack3 = itemStack;
         float f3 = 0.0F;
         float f4;
         if (itemStack3 == null) {
            f4 = 0.0F;
         } else if (itemStack3.isEmpty()) {
            f4 = 0.0F;
         } else {
            if (itemStack3.getItem() instanceof AxeItem && ItemUtil.afp$p(itemStack3)) {
               Hand hand3 = Hand.MAIN_HAND;
               RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
               Float floatValue2 = f3;
               ItemStack itemStack4 = itemStack3;
               RegistryEntry registryEntry4 = registryEntry3;
               Hand hand4 = hand3;
               EquipmentSlot equipmentSlot2;
               if (hand4.equals(Hand.MAIN_HAND)) {
                  equipmentSlot2 = EquipmentSlot.MAINHAND;
               } else {
                  equipmentSlot2 = EquipmentSlot.OFFHAND;
               }

               double d2;
               if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry4)) {
                  d2 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry4);
               } else {
                  d2 = 0.0;
               }

               AttributeModifiersComponent orDefault2 = itemStack4.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
               Double doubleValue2 = orDefault2.applyOperations(d2, equipmentSlot2);
               f3 = floatValue2 + (float)doubleValue2.doubleValue();
            }

            int level2 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack3);
            if (level2 > 0) {
               f3 += 1.25F * (float)level2;
            }

            f4 = f3;
         }

         return f4;
      } else {
         return 0.0F;
      }
   }

   public boolean shouldStealItem(GenericContainerScreenHandler genericContainerScreenHandler, ItemStack itemStack) {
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

      if (!flag && !ItemUtil.afp$p(itemStack)) {
         for (int i = 0; i < genericContainerScreenHandler.getRows() * 9; i++) {
            ItemStack stack = genericContainerScreenHandler.getSlot(i).getStack();
            if (itemStack.getItem() instanceof ArmorItem && stack.getItem() instanceof ArmorItem) {
               int n = 0;
               float f;
               if (itemStack == null) {
                  f = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f = 0.0F;
               } else {
                  if (itemStack.getItem() instanceof ArmorItem) {
                     ItemStack itemStacks = itemStack;
                     EquippableComponent equippableComponent = itemStacks.get(DataComponentTypes.EQUIPPABLE);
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
                  f = (float)n;
               }

               itemStack2 = itemStack;
               EquipmentSlot equipmentSlot = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
               EquipmentSlot equipmentSlot2 = equipmentSlot;
               float f2;
               if (equipmentSlot2 == EquipmentSlot.HEAD) {
                  ItemStack itemStack3 = ItemUtil.minecraftClient.player.getInventory().armor.get(3);
                  int n2 = 0;
                  float f3;
                  if (itemStack3 == null) {
                     f3 = 0.0F;
                  } else if (itemStack3.isEmpty()) {
                     f3 = 0.0F;
                  } else {
                     if (itemStack3.getItem() instanceof ArmorItem) {
                        ItemStack itemStack4 = itemStack3;
                        EquippableComponent equippableComponent2 = itemStack4.get(DataComponentTypes.EQUIPPABLE);
                        RegistryKey registryKey2;
                        if (equippableComponent2 != null) {
                           registryKey2 = equippableComponent2.assetId().orElse(null);
                        } else {
                           registryKey2 = null;
                        }

                        if (registryKey2 != null) {
                           if (EquipmentAssetKeys.LEATHER.equals(registryKey2)) {
                              n2 += 100;
                           } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey2)) {
                              n2 += 200;
                           } else if (EquipmentAssetKeys.IRON.equals(registryKey2)) {
                              n2 += 400;
                           } else if (EquipmentAssetKeys.GOLD.equals(registryKey2)) {
                              n2 += 300;
                           } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey2)) {
                              n2 += 500;
                           } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey2)) {
                              n2 += 600;
                           }
                        }
                     }

                     n2 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack3);
                     f3 = (float)n2;
                  }

                  f2 = f3;
               } else if (equipmentSlot2 == EquipmentSlot.CHEST) {
                  ItemStack itemStack5 = ItemUtil.minecraftClient.player.getInventory().armor.get(2);
                  int n3 = 0;
                  float f4;
                  if (itemStack5 == null) {
                     f4 = 0.0F;
                  } else if (itemStack5.isEmpty()) {
                     f4 = 0.0F;
                  } else {
                     if (itemStack5.getItem() instanceof ArmorItem) {
                        ItemStack itemStack6 = itemStack5;
                        EquippableComponent equippableComponent3 = itemStack6.get(DataComponentTypes.EQUIPPABLE);
                        RegistryKey registryKey3;
                        if (equippableComponent3 != null) {
                           registryKey3 = equippableComponent3.assetId().orElse(null);
                        } else {
                           registryKey3 = null;
                        }

                        if (registryKey3 != null) {
                           if (EquipmentAssetKeys.LEATHER.equals(registryKey3)) {
                              n3 += 100;
                           } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey3)) {
                              n3 += 200;
                           } else if (EquipmentAssetKeys.IRON.equals(registryKey3)) {
                              n3 += 400;
                           } else if (EquipmentAssetKeys.GOLD.equals(registryKey3)) {
                              n3 += 300;
                           } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey3)) {
                              n3 += 500;
                           } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey3)) {
                              n3 += 600;
                           }
                        }
                     }

                     n3 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack5);
                     f4 = (float)n3;
                  }

                  f2 = f4;
               } else if (equipmentSlot2 == EquipmentSlot.LEGS) {
                  ItemStack itemStack7 = ItemUtil.minecraftClient.player.getInventory().armor.get(1);
                  int n4 = 0;
                  float f5;
                  if (itemStack7 == null) {
                     f5 = 0.0F;
                  } else if (itemStack7.isEmpty()) {
                     f5 = 0.0F;
                  } else {
                     if (itemStack7.getItem() instanceof ArmorItem) {
                        ItemStack itemStack8 = itemStack7;
                        EquippableComponent equippableComponent4 = itemStack8.get(DataComponentTypes.EQUIPPABLE);
                        RegistryKey registryKey4;
                        if (equippableComponent4 != null) {
                           registryKey4 = equippableComponent4.assetId().orElse(null);
                        } else {
                           registryKey4 = null;
                        }

                        if (registryKey4 != null) {
                           if (EquipmentAssetKeys.LEATHER.equals(registryKey4)) {
                              n4 += 100;
                           } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey4)) {
                              n4 += 200;
                           } else if (EquipmentAssetKeys.IRON.equals(registryKey4)) {
                              n4 += 400;
                           } else if (EquipmentAssetKeys.GOLD.equals(registryKey4)) {
                              n4 += 300;
                           } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey4)) {
                              n4 += 500;
                           } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey4)) {
                              n4 += 600;
                           }
                        }
                     }

                     n4 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack7);
                     f5 = (float)n4;
                  }

                  f2 = f5;
               } else if (equipmentSlot2 == EquipmentSlot.FEET) {
                  ItemStack itemStack9 = ItemUtil.minecraftClient.player.getInventory().armor.get(0);
                  int n5 = 0;
                  float f6;
                  if (itemStack9 == null) {
                     f6 = 0.0F;
                  } else if (itemStack9.isEmpty()) {
                     f6 = 0.0F;
                  } else {
                     if (itemStack9.getItem() instanceof ArmorItem) {
                        ItemStack itemStack10 = itemStack9;
                        EquippableComponent equippableComponent5 = itemStack10.get(DataComponentTypes.EQUIPPABLE);
                        RegistryKey registryKey5;
                        if (equippableComponent5 != null) {
                           registryKey5 = equippableComponent5.assetId().orElse(null);
                        } else {
                           registryKey5 = null;
                        }

                        if (registryKey5 != null) {
                           if (EquipmentAssetKeys.LEATHER.equals(registryKey5)) {
                              n5 += 100;
                           } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey5)) {
                              n5 += 200;
                           } else if (EquipmentAssetKeys.IRON.equals(registryKey5)) {
                              n5 += 400;
                           } else if (EquipmentAssetKeys.GOLD.equals(registryKey5)) {
                              n5 += 300;
                           } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey5)) {
                              n5 += 500;
                           } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey5)) {
                              n5 += 600;
                           }
                        }
                     }

                     n5 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack9);
                     f6 = (float)n5;
                  }

                  f2 = f6;
               } else {
                  f2 = 0.0F;
               }

               if (f2 >= f) {
                  return false;
               }

               itemStack2 = itemStack;
               EquipmentSlot equipmentSlot3 = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
               EquipmentSlot equipmentSlot4 = equipmentSlot3;
               ArrayList<ItemStack> itemStacksx = new ArrayList<>(40);
               itemStacksx.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacksx.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f7 = itemStacksx.stream()
                  .filter(var1x -> ItemUtil.isArmorForSlot(equipmentSlot4, var1x))
                  .map(ItemUtil::getArmorScore)
                  .max(Float::compareTo)
                  .orElse(0.0F);
               boolean flag2;
               if (!(f < f7)) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               return flag2;
            }

            if (itemStack.getItem() instanceof SwordItem && stack.getItem() instanceof SwordItem) {
               float f8 = 0.0F;
               float f9;
               if (stack == null) {
                  f9 = 0.0F;
               } else if (stack.isEmpty()) {
                  f9 = 0.0F;
               } else {
                  if (stack.getItem() instanceof SwordItem) {
                     Hand hand = Hand.MAIN_HAND;
                     RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
                     Float floatValue = f8;
                     ItemStack itemStack11 = stack;
                     RegistryEntry registryEntry2 = registryEntry;
                     Hand hand2 = hand;
                     EquipmentSlot equipmentSlot5;
                     if (hand2.equals(Hand.MAIN_HAND)) {
                        equipmentSlot5 = EquipmentSlot.MAINHAND;
                     } else {
                        equipmentSlot5 = EquipmentSlot.OFFHAND;
                     }

                     double d;
                     if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                        d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
                     } else {
                        d = 0.0;
                     }

                     AttributeModifiersComponent orDefault = itemStack11.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                     Double doubleValue = orDefault.applyOperations(d, equipmentSlot5);
                     f8 = floatValue + (float)doubleValue.doubleValue();
                  }

                  int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
                  if (level > 0) {
                     f8 += 1.25F * (float)level;
                  }

                  f9 = f8;
               }

               Float floatValue2 = f9;
               f8 = 0.0F;
               float f10;
               if (itemStack == null) {
                  f10 = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f10 = 0.0F;
               } else {
                  if (itemStack.getItem() instanceof SwordItem) {
                     Hand hand3 = Hand.MAIN_HAND;
                     RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
                     Float floatValue3 = f8;
                     ItemStack itemStack12 = itemStack;
                     RegistryEntry registryEntry4 = registryEntry3;
                     Hand hand4 = hand3;
                     EquipmentSlot equipmentSlot6;
                     if (hand4.equals(Hand.MAIN_HAND)) {
                        equipmentSlot6 = EquipmentSlot.MAINHAND;
                     } else {
                        equipmentSlot6 = EquipmentSlot.OFFHAND;
                     }

                     double d2;
                     if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry4)) {
                        d2 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry4);
                     } else {
                        d2 = 0.0;
                     }

                     AttributeModifiersComponent orDefault2 = itemStack12.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                     Double doubleValue2 = orDefault2.applyOperations(d2, equipmentSlot6);
                     f8 = floatValue3 + (float)doubleValue2.doubleValue();
                  }

                  int level2 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
                  if (level2 > 0) {
                     f8 += 1.25F * (float)level2;
                  }

                  f10 = f8;
               }

               Float floatValue4 = f10;
               if (floatValue2 > floatValue4) {
                  return false;
               }
            } else if (itemStack.getItem() instanceof PickaxeItem && stack.getItem() instanceof PickaxeItem) {
               float f11 = 0.0F;
               float f12;
               if (stack == null) {
                  f12 = 0.0F;
               } else if (stack.isEmpty()) {
                  f12 = 0.0F;
               } else {
                  ItemStack itemStack13 = stack;
                  boolean flag3;
                  if (itemStack13.isEmpty()) {
                     flag3 = false;
                  } else if (itemStack13.getItem() instanceof AxeItem
                     && itemStack13.getItem() == Items.GOLDEN_AXE
                     && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack13) > 100) {
                     flag3 = true;
                  } else if (itemStack13.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack13) > 1) {
                     flag3 = true;
                  } else if (itemStack13.getItem() == Items.TOTEM_OF_UNDYING) {
                     flag3 = true;
                  } else if (itemStack13.getItem() == Items.END_CRYSTAL) {
                     flag3 = true;
                  } else {
                     flag3 = false;
                  }

                  if (flag3) {
                     f12 = 0.0F;
                  } else if (ItemUtil.afp$p(stack)) {
                     f12 = 0.0F;
                  } else {
                     label742: {
                        if (stack.getItem() instanceof PickaxeItem) {
                           f11 += stack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                        } else if (stack.getItem() instanceof AxeItem) {
                           f11 += stack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                        } else {
                           if (!(stack.getItem() instanceof ShovelItem)) {
                              f12 = 0.0F;
                              break label742;
                           }

                           f11 += stack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                        }

                        int level3 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, stack);
                        if (level3 > 0) {
                           f11 += (float)level3 * 0.0075F;
                        }

                        f12 = f11;
                     }
                  }
               }

               Float floatValue5 = f12;
               f11 = 0.0F;
               float f13;
               if (itemStack == null) {
                  f13 = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f13 = 0.0F;
               } else {
                  ItemStack itemStack14 = itemStack;
                  boolean flag4;
                  if (itemStack14.isEmpty()) {
                     flag4 = false;
                  } else if (itemStack14.getItem() instanceof AxeItem
                     && itemStack14.getItem() == Items.GOLDEN_AXE
                     && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack14) > 100) {
                     flag4 = true;
                  } else if (itemStack14.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack14) > 1) {
                     flag4 = true;
                  } else if (itemStack14.getItem() == Items.TOTEM_OF_UNDYING) {
                     flag4 = true;
                  } else if (itemStack14.getItem() == Items.END_CRYSTAL) {
                     flag4 = true;
                  } else {
                     flag4 = false;
                  }

                  if (flag4) {
                     f13 = 0.0F;
                  } else if (ItemUtil.afp$p(itemStack)) {
                     f13 = 0.0F;
                  } else {
                     label746: {
                        if (itemStack.getItem() instanceof PickaxeItem) {
                           f11 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                        } else if (itemStack.getItem() instanceof AxeItem) {
                           f11 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                        } else {
                           if (!(itemStack.getItem() instanceof ShovelItem)) {
                              f13 = 0.0F;
                              break label746;
                           }

                           f11 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                        }

                        int level4 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                        if (level4 > 0) {
                           f11 += (float)level4 * 0.0075F;
                        }

                        f13 = f11;
                     }
                  }
               }

               Float floatValue6 = f13;
               if (floatValue5 > floatValue6) {
                  return false;
               }
            } else if (itemStack.getItem() instanceof AxeItem && stack.getItem() instanceof AxeItem) {
               float f14 = 0.0F;
               float f15;
               if (stack == null) {
                  f15 = 0.0F;
               } else if (stack.isEmpty()) {
                  f15 = 0.0F;
               } else {
                  ItemStack itemStack15 = stack;
                  boolean flag5;
                  if (itemStack15.isEmpty()) {
                     flag5 = false;
                  } else if (itemStack15.getItem() instanceof AxeItem
                     && itemStack15.getItem() == Items.GOLDEN_AXE
                     && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack15) > 100) {
                     flag5 = true;
                  } else if (itemStack15.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack15) > 1) {
                     flag5 = true;
                  } else if (itemStack15.getItem() == Items.TOTEM_OF_UNDYING) {
                     flag5 = true;
                  } else if (itemStack15.getItem() == Items.END_CRYSTAL) {
                     flag5 = true;
                  } else {
                     flag5 = false;
                  }

                  if (flag5) {
                     f15 = 0.0F;
                  } else if (ItemUtil.afp$p(stack)) {
                     f15 = 0.0F;
                  } else {
                     label750: {
                        if (stack.getItem() instanceof PickaxeItem) {
                           f14 += stack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                        } else if (stack.getItem() instanceof AxeItem) {
                           f14 += stack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                        } else {
                           if (!(stack.getItem() instanceof ShovelItem)) {
                              f15 = 0.0F;
                              break label750;
                           }

                           f14 += stack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                        }

                        int level5 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, stack);
                        if (level5 > 0) {
                           f14 += (float)level5 * 0.0075F;
                        }

                        f15 = f14;
                     }
                  }
               }

               Float floatValue7 = f15;
               f14 = 0.0F;
               float f16;
               if (itemStack == null) {
                  f16 = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f16 = 0.0F;
               } else {
                  ItemStack itemStack16 = itemStack;
                  boolean flag6;
                  if (itemStack16.isEmpty()) {
                     flag6 = false;
                  } else if (itemStack16.getItem() instanceof AxeItem
                     && itemStack16.getItem() == Items.GOLDEN_AXE
                     && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack16) > 100) {
                     flag6 = true;
                  } else if (itemStack16.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack16) > 1) {
                     flag6 = true;
                  } else if (itemStack16.getItem() == Items.TOTEM_OF_UNDYING) {
                     flag6 = true;
                  } else if (itemStack16.getItem() == Items.END_CRYSTAL) {
                     flag6 = true;
                  } else {
                     flag6 = false;
                  }

                  if (flag6) {
                     f16 = 0.0F;
                  } else if (ItemUtil.afp$p(itemStack)) {
                     f16 = 0.0F;
                  } else {
                     label754: {
                        if (itemStack.getItem() instanceof PickaxeItem) {
                           f14 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                        } else if (itemStack.getItem() instanceof AxeItem) {
                           f14 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                        } else {
                           if (!(itemStack.getItem() instanceof ShovelItem)) {
                              f16 = 0.0F;
                              break label754;
                           }

                           f14 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                        }

                        int level6 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                        if (level6 > 0) {
                           f14 += (float)level6 * 0.0075F;
                        }

                        f16 = f14;
                     }
                  }
               }

               Float floatValue8 = f16;
               if (floatValue7 > floatValue8) {
                  return false;
               }
            } else if (itemStack.getItem() instanceof ShovelItem && stack.getItem() instanceof ShovelItem) {
               float f17 = 0.0F;
               float f18;
               if (stack == null) {
                  f18 = 0.0F;
               } else if (stack.isEmpty()) {
                  f18 = 0.0F;
               } else {
                  ItemStack itemStack17 = stack;
                  boolean flag7;
                  if (itemStack17.isEmpty()) {
                     flag7 = false;
                  } else if (itemStack17.getItem() instanceof AxeItem
                     && itemStack17.getItem() == Items.GOLDEN_AXE
                     && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack17) > 100) {
                     flag7 = true;
                  } else if (itemStack17.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack17) > 1) {
                     flag7 = true;
                  } else if (itemStack17.getItem() == Items.TOTEM_OF_UNDYING) {
                     flag7 = true;
                  } else if (itemStack17.getItem() == Items.END_CRYSTAL) {
                     flag7 = true;
                  } else {
                     flag7 = false;
                  }

                  if (flag7) {
                     f18 = 0.0F;
                  } else if (ItemUtil.afp$p(stack)) {
                     f18 = 0.0F;
                  } else {
                     label758: {
                        if (stack.getItem() instanceof PickaxeItem) {
                           f17 += stack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                        } else if (stack.getItem() instanceof AxeItem) {
                           f17 += stack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                        } else {
                           if (!(stack.getItem() instanceof ShovelItem)) {
                              f18 = 0.0F;
                              break label758;
                           }

                           f17 += stack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                        }

                        int level7 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, stack);
                        if (level7 > 0) {
                           f17 += (float)level7 * 0.0075F;
                        }

                        f18 = f17;
                     }
                  }
               }

               Float floatValue9 = f18;
               f17 = 0.0F;
               float f19;
               if (itemStack == null) {
                  f19 = 0.0F;
               } else if (itemStack.isEmpty()) {
                  f19 = 0.0F;
               } else {
                  ItemStack itemStack18 = itemStack;
                  boolean flag8;
                  if (itemStack18.isEmpty()) {
                     flag8 = false;
                  } else if (itemStack18.getItem() instanceof AxeItem
                     && itemStack18.getItem() == Items.GOLDEN_AXE
                     && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack18) > 100) {
                     flag8 = true;
                  } else if (itemStack18.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack18) > 1) {
                     flag8 = true;
                  } else if (itemStack18.getItem() == Items.TOTEM_OF_UNDYING) {
                     flag8 = true;
                  } else if (itemStack18.getItem() == Items.END_CRYSTAL) {
                     flag8 = true;
                  } else {
                     flag8 = false;
                  }

                  if (flag8) {
                     f19 = 0.0F;
                  } else if (ItemUtil.afp$p(itemStack)) {
                     f19 = 0.0F;
                  } else {
                     label762: {
                        if (itemStack.getItem() instanceof PickaxeItem) {
                           f17 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                        } else if (itemStack.getItem() instanceof AxeItem) {
                           f17 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                        } else {
                           if (!(itemStack.getItem() instanceof ShovelItem)) {
                              f19 = 0.0F;
                              break label762;
                           }

                           f17 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                        }

                        int level8 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                        if (level8 > 0) {
                           f17 += (float)level8 * 0.0075F;
                        }

                        f19 = f17;
                     }
                  }
               }

               Float floatValue10 = f19;
               if (floatValue9 > floatValue10) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return true;
      }
   }

   public BlockHitResult raycastChestFromRotation() {
      StealerB.getObfuscatedState();
      Rotation currentRotation = RotationUtil.getCurrentRotation();
      float tickDelta = Module.minecraftClient.getRenderTickCounter().getTickDelta(false);
      Vec3d cameraPosVec = Module.minecraftClient.player.getCameraPosVec(tickDelta);
      Vec3d rotationVec = Module.minecraftClient.player.getRotationVec(tickDelta);
      if (currentRotation != null) {
         float f = MathHelper.cos(-currentRotation.yaw * (float) (Math.PI / 180.0));
         float f2 = MathHelper.sin(-currentRotation.yaw * (float) (Math.PI / 180.0));
         Rotation.getMarker();
         float f3 = MathHelper.cos(currentRotation.pitch * (float) (Math.PI / 180.0));
         float f4 = MathHelper.sin(currentRotation.pitch * (float) (Math.PI / 180.0));
         rotationVec = new Vec3d((double)(f2 * f3), (double)(-f4), (double)(f * f3));
      }

      cameraPosVec.add(rotationVec.multiply(4.5));
      double d = 0.1;
      int n = (int)(4.5 / d);
      Vec3d vec3d = rotationVec.multiply(d);
      Vec3d vec3d2 = cameraPosVec;

      for (int i = 0; i <= n; i++) {
         BlockPos blockPos = new BlockPos((int)Math.floor(vec3d2.x), (int)Math.floor(vec3d2.y), (int)Math.floor(vec3d2.z));
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         if (this.isChestLikeBlock(blockState) && this.isVecInsideBlockBox(blockPos, vec3d2)) {
            float yaw = Module.minecraftClient.player.getYaw();
            float pitch = Module.minecraftClient.player.getPitch();
            long l = 30853584709285L;
            float f5 = pitch;
            float f6 = yaw;
            BlockRaycastUtil.getAnchorMarker();
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            double blockInteractionRange = minecraftClient.player.getBlockInteractionRange();
            Vec3d eyePos = BlockRaycastUtil.eyePos;
            Vec3d vec3d3 = Vec3d.fromPolar(f5, f6);
            Vec3d vec3d4 = eyePos.add(vec3d3.multiply(blockInteractionRange));
            if (vec3d3.x == 0.0) {
               vec3d3 = new Vec3d(1.0E-7, vec3d3.y, vec3d3.z);
            }

            if (vec3d3.y == 0.0) {
               vec3d3 = new Vec3d(vec3d3.x, 1.0E-7, vec3d3.z);
            }

            if (vec3d3.z == 0.0) {
               vec3d3 = new Vec3d(vec3d3.x, vec3d3.y, 1.0E-7);
            }

            BlockPos blockPos2 = BlockPos.ofFloored(eyePos);
            int n2 = (int)Math.signum(vec3d3.x);
            int n3 = (int)Math.signum(vec3d3.y);
            int n4 = (int)Math.signum(vec3d3.z);
            double d2;
            if (n2 > 0) {
               d2 = (double)(blockPos2.getX() + 1);
            } else {
               d2 = (double)blockPos2.getX();
            }

            double d3;
            if (n3 > 0) {
               d3 = (double)(blockPos2.getY() + 1);
            } else {
               d3 = (double)blockPos2.getY();
            }

            double d4;
            if (n4 > 0) {
               d4 = (double)(blockPos2.getZ() + 1);
            } else {
               d4 = (double)blockPos2.getZ();
            }

            double d5 = (d2 - eyePos.x) / vec3d3.x;
            double d6 = (d3 - eyePos.y) / vec3d3.y;
            double d7 = (d4 - eyePos.z) / vec3d3.z;
            double d8 = (double)n2 / vec3d3.x;
            double d9 = (double)n3 / vec3d3.y;
            double d10 = (double)n4 / vec3d3.z;
            BlockHitResult blockHitResult = null;

            while (true) {
               if (!(eyePos.distanceTo(blockPos2.toCenterPos()) <= blockInteractionRange)) {
                  blockHitResult = null;
                  break;
               }

               if (!BlockRaycastUtil.minecraftClient.player.getWorld().isAir(blockPos2)) {
                  BlockState blockState2 = BlockRaycastUtil.minecraftClient.player.getWorld().getBlockState(blockPos2);
                  BlockState blockState3 = blockState2;
                  boolean flag;
                  if (!(blockState3.getBlock() instanceof ChestBlock)
                     && !(blockState3.getBlock() instanceof EnderChestBlock)
                     && !(blockState3.getBlock() instanceof ShulkerBoxBlock)) {
                     flag = false;
                  } else {
                     flag = true;
                  }

                  if (flag) {
                     Box box = new Box(blockPos2);
                     Optional optional = box.raycast(eyePos, vec3d4);
                     if (optional.isPresent()) {
                        Vec3d vec3d5 = (Vec3d)optional.get();
                        Direction hitFace = BlockRaycastUtil.getHitFace(vec3d5, box);
                        boolean flag2 = box.contains(eyePos);
                        blockHitResult = new BlockHitResult(vec3d5, hitFace, blockPos2, flag2);
                        break;
                     }
                  }
               }

               if (d5 < d6) {
                  if (d5 < d7) {
                     blockPos2 = blockPos2.add(n2, 0, 0);
                     d5 += d8;
                  } else {
                     blockPos2 = blockPos2.add(0, 0, n4);
                     d7 += d10;
                  }
               } else if (d6 < d7) {
                  blockPos2 = blockPos2.add(0, n3, 0);
                  d6 += d9;
               } else {
                  blockPos2 = blockPos2.add(0, 0, n4);
                  d7 += d10;
               }
            }

            return blockHitResult;
         }

         vec3d2 = vec3d2.add(vec3d);
      }

      return null;
   }

   public boolean isBetterProjectileInSlot(int n, ItemStack itemStack) {
      if (itemStack.getItem() != Items.EGG && itemStack.getItem() != Items.SNOWBALL) {
         return false;
      } else {
         ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         if (!itemStack2.isEmpty() && (itemStack2.getItem() == Items.EGG || itemStack2.getItem() == Items.SNOWBALL)) {
            boolean flag;
            if (itemStack.getCount() > itemStack2.getCount()) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         } else {
            return true;
         }
      }
   }

   public static boolean shouldConsiderItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else if (!itemStack.getItem().equals(Items.BOOK) && !itemStack.getItem().equals(Items.BOOKSHELF) && !itemStack.getItem().equals(Items.WRITABLE_BOOK)) {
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

         if (flag || ItemUtil.afp$p(itemStack)) {
            return true;
         } else if (itemStack.getItem() instanceof ArmorItem) {
            itemStack.getItem();
            int n = 0;
            float f;
            if (itemStack == null) {
               f = 0.0F;
            } else if (itemStack.isEmpty()) {
               f = 0.0F;
            } else {
               if (itemStack.getItem() instanceof ArmorItem) {
                  ItemStack itemStack3 = itemStack;
                  EquippableComponent equippableComponent = itemStack3.get(DataComponentTypes.EQUIPPABLE);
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
               f = (float)n;
            }

            itemStack2 = itemStack;
            EquipmentSlot equipmentSlot = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
            EquipmentSlot equipmentSlot2 = equipmentSlot;
            ArrayList<ItemStack> itemStacks3 = new ArrayList<>(40);
            itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            float f2 = itemStacks3.stream()
               .filter(var1 -> ItemUtil.isArmorForSlot(equipmentSlot2, var1))
               .map(ItemUtil::getArmorScore)
               .max(Float::compareTo)
               .orElse(0.0F);
            boolean flag2;
            if (!(f <= f2)) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            return flag2;
         } else if (itemStack.getItem() instanceof SwordItem) {
            float f3 = 0.0F;
            float f4;
            if (itemStack == null) {
               f4 = 0.0F;
            } else if (itemStack.isEmpty()) {
               f4 = 0.0F;
            } else {
               if (itemStack.getItem() instanceof SwordItem) {
                  Hand hand = Hand.MAIN_HAND;
                  RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
                  Float floatValue = f3;
                  ItemStack itemStack4 = itemStack;
                  RegistryEntry registryEntry2 = registryEntry;
                  Hand hand2 = hand;
                  EquipmentSlot equipmentSlot3;
                  if (hand2.equals(Hand.MAIN_HAND)) {
                     equipmentSlot3 = EquipmentSlot.MAINHAND;
                  } else {
                     equipmentSlot3 = EquipmentSlot.OFFHAND;
                  }

                  double d;
                  if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                     d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
                  } else {
                     d = 0.0;
                  }

                  AttributeModifiersComponent orDefault = itemStack4.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                  Double doubleValue = orDefault.applyOperations(d, equipmentSlot3);
                  f3 = floatValue + (float)doubleValue.doubleValue();
               }

               int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
               if (level > 0) {
                  f3 += 1.25F * (float)level;
               }

               f4 = f3;
            }

            ArrayList<ItemStack> itemStacks9 = new ArrayList<>(40);
            itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            float f5 = itemStacks9.stream().filter(ItemUtil::isSwordItem).map(ItemUtil::getSwordAttackDamage).max(Float::compareTo).orElse(0.0F);
            boolean flag3;
            if (!(f4 <= f5)) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            return flag3;
         } else if (itemStack.getItem() instanceof PickaxeItem) {
            float f6 = 0.0F;
            float f7;
            if (itemStack == null) {
               f7 = 0.0F;
            } else if (itemStack.isEmpty()) {
               f7 = 0.0F;
            } else {
               ItemStack itemStack5 = itemStack;
               boolean flag4;
               if (itemStack5.isEmpty()) {
                  flag4 = false;
               } else if (itemStack5.getItem() instanceof AxeItem
                  && itemStack5.getItem() == Items.GOLDEN_AXE
                  && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack5) > 100) {
                  flag4 = true;
               } else if (itemStack5.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack5) > 1) {
                  flag4 = true;
               } else if (itemStack5.getItem() == Items.TOTEM_OF_UNDYING) {
                  flag4 = true;
               } else if (itemStack5.getItem() == Items.END_CRYSTAL) {
                  flag4 = true;
               } else {
                  flag4 = false;
               }

               if (flag4) {
                  f7 = 0.0F;
               } else if (ItemUtil.afp$p(itemStack)) {
                  f7 = 0.0F;
               } else {
                  label636: {
                     if (itemStack.getItem() instanceof PickaxeItem) {
                        f6 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                     } else if (itemStack.getItem() instanceof AxeItem) {
                        f6 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                     } else {
                        if (!(itemStack.getItem() instanceof ShovelItem)) {
                           f7 = 0.0F;
                           break label636;
                        }

                        f6 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                     }

                     int level2 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                     if (level2 > 0) {
                        f6 += (float)level2 * 0.0075F;
                     }

                     f7 = f6;
                  }
               }
            }

            ArrayList<ItemStack> itemStacks15 = new ArrayList<>(40);
            itemStacks15.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks15.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            float f8 = itemStacks15.stream().filter(ItemUtil::isUsablePickaxeStone).map(ItemUtil::getToolMiningSpeed).max(Float::compareTo).orElse(0.0F);
            boolean flag5;
            if (!(f7 <= f8)) {
               flag5 = true;
            } else {
               flag5 = false;
            }

            return flag5;
         } else if (itemStack.getItem() instanceof AxeItem) {
            float f9 = 0.0F;
            float f10;
            if (itemStack == null) {
               f10 = 0.0F;
            } else if (itemStack.isEmpty()) {
               f10 = 0.0F;
            } else {
               ItemStack itemStack6 = itemStack;
               boolean flag6;
               if (itemStack6.isEmpty()) {
                  flag6 = false;
               } else if (itemStack6.getItem() instanceof AxeItem
                  && itemStack6.getItem() == Items.GOLDEN_AXE
                  && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack6) > 100) {
                  flag6 = true;
               } else if (itemStack6.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack6) > 1) {
                  flag6 = true;
               } else if (itemStack6.getItem() == Items.TOTEM_OF_UNDYING) {
                  flag6 = true;
               } else if (itemStack6.getItem() == Items.END_CRYSTAL) {
                  flag6 = true;
               } else {
                  flag6 = false;
               }

               if (flag6) {
                  f10 = 0.0F;
               } else if (ItemUtil.afp$p(itemStack)) {
                  f10 = 0.0F;
               } else {
                  label639: {
                     if (itemStack.getItem() instanceof PickaxeItem) {
                        f9 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                     } else if (itemStack.getItem() instanceof AxeItem) {
                        f9 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                     } else {
                        if (!(itemStack.getItem() instanceof ShovelItem)) {
                           f10 = 0.0F;
                           break label639;
                        }

                        f9 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                     }

                     int level3 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                     if (level3 > 0) {
                        f9 += (float)level3 * 0.0075F;
                     }

                     f10 = f9;
                  }
               }
            }

            ArrayList<ItemStack> itemStacks4 = new ArrayList<>(40);
            itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            float f11 = itemStacks4.stream().filter(ItemUtil::isUsableAxe).map(ItemUtil::getToolMiningSpeed).max(Float::compareTo).orElse(0.0F);
            boolean flag7;
            if (!(f10 <= f11)) {
               flag7 = true;
            } else {
               flag7 = false;
            }

            return flag7;
         } else if (itemStack.getItem() instanceof ShovelItem) {
            float f12 = 0.0F;
            float f13;
            if (itemStack == null) {
               f13 = 0.0F;
            } else if (itemStack.isEmpty()) {
               f13 = 0.0F;
            } else {
               ItemStack itemStack7 = itemStack;
               boolean flag8;
               if (itemStack7.isEmpty()) {
                  flag8 = false;
               } else if (itemStack7.getItem() instanceof AxeItem
                  && itemStack7.getItem() == Items.GOLDEN_AXE
                  && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack7) > 100) {
                  flag8 = true;
               } else if (itemStack7.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack7) > 1) {
                  flag8 = true;
               } else if (itemStack7.getItem() == Items.TOTEM_OF_UNDYING) {
                  flag8 = true;
               } else if (itemStack7.getItem() == Items.END_CRYSTAL) {
                  flag8 = true;
               } else {
                  flag8 = false;
               }

               if (flag8) {
                  f13 = 0.0F;
               } else if (ItemUtil.afp$p(itemStack)) {
                  f13 = 0.0F;
               } else {
                  label642: {
                     if (itemStack.getItem() instanceof PickaxeItem) {
                        f12 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                     } else if (itemStack.getItem() instanceof AxeItem) {
                        f12 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                     } else {
                        if (!(itemStack.getItem() instanceof ShovelItem)) {
                           f13 = 0.0F;
                           break label642;
                        }

                        f12 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                     }

                     int level4 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                     if (level4 > 0) {
                        f12 += (float)level4 * 0.0075F;
                     }

                     f13 = f12;
                  }
               }
            }

            ArrayList<ItemStack> itemStacks16 = new ArrayList<>(40);
            itemStacks16.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks16.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            float f14 = itemStacks16.stream().filter(ItemUtil::isUsableShovel).map(ItemUtil::getToolMiningSpeed).max(Float::compareTo).orElse(0.0F);
            boolean flag9;
            if (!(f13 <= f14)) {
               flag9 = true;
            } else {
               flag9 = false;
            }

            return flag9;
         } else if (itemStack.getItem() instanceof CrossbowItem) {
            float crossbowScore = StealerItemUtil.getCrossbowScore(itemStack);
            ArrayList<ItemStack> itemStacks11 = new ArrayList<>(40);
            itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            float f15 = itemStacks11.stream().filter(ItemUtil::isUsableCrossbow).map(ItemUtil::getCrossbowEnchantScore).max(Float::compareTo).orElse(0.0F);
            boolean flag10;
            if (!(crossbowScore <= f15)) {
               flag10 = true;
            } else {
               flag10 = false;
            }

            return flag10;
         } else {
            if (itemStack.getItem() instanceof BowItem) {
               itemStack2 = itemStack;
               float f16;
               if (itemStack2 == null) {
                  f16 = 0.0F;
               } else if (itemStack2.isEmpty()) {
                  f16 = 0.0F;
               } else if (itemStack2.getItem() instanceof BowItem) {
                  float f17 = 10.0F;
                  f17 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack2);
                  f17 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack2);
                  f17 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack2);
                  f17 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack2) / 10.0F;
                  f16 = f17 + (float)itemStack2.getDamage() / (float)itemStack2.getMaxDamage();
               } else {
                  f16 = 0.0F;
               }

               boolean flag11;
               label596: {
                  if (f16 > 10.0F) {
                     boolean flag12;
                     label593: {
                        ItemStack itemStack8 = itemStack2;
                        if (!itemStack8.isEmpty()) {
                           if (itemStack8.getItem() instanceof PlayerHeadItem) {
                              flag12 = false;
                              break label593;
                           }

                           String string = itemStack8.getName().getString();
                           if (string.contains("Click")) {
                              flag12 = false;
                              break label593;
                           }

                           if (string.contains("Right")) {
                              flag12 = false;
                              break label593;
                           }

                           if (string.contains("点击")) {
                              flag12 = false;
                              break label593;
                           }

                           if (string.contains("Teleport")) {
                              flag12 = false;
                              break label593;
                           }

                           if (string.contains("使用")) {
                              flag12 = false;
                              break label593;
                           }

                           if (string.contains("传送")) {
                              flag12 = false;
                              break label593;
                           }

                           if (string.contains("再来")) {
                              flag12 = false;
                              break label593;
                           }
                        }

                        flag12 = true;
                     }

                     if (flag12) {
                        flag11 = true;
                        break label596;
                     }
                  }

                  flag11 = false;
               }

               if (flag11) {
                  float f18;
                  if (itemStack == null) {
                     f18 = 0.0F;
                  } else if (itemStack.isEmpty()) {
                     f18 = 0.0F;
                  } else if (itemStack.getItem() instanceof BowItem) {
                     float f19 = 10.0F;
                     f19 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack);
                     f19 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
                     f19 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
                     f19 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack) / 10.0F;
                     f18 = f19 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
                  } else {
                     f18 = 0.0F;
                  }

                  ArrayList<ItemStack> itemStacks12 = new ArrayList<>(40);
                  itemStacks12.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks12.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  float f20 = itemStacks12.stream().filter(ItemUtil::isUsableBow).map(ItemUtil::getBowAimScore).max(Float::compareTo).orElse(0.0F);
                  boolean flag13;
                  if (!(f18 <= f20)) {
                     flag13 = true;
                  } else {
                     flag13 = false;
                  }

                  return flag13;
               }
            }

            if (itemStack.getItem() instanceof BowItem) {
               long l = 32518118435508L;
               ItemStack itemStack9 = itemStack;
               float f21;
               if (itemStack9 == null) {
                  f21 = 0.0F;
               } else if (itemStack9.isEmpty()) {
                  f21 = 0.0F;
               } else if (itemStack9.getItem() instanceof BowItem) {
                  float f22 = 10.0F;
                  f22 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack9) / 10.0F;
                  f22 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack9);
                  f22 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack9);
                  f22 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack9);
                  f21 = f22 + (float)itemStack9.getDamage() / (float)itemStack9.getMaxDamage();
               } else {
                  f21 = 0.0F;
               }

               boolean flag14;
               label569: {
                  if (f21 > 10.0F) {
                     boolean flag15;
                     label566: {
                        ItemStack itemStack10 = itemStack9;
                        if (!itemStack10.isEmpty()) {
                           if (itemStack10.getItem() instanceof PlayerHeadItem) {
                              flag15 = false;
                              break label566;
                           }

                           String string2 = itemStack10.getName().getString();
                           if (string2.contains("Click")) {
                              flag15 = false;
                              break label566;
                           }

                           if (string2.contains("Right")) {
                              flag15 = false;
                              break label566;
                           }

                           if (string2.contains("点击")) {
                              flag15 = false;
                              break label566;
                           }

                           if (string2.contains("Teleport")) {
                              flag15 = false;
                              break label566;
                           }

                           if (string2.contains("使用")) {
                              flag15 = false;
                              break label566;
                           }

                           if (string2.contains("传送")) {
                              flag15 = false;
                              break label566;
                           }

                           if (string2.contains("再来")) {
                              flag15 = false;
                              break label566;
                           }
                        }

                        flag15 = true;
                     }

                     if (flag15) {
                        flag14 = true;
                        break label569;
                     }
                  }

                  flag14 = false;
               }

               if (flag14) {
                  float f23;
                  if (itemStack == null) {
                     f23 = 0.0F;
                  } else if (itemStack.isEmpty()) {
                     f23 = 0.0F;
                  } else if (itemStack.getItem() instanceof BowItem) {
                     float f24 = 10.0F;
                     f24 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack) / 10.0F;
                     f24 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack);
                     f24 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack);
                     f24 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack);
                     f23 = f24 + (float)itemStack.getDamage() / (float)itemStack.getMaxDamage();
                  } else {
                     f23 = 0.0F;
                  }

                  Object[] objs = new Object[]{null, null, 26222};
                  objs[1] = 46690;
                  objs[0] = 22080;
                  ArrayList<ItemStack> itemStacks8 = new ArrayList<>(40);
                  itemStacks8.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks8.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  float f25 = itemStacks8.stream().filter(ItemUtil::isUsableBowAmmo).map(ItemUtil::getBowCombatScore).max(Float::compareTo).orElse(0.0F);
                  boolean flag16;
                  if (!(f23 <= f25)) {
                     flag16 = true;
                  } else {
                     flag16 = false;
                  }

                  return flag16;
               }
            }

            if (itemStack.getItem() == Items.COMPASS) {
               Item item = itemStack.getItem();
               Item item2 = item;
               ArrayList<ItemStack> itemStacks13 = new ArrayList<>(40);
               itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               boolean flag17;
               if (!itemStacks13.stream().anyMatch(var1 -> ItemUtil.isItemStackOf(item2, var1))) {
                  flag17 = true;
               } else {
                  flag17 = false;
               }

               return flag17;
            } else {
               if (itemStack.getItem() == Items.WATER_BUCKET) {
                  long l2 = 83586166154130L;
                  Item item3 = Items.WATER_BUCKET;
                  Item item4 = item3;
                  ArrayList<ItemStack> itemStacks5 = new ArrayList<>(40);
                  itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  if (itemStacks5.stream().filter(var1 -> ItemUtil.isStackOfItem(item4, var1)).mapToInt(ItemStack::getCount).sum()
                     >= InvManager.getMaxWaterBucketCount()) {
                     return false;
                  }
               }

               if (itemStack.getItem() == Items.LAVA_BUCKET) {
                  Item item5 = Items.LAVA_BUCKET;
                  Item item6 = item5;
                  ArrayList<ItemStack> itemStacks6 = new ArrayList<>(40);
                  itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  if (itemStacks6.stream().filter(var1 -> ItemUtil.isStackOfItem(item6, var1)).mapToInt(ItemStack::getCount).sum()
                     >= InvManager.getMaxLavaBucketSlotCount()) {
                     return false;
                  }
               }

               if (itemStack.getItem() instanceof BlockItem) {
                  itemStack2 = itemStack;
                  boolean flag18;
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

                        boolean flag19;
                        if (defaultState.isFullCube((BlockView)obj, BlockPos.ORIGIN) && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
                           flag19 = false;
                        } else {
                           flag19 = true;
                        }

                        flag18 = flag19;
                     } else {
                        flag18 = false;
                     }
                  } else {
                     flag18 = false;
                  }

                  if (!flag18) {
                     ArrayList<ItemStack> itemStacks7 = new ArrayList<>(40);
                     itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (itemStacks7.stream().filter(ItemUtil::isValidScaffoldBlock).mapToInt(ItemStack::getCount).sum() + itemStack.getCount()
                        >= InvManager.getMaxBlockSize()) {
                        return false;
                     }
                  }
               }

               if (itemStack.getItem() == Items.ARROW) {
                  Item item7 = Items.ARROW;
                  Item item8 = item7;
                  ArrayList<ItemStack> itemStacks = new ArrayList<>(40);
                  itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  if (itemStacks.stream().filter(var1 -> ItemUtil.isStackOfItem(item8, var1)).mapToInt(ItemStack::getCount).sum() + itemStack.getCount()
                     >= InvManager.getMaxArrowSize()) {
                     return false;
                  }
               }

               if (itemStack.getItem() instanceof FishingRodItem) {
                  long l3 = 83586166154130L;
                  Item item9 = Items.FISHING_ROD;
                  Item item10 = item9;
                  ArrayList<ItemStack> itemStacks14 = new ArrayList<>(40);
                  itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  if (itemStacks14.stream().filter(var1 -> ItemUtil.isStackOfItem(item10, var1)).mapToInt(ItemStack::getCount).sum() >= 1) {
                     return false;
                  }
               }

               if (itemStack.getItem() == Items.SNOWBALL || itemStack.getItem() == Items.EGG) {
                  long l4 = 83586166154130L;
                  Item item11 = Items.SNOWBALL;
                  Item item12 = item11;
                  ArrayList<ItemStack> itemStacks2 = new ArrayList<>(40);
                  itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  int n2 = itemStacks2.stream().filter(var1 -> ItemUtil.isStackOfItem(item12, var1)).mapToInt(ItemStack::getCount).sum();
                  Item item13 = Items.EGG;
                  Item item14 = item13;
                  itemStacks2 = new ArrayList<>(40);
                  int n3 = n2;
                  itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  if (n3 + itemStacks2.stream().filter(var1 -> ItemUtil.isStackOfItem(item14, var1)).mapToInt(ItemStack::getCount).sum() + itemStack.getCount()
                        >= InvManager.getMaxEggsSnowballsSize()
                     || !InvManager.isKeepEggsSnowballsEnabled()) {
                     return false;
                  }
               }

               itemStack2 = itemStack;
               boolean flag20;
               if (itemStack2.isEmpty()) {
                  flag20 = true;
               } else {
                  Item item15 = itemStack2.getItem();
                  if (item15 instanceof WrittenBookItem) {
                     flag20 = false;
                  } else if (item15 instanceof WritableBookItem) {
                     flag20 = false;
                  } else if (item15 instanceof ExperienceBottleItem) {
                     flag20 = false;
                  } else if (item15 instanceof FireworkRocketItem) {
                     flag20 = false;
                  } else if (item15.equals(Items.CHEST) || item15.equals(Items.ANVIL) || item15.equals(Items.ENCHANTING_TABLE) || item15.equals(Items.COBWEB)) {
                     flag20 = false;
                  } else if (item15 == Items.WHEAT_SEEDS
                     || item15 == Items.BEETROOT_SEEDS
                     || item15 == Items.MELON_SEEDS
                     || item15 == Items.PUMPKIN_SEEDS
                     || item15 == Items.TORCHFLOWER_SEEDS) {
                     flag20 = false;
                  } else if (item15 == Items.FLINT_AND_STEEL) {
                     flag20 = false;
                  } else {
                     flag20 = true;
                  }
               }

               return flag20;
            }
         }
      } else {
         return false;
      }
   }

   public int findEmptyContainerSlot() {
      for (Slot slot : Module.minecraftClient.player.currentScreenHandler.slots) {
         if (slot.inventory != Module.minecraftClient.player.getInventory() && slot.getStack().isEmpty()) {
            return slot.id;
         }
      }

      return -1;
   }

   public boolean addOffhandItemOperation(List list) {
      if (this.invManage.getValue() && this.instant.getValue()) {
         if (Module.minecraftClient.currentScreen instanceof GenericContainerScreen genericContainerScreen) {
            GenericContainerScreenHandler screenHandler = genericContainerScreen.getScreenHandler();
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<InvManager> clazz = InvManager.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            InvManager invManager = (InvManager)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
            ModeSetting offhandItems = invManager.offhandItems;
            ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
            (new Object[1])[0] = "Golden Apple";
            String str = "Golden Apple";
            if (offhandItems.options[offhandItems.getValue()].equalsIgnoreCase(str)) {
               int n = this.findContainerSlotByItem(Items.GOLDEN_APPLE);
               if (n == -1) {
                  Item item = Items.GOLDEN_APPLE;
                  Item item2 = item;
                  int n2 = 0;

                  int n3;
                  while (true) {
                     if (n2 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                        n3 = -1;
                        break;
                     }

                     ItemStack itemStack = ItemUtil.minecraftClient.player.getInventory().main.get(n2);
                     if (itemStack.getItem() == item2) {
                        n3 = n2;
                        break;
                     }

                     n2++;
                  }

                  Integer integer = n3;
                  n = this.toScreenHandlerSlot(integer);
               }

               if (offHandStack != null && offHandStack.getCount() >= screenHandler.getSlot(n).getStack().getCount()) {
                  return true;
               }

               if (n != -1) {
                  list.add(new Stealer2.SlotOperation(n, -1, 2, null));
               }
            } else {
               (new Object[1])[0] = "Projectile";
               str = "Projectile";
               if (offhandItems.options[offhandItems.getValue()].equalsIgnoreCase(str)) {
                  ItemStack itemStack2 = StealerItemUtil.getAllSlots()
                     .stream()
                     .filter(StealerItemUtil::isThrowableProjectile)
                     .sorted(Comparator.comparingDouble(StealerItemUtil::getNegatedStackCount2))
                     .filter(StealerItemUtil::isInOtherInventory17)
                     .map(Slot::getStack)
                     .findFirst()
                     .orElse(null);
                  boolean flag = false;
                  if (itemStack2 == null) {
                     ArrayList<ItemStack> itemStacks = new ArrayList<>(40);
                     itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     itemStack2 = itemStacks.stream().filter(ItemUtil::isUsableThrowable).max(Comparator.comparingInt(ItemStack::getCount)).orElse(null);
                     flag = true;
                  }

                  if (itemStack2 != null) {
                     int n4;
                     if (!flag) {
                        n4 = this.findContainerSlotByStack(itemStack2);
                     } else {
                        ItemStack itemStack3 = itemStack2;
                        int n5;
                        if (itemStack3 == null) {
                           n5 = -1;
                        } else {
                           int n6 = 0;

                           while (true) {
                              if (n6 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                                 n5 = -1;
                                 break;
                              }

                              if (ItemUtil.minecraftClient.player.getInventory().main.get(n6) == itemStack3) {
                                 n5 = n6;
                                 break;
                              }

                              n6++;
                           }
                        }

                        Integer integer2 = n5;
                        n4 = this.toScreenHandlerSlot(integer2);
                     }

                     if (offHandStack != null
                        && (offHandStack.getItem() == Items.EGG || offHandStack.getItem() == Items.SNOWBALL)
                        && offHandStack.getCount() >= screenHandler.getSlot(n4).getStack().getCount()) {
                        return true;
                     }

                     if (n4 != -1) {
                        list.add(new Stealer2.SlotOperation(n4, -1, 2, null));
                     }
                  }
               } else {
                  (new Object[1])[0] = "Fishing Rod";
                  str = "Fishing Rod";
                  if (offhandItems.options[offhandItems.getValue()].equalsIgnoreCase(str)) {
                     int n7 = this.findContainerSlotByItem(Items.FISHING_ROD);
                     if (n7 == -1) {
                        Item item3 = Items.FISHING_ROD;
                        Item item4 = item3;
                        int n8 = 0;

                        int n9;
                        while (true) {
                           if (n8 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                              n9 = -1;
                              break;
                           }

                           ItemStack itemStack4 = ItemUtil.minecraftClient.player.getInventory().main.get(n8);
                           if (itemStack4.getItem() == item4) {
                              n9 = n8;
                              break;
                           }

                           n8++;
                        }

                        Integer integer3 = n9;
                        n7 = this.toScreenHandlerSlot(integer3);
                     }

                     if (n7 != -1) {
                        list.add(new Stealer2.SlotOperation(n7, -1, 2, null));
                     }
                  } else {
                     (new Object[1])[0] = "Block";
                     str = "Block";
                     if (offhandItems.options[offhandItems.getValue()].equalsIgnoreCase(str)) {
                        ItemStack bestBlockStack = StealerItemUtil.findBestBlockStack();
                        boolean flag2 = false;
                        if (bestBlockStack == null) {
                           ArrayList<ItemStack> itemStacks2 = new ArrayList<>(40);
                           itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                           itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                           bestBlockStack = itemStacks2.stream().filter(ItemUtil::isValidPlacementBlock).max(Comparator.comparingInt(ItemStack::getCount)).orElse(null);
                           flag2 = true;
                        }

                        if (bestBlockStack != null) {
                           int n10;
                           if (!flag2) {
                              n10 = this.findContainerSlotByStack(bestBlockStack);
                           } else {
                              ItemStack itemStack5 = bestBlockStack;
                              int n11;
                              if (itemStack5 == null) {
                                 n11 = -1;
                              } else {
                                 int n12 = 0;

                                 while (true) {
                                    if (n12 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                                       n11 = -1;
                                       break;
                                    }

                                    if (ItemUtil.minecraftClient.player.getInventory().main.get(n12) == itemStack5) {
                                       n11 = n12;
                                       break;
                                    }

                                    n12++;
                                 }
                              }

                              Integer integer4 = n11;
                              n10 = this.toScreenHandlerSlot(integer4);
                           }

                           if (n10 != -1) {
                              list.add(new Stealer2.SlotOperation(n10, -1, 2, null));
                           }
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean isBetterPickaxeInSlot(int n, ItemStack itemStack) {
      if (!(itemStack.getItem() instanceof PickaxeItem)) {
         return false;
      } else {
         ItemStack itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         float f = 0.0F;
         float f2;
         if (itemStack == null) {
            f2 = 0.0F;
         } else if (itemStack.isEmpty()) {
            f2 = 0.0F;
         } else {
            ItemStack itemStack3 = itemStack;
            boolean flag;
            if (itemStack3.isEmpty()) {
               flag = false;
            } else if (itemStack3.getItem() instanceof AxeItem
               && itemStack3.getItem() == Items.GOLDEN_AXE
               && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack3) > 100) {
               flag = true;
            } else if (itemStack3.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack3) > 1) {
               flag = true;
            } else if (itemStack3.getItem() == Items.TOTEM_OF_UNDYING) {
               flag = true;
            } else if (itemStack3.getItem() == Items.END_CRYSTAL) {
               flag = true;
            } else {
               flag = false;
            }

            if (flag) {
               f2 = 0.0F;
            } else if (ItemUtil.afp$p(itemStack)) {
               f2 = 0.0F;
            } else {
               label141: {
                  if (itemStack.getItem() instanceof PickaxeItem) {
                     f += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                  } else if (itemStack.getItem() instanceof AxeItem) {
                     f += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                  } else {
                     if (!(itemStack.getItem() instanceof ShovelItem)) {
                        f2 = 0.0F;
                        break label141;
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
         }

         float f3;
         if (itemStack2.getItem() instanceof PickaxeItem) {
            f = 0.0F;
            float f4;
            if (itemStack2 == null) {
               f4 = 0.0F;
            } else if (itemStack2.isEmpty()) {
               f4 = 0.0F;
            } else {
               ItemStack itemStack4 = itemStack2;
               boolean flag2;
               if (itemStack4.isEmpty()) {
                  flag2 = false;
               } else if (itemStack4.getItem() instanceof AxeItem
                  && itemStack4.getItem() == Items.GOLDEN_AXE
                  && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack4) > 100) {
                  flag2 = true;
               } else if (itemStack4.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack4) > 1) {
                  flag2 = true;
               } else if (itemStack4.getItem() == Items.TOTEM_OF_UNDYING) {
                  flag2 = true;
               } else if (itemStack4.getItem() == Items.END_CRYSTAL) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               if (flag2) {
                  f4 = 0.0F;
               } else if (ItemUtil.afp$p(itemStack2)) {
                  f4 = 0.0F;
               } else {
                  label149: {
                     if (itemStack2.getItem() instanceof PickaxeItem) {
                        f += itemStack2.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                     } else if (itemStack2.getItem() instanceof AxeItem) {
                        f += itemStack2.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                     } else {
                        if (!(itemStack2.getItem() instanceof ShovelItem)) {
                           f4 = 0.0F;
                           break label149;
                        }

                        f += itemStack2.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                     }

                     int level2 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack2);
                     if (level2 > 0) {
                        f += (float)level2 * 0.0075F;
                     }

                     f4 = f;
                  }
               }
            }

            f3 = f4;
         } else {
            f3 = 0.0F;
         }

         boolean flag3;
         if (f2 > f3) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         return flag3;
      }
   }

   public static int findEmptyHotbarSlot() {
      PlayerInventory inventory = Module.minecraftClient.player.getInventory();

      for (int i = 0; i < inventory.size(); i++) {
         if (i != 8 && inventory.getStack(i).isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   public boolean tryInvManagerSwap(GenericContainerScreenHandler genericContainerScreenHandler, int n, ItemStack itemStack) {
      StealerB.getObfuscatedState();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<InvManager> clazz = InvManager.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      InvManager invManager = (InvManager)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (invManager == null) {
         return false;
      } else {
         OptionalInt optionalInt = this.findOffhandSwitchSlotForItem(invManager, itemStack);
         boolean flag;
         if (optionalInt.isPresent() && this.swapAndQuickMoveSlot(genericContainerScreenHandler.syncId, n, optionalInt.getAsInt())) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   @SneakyThrows
   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         -2432054100725844275L,
         -6639679625041235895L,
         3920776479210561647L,
         -7825311138481306238L,
         6595778175771619552L,
         -4024788286750808569L,
         -1597392746604448058L,
         6404530160790323893L,
         322291336401248755L,
         -1513858897015673658L,
         1606843042229976561L,
         -7334775998535069943L,
         9191948004690889263L,
         -4159370339839485211L,
         -2359044073526100913L,
         5375744109054880179L,
         -3250370615344810004L,
         -4884249910134341763L,
         -4102371547859383871L,
         6189314114920707074L,
         -4859102158493200717L,
         3369912432531901217L
      };
      INTEGER_ARRAY = new Integer[22];
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(59279746597119L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      byte b2 = -1;
      long l = 1560896263686051800L;
      byte[] bs3 = instance.doFinal(new byte[]{21, -87, 106, -31, -64, 61, -41, -40});
      long l2 = ((long)bs3[0] & 255L) << 56
         | ((long)bs3[1] & 255L) << 48
         | ((long)bs3[2] & 255L) << 40
         | ((long)bs3[3] & 255L) << 32
         | ((long)bs3[4] & 255L) << 24
         | ((long)bs3[5] & 255L) << 16
         | ((long)bs3[6] & 255L) << 8
         | (long)bs3[7] & 255L;
      LONG_VALUE = l2;
      saveIntervalTimer = new TimerUtil();
      multiStackTimer = new TimerUtil();
      closeDelayTimer = new TimerUtil();
   }

   public static record SlotOperation(int slotId, int targetSlotId, int operationType, ItemStack itemStack) {

      public int getTargetSlotId() {
         return this.targetSlotId;
      }

      public int getSourceSlotId() {
         return this.slotId;
      }

      public ItemStack getItemStack() {
         return this.itemStack;
      }

      public int getOperationType() {
         return this.operationType;
      }
   }
}
