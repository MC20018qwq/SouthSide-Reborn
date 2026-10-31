package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.ItemUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.TimerUtil;
import dev.southside.util.player.StealerItemUtil;
import dev.southside.world.ChestTracker;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.item.ProjectileItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;
import org.jetbrains.annotations.NotNull;

public class StealerB extends Module {
   public final NumberSetting startDelay;
   public final NumberSetting closeDelay;
   public final NumberSetting minDelay;
   public final NumberSetting maxDelay;
   public final BooleanSetting mergeSameStacks;
   public final BooleanSetting enderChest;
   public final BooleanSetting autoDisable;
   public final TimerUtil closeTimer;
   public final TimerUtil of;
   public long nextClickDelay;
   public Screen screen;
   public static final float FLOAT_VALUE = 0.1F;
   public static final float FLOAT_VALUE2 = 0.2F;
   public static final float FLOAT_VALUE3 = 0.3F;
   public static final float FLOAT_VALUE4 = 0.33F;
   public static final float FLOAT_VALUE5 = 0.35F;
   public static final float FLOAT_VALUE6 = 0.4F;
   public static final float FLOAT_VALUE7 = 0.5F;
   public static final float FLOAT_VALUE8 = 0.6F;
   public static final float FLOAT_VALUE9 = 0.7F;
   public static final float FLOAT_VALUE10 = 2.35F;
   public static final float FLOAT_VALUE11 = 4.35F;
   public static final float FLOAT_VALUE12 = 5.5F;
   public static final float FLOAT_VALUE13 = 55.5F;
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = 0;
   public static final int INT_VALUE3 = 0;
   public static final int INT_VALUE4 = 0;
   public static final int INT_VALUE5 = 0;
   public static final int INT_VALUE6 = 1;
   public static final int INT_VALUE7 = 2;
   public static final int INT_VALUE8 = 3;
   public static final int INT_VALUE9 = 4;
   public static final int INT_VALUE10 = 5;
   public static final int INT_VALUE11 = 6;
   public static final int INT_VALUE12 = 7;
   public static final int INT_VALUE13 = 8;
   public static final int INT_VALUE14 = 9;
   public static String obfuscatedState;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCacheByThread;

   public static StealerB.SlotClickBuilder newSlotClickBuilder() {
      return new StealerB.SlotClickBuilder();
   }

   public static MinecraftClient mcForClick() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick2() {
      return Module.minecraftClient;
   }

   static {
      clinit$body();
   }

   public static MinecraftClient mcForClick3() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick4() {
      return Module.minecraftClient;
   }

   public static MinecraftClient of() {
      return Module.minecraftClient;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      this.linkMinMax(this.minDelay, this.maxDelay);
   }

   public static MinecraftClient mcForClick5() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick6() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick7() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick8() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick9() {
      return Module.minecraftClient;
   }

   public boolean isAutoDisableTriggered() {
      if (this.autoDisable.getValue() && Module.minecraftClient.world != null) {
         if (!Module.minecraftClient.player.isAlive()) {
            this.setEnabledSilently(false);
            return true;
         }

         if (Module.minecraftClient.player.age <= 1) {
            this.setEnabledSilently(false);
         }
      }

      return false;
   }

   public StealerB(long l) {
      super(Category.Player, "StealerB", "打不过zen");
      l = 85448833651903L ^ l;
      this.startDelay = new NumberSetting(
         "Start Delay", decryptIntConst(14933, 1240765355226631479L ^ l), 0, decryptIntConst(28205, 1177755523961280841L ^ l), 1
      );
      this.closeDelay = new NumberSetting(
         "Close Delay", decryptIntConst(15069, 5911726794708192692L ^ l), 0, decryptIntConst(11479, 1459012223951117234L ^ l), 1
      );
      this.minDelay = new NumberSetting(
         "Min Delay", decryptIntConst(21061, 5453566552057406765L ^ l), 0, decryptIntConst(13513, 4650382449988666282L ^ l), 1
      );
      this.maxDelay = new NumberSetting(
         "Max Delay", decryptIntConst(30995, 264411898024578684L ^ l), 0, decryptIntConst(29749, 3672982464485147487L ^ l), 1
      );
      this.mergeSameStacks = new BooleanSetting("Merge Same Stacks", false);
      this.enderChest = new BooleanSetting("Ender Chest", false);
      this.autoDisable = new BooleanSetting("Auto Disable", false);
      this.closeTimer = new TimerUtil();
      this.of = new TimerUtil();
      this.nextClickDelay = 0L;
   }

   public static MinecraftClient mcForClick10() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick11() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick12() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick13() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick14() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick15() {
      return Module.minecraftClient;
   }

   public static MinecraftClient or() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick16() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick17() {
      return Module.minecraftClient;
   }

   public static String getObfuscatedState() {
      return obfuscatedState;
   }

   public static MinecraftClient mcForClick18() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick19() {
      return Module.minecraftClient;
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

   public static MinecraftClient mcForClick20() {
      return Module.minecraftClient;
   }

   @EventTarget(
      priority = 1
   )
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase() == EventPhase.PRE && !this.isAutoDisableTriggered()) {
         ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();
         Screen currentScreen = Module.minecraftClient.currentScreen;
         if (currentScreen instanceof GenericContainerScreen genericContainerScreen) {
            GenericContainerScreenHandler screenHandler = genericContainerScreen.getScreenHandler();
            if (currentScreen != this.screen) {
               this.of.reset();
               this.nextClickDelay = (long)this.startDelay.getValue().floatValue();
            } else {
               String string = genericContainerScreen.getTitle().getString();
               String string2 = Text.translatable("container.chest").getString();
               String string3 = Text.translatable("container.chestDouble").getString();
               String string4 = Text.translatable("container.enderchest").getString();
               if ((string.equals(string2) || string.equals(string3) || string.equals("Chest") || this.enderChest.getValue() && string.equals(string4))
                  && this.of.hasElapsed(this.nextClickDelay)) {
                  StealerB.ContainerSnapshot containerSnapshot = StealerB.ContainerSnapshot.ofGenericContainer(screenHandler);
                  containerSnapshot.buildNodes();
                  StealerB.ContainerLootPlanner planner = containerSnapshot.createPlanner();
                  List<StealerB.SlotClickAction> slotClickActions = planner.planClickActions();
                  if (!slotClickActions.isEmpty()) {
                     for (StealerB.SlotClickAction slotClickAction : slotClickActions) {
                        slotClickAction.execute();
                     }
                  } else if (this.closeTimer.hasElapsed((long)this.closeDelay.getValue().intValue())) {
                     chestTracker.flushOpenedChests();
                     Module.minecraftClient.player.closeHandledScreen();
                     this.closeTimer.reset();
                  }

                  this.of.reset();
                  this.randomizeNextClickDelay();
               }
            }
         }

         this.screen = currentScreen;
      }
   }

   public static MinecraftClient mcForClick21() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick22() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick23() {
      return Module.minecraftClient;
   }

   public static MinecraftClient on() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick24() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick25() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick26() {
      return Module.minecraftClient;
   }

   public static int decryptIntConst(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 19286;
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
         Object[] objs = cipherCacheByThread.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCacheByThread.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/V0", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public static MinecraftClient mcForClick27() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick28() {
      return Module.minecraftClient;
   }

   public static void setObfuscatedState(String str) {
      obfuscatedState = str;
   }

   public static MinecraftClient mcForClick29() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick30() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick31() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick32() {
      return Module.minecraftClient;
   }

   @Override
   public void onEnable$k() {
      this.of.reset();
   }

   public static MinecraftClient mcForClick33() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick34() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick35() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick36() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mcForClick37() {
      return Module.minecraftClient;
   }

   private static void clinit$body() {
      obfuscatedState = "mjjKgc";
      cipherCacheByThread = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         4791196676597473990L,
         -3539543942367907041L,
         -7800293921369172768L,
         7558665978037520175L,
         -3135824461743442008L,
         -1707284374376436831L,
         -5710692643283881487L,
         5666200281844995787L,
         1990677181724568876L,
         -5547570635516239789L,
         4201093200918196196L,
         -929100275644060056L,
         -2988314596909801804L,
         9031919075533486697L,
         -1418613417449501843L,
         -217630100201574646L
      };
      INTEGER_ARRAY = new Integer[16];
   }

   public static class ContainerLootPlanner<T extends ScreenHandler> {
      public final StealerB.ContainerSnapshot<T> snapshot;

      public boolean isWorthTaking(StealerB.Node node) {
         boolean flag;
         if (this.isStealableItem(node) && this.isItemUpgrade(node)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      public List<StealerB.SlotClickAction> planClickActions() {
         ArrayList<StealerB.Node> nodes = new ArrayList<>(this.snapshot.nodes.values().stream().filter(this::isWorthTaking).toList());
         ArrayList<StealerB.ScoredNode> scoredNodes = new ArrayList<>();

         for (StealerB.Node node : nodes) {
            float slotClickActions = 0.0F;
            if (node.isEmpty()) {
               slotClickActions -= 100.0F;
            }

            ItemStack itemStack = node.itemStack;
            Item item = itemStack.getItem();
            if (item instanceof SwordItem) {
               slotClickActions += 2.5F;
            } else if (item instanceof MiningToolItem) {
               slotClickActions += 0.5F;
               ItemStack itemStack2 = itemStack;
               boolean flag;
               if (itemStack2.isEmpty()) {
                  flag = false;
               } else {
                  String string = itemStack2.getName().getString();
                  if (string.contains("一刀")) {
                     flag = true;
                  } else if (itemStack2.getComponents() != null && itemStack2.getComponents().toString().contains("一刀")) {
                     flag = true;
                  } else if (itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
                     flag = true;
                  } else {
                     flag = false;
                  }
               }

               if (flag) {
                  slotClickActions += 27.5F;
               }
            } else if (item.equals(Items.WATER_BUCKET)) {
               slotClickActions++;
            } else if (item.equals(Items.GOLDEN_APPLE)) {
               slotClickActions += 2.0F;
               if (StealerB.mcForClick29().player.getHealth() < 10.0F) {
                  slotClickActions++;
               }
            } else if (item.equals(Items.ENCHANTED_GOLDEN_APPLE)) {
               slotClickActions += 21.75F;
            } else if (item.equals(Items.END_CRYSTAL)) {
               slotClickActions += 11.75F;
            } else if (item instanceof ArmorItem) {
               slotClickActions += 3.5F;
            } else if (item instanceof BlockItem) {
               slotClickActions++;
               if (node.isFullOrNoMergeTarget()) {
                  slotClickActions += 0.99F;
               }
            } else if (item instanceof ProjectileItem) {
               slotClickActions++;
            } else if (item.equals(Items.TOTEM_OF_UNDYING)) {
               slotClickActions += 277.5F;
            }

            scoredNodes.add(new StealerB.ScoredNode(node, slotClickActions));
         }

         scoredNodes.sort(Comparator.comparingDouble(StealerB.ContainerLootPlanner::getScoreAsDouble));
         Collections.reverse(scoredNodes);
         if (scoredNodes.isEmpty()) {
            return List.of();
         } else {
            StealerB.ScoredNode first = scoredNodes.getFirst();
            int emptyHotbarSlot = this.findEmptyHotbarSlot();
            if (emptyHotbarSlot != -1 && emptyHotbarSlot + 18 < 54) {
               ArrayList<StealerB.SlotClickAction> slotClickActionsx = new ArrayList<>();
               StealerB.Node node2 = first.node;
               slotClickActionsx.add(
                  StealerB.newSlotClickBuilder()
                     .withSlot(node2.slotId)
                     .withSecondSlot(emptyHotbarSlot)
                     .withPrimaryIndexConverted()
                     .withSecondaryIndexConverted()
                     .withThirdIndexConverted()
                     .withQuickMove()
                     .withStack(node2.itemStack)
                     .build()
               );
               return slotClickActionsx;
            } else {
               return List.of();
            }
         }
      }

      @Generated
      public ContainerLootPlanner(StealerB.ContainerSnapshot<T> containerSnapshot) {
         this.snapshot = containerSnapshot;
      }

      public int findEmptyHotbarSlot() {
         for (Slot slot : this.snapshot.screenHandler.slots) {
            if (slot.inventory.equals(StealerB.mcForClick23().player.getInventory()) && slot.getStack().isEmpty()) {
               return slot.id;
            }
         }

         return -1;
      }

      public static double getScoreAsDouble(StealerB.ScoredNode scoredNode) {
         return (double)scoredNode.score;
      }

      public boolean isStealableItem(StealerB.Node node) {
         ItemStack itemStack = node.itemStack;
         if (itemStack.isEmpty()) {
            return false;
         } else if (!itemStack.getItem().equals(Items.BOOK) && !itemStack.getItem().equals(Items.BOOKSHELF) && !itemStack.getItem().equals(Items.WRITABLE_BOOK)) {
            ItemStack itemStack2 = itemStack;
            boolean flag;
            if (itemStack2.isEmpty()) {
               flag = false;
            } else if (itemStack2.getItem() instanceof AxeItem
               && itemStack2.getItem() == Items.GOLDEN_AXE
               && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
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
               ArrayList<ItemStack> itemStacks14 = new ArrayList<>(40);
               itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f2 = itemStacks14.stream()
                  .filter(var1x -> ItemUtil.isArmorForSlot(equipmentSlot2, var1x))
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

               ArrayList<ItemStack> itemStacks11 = new ArrayList<>(40);
               itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f5 = itemStacks11.stream().filter(ItemUtil::isSwordItem).map(ItemUtil::getSwordAttackDamage).max(Float::compareTo).orElse(0.0F);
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

               ArrayList<ItemStack> itemStacks12 = new ArrayList<>(40);
               itemStacks12.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks12.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f8 = itemStacks12.stream().filter(ItemUtil::isUsablePickaxeStone).map(ItemUtil::getToolMiningSpeed).max(Float::compareTo).orElse(0.0F);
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

               ArrayList<ItemStack> itemStacks13 = new ArrayList<>(40);
               itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f11 = itemStacks13.stream().filter(ItemUtil::isUsableAxe).map(ItemUtil::getToolMiningSpeed).max(Float::compareTo).orElse(0.0F);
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

               ArrayList<ItemStack> itemStacks = new ArrayList<>(40);
               itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f14 = itemStacks.stream().filter(ItemUtil::isUsableShovel).map(ItemUtil::getToolMiningSpeed).max(Float::compareTo).orElse(0.0F);
               boolean flag9;
               if (!(f13 <= f14)) {
                  flag9 = true;
               } else {
                  flag9 = false;
               }

               return flag9;
            } else if (itemStack.getItem() instanceof CrossbowItem) {
               float crossbowScore = StealerItemUtil.getCrossbowScore(itemStack);
               ArrayList<ItemStack> itemStacks5 = new ArrayList<>(40);
               itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f15 = itemStacks5.stream().filter(ItemUtil::isUsableCrossbow).map(ItemUtil::getCrossbowEnchantScore).max(Float::compareTo).orElse(0.0F);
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
                           ItemStack itemStacks15 = itemStack2;
                           if (!itemStacks15.isEmpty()) {
                              if (itemStacks15.getItem() instanceof PlayerHeadItem) {
                                 flag12 = false;
                                 break label593;
                              }

                              String string = itemStacks15.getName().getString();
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

                     ArrayList<ItemStack> itemStacks6 = new ArrayList<>(40);
                     itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     float f20 = itemStacks6.stream().filter(ItemUtil::isUsableBow).map(ItemUtil::getBowAimScore).max(Float::compareTo).orElse(0.0F);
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
                  ItemStack itemStack8 = itemStack;
                  float f21;
                  if (itemStack8 == null) {
                     f21 = 0.0F;
                  } else if (itemStack8.isEmpty()) {
                     f21 = 0.0F;
                  } else if (itemStack8.getItem() instanceof BowItem) {
                     float f22 = 10.0F;
                     f22 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack8) / 10.0F;
                     f22 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack8);
                     f22 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack8);
                     f22 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack8);
                     f21 = f22 + (float)itemStack8.getDamage() / (float)itemStack8.getMaxDamage();
                  } else {
                     f21 = 0.0F;
                  }

                  boolean flag14;
                  label569: {
                     if (f21 > 10.0F) {
                        boolean flag15;
                        label566: {
                           ItemStack itemStack9 = itemStack8;
                           if (!itemStack9.isEmpty()) {
                              if (itemStack9.getItem() instanceof PlayerHeadItem) {
                                 flag15 = false;
                                 break label566;
                              }

                              String string2 = itemStack9.getName().getString();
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
                     ArrayList<ItemStack> itemStacks3 = new ArrayList<>(40);
                     itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     float f25 = itemStacks3.stream().filter(ItemUtil::isUsableBowAmmo).map(ItemUtil::getBowCombatScore).max(Float::compareTo).orElse(0.0F);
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
                  ArrayList<ItemStack> itemStacks7 = new ArrayList<>(40);
                  itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                  itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                  boolean flag17;
                  if (!itemStacks7.stream().anyMatch(var1x -> ItemUtil.isItemStackOf(item2, var1x))) {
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
                     ArrayList<ItemStack> itemStacks4 = new ArrayList<>(40);
                     itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (itemStacks4.stream().filter(var1x -> ItemUtil.isStackOfItem(item4, var1x)).mapToInt(ItemStack::getCount).sum()
                        >= InvManager.getMaxWaterBucketCount()) {
                        return false;
                     }
                  }

                  if (itemStack.getItem() == Items.LAVA_BUCKET) {
                     Item item5 = Items.LAVA_BUCKET;
                     Item item6 = item5;
                     ArrayList<ItemStack> itemStacks10 = new ArrayList<>(40);
                     itemStacks10.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks10.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (itemStacks10.stream().filter(var1x -> ItemUtil.isStackOfItem(item6, var1x)).mapToInt(ItemStack::getCount).sum()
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
                        ArrayList<ItemStack> itemStacks15 = new ArrayList<>(40);
                        itemStacks15.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks15.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        if (itemStacks15.stream().filter(ItemUtil::isValidScaffoldBlock).mapToInt(ItemStack::getCount).sum() + itemStack.getCount()
                           >= InvManager.getMaxBlockSize()) {
                           return false;
                        }
                     }
                  }

                  if (itemStack.getItem() == Items.ARROW) {
                     Item item7 = Items.ARROW;
                     Item item8 = item7;
                     ArrayList<ItemStack> itemStacks16 = new ArrayList<>(40);
                     itemStacks16.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks16.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (itemStacks16.stream().filter(var1x -> ItemUtil.isStackOfItem(item8, var1x)).mapToInt(ItemStack::getCount).sum() + itemStack.getCount()
                        >= InvManager.getMaxArrowSize()) {
                        return false;
                     }
                  }

                  if (itemStack.getItem() instanceof FishingRodItem) {
                     long l3 = 83586166154130L;
                     Item item9 = Items.FISHING_ROD;
                     Item item10 = item9;
                     ArrayList<ItemStack> itemStacks2 = new ArrayList<>(40);
                     itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (itemStacks2.stream().filter(var1x -> ItemUtil.isStackOfItem(item10, var1x)).mapToInt(ItemStack::getCount).sum() >= 1) {
                        return false;
                     }
                  }

                  if (itemStack.getItem() == Items.SNOWBALL || itemStack.getItem() == Items.EGG) {
                     long l4 = 83586166154130L;
                     Item item11 = Items.SNOWBALL;
                     Item item12 = item11;
                     ArrayList<ItemStack> itemStacks9 = new ArrayList<>(40);
                     itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     int n2 = itemStacks9.stream().filter(var1x -> ItemUtil.isStackOfItem(item12, var1x)).mapToInt(ItemStack::getCount).sum();
                     Item item13 = Items.EGG;
                     Item item14 = item13;
                     itemStacks9 = new ArrayList<>(40);
                     int n3 = n2;
                     itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (n3
                              + itemStacks9.stream().filter(var1x -> ItemUtil.isStackOfItem(item14, var1x)).mapToInt(ItemStack::getCount).sum()
                              + itemStack.getCount()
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

      public boolean isItemUpgrade(StealerB.Node node) {
         ItemStack itemStack = node.itemStack;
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
            for (StealerB.Node node2 : this.snapshot.nodes.values()) {
               if (!node2.equals(node)) {
                  ItemStack itemStack3 = node2.itemStack;
                  if (itemStack.getItem() instanceof ArmorItem && itemStack3.getItem() instanceof ArmorItem) {
                     int n = 0;
                     float f;
                     if (itemStack == null) {
                        f = 0.0F;
                     } else if (itemStack.isEmpty()) {
                        f = 0.0F;
                     } else {
                        if (itemStack.getItem() instanceof ArmorItem) {
                           ItemStack itemStack4 = itemStack;
                           EquippableComponent equippableComponent = itemStack4.get(DataComponentTypes.EQUIPPABLE);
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
                        ItemStack itemStack5 = ItemUtil.minecraftClient.player.getInventory().armor.get(3);
                        int n2 = 0;
                        float f3;
                        if (itemStack5 == null) {
                           f3 = 0.0F;
                        } else if (itemStack5.isEmpty()) {
                           f3 = 0.0F;
                        } else {
                           if (itemStack5.getItem() instanceof ArmorItem) {
                              ItemStack itemStack6 = itemStack5;
                              EquippableComponent equippableComponent2 = itemStack6.get(DataComponentTypes.EQUIPPABLE);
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

                           n2 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack5);
                           f3 = (float)n2;
                        }

                        f2 = f3;
                     } else if (equipmentSlot2 == EquipmentSlot.CHEST) {
                        ItemStack itemStack7 = ItemUtil.minecraftClient.player.getInventory().armor.get(2);
                        int n3 = 0;
                        float f4;
                        if (itemStack7 == null) {
                           f4 = 0.0F;
                        } else if (itemStack7.isEmpty()) {
                           f4 = 0.0F;
                        } else {
                           if (itemStack7.getItem() instanceof ArmorItem) {
                              ItemStack itemStack8 = itemStack7;
                              EquippableComponent equippableComponent3 = itemStack8.get(DataComponentTypes.EQUIPPABLE);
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

                           n3 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack7);
                           f4 = (float)n3;
                        }

                        f2 = f4;
                     } else if (equipmentSlot2 == EquipmentSlot.LEGS) {
                        ItemStack itemStack9 = ItemUtil.minecraftClient.player.getInventory().armor.get(1);
                        int n4 = 0;
                        float f5;
                        if (itemStack9 == null) {
                           f5 = 0.0F;
                        } else if (itemStack9.isEmpty()) {
                           f5 = 0.0F;
                        } else {
                           if (itemStack9.getItem() instanceof ArmorItem) {
                              ItemStack itemStack10 = itemStack9;
                              EquippableComponent equippableComponent4 = itemStack10.get(DataComponentTypes.EQUIPPABLE);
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

                           n4 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack9);
                           f5 = (float)n4;
                        }

                        f2 = f5;
                     } else if (equipmentSlot2 == EquipmentSlot.FEET) {
                        ItemStack itemStack11 = ItemUtil.minecraftClient.player.getInventory().armor.get(0);
                        int n5 = 0;
                        float f6;
                        if (itemStack11 == null) {
                           f6 = 0.0F;
                        } else if (itemStack11.isEmpty()) {
                           f6 = 0.0F;
                        } else {
                           if (itemStack11.getItem() instanceof ArmorItem) {
                              ItemStack itemStack12 = itemStack11;
                              EquippableComponent equippableComponent5 = itemStack12.get(DataComponentTypes.EQUIPPABLE);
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

                           n5 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack11);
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
                     ArrayList<ItemStack> itemStacks = new ArrayList<>(40);
                     itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     float f7 = itemStacks.stream()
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

                  if (itemStack.getItem() instanceof SwordItem && itemStack3.getItem() instanceof SwordItem) {
                     float itemStacks = 0.0F;
                     float f8;
                     if (itemStack3 == null) {
                        f8 = 0.0F;
                     } else if (itemStack3.isEmpty()) {
                        f8 = 0.0F;
                     } else {
                        if (itemStack3.getItem() instanceof SwordItem) {
                           Hand hand = Hand.MAIN_HAND;
                           RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
                           Float floatValue = itemStacks;
                           ItemStack itemStack13 = itemStack3;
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

                           AttributeModifiersComponent orDefault = itemStack13.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                           Double doubleValue = orDefault.applyOperations(d, equipmentSlot5);
                           itemStacks = floatValue + (float)doubleValue.doubleValue();
                        }

                        int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack3);
                        if (level > 0) {
                           itemStacks += 1.25F * (float)level;
                        }

                        f8 = itemStacks;
                     }

                     Float floatValue2 = f8;
                     itemStacks = 0.0F;
                     float f9;
                     if (itemStack == null) {
                        f9 = 0.0F;
                     } else if (itemStack.isEmpty()) {
                        f9 = 0.0F;
                     } else {
                        if (itemStack.getItem() instanceof SwordItem) {
                           Hand hand3 = Hand.MAIN_HAND;
                           RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
                           Float floatValue3 = itemStacks;
                           ItemStack itemStack14 = itemStack;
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

                           AttributeModifiersComponent orDefault2 = itemStack14.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                           Double doubleValue2 = orDefault2.applyOperations(d2, equipmentSlot6);
                           itemStacks = floatValue3 + (float)doubleValue2.doubleValue();
                        }

                        int level2 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack);
                        if (level2 > 0) {
                           itemStacks += 1.25F * (float)level2;
                        }

                        f9 = itemStacks;
                     }

                     Float floatValue4 = f9;
                     if (floatValue2 > floatValue4) {
                        return false;
                     }
                  } else if (itemStack.getItem() instanceof PickaxeItem && itemStack3.getItem() instanceof PickaxeItem) {
                     float f10 = 0.0F;
                     float f11;
                     if (itemStack3 == null) {
                        f11 = 0.0F;
                     } else if (itemStack3.isEmpty()) {
                        f11 = 0.0F;
                     } else {
                        ItemStack itemStack15 = itemStack3;
                        boolean flag3;
                        if (itemStack15.isEmpty()) {
                           flag3 = false;
                        } else if (itemStack15.getItem() instanceof AxeItem
                           && itemStack15.getItem() == Items.GOLDEN_AXE
                           && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack15) > 100) {
                           flag3 = true;
                        } else if (itemStack15.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack15) > 1) {
                           flag3 = true;
                        } else if (itemStack15.getItem() == Items.TOTEM_OF_UNDYING) {
                           flag3 = true;
                        } else if (itemStack15.getItem() == Items.END_CRYSTAL) {
                           flag3 = true;
                        } else {
                           flag3 = false;
                        }

                        if (flag3) {
                           f11 = 0.0F;
                        } else if (ItemUtil.afp$p(itemStack3)) {
                           f11 = 0.0F;
                        } else {
                           label702: {
                              if (itemStack3.getItem() instanceof PickaxeItem) {
                                 f10 += itemStack3.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                              } else if (itemStack3.getItem() instanceof AxeItem) {
                                 f10 += itemStack3.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                              } else {
                                 if (!(itemStack3.getItem() instanceof ShovelItem)) {
                                    f11 = 0.0F;
                                    break label702;
                                 }

                                 f10 += itemStack3.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                              }

                              int level3 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack3);
                              if (level3 > 0) {
                                 f10 += (float)level3 * 0.0075F;
                              }

                              f11 = f10;
                           }
                        }
                     }

                     Float floatValue5 = f11;
                     f10 = 0.0F;
                     float f12;
                     if (itemStack == null) {
                        f12 = 0.0F;
                     } else if (itemStack.isEmpty()) {
                        f12 = 0.0F;
                     } else {
                        ItemStack itemStack16 = itemStack;
                        boolean flag4;
                        if (itemStack16.isEmpty()) {
                           flag4 = false;
                        } else if (itemStack16.getItem() instanceof AxeItem
                           && itemStack16.getItem() == Items.GOLDEN_AXE
                           && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack16) > 100) {
                           flag4 = true;
                        } else if (itemStack16.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack16) > 1) {
                           flag4 = true;
                        } else if (itemStack16.getItem() == Items.TOTEM_OF_UNDYING) {
                           flag4 = true;
                        } else if (itemStack16.getItem() == Items.END_CRYSTAL) {
                           flag4 = true;
                        } else {
                           flag4 = false;
                        }

                        if (flag4) {
                           f12 = 0.0F;
                        } else if (ItemUtil.afp$p(itemStack)) {
                           f12 = 0.0F;
                        } else {
                           label704: {
                              if (itemStack.getItem() instanceof PickaxeItem) {
                                 f10 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                              } else if (itemStack.getItem() instanceof AxeItem) {
                                 f10 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                              } else {
                                 if (!(itemStack.getItem() instanceof ShovelItem)) {
                                    f12 = 0.0F;
                                    break label704;
                                 }

                                 f10 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                              }

                              int level4 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                              if (level4 > 0) {
                                 f10 += (float)level4 * 0.0075F;
                              }

                              f12 = f10;
                           }
                        }
                     }

                     Float floatValue6 = f12;
                     if (floatValue5 > floatValue6) {
                        return false;
                     }
                  } else if (itemStack.getItem() instanceof AxeItem && itemStack3.getItem() instanceof AxeItem) {
                     float f13 = 0.0F;
                     float f14;
                     if (itemStack3 == null) {
                        f14 = 0.0F;
                     } else if (itemStack3.isEmpty()) {
                        f14 = 0.0F;
                     } else {
                        ItemStack itemStack17 = itemStack3;
                        boolean flag5;
                        if (itemStack17.isEmpty()) {
                           flag5 = false;
                        } else if (itemStack17.getItem() instanceof AxeItem
                           && itemStack17.getItem() == Items.GOLDEN_AXE
                           && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack17) > 100) {
                           flag5 = true;
                        } else if (itemStack17.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack17) > 1) {
                           flag5 = true;
                        } else if (itemStack17.getItem() == Items.TOTEM_OF_UNDYING) {
                           flag5 = true;
                        } else if (itemStack17.getItem() == Items.END_CRYSTAL) {
                           flag5 = true;
                        } else {
                           flag5 = false;
                        }

                        if (flag5) {
                           f14 = 0.0F;
                        } else if (ItemUtil.afp$p(itemStack3)) {
                           f14 = 0.0F;
                        } else {
                           label707: {
                              if (itemStack3.getItem() instanceof PickaxeItem) {
                                 f13 += itemStack3.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                              } else if (itemStack3.getItem() instanceof AxeItem) {
                                 f13 += itemStack3.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                              } else {
                                 if (!(itemStack3.getItem() instanceof ShovelItem)) {
                                    f14 = 0.0F;
                                    break label707;
                                 }

                                 f13 += itemStack3.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                              }

                              int level5 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack3);
                              if (level5 > 0) {
                                 f13 += (float)level5 * 0.0075F;
                              }

                              f14 = f13;
                           }
                        }
                     }

                     Float floatValue7 = f14;
                     f13 = 0.0F;
                     float f15;
                     if (itemStack == null) {
                        f15 = 0.0F;
                     } else if (itemStack.isEmpty()) {
                        f15 = 0.0F;
                     } else {
                        ItemStack itemStack18 = itemStack;
                        boolean flag6;
                        if (itemStack18.isEmpty()) {
                           flag6 = false;
                        } else if (itemStack18.getItem() instanceof AxeItem
                           && itemStack18.getItem() == Items.GOLDEN_AXE
                           && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack18) > 100) {
                           flag6 = true;
                        } else if (itemStack18.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack18) > 1) {
                           flag6 = true;
                        } else if (itemStack18.getItem() == Items.TOTEM_OF_UNDYING) {
                           flag6 = true;
                        } else if (itemStack18.getItem() == Items.END_CRYSTAL) {
                           flag6 = true;
                        } else {
                           flag6 = false;
                        }

                        if (flag6) {
                           f15 = 0.0F;
                        } else if (ItemUtil.afp$p(itemStack)) {
                           f15 = 0.0F;
                        } else {
                           label709: {
                              if (itemStack.getItem() instanceof PickaxeItem) {
                                 f13 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                              } else if (itemStack.getItem() instanceof AxeItem) {
                                 f13 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                              } else {
                                 if (!(itemStack.getItem() instanceof ShovelItem)) {
                                    f15 = 0.0F;
                                    break label709;
                                 }

                                 f13 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                              }

                              int level6 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                              if (level6 > 0) {
                                 f13 += (float)level6 * 0.0075F;
                              }

                              f15 = f13;
                           }
                        }
                     }

                     Float floatValue8 = f15;
                     if (floatValue7 > floatValue8) {
                        return false;
                     }
                  } else if (itemStack.getItem() instanceof ShovelItem && itemStack3.getItem() instanceof ShovelItem) {
                     float f16 = 0.0F;
                     float f17;
                     if (itemStack3 == null) {
                        f17 = 0.0F;
                     } else if (itemStack3.isEmpty()) {
                        f17 = 0.0F;
                     } else {
                        ItemStack itemStack19 = itemStack3;
                        boolean flag7;
                        if (itemStack19.isEmpty()) {
                           flag7 = false;
                        } else if (itemStack19.getItem() instanceof AxeItem
                           && itemStack19.getItem() == Items.GOLDEN_AXE
                           && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack19) > 100) {
                           flag7 = true;
                        } else if (itemStack19.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack19) > 1) {
                           flag7 = true;
                        } else if (itemStack19.getItem() == Items.TOTEM_OF_UNDYING) {
                           flag7 = true;
                        } else if (itemStack19.getItem() == Items.END_CRYSTAL) {
                           flag7 = true;
                        } else {
                           flag7 = false;
                        }

                        if (flag7) {
                           f17 = 0.0F;
                        } else if (ItemUtil.afp$p(itemStack3)) {
                           f17 = 0.0F;
                        } else {
                           label711: {
                              if (itemStack3.getItem() instanceof PickaxeItem) {
                                 f16 += itemStack3.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                              } else if (itemStack3.getItem() instanceof AxeItem) {
                                 f16 += itemStack3.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                              } else {
                                 if (!(itemStack3.getItem() instanceof ShovelItem)) {
                                    f17 = 0.0F;
                                    break label711;
                                 }

                                 f16 += itemStack3.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                              }

                              int level7 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack3);
                              if (level7 > 0) {
                                 f16 += (float)level7 * 0.0075F;
                              }

                              f17 = f16;
                           }
                        }
                     }

                     Float floatValue9 = f17;
                     f16 = 0.0F;
                     float f18;
                     if (itemStack == null) {
                        f18 = 0.0F;
                     } else if (itemStack.isEmpty()) {
                        f18 = 0.0F;
                     } else {
                        ItemStack itemStack20 = itemStack;
                        boolean flag8;
                        if (itemStack20.isEmpty()) {
                           flag8 = false;
                        } else if (itemStack20.getItem() instanceof AxeItem
                           && itemStack20.getItem() == Items.GOLDEN_AXE
                           && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack20) > 100) {
                           flag8 = true;
                        } else if (itemStack20.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack20) > 1) {
                           flag8 = true;
                        } else if (itemStack20.getItem() == Items.TOTEM_OF_UNDYING) {
                           flag8 = true;
                        } else if (itemStack20.getItem() == Items.END_CRYSTAL) {
                           flag8 = true;
                        } else {
                           flag8 = false;
                        }

                        if (flag8) {
                           f18 = 0.0F;
                        } else if (ItemUtil.afp$p(itemStack)) {
                           f18 = 0.0F;
                        } else {
                           label713: {
                              if (itemStack.getItem() instanceof PickaxeItem) {
                                 f16 += itemStack.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                              } else if (itemStack.getItem() instanceof AxeItem) {
                                 f16 += itemStack.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                              } else {
                                 if (!(itemStack.getItem() instanceof ShovelItem)) {
                                    f18 = 0.0F;
                                    break label713;
                                 }

                                 f16 += itemStack.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                              }

                              int level8 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack);
                              if (level8 > 0) {
                                 f16 += (float)level8 * 0.0075F;
                              }

                              f18 = f16;
                           }
                        }
                     }

                     Float floatValue10 = f18;
                     if (floatValue9 > floatValue10) {
                        return false;
                     }
                  }
               }
            }

            return true;
         } else {
            return true;
         }
      }
   }

   public static class ContainerSnapshot<T extends ScreenHandler> {
      public final Map<Integer, StealerB.Node> nodes = new LinkedHashMap<>();
      public final int columns = 9;
      public final int rows;
      public final T screenHandler;

      public static boolean isOtherNode(StealerB.Node node, StealerB.Node node2) {
         boolean flag;
         if (node2 != node) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      public StealerB.ContainerLootPlanner createPlanner() {
         return new StealerB.ContainerLootPlanner<>(this);
      }

      public static List newNodeList(StealerB.ItemStackKey itemStackKey) {
         return new LinkedList();
      }

      public void buildNodes() {
         for (Slot istIterator : this.screenHandler.slots) {
            if (!istIterator.inventory.equals(StealerB.mcForClick36().player.getInventory())) {
               StealerB.Node nodes = new StealerB.Node(istIterator.getIndex(), istIterator.id, istIterator.getStack(), new LinkedList<>());
               this.nodes.put(nodes.slotIndex, nodes);
            }
         }

         HashMap<StealerB.ItemStackKey, List> istMap = new HashMap<>();

         for (StealerB.Node node : this.nodes.values()) {
            StealerB.ItemStackKey nodeIterator = new StealerB.ItemStackKey(node.itemStack);
            ((List)istMap.computeIfAbsent(nodeIterator, StealerB.ContainerSnapshot::newNodeList)).add(node);
         }

         for (List<StealerB.Node> nodes : istMap.values()) {
            if (nodes.size() > 1) {
               for (StealerB.Node node2 : nodes) {
                  List duplicateNodes = node2.duplicateNodes;
                  duplicateNodes.addAll(nodes.stream().filter(var1 -> isOtherNode(node2, var1)).toList());
               }
            }
         }
      }

      public static StealerB.ContainerSnapshot ofGenericContainer(GenericContainerScreenHandler genericContainerScreenHandler) {
         return new StealerB.ContainerSnapshot(genericContainerScreenHandler.getRows(), genericContainerScreenHandler);
      }

      @Generated
      public ContainerSnapshot(int n, ScreenHandler screenHandler) {
         this.rows = n;
         this.screenHandler = (T)screenHandler;
      }
   }

   public static record ItemStackKey(ItemStack itemStack) {

      @Override
      public int hashCode() {
         return Objects.hash(this.itemStack.getItem(), this.itemStack.getComponents());
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else {
            return obj instanceof StealerB.ItemStackKey itemStackKey ? ItemStack.areItemsAndComponentsEqual(this.itemStack, itemStackKey.itemStack) : false;
         }
      }

      public ItemStack getStack() {
         return this.itemStack;
      }
   }

   public static record Node(int slotIndex, int slotId, ItemStack itemStack, List<StealerB.Node> duplicateNodes) {

      public int getSlotId() {
         return this.slotId;
      }

      public ItemStack getItemStack() {
         return this.itemStack;
      }

      public boolean isFullOrNoMergeTarget() {
         if (this.itemStack.getCount() >= this.itemStack.getMaxCount()) {
            return true;
         } else if (this.duplicateNodes.isEmpty()) {
            return true;
         } else {
            int n = 0;

            for (StealerB.Node node : this.duplicateNodes) {
               if (!node.equals(this)) {
                  ItemStack itemStack2 = node.itemStack;
                  if (itemStack2.getCount() < itemStack2.getMaxCount()) {
                     n++;
                  }
               }
            }

            boolean flag;
            if (n == 0) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.slotIndex, this.slotId);
      }

      public List<StealerB.Node> getDuplicateNodes() {
         return this.duplicateNodes;
      }

      public int getSlotIndex() {
         return this.slotIndex;
      }

      public boolean isEmpty() {
         boolean flag;
         if (this.itemStack != null && !this.itemStack.isEmpty()) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }

      @NotNull
      @Override
      public String toString() {
         int slotIndex2 = this.slotIndex;
         int slotId2 = this.slotId;
         String str = String.valueOf(this.itemStack);
         int n;
         int n2;
         String str2;
         boolean flag;
         if (this.isFullOrNoMergeTarget()) {
            String str3 = str;
            int n3 = slotId2;
            int n4 = slotIndex2;
            flag = false;
            str2 = str3;
            n2 = n3;
            n = n4;
         } else {
            flag = true;
            str2 = str;
            n2 = slotId2;
            n = slotIndex2;
         }

         return "Node(" + n + ", " + n2 + ", " + str2 + ", canMerge = " + flag + ")";
      }

      @Override
      public boolean equals(Object obj) {
         if (obj != null && this.getClass() == obj.getClass()) {
            StealerB.Node node = (StealerB.Node)obj;
            boolean flag;
            if (this.slotIndex == node.slotIndex && this.slotId == node.slotId) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         } else {
            return false;
         }
      }
   }

   public static record ScoredNode(StealerB.Node node, float score) {

      public float getScore() {
         return this.score;
      }

      public StealerB.Node getNode() {
         return this.node;
      }
   }

   public static record SlotClickAction(
      int slotIndex, int secondSlotIndex, int primaryResolveFlag, int secondaryIndexMode, int thirdIndexMode, int clickMode, ItemStack itemStack
   ) {

      public ItemStack getItemStack() {
         return this.itemStack;
      }

      public int getSlotIndex() {
         return this.slotIndex;
      }

      public int resolvePrimaryIndex() {
         return switch (this.primaryResolveFlag) {
            case 0 -> this.toScreenHandlerSlot(this.slotIndex);
            default -> this.slotIndex;
         };
      }

      public int getClickModeRaw() {
         return this.thirdIndexMode;
      }

      public int getResolveSecondaryFlag() {
         return this.secondaryIndexMode;
      }

      public int getSecondSlotIndex() {
         return this.secondSlotIndex;
      }

      public int getClickMode() {
         return this.clickMode;
      }

      public void execute() {
         int syncId = StealerB.mcForClick33().player.currentScreenHandler.syncId;
         switch (this.clickMode) {
            case 0:
               StealerB.mcForClick26().interactionManager.clickSlot(syncId, this.slotIndex, 0, SlotActionType.THROW, StealerB.mcForClick6().player);
               break;
            case 1:
               StealerB.of().interactionManager.clickSlot(syncId, this.secondSlotIndex, 8, SlotActionType.SWAP, StealerB.mcForClick17().player);
               StealerB.mcForClick11().interactionManager.clickSlot(syncId, this.slotIndex, 8, SlotActionType.SWAP, StealerB.mcForClick3().player);
               break;
            case 2:
               StealerB.mcForClick14().interactionManager.clickSlot(syncId, this.slotIndex, 40, SlotActionType.SWAP, StealerB.mcForClick24().player);
               break;
            case 3:
               StealerB.mcForClick4().interactionManager.clickSlot(syncId, this.secondSlotIndex, 40, SlotActionType.SWAP, StealerB.mcForClick10().player);
               break;
            case 4:
               StealerB.on().interactionManager.clickSlot(syncId, this.slotIndex, 0, SlotActionType.QUICK_MOVE, StealerB.mcForClick31().player);
               break;
            case 5:
               StealerB.mcForClick12()
                  .interactionManager
                  .clickSlot(syncId, this.slotIndex, this.secondSlotIndex, SlotActionType.SWAP, StealerB.mcForClick22().player);
               break;
            case 6:
               StealerB.mcForClick9()
                  .interactionManager
                  .clickSlot(StealerB.mcForClick32().player.currentScreenHandler.syncId, this.slotIndex, 0, SlotActionType.PICKUP, StealerB.or().player);
               StealerB.mcForClick8()
                  .interactionManager
                  .clickSlot(
                     StealerB.mcForClick2().player.currentScreenHandler.syncId, this.slotIndex, 0, SlotActionType.PICKUP_ALL, StealerB.mcForClick30().player
                  );
               break;
            case 7:
               StealerB.mcForClick13()
                  .interactionManager
                  .clickSlot(
                     StealerB.mcForClick18().player.currentScreenHandler.syncId, this.slotIndex, 0, SlotActionType.PICKUP, StealerB.mcForClick19().player
                  );
               StealerB.mcForClick27()
                  .interactionManager
                  .clickSlot(
                     StealerB.mcForClick28().player.currentScreenHandler.syncId, this.slotIndex, 0, SlotActionType.PICKUP_ALL, StealerB.mcForClick16().player
                  );
               StealerB.mcForClick21()
                  .interactionManager
                  .clickSlot(
                     StealerB.mcForClick20().player.currentScreenHandler.syncId, this.slotIndex, 0, SlotActionType.PICKUP, StealerB.mcForClick37().player
                  );
               break;
            case 8:
               StealerB.mcForClick25()
                  .interactionManager
                  .clickSlot(
                     StealerB.mcForClick15().player.currentScreenHandler.syncId, this.secondSlotIndex, 0, SlotActionType.PICKUP, StealerB.mcForClick5().player
                  );
               break;
            case 9:
               StealerB.mcForClick()
                  .interactionManager
                  .clickSlot(
                     StealerB.mcForClick7().player.currentScreenHandler.syncId, this.slotIndex, 0, SlotActionType.PICKUP, StealerB.mcForClick34().player
                  );
         }
      }

      public int getPrimaryResolveFlag() {
         return this.primaryResolveFlag;
      }

      public int toScreenHandlerSlot(int n) {
         int n2 = StealerB.mcForClick35().player.currentScreenHandler.slots.size();
         return n < 9 ? n2 - 9 + n : n2 - 45 + n;
      }

      public int resolveSecondaryIndex() {
         return switch (this.secondaryIndexMode) {
            case 0 -> this.toScreenHandlerSlot(this.slotIndex);
            default -> this.slotIndex;
         };
      }
   }

   public static class SlotClickBuilder {
      public int screenHandlerSlotId;
      public int hotbarSlotId;
      public int primaryIndexMode;
      public int secondaryIndexMode;
      public int thirdIndexMode;
      public int clickMode;
      public ItemStack itemStack;

      public StealerB.SlotClickBuilder withSecondSlot(int n) {
         this.hotbarSlotId = n;
         return this;
      }

      public StealerB.SlotClickBuilder withStack(ItemStack itemStack) {
         this.itemStack = itemStack;
         return this;
      }

      public StealerB.SlotClickBuilder withPrimaryIndexConverted() {
         this.primaryIndexMode = 0;
         return this;
      }

      public StealerB.SlotClickBuilder withThirdIndexConverted() {
         this.thirdIndexMode = 0;
         return this;
      }

      public StealerB.SlotClickBuilder withQuickMove() {
         this.clickMode = 4;
         return this;
      }

      public StealerB.SlotClickBuilder withSlot(int n) {
         this.screenHandlerSlotId = n;
         return this;
      }

      public StealerB.SlotClickAction build() {
         return new StealerB.SlotClickAction(
            this.screenHandlerSlotId, this.hotbarSlotId, this.primaryIndexMode, this.secondaryIndexMode, this.thirdIndexMode, this.clickMode, this.itemStack
         );
      }

      public StealerB.SlotClickBuilder withSecondaryIndexConverted() {
         this.secondaryIndexMode = 0;
         return this;
      }
   }
}
