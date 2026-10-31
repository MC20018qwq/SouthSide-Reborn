package dev.southside.module.impl.player;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ElapsedTimer;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.InventoryUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.RandomUtil;
import dev.southside.util.TimerUtil;
import dev.southside.util.player.MovementUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.EquipmentSlot.Type;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class Stealer extends Module {
   public final NumberSetting startDelay;
   public final NumberSetting minDelay;
   public final NumberSetting maxDelay;
   public final BooleanSetting autoDisable;
   public final BooleanSetting pickTrash;
   public final BooleanSetting onlyGoldApples;
   public final BooleanSetting noMove;
   public final BooleanSetting random;
   public final BooleanSetting checkInv;
   public final BooleanSetting stealOtherContainers;
   public final TimerUtil startDelayTimer;
   public final ElapsedTimer lootActionTimer;
   public boolean containerOpenFlag;
   public long nextLootDelayMs;
   public final int[] intValueArray;
   public int bestWeaponSlot;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;
   public static Map integerCache;

   @Override
   public void onEnable$k() {
      this.lootActionTimer.reset();
      this.containerOpenFlag = false;
   }

   public void stealFromContainer() {
      if (Module.minecraftClient.currentScreen instanceof HandledScreen handledScreen) {
         if (Module.minecraftClient.currentScreen instanceof InventoryScreen || !this.lootActionTimer.hasElapsed(this.nextLootDelayMs)) {
            return;
         }

         for (int i = 0; i < this.intValueArray.length; i++) {
            this.intValueArray[i] = -1;
         }

         this.bestWeaponSlot = -1;
         if (handledScreen.getScreenHandler() instanceof GenericContainerScreenHandler
            || this.stealOtherContainers.getValue()
               && (handledScreen.getScreenHandler() instanceof FurnaceScreenHandler || handledScreen.getScreenHandler() instanceof BrewingStandScreenHandler)) {
            ArrayList<Integer> integers = new ArrayList<>();
            int n;
            if (handledScreen.getScreenHandler() instanceof GenericContainerScreenHandler genericContainerScreenHandler) {
               n = genericContainerScreenHandler.getRows() * 9;
            } else {
               n = handledScreen.getScreenHandler().slots.size();
            }

            int n2 = n;

            for (int integerIterator = 0; integerIterator < n2; integerIterator++) {
               try {
                  ItemStack stack = handledScreen.getScreenHandler().getSlot(integerIterator).getStack();
                  boolean empty = stack.isEmpty();
                  if (!empty) {
                     Item item = stack.getItem();
                     if (item instanceof ArmorItem) {
                        ScreenHandler screenHandler = handledScreen.getScreenHandler();
                        boolean checkInv = this.checkInv.getValue();
                        ScreenHandler screenHandler2 = screenHandler;
                        ScreenHandler screenHandler3 = screenHandler2;
                        ItemStack itemStack = stack;
                        itemStack.getItem();
                        ItemStack itemStack2 = itemStack;
                        Item item2 = itemStack2.getItem();
                        double d;
                        if (item2 instanceof ArmorItem) {
                           RegistryEntry registryEntry = EntityAttributes.ARMOR;
                           ItemStack itemStack3 = itemStack2;
                           RegistryEntry registryEntry2 = registryEntry;
                           ItemStack itemStack4 = itemStack3;
                           EquipmentSlot equipmentSlot = Objects.requireNonNull(itemStack4.get(DataComponentTypes.EQUIPPABLE)).slot();
                           double d2;
                           if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                              ClientPlayerEntity player = MinecraftInstance.client.player;
                              d2 = player.getAttributeBaseValue(registryEntry2);
                           } else {
                              d2 = 0.0;
                           }

                           AttributeModifiersComponent orDefault = itemStack3.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                           double d3 = orDefault.applyOperations(d2, equipmentSlot);
                           RegistryEntry registryEntry3 = EntityAttributes.ARMOR_TOUGHNESS;
                           itemStack3 = itemStack2;
                           registryEntry2 = registryEntry3;
                           itemStack4 = itemStack3;
                           equipmentSlot = Objects.requireNonNull(itemStack4.get(DataComponentTypes.EQUIPPABLE)).slot();
                           double d4;
                           if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                              ClientPlayerEntity player2 = MinecraftInstance.client.player;
                              d4 = player2.getAttributeBaseValue(registryEntry2);
                           } else {
                              d4 = 0.0;
                           }

                           orDefault = itemStack3.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                           double d5 = orDefault.applyOperations(d4, equipmentSlot);
                           int level = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack2);
                           double d6 = (double)level * 0.04;
                           d = d3 + d5 * 0.5 + d6 * 10.0;
                        } else {
                           d = 0.0;
                        }

                        Double doubleValue = d;
                        double d7 = doubleValue;
                        double d8 = 0.0;
                        if (MinecraftInstance.client.player != null) {
                           ClientPlayerEntity player3 = MinecraftInstance.client.player;
                           itemStack2 = itemStack;
                           ItemStack itemStack5 = player3.getEquippedStack(Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot());
                           if (!itemStack5.isEmpty()) {
                              Item item3 = itemStack5.getItem();
                              if (item3 instanceof ArmorItem) {
                                 itemStack2 = itemStack5;
                                 EquipmentSlot equipmentSlot2 = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
                                 itemStack2 = itemStack;
                                 if (equipmentSlot2 == Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot()) {
                                    itemStack2 = itemStack5;
                                    item2 = itemStack2.getItem();
                                    double d9;
                                    if (item2 instanceof ArmorItem) {
                                       RegistryEntry registryEntry4 = EntityAttributes.ARMOR;
                                       ItemStack itemStack6 = itemStack2;
                                       RegistryEntry registryEntry5 = registryEntry4;
                                       ItemStack itemStack7 = itemStack6;
                                       EquipmentSlot equipmentSlot3 = Objects.requireNonNull(itemStack7.get(DataComponentTypes.EQUIPPABLE)).slot();
                                       double d10;
                                       if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry5)) {
                                          ClientPlayerEntity player4 = MinecraftInstance.client.player;
                                          d10 = player4.getAttributeBaseValue(registryEntry5);
                                       } else {
                                          d10 = 0.0;
                                       }

                                       AttributeModifiersComponent orDefault2 = itemStack6.getOrDefault(
                                          DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                       );
                                       double d11 = orDefault2.applyOperations(d10, equipmentSlot3);
                                       RegistryEntry registryEntry6 = EntityAttributes.ARMOR_TOUGHNESS;
                                       itemStack6 = itemStack2;
                                       registryEntry5 = registryEntry6;
                                       itemStack7 = itemStack6;
                                       equipmentSlot3 = Objects.requireNonNull(itemStack7.get(DataComponentTypes.EQUIPPABLE)).slot();
                                       double d12;
                                       if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry5)) {
                                          ClientPlayerEntity player5 = MinecraftInstance.client.player;
                                          d12 = player5.getAttributeBaseValue(registryEntry5);
                                       } else {
                                          d12 = 0.0;
                                       }

                                       orDefault2 = itemStack6.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                       double d13 = orDefault2.applyOperations(d12, equipmentSlot3);
                                       int level2 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack2);
                                       double d14 = (double)level2 * 0.04;
                                       d9 = d11 + d13 * 0.5 + d14 * 10.0;
                                    } else {
                                       d9 = 0.0;
                                    }

                                    d8 = d9;
                                 }
                              }
                           }
                        }

                        double d15 = 0.0;
                        ItemStack itemStack8 = ItemStack.EMPTY;

                        for (int j = 5; j < 45; j++) {
                           ItemStack stack2 = screenHandler3.getSlot(j).getStack();
                           boolean empty2 = stack2.isEmpty();
                           if (!empty2) {
                              Item item4 = stack2.getItem();
                              if (item4 instanceof ArmorItem) {
                                 itemStack2 = stack2;
                                 int n3 = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot().getIndex() - 1;
                                 itemStack2 = itemStack;
                                 if (n3 == Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot().getIndex() - 1) {
                                    itemStack2 = stack2;
                                    item2 = itemStack2.getItem();
                                    double d16;
                                    if (item2 instanceof ArmorItem) {
                                       RegistryEntry registryEntry7 = EntityAttributes.ARMOR;
                                       ItemStack itemStack9 = itemStack2;
                                       RegistryEntry registryEntry8 = registryEntry7;
                                       ItemStack itemStack10 = itemStack9;
                                       EquipmentSlot equipmentSlot4 = Objects.requireNonNull(itemStack10.get(DataComponentTypes.EQUIPPABLE)).slot();
                                       double d17;
                                       if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry8)) {
                                          ClientPlayerEntity player6 = MinecraftInstance.client.player;
                                          d17 = player6.getAttributeBaseValue(registryEntry8);
                                       } else {
                                          d17 = 0.0;
                                       }

                                       AttributeModifiersComponent orDefault3 = itemStack9.getOrDefault(
                                          DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                       );
                                       double d18 = orDefault3.applyOperations(d17, equipmentSlot4);
                                       RegistryEntry registryEntry9 = EntityAttributes.ARMOR_TOUGHNESS;
                                       itemStack9 = itemStack2;
                                       registryEntry8 = registryEntry9;
                                       itemStack10 = itemStack9;
                                       equipmentSlot4 = Objects.requireNonNull(itemStack10.get(DataComponentTypes.EQUIPPABLE)).slot();
                                       double d19;
                                       if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry8)) {
                                          ClientPlayerEntity player7 = MinecraftInstance.client.player;
                                          d19 = player7.getAttributeBaseValue(registryEntry8);
                                       } else {
                                          d19 = 0.0;
                                       }

                                       orDefault3 = itemStack9.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                       double d20 = orDefault3.applyOperations(d19, equipmentSlot4);
                                       int level3 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack2);
                                       double d21 = (double)level3 * 0.04;
                                       d16 = d18 + d20 * 0.5 + d21 * 10.0;
                                    } else {
                                       d16 = 0.0;
                                    }

                                    if (d16 > d15) {
                                       d15 = d16;
                                       itemStack8 = stack2;
                                    }
                                 }
                              }
                           }
                        }

                        boolean flag;
                        if (checkInv && MinecraftInstance.client.player != null) {
                           double d22 = 0.0;

                           for (int k = 0; k < 36; k++) {
                              ItemStack stack3 = MinecraftInstance.client.player.getInventory().getStack(k);
                              boolean empty3 = stack3.isEmpty();
                              if (!empty3) {
                                 Item item5 = stack3.getItem();
                                 if (item5 instanceof ArmorItem) {
                                    itemStack2 = stack3;
                                    int n4 = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot().getIndex() - 1;
                                    itemStack2 = itemStack;
                                    if (n4 == Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot().getIndex() - 1) {
                                       itemStack2 = stack3;
                                       item2 = itemStack2.getItem();
                                       double d23;
                                       if (item2 instanceof ArmorItem) {
                                          RegistryEntry registryEntry10 = EntityAttributes.ARMOR;
                                          ItemStack itemStack11 = itemStack2;
                                          RegistryEntry registryEntry11 = registryEntry10;
                                          ItemStack itemStack12 = itemStack11;
                                          EquipmentSlot equipmentSlot5 = Objects.requireNonNull(itemStack12.get(DataComponentTypes.EQUIPPABLE)).slot();
                                          double d24;
                                          if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry11)) {
                                             ClientPlayerEntity player8 = MinecraftInstance.client.player;
                                             d24 = player8.getAttributeBaseValue(registryEntry11);
                                          } else {
                                             d24 = 0.0;
                                          }

                                          AttributeModifiersComponent orDefault4 = itemStack11.getOrDefault(
                                             DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                          );
                                          double d25 = orDefault4.applyOperations(d24, equipmentSlot5);
                                          RegistryEntry registryEntry12 = EntityAttributes.ARMOR_TOUGHNESS;
                                          itemStack11 = itemStack2;
                                          registryEntry11 = registryEntry12;
                                          itemStack12 = itemStack11;
                                          equipmentSlot5 = Objects.requireNonNull(itemStack12.get(DataComponentTypes.EQUIPPABLE)).slot();
                                          double d26;
                                          if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry11)) {
                                             ClientPlayerEntity player9 = MinecraftInstance.client.player;
                                             d26 = player9.getAttributeBaseValue(registryEntry11);
                                          } else {
                                             d26 = 0.0;
                                          }

                                          orDefault4 = itemStack11.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                          double d27 = orDefault4.applyOperations(d26, equipmentSlot5);
                                          int level4 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack2);
                                          double d28 = (double)level4 * 0.04;
                                          d23 = d25 + d27 * 0.5 + d28 * 10.0;
                                       } else {
                                          d23 = 0.0;
                                       }

                                       if (d23 > d22) {
                                          d22 = d23;
                                       }
                                    }
                                 }
                              }
                           }

                           boolean flag2;
                           if (d7 > Math.max(d22, d8)) {
                              flag2 = true;
                           } else {
                              flag2 = false;
                           }

                           flag = flag2;
                        } else {
                           label1075: {
                              if (!itemStack8.equals(itemStack)) {
                                 double d29;
                                 int n5 = (d29 = d7 - Math.max(d15, d8)) == 0.0 ? 0 : (d29 < 0.0 ? -1 : 1);
                                 if (n5 <= 0) {
                                    flag = false;
                                    break label1075;
                                 }
                              }

                              flag = true;
                           }
                        }

                        if (flag) {
                           ItemStack itemStack13 = stack;
                           Item item6 = itemStack13.getItem();
                           boolean flag3;
                           if (item6 instanceof ArmorItem) {
                              itemStack2 = itemStack13;
                              item2 = itemStack2.getItem();
                              double d30;
                              if (item2 instanceof ArmorItem) {
                                 RegistryEntry registryEntry13 = EntityAttributes.ARMOR;
                                 ItemStack itemStack14 = itemStack2;
                                 RegistryEntry registryEntry14 = registryEntry13;
                                 ItemStack itemStack15 = itemStack14;
                                 EquipmentSlot equipmentSlot6 = Objects.requireNonNull(itemStack15.get(DataComponentTypes.EQUIPPABLE)).slot();
                                 double d31;
                                 if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry14)) {
                                    ClientPlayerEntity player10 = MinecraftInstance.client.player;
                                    d31 = player10.getAttributeBaseValue(registryEntry14);
                                 } else {
                                    d31 = 0.0;
                                 }

                                 AttributeModifiersComponent orDefault5 = itemStack14.getOrDefault(
                                    DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                 );
                                 double d32 = orDefault5.applyOperations(d31, equipmentSlot6);
                                 RegistryEntry registryEntry15 = EntityAttributes.ARMOR_TOUGHNESS;
                                 itemStack14 = itemStack2;
                                 registryEntry14 = registryEntry15;
                                 itemStack15 = itemStack14;
                                 equipmentSlot6 = Objects.requireNonNull(itemStack15.get(DataComponentTypes.EQUIPPABLE)).slot();
                                 double d33;
                                 if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry14)) {
                                    ClientPlayerEntity player11 = MinecraftInstance.client.player;
                                    d33 = player11.getAttributeBaseValue(registryEntry14);
                                 } else {
                                    d33 = 0.0;
                                 }

                                 orDefault5 = itemStack14.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                 double d34 = orDefault5.applyOperations(d33, equipmentSlot6);
                                 int level5 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack2);
                                 double d35 = (double)level5 * 0.04;
                                 d30 = d32 + d34 * 0.5 + d35 * 10.0;
                              } else {
                                 d30 = 0.0;
                              }

                              itemStack2 = itemStack13;
                              EquipmentSlot equipmentSlot7 = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
                              EquipmentSlot equipmentSlot8 = equipmentSlot7;
                              StealerB.getObfuscatedState();
                              double d36;
                              if (Module.minecraftClient.player == null) {
                                 d36 = -1.0;
                              } else {
                                 double d37 = -1.0;
                                 ItemStack equippedStack = Module.minecraftClient.player.getEquippedStack(equipmentSlot8);
                                 if (!equippedStack.isEmpty()) {
                                    boolean flag4 = equippedStack.getItem() instanceof ArmorItem;
                                    if (flag4) {
                                       Double doubleValue2 = d37;
                                       ItemStack itemStack16 = equippedStack;
                                       Item item7 = itemStack16.getItem();
                                       double d38;
                                       if (item7 instanceof ArmorItem) {
                                          RegistryEntry registryEntry16 = EntityAttributes.ARMOR;
                                          ItemStack itemStack17 = itemStack16;
                                          RegistryEntry registryEntry17 = registryEntry16;
                                          ItemStack itemStack18 = itemStack17;
                                          EquipmentSlot equipmentSlot9 = Objects.requireNonNull(itemStack18.get(DataComponentTypes.EQUIPPABLE)).slot();
                                          double d39;
                                          if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry17)) {
                                             ClientPlayerEntity player12 = MinecraftInstance.client.player;
                                             d39 = player12.getAttributeBaseValue(registryEntry17);
                                          } else {
                                             d39 = 0.0;
                                          }

                                          AttributeModifiersComponent orDefault6 = itemStack17.getOrDefault(
                                             DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                          );
                                          double d40 = orDefault6.applyOperations(d39, equipmentSlot9);
                                          RegistryEntry registryEntry18 = EntityAttributes.ARMOR_TOUGHNESS;
                                          itemStack17 = itemStack16;
                                          registryEntry17 = registryEntry18;
                                          itemStack18 = itemStack17;
                                          equipmentSlot9 = Objects.requireNonNull(itemStack18.get(DataComponentTypes.EQUIPPABLE)).slot();
                                          double d41;
                                          if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry17)) {
                                             ClientPlayerEntity player13 = MinecraftInstance.client.player;
                                             d41 = player13.getAttributeBaseValue(registryEntry17);
                                          } else {
                                             d41 = 0.0;
                                          }

                                          orDefault6 = itemStack17.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                          double d42 = orDefault6.applyOperations(d41, equipmentSlot9);
                                          int level6 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack16);
                                          double d43 = (double)level6 * 0.04;
                                          d38 = d40 + d42 * 0.5 + d43 * 10.0;
                                       } else {
                                          d38 = 0.0;
                                       }

                                       Double doubleValue3 = d38;
                                       d37 = Math.max(doubleValue2, doubleValue3);
                                    }
                                 }

                                 for (int l = 0; l < Module.minecraftClient.player.getInventory().size(); l++) {
                                    ItemStack stack4 = Module.minecraftClient.player.getInventory().getStack(l);
                                    if (!stack4.isEmpty()) {
                                       Item item8 = stack4.getItem();
                                       if (item8 instanceof ArmorItem) {
                                          ItemStack itemStack19 = stack4;
                                          if (Objects.requireNonNull(itemStack19.get(DataComponentTypes.EQUIPPABLE)).slot() == equipmentSlot8) {
                                             Double doubleValue4 = d37;
                                             itemStack19 = stack4;
                                             Item item9 = itemStack19.getItem();
                                             double d44;
                                             if (item9 instanceof ArmorItem) {
                                                RegistryEntry registryEntry19 = EntityAttributes.ARMOR;
                                                ItemStack itemStack20 = itemStack19;
                                                RegistryEntry registryEntry20 = registryEntry19;
                                                ItemStack itemStack21 = itemStack20;
                                                EquipmentSlot equipmentSlot10 = Objects.requireNonNull(itemStack21.get(DataComponentTypes.EQUIPPABLE)).slot();
                                                double d45;
                                                if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry20)) {
                                                   ClientPlayerEntity player14 = MinecraftInstance.client.player;
                                                   d45 = player14.getAttributeBaseValue(registryEntry20);
                                                } else {
                                                   d45 = 0.0;
                                                }

                                                AttributeModifiersComponent orDefault7 = itemStack20.getOrDefault(
                                                   DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                                );
                                                double d46 = orDefault7.applyOperations(d45, equipmentSlot10);
                                                RegistryEntry registryEntry21 = EntityAttributes.ARMOR_TOUGHNESS;
                                                itemStack20 = itemStack19;
                                                registryEntry20 = registryEntry21;
                                                itemStack21 = itemStack20;
                                                equipmentSlot10 = Objects.requireNonNull(itemStack21.get(DataComponentTypes.EQUIPPABLE)).slot();
                                                double d47;
                                                if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry20)) {
                                                   ClientPlayerEntity player15 = MinecraftInstance.client.player;
                                                   d47 = player15.getAttributeBaseValue(registryEntry20);
                                                } else {
                                                   d47 = 0.0;
                                                }

                                                orDefault7 = itemStack20.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                                double d48 = orDefault7.applyOperations(d47, equipmentSlot10);
                                                int level7 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack19);
                                                double d49 = (double)level7 * 0.04;
                                                d44 = d46 + d48 * 0.5 + d49 * 10.0;
                                             } else {
                                                d44 = 0.0;
                                             }

                                             Double doubleValue5 = d44;
                                             d37 = Math.max(doubleValue4, doubleValue5);
                                          }
                                       }
                                    }
                                 }

                                 d36 = d37;
                              }

                              if (d30 > d36 + 1.0E-6) {
                                 flag3 = true;
                              } else {
                                 flag3 = false;
                              }
                           } else {
                              boolean flag5 = false;
                              flag3 = flag5;
                           }

                           if (flag3) {
                              itemStack = stack;
                              EquipmentSlot equipmentSlot11 = Objects.requireNonNull(itemStack.get(DataComponentTypes.EQUIPPABLE)).slot();
                              if (equipmentSlot11.getType() == Type.HUMANOID_ARMOR) {
                                 int n6 = equipmentSlot11.ordinal();
                                 if (n6 >= 0 && n6 < this.intValueArray.length) {
                                    int n7 = this.intValueArray[n6];
                                    if (n7 == -1 || integerIterator != n7) {
                                       this.intValueArray[n6] = integerIterator;
                                    }
                                 }
                              }
                           }
                        }
                     }

                     if (!(item instanceof SwordItem)) {
                        boolean flag6 = item instanceof TridentItem;
                        if (!flag6) {
                           continue;
                        }
                     }

                     boolean flag7 = InventoryUtil.isBestWeapon(handledScreen.getScreenHandler(), stack, this.checkInv.getValue());
                     if (flag7) {
                        ItemStack itemStack22 = stack;
                        boolean flag8;
                        if (!(itemStack22.getItem() instanceof SwordItem) && !(itemStack22.getItem() instanceof TridentItem)) {
                           flag8 = false;
                        } else {
                           long l2 = 97108172396059L;
                           ItemStack itemStack23 = itemStack22;
                           Hand hand = Hand.MAIN_HAND;
                           RegistryEntry registryEntry22 = EntityAttributes.ATTACK_DAMAGE;
                           ItemStack itemStack24 = itemStack23;
                           RegistryEntry registryEntry23 = registryEntry22;
                           Hand hand2 = hand;
                           EquipmentSlot equipmentSlot12;
                           if (hand2.equals(Hand.MAIN_HAND)) {
                              equipmentSlot12 = EquipmentSlot.MAINHAND;
                           } else {
                              equipmentSlot12 = EquipmentSlot.OFFHAND;
                           }

                           double d50;
                           if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry23)) {
                              ClientPlayerEntity player16 = MinecraftInstance.client.player;
                              d50 = player16.getAttributeBaseValue(registryEntry23);
                           } else {
                              d50 = 0.0;
                           }

                           AttributeModifiersComponent orDefault8 = itemStack24.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                           double d51 = orDefault8.applyOperations(d50, equipmentSlot12);
                           double d52 = d51;
                           int level8 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack23);
                           if (level8 > 0) {
                              d52 = d51 + 1.0 + (double)(level8 - 1) * 0.5;
                           }

                           double d53;
                           if (Module.minecraftClient.player == null) {
                              d53 = -1.0;
                           } else {
                              double d54 = -1.0;

                              for (int m = 0; m < Module.minecraftClient.player.getInventory().size(); m++) {
                                 ItemStack stack5 = Module.minecraftClient.player.getInventory().getStack(m);
                                 if (!stack5.isEmpty()) {
                                    boolean flag9 = stack5.getItem() instanceof SwordItem;
                                    if (!flag9) {
                                       boolean flag10 = stack5.getItem() instanceof TridentItem;
                                       if (!flag10) {
                                          continue;
                                       }
                                    }

                                    itemStack24 = stack5;
                                    Hand hand3 = Hand.MAIN_HAND;
                                    RegistryEntry registryEntry24 = EntityAttributes.ATTACK_DAMAGE;
                                    Double doubleValue6 = d54;
                                    ItemStack itemStack25 = itemStack24;
                                    RegistryEntry registryEntry25 = registryEntry24;
                                    Hand hand4 = hand3;
                                    EquipmentSlot equipmentSlot13;
                                    if (hand4.equals(Hand.MAIN_HAND)) {
                                       equipmentSlot13 = EquipmentSlot.MAINHAND;
                                    } else {
                                       equipmentSlot13 = EquipmentSlot.OFFHAND;
                                    }

                                    double d55;
                                    if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry25)) {
                                       ClientPlayerEntity player17 = MinecraftInstance.client.player;
                                       d55 = player17.getAttributeBaseValue(registryEntry25);
                                    } else {
                                       d55 = 0.0;
                                    }

                                    AttributeModifiersComponent orDefault9 = itemStack25.getOrDefault(
                                       DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                    );
                                    double d56 = orDefault9.applyOperations(d55, equipmentSlot13);
                                    Double doubleValue7 = d56;
                                    double d57 = doubleValue6;
                                    double d58 = doubleValue7;
                                    int level9 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack24);
                                    double d59;
                                    if (level9 <= 0) {
                                       d59 = d57;
                                    } else {
                                       d58 += 1.0 + (double)(level9 - 1) * 0.5;
                                       d59 = d57;
                                    }

                                    d54 = Math.max(d59, d58);
                                 }
                              }

                              d53 = d54;
                           }

                           if (d52 > d53 + 1.0E-6) {
                              flag8 = true;
                           } else {
                              flag8 = false;
                           }
                        }

                        if (flag8) {
                           this.bestWeaponSlot = integerIterator;
                        }
                     }
                  }
               } catch (Exception exception) {
               }
            }

            for (int index = 0; index < n2; index++) {
               integers.add(index);
            }

            if (this.random.getValue()) {
               Collections.shuffle(integers);
            }

            for (int n8 : integers) {
               try {
                  ItemStack itemStack26;
                  itemStack26 = handledScreen.getScreenHandler().getSlot(n8).getStack();
                  boolean empty4 = itemStack26.isEmpty();
                  label896:
                  if (!empty4) {
                     boolean flag11 = itemStack26.getItem() instanceof ArmorItem;
                     if (flag11) {
                        ItemStack itemStack27 = itemStack26;
                        Item item10 = itemStack27.getItem();
                        boolean flag12;
                        if (item10 instanceof ArmorItem) {
                           ItemStack itemStack28 = itemStack27;
                           Item item11 = itemStack28.getItem();
                           double d60;
                           if (item11 instanceof ArmorItem) {
                              RegistryEntry registryEntry26 = EntityAttributes.ARMOR;
                              ItemStack itemStack29 = itemStack28;
                              RegistryEntry registryEntry27 = registryEntry26;
                              ItemStack itemStack30 = itemStack29;
                              EquipmentSlot equipmentSlot14 = Objects.requireNonNull(itemStack30.get(DataComponentTypes.EQUIPPABLE)).slot();
                              double d61;
                              if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry27)) {
                                 ClientPlayerEntity player18 = MinecraftInstance.client.player;
                                 d61 = player18.getAttributeBaseValue(registryEntry27);
                              } else {
                                 d61 = 0.0;
                              }

                              AttributeModifiersComponent orDefault10 = itemStack29.getOrDefault(
                                 DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                              );
                              double d62 = orDefault10.applyOperations(d61, equipmentSlot14);
                              RegistryEntry registryEntry28 = EntityAttributes.ARMOR_TOUGHNESS;
                              itemStack29 = itemStack28;
                              registryEntry27 = registryEntry28;
                              itemStack30 = itemStack29;
                              equipmentSlot14 = Objects.requireNonNull(itemStack30.get(DataComponentTypes.EQUIPPABLE)).slot();
                              double d63;
                              if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry27)) {
                                 ClientPlayerEntity player19 = MinecraftInstance.client.player;
                                 d63 = player19.getAttributeBaseValue(registryEntry27);
                              } else {
                                 d63 = 0.0;
                              }

                              orDefault10 = itemStack29.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                              double d64 = orDefault10.applyOperations(d63, equipmentSlot14);
                              int level10 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack28);
                              double d65 = (double)level10 * 0.04;
                              d60 = d62 + d64 * 0.5 + d65 * 10.0;
                           } else {
                              d60 = 0.0;
                           }

                           itemStack28 = itemStack27;
                           EquipmentSlot equipmentSlot15 = Objects.requireNonNull(itemStack28.get(DataComponentTypes.EQUIPPABLE)).slot();
                           EquipmentSlot equipmentSlot16 = equipmentSlot15;
                           StealerB.getObfuscatedState();
                           double d66;
                           if (Module.minecraftClient.player == null) {
                              d66 = -1.0;
                           } else {
                              double d67 = -1.0;
                              ItemStack equippedStack2 = Module.minecraftClient.player.getEquippedStack(equipmentSlot16);
                              if (!equippedStack2.isEmpty()) {
                                 boolean flag13 = equippedStack2.getItem() instanceof ArmorItem;
                                 if (flag13) {
                                    Double doubleValue8 = d67;
                                    ItemStack itemStack31 = equippedStack2;
                                    Item item12 = itemStack31.getItem();
                                    double d68;
                                    if (item12 instanceof ArmorItem) {
                                       RegistryEntry registryEntry29 = EntityAttributes.ARMOR;
                                       ItemStack itemStack32 = itemStack31;
                                       RegistryEntry registryEntry30 = registryEntry29;
                                       ItemStack itemStack33 = itemStack32;
                                       EquipmentSlot equipmentSlot17 = Objects.requireNonNull(itemStack33.get(DataComponentTypes.EQUIPPABLE)).slot();
                                       double d69;
                                       if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry30)) {
                                          ClientPlayerEntity player20 = MinecraftInstance.client.player;
                                          d69 = player20.getAttributeBaseValue(registryEntry30);
                                       } else {
                                          d69 = 0.0;
                                       }

                                       AttributeModifiersComponent orDefault11 = itemStack32.getOrDefault(
                                          DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                       );
                                       double d70 = orDefault11.applyOperations(d69, equipmentSlot17);
                                       RegistryEntry registryEntry31 = EntityAttributes.ARMOR_TOUGHNESS;
                                       itemStack32 = itemStack31;
                                       registryEntry30 = registryEntry31;
                                       itemStack33 = itemStack32;
                                       equipmentSlot17 = Objects.requireNonNull(itemStack33.get(DataComponentTypes.EQUIPPABLE)).slot();
                                       double d71;
                                       if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry30)) {
                                          ClientPlayerEntity player21 = MinecraftInstance.client.player;
                                          d71 = player21.getAttributeBaseValue(registryEntry30);
                                       } else {
                                          d71 = 0.0;
                                       }

                                       orDefault11 = itemStack32.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                       double d72 = orDefault11.applyOperations(d71, equipmentSlot17);
                                       int level11 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack31);
                                       double d73 = (double)level11 * 0.04;
                                       d68 = d70 + d72 * 0.5 + d73 * 10.0;
                                    } else {
                                       d68 = 0.0;
                                    }

                                    Double doubleValue9 = d68;
                                    d67 = Math.max(doubleValue8, doubleValue9);
                                 }
                              }

                              for (int index2 = 0; index2 < Module.minecraftClient.player.getInventory().size(); index2++) {
                                 ItemStack stack6 = Module.minecraftClient.player.getInventory().getStack(index2);
                                 if (!stack6.isEmpty()) {
                                    Item item13 = stack6.getItem();
                                    if (item13 instanceof ArmorItem) {
                                       ItemStack itemStack34 = stack6;
                                       if (Objects.requireNonNull(itemStack34.get(DataComponentTypes.EQUIPPABLE)).slot() == equipmentSlot16) {
                                          Double doubleValue10 = d67;
                                          itemStack34 = stack6;
                                          Item item14 = itemStack34.getItem();
                                          double d74;
                                          if (item14 instanceof ArmorItem) {
                                             RegistryEntry registryEntry32 = EntityAttributes.ARMOR;
                                             ItemStack itemStack35 = itemStack34;
                                             RegistryEntry registryEntry33 = registryEntry32;
                                             ItemStack itemStack36 = itemStack35;
                                             EquipmentSlot equipmentSlot18 = Objects.requireNonNull(itemStack36.get(DataComponentTypes.EQUIPPABLE)).slot();
                                             double d75;
                                             if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry33)) {
                                                ClientPlayerEntity player22 = MinecraftInstance.client.player;
                                                d75 = player22.getAttributeBaseValue(registryEntry33);
                                             } else {
                                                d75 = 0.0;
                                             }

                                             AttributeModifiersComponent orDefault12 = itemStack35.getOrDefault(
                                                DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                             );
                                             double d76 = orDefault12.applyOperations(d75, equipmentSlot18);
                                             RegistryEntry registryEntry34 = EntityAttributes.ARMOR_TOUGHNESS;
                                             itemStack35 = itemStack34;
                                             registryEntry33 = registryEntry34;
                                             itemStack36 = itemStack35;
                                             equipmentSlot18 = Objects.requireNonNull(itemStack36.get(DataComponentTypes.EQUIPPABLE)).slot();
                                             double d77;
                                             if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry33)) {
                                                ClientPlayerEntity player23 = MinecraftInstance.client.player;
                                                d77 = player23.getAttributeBaseValue(registryEntry33);
                                             } else {
                                                d77 = 0.0;
                                             }

                                             orDefault12 = itemStack35.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                                             double d78 = orDefault12.applyOperations(d77, equipmentSlot18);
                                             int level12 = EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack34);
                                             double d79 = (double)level12 * 0.04;
                                             d74 = d76 + d78 * 0.5 + d79 * 10.0;
                                          } else {
                                             d74 = 0.0;
                                          }

                                          Double doubleValue11 = d74;
                                          d67 = Math.max(doubleValue10, doubleValue11);
                                       }
                                    }
                                 }
                              }

                              d66 = d67;
                           }

                           if (d60 > d66 + 1.0E-6) {
                              flag12 = true;
                           } else {
                              flag12 = false;
                           }
                        } else {
                           boolean flag14 = false;
                           flag12 = flag14;
                        }

                        if (!flag12) {
                           boolean flag15 = this.isProtectedSlot(n8);
                           if (!flag15) {
                              continue;
                           }
                        }
                     }

                     if (!(itemStack26.getItem() instanceof SwordItem)) {
                        boolean flag16 = itemStack26.getItem() instanceof TridentItem;
                        if (!flag16) {
                           break label896;
                        }
                     }

                     ItemStack itemStack37 = itemStack26;
                     boolean flag17;
                     if (!(itemStack37.getItem() instanceof SwordItem) && !(itemStack37.getItem() instanceof TridentItem)) {
                        flag17 = false;
                     } else {
                        long l3 = 97108172396059L;
                        ItemStack itemStack38 = itemStack37;
                        Hand hand5 = Hand.MAIN_HAND;
                        RegistryEntry registryEntry35 = EntityAttributes.ATTACK_DAMAGE;
                        ItemStack itemStack39 = itemStack38;
                        RegistryEntry registryEntry36 = registryEntry35;
                        Hand hand6 = hand5;
                        EquipmentSlot equipmentSlot19;
                        if (hand6.equals(Hand.MAIN_HAND)) {
                           equipmentSlot19 = EquipmentSlot.MAINHAND;
                        } else {
                           equipmentSlot19 = EquipmentSlot.OFFHAND;
                        }

                        double d80;
                        if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry36)) {
                           ClientPlayerEntity player24 = MinecraftInstance.client.player;
                           d80 = player24.getAttributeBaseValue(registryEntry36);
                        } else {
                           d80 = 0.0;
                        }

                        AttributeModifiersComponent orDefault13 = itemStack39.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                        double d81 = orDefault13.applyOperations(d80, equipmentSlot19);
                        double d82 = d81;
                        int level13 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack38);
                        if (level13 > 0) {
                           d82 = d81 + 1.0 + (double)(level13 - 1) * 0.5;
                        }

                        double d83;
                        if (Module.minecraftClient.player == null) {
                           d83 = -1.0;
                        } else {
                           double d84 = -1.0;

                           for (int index3 = 0; index3 < Module.minecraftClient.player.getInventory().size(); index3++) {
                              ItemStack stack7 = Module.minecraftClient.player.getInventory().getStack(index3);
                              if (!stack7.isEmpty()) {
                                 boolean flag18 = stack7.getItem() instanceof SwordItem;
                                 if (!flag18) {
                                    boolean flag19 = stack7.getItem() instanceof TridentItem;
                                    if (!flag19) {
                                       continue;
                                    }
                                 }

                                 itemStack39 = stack7;
                                 Hand hand7 = Hand.MAIN_HAND;
                                 RegistryEntry registryEntry37 = EntityAttributes.ATTACK_DAMAGE;
                                 Double doubleValue12 = d84;
                                 ItemStack itemStack40 = itemStack39;
                                 RegistryEntry registryEntry38 = registryEntry37;
                                 Hand hand8 = hand7;
                                 EquipmentSlot equipmentSlot20;
                                 if (hand8.equals(Hand.MAIN_HAND)) {
                                    equipmentSlot20 = EquipmentSlot.MAINHAND;
                                 } else {
                                    equipmentSlot20 = EquipmentSlot.OFFHAND;
                                 }

                                 double d85;
                                 if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry38)) {
                                    ClientPlayerEntity player25 = MinecraftInstance.client.player;
                                    d85 = player25.getAttributeBaseValue(registryEntry38);
                                 } else {
                                    d85 = 0.0;
                                 }

                                 AttributeModifiersComponent orDefault14 = itemStack40.getOrDefault(
                                    DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                 );
                                 double d86 = orDefault14.applyOperations(d85, equipmentSlot20);
                                 Double doubleValue13 = d86;
                                 double d87 = doubleValue12;
                                 double d88 = doubleValue13;
                                 int level14 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack39);
                                 double d89;
                                 if (level14 <= 0) {
                                    d89 = d87;
                                 } else {
                                    d88 += 1.0 + (double)(level14 - 1) * 0.5;
                                    d89 = d87;
                                 }

                                 d84 = Math.max(d89, d88);
                              }
                           }

                           d83 = d84;
                        }

                        if (d82 > d83 + 1.0E-6) {
                           flag17 = true;
                        } else {
                           flag17 = false;
                        }
                     }

                     if (!flag17) {
                        boolean flag20 = this.isProtectedSlot(n8);
                        if (!flag20) {
                           continue;
                        }
                     }
                  }

                  if (!itemStack26.isEmpty()) {
                     ScreenHandler screenHandler4 = handledScreen.getScreenHandler();
                     boolean flag21 = this.isWantedItem(itemStack26);
                     if (flag21 || this.pickTrash.getValue() || this.isProtectedSlot(n8)) {
                        Module.minecraftClient
                           .interactionManager
                           .clickSlot(handledScreen.getScreenHandler().syncId, n8, 0, SlotActionType.QUICK_MOVE, Module.minecraftClient.player);
                        this.lootActionTimer.reset();
                        Object random = this.random.getValue();
                        Stealer stealer;
                        float f;
                        if (!(Boolean)random) {
                           double d90;
                           label1054: {
                              double d91 = this.minDelay.asDouble();
                              long l4 = 94811005335398L;
                              double d92 = this.maxDelay.asDouble();
                              double d93 = d91;
                              if (d93 != d92) {
                                 double d94 = d92 - d93;
                                 double d95 = 0.0;
                                 double d96 = d94;
                                 if (!(d96 <= d95)) {
                                    d90 = d93 + (d92 - d93) * RandomUtil.random.nextDouble();
                                    break label1054;
                                 }
                              }

                              d90 = d93;
                           }

                           Float floatValue = (float)d90;
                           Stealer stealer2 = this;
                           f = floatValue;
                           stealer = stealer2;
                        } else {
                           double d97;
                           label1055: {
                              double d98 = this.minDelay.asDouble();
                              long l5 = 94811005335398L;
                              double d99 = this.maxDelay.asDouble();
                              double d100 = d98;
                              if (d100 != d99) {
                                 double d101 = d99 - d100;
                                 double d102 = 0.0;
                                 double d103 = d101;
                                 if (!(d103 <= d102)) {
                                    d97 = d100 + (d99 - d100) * RandomUtil.random.nextDouble();
                                    break label1055;
                                 }
                              }

                              d97 = d100;
                           }

                           Float floatValue2 = (float)d97;
                           Stealer stealer3 = this;
                           Float floatValue3 = floatValue2;
                           Stealer stealer4 = stealer3;
                           Long longValue = ThreadLocalRandom.current().nextLong(-35L, 35L);
                           stealer3 = stealer4;
                           f = floatValue3 + (float)longValue.longValue();
                           stealer = stealer3;
                        }

                        stealer.nextLootDelayMs = (long)f;
                        return;
                     }
                  }
               } catch (Exception exception2) {
               }
            }

            Module.minecraftClient.player.closeHandledScreen();
         }
      }
   }

   static {
      clinit$body();
   }

   public Stealer(long l) {
      super(Category.Player, "Stealer", "箱子小偷 自动偷东西");
      l = 134584667896474L ^ l;
      this.startDelay = new NumberSetting("Start Delay", decryptInt(20959, 3931037216602362139L ^ l), 0, decryptInt(21968, 3837354370766116113L ^ l), 1);
      this.minDelay = new NumberSetting("Min Delay", decryptInt(11342, 6498436045274049677L ^ l), 0, decryptInt(25604, 7165559019149665476L ^ l), 1);
      this.maxDelay = new NumberSetting("Max Delay", decryptInt(1344, 3837715027696928136L ^ l), 0, decryptInt(1533, 7529485031101383994L ^ l), 1);
      this.autoDisable = new BooleanSetting("Auto Disable", false);
      this.pickTrash = new BooleanSetting("Pick Trash", false);
      this.onlyGoldApples = new BooleanSetting("Only Gold Apples", true);
      this.noMove = new BooleanSetting("No Move", false);
      this.random = new BooleanSetting("Random", false);
      this.checkInv = new BooleanSetting("Check Inv", false);
      this.stealOtherContainers = new BooleanSetting("Steal Other Containers", false);
      this.startDelayTimer = new TimerUtil();
      this.lootActionTimer = new ElapsedTimer();
      this.containerOpenFlag = false;
      this.nextLootDelayMs = 0L;
      int[] ns = new int[decryptInt(418, 8439439371676959072L ^ l)];
      ns[0] = -1;
      ns[1] = -1;
      ns[2] = -1;
      ns[3] = -1;
      ns[4] = -1;
      ns[5] = -1;
      ns[decryptInt(17876, 3233021869821723922L ^ l)] = -1;
      ns[decryptInt(20278, 4263639148775641087L ^ l)] = -1;
      this.intValueArray = ns;
      this.bestWeaponSlot = -1;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (clientTickPostEvent.getPhase() != EventPhase.PRE) {
            if (this.autoDisable.getValue() && Module.minecraftClient.world != null) {
               if (!Module.minecraftClient.player.isAlive()) {
                  this.setEnabledSilently(false);
                  return;
               }

               if (Module.minecraftClient.player.age <= 1) {
                  this.setEnabledSilently(false);
               }
            }

            if (this.noMove.getValue()) {
               boolean flag;
               if (MovementUtil.client.player == null) {
                  flag = false;
               } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
                  flag = false;
               } else {
                  flag = true;
               }

               if (flag) {
                  return;
               }
            }

            if (Module.minecraftClient.currentScreen == null) {
               this.containerOpenFlag = false;
            } else if (Module.minecraftClient.player.currentScreenHandler instanceof GenericContainerScreenHandler
               || this.stealOtherContainers.getValue()
                  && (
                     Module.minecraftClient.player.currentScreenHandler instanceof FurnaceScreenHandler
                        || Module.minecraftClient.player.currentScreenHandler instanceof BrewingStandScreenHandler
                  )) {
               if (!this.containerOpenFlag) {
                  this.startDelayTimer.reset();
                  this.containerOpenFlag = true;
               } else {
                  if (this.startDelayTimer.hasPassed(this.startDelay.getValue().longValue())) {
                     this.stealFromContainer();
                  }
               }
            } else {
               this.containerOpenFlag = false;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.lootActionTimer.reset();
      this.containerOpenFlag = false;
   }

   public static int decryptInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 29577;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/Vq", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public boolean isWantedItem(ItemStack itemStack) {
      Item item = itemStack.getItem();
      boolean flag;
      if (item != Items.TOTEM_OF_UNDYING
         && item != Items.SLIME_BALL
         && item != Items.END_CRYSTAL
         && item != Items.FIRE_CHARGE
         && item != Items.TNT
         && item != Items.ARROW
         && item != Items.ENDER_PEARL
         && item != Items.COMPASS
         && item != Items.ELYTRA
         && item != Items.FISHING_ROD
         && item != Items.SNOWBALL
         && item != Items.EGG
         && !(item instanceof AxeItem)
         && !(item instanceof PickaxeItem)
         && !(item instanceof BowItem)
         && !(item instanceof CrossbowItem)
         && !(item instanceof PotionItem)
         && !(item instanceof BlockItem)
         && item != Items.WATER_BUCKET
         && (this.onlyGoldApples.getValue() ? item != Items.GOLDEN_APPLE && item != Items.ENCHANTED_GOLDEN_APPLE : itemStack.get(DataComponentTypes.FOOD) == null)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public boolean isProtectedSlot(int n) {
      for (int n2 : this.intValueArray) {
         if (n2 == n) {
            return true;
         }
      }

      boolean flag;
      if (n == this.bestWeaponSlot) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @SneakyThrows
   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         1546357220953285684L,
         -1837402009907127473L,
         6748270396736578145L,
         5803917497534084372L,
         -2910260925249625623L,
         -6021992953146126061L,
         1875776677288465377L,
         5499425511602360378L,
         -4860423056900907476L,
         -7877810803590104595L
      };
      INTEGER_ARRAY = new Integer[10];
      integerCache = new HashMap(13);
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(106565804369406L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      long[] ls = new long[2];
      int n2 = 0;
      String str = "\u008af\u0013ÊZ@\u0089!Ã\u0080\u0083ßAFã\u0007";
      int n3 = str.length();
      byte b2 = 0;

      do {
         int n4 = b2;
         b2 += 8;
         byte[] bytes = str.substring(n4, b2).getBytes("ISO-8859-1");
         n4 = n2++;
         long l = ((long)bytes[0] & 255L) << 56
            | ((long)bytes[1] & 255L) << 48
            | ((long)bytes[2] & 255L) << 40
            | ((long)bytes[3] & 255L) << 32
            | ((long)bytes[4] & 255L) << 24
            | ((long)bytes[5] & 255L) << 16
            | ((long)bytes[6] & 255L) << 8
            | (long)bytes[7] & 255L;
         byte b3 = -1;
         long l2 = l;
         int n5 = n4;
         byte[] bs3 = instance.doFinal(
            new byte[]{
               (byte)((int)(l2 >>> 56)),
               (byte)((int)(l2 >>> 48)),
               (byte)((int)(l2 >>> 40)),
               (byte)((int)(l2 >>> 32)),
               (byte)((int)(l2 >>> 24)),
               (byte)((int)(l2 >>> 16)),
               (byte)((int)(l2 >>> 8)),
               (byte)((int)l2)
            }
         );
         long l3 = ((long)bs3[0] & 255L) << 56
            | ((long)bs3[1] & 255L) << 48
            | ((long)bs3[2] & 255L) << 40
            | ((long)bs3[3] & 255L) << 32
            | ((long)bs3[4] & 255L) << 24
            | ((long)bs3[5] & 255L) << 16
            | ((long)bs3[6] & 255L) << 8
            | (long)bs3[7] & 255L;
         ls[n5] = l3;
      } while (b2 < n3);
   }
}
