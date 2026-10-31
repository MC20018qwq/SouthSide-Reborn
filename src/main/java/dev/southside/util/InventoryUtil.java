package dev.southside.util;

import dev.southside.data.InventorySlot;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen.CreativeScreenHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.BlastFurnaceScreenHandler;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.CartographyTableScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.HorseScreenHandler;
import net.minecraft.screen.LecternScreenHandler;
import net.minecraft.screen.LoomScreenHandler;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.SmokerScreenHandler;
import net.minecraft.screen.StonecutterScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class InventoryUtil {
   public static final InventoryUtil.SlotClickExecutor slotClickHelper = new InventoryUtil.SlotClickExecutor();
   public static final long[] LONG_VALUE_ARRAY = new long[]{
      -892377217253620542L, 501273936843512403L, 1238929481107610625L, 2714427126565198770L, 8777851975551452996L, -4808472560455380968L, 9213341126354380136L
   };
   public static final Integer[] INTEGER_ARRAY = new Integer[7];
   public static final Map<Object, Object[]> threadLocalCipherCache = new HashMap<>(13);

   public static boolean isGodSlimeBall(ItemStack itemStack) {
      boolean flag;
      if (itemStack.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack) == 3) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static double getBowScore(ItemStack itemStack) {
      double d = 0.0;
      if (itemStack.getItem() instanceof BowItem && itemStack.hasEnchantments()) {
         d += (double)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack);
      }

      return d;
   }

   public static boolean isInventoryFull(PlayerInventory playerInventory) {
      for (ItemStack itemStack : playerInventory.main) {
         if (itemStack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public static boolean isBestWeapon(ScreenHandler screenHandler, ItemStack itemStack, boolean flag) {
      ItemStack itemStack2 = itemStack;
      Hand hand = Hand.MAIN_HAND;
      RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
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
      double d2 = orDefault.applyOperations(d, equipmentSlot);
      int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2);
      if (level > 0) {
         d2 += 1.0 + (double)(level - 1) * 0.5;
      }

      double d3 = 0.0;
      ItemStack itemStack4 = ItemStack.EMPTY;

      for (int i = 9; i < 45; i++) {
         ItemStack stack = screenHandler.getSlot(i).getStack();
         if (!stack.isEmpty() && (stack.getItem() instanceof SwordItem || stack.getItem() instanceof TridentItem)) {
            long l = 97108172396059L;
            itemStack2 = stack;
            Hand hand3 = Hand.MAIN_HAND;
            RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
            itemStack3 = itemStack2;
            registryEntry2 = registryEntry3;
            hand2 = hand3;
            EquipmentSlot equipmentSlot2;
            if (hand2.equals(Hand.MAIN_HAND)) {
               equipmentSlot2 = EquipmentSlot.MAINHAND;
            } else {
               equipmentSlot2 = EquipmentSlot.OFFHAND;
            }

            double d4;
            if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
               d4 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
            } else {
               d4 = 0.0;
            }

            orDefault = itemStack3.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
            d2 = orDefault.applyOperations(d4, equipmentSlot2);
            level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2);
            if (level > 0) {
               d2 += 1.0 + (double)(level - 1) * 0.5;
            }

            if (d2 > d3) {
               d3 = d2;
               itemStack4 = stack;
            }
         }
      }

      if (flag && MinecraftInstance.client.player != null) {
         double d5 = 0.0;

         for (int j = 0; j < 36; j++) {
            ItemStack stack2 = MinecraftInstance.client.player.getInventory().getStack(j);
            if (!stack2.isEmpty() && (stack2.getItem() instanceof SwordItem || stack2.getItem() instanceof TridentItem)) {
               long l2 = 97108172396059L;
               itemStack2 = stack2;
               Hand hand4 = Hand.MAIN_HAND;
               RegistryEntry registryEntry4 = EntityAttributes.ATTACK_DAMAGE;
               itemStack3 = itemStack2;
               registryEntry2 = registryEntry4;
               hand2 = hand4;
               EquipmentSlot equipmentSlot3;
               if (hand2.equals(Hand.MAIN_HAND)) {
                  equipmentSlot3 = EquipmentSlot.MAINHAND;
               } else {
                  equipmentSlot3 = EquipmentSlot.OFFHAND;
               }

               double d6;
               if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                  d6 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
               } else {
                  d6 = 0.0;
               }

               orDefault = itemStack3.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
               d2 = orDefault.applyOperations(d6, equipmentSlot3);
               level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2);
               if (level > 0) {
                  d2 += 1.0 + (double)(level - 1) * 0.5;
               }

               if (d2 > d5) {
                  d5 = d2;
               }
            }
         }

         boolean flag2;
         if (d2 > d5) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         return flag2;
      } else {
         boolean flag3;
         if (!itemStack4.equals(itemStack) && !(d2 > d3)) {
            flag3 = false;
         } else {
            flag3 = true;
         }

         return flag3;
      }
   }

   public static double getCrossbowScore(ItemStack itemStack) {
      double d = 0.0;
      if (itemStack.getItem() instanceof CrossbowItem && itemStack.hasEnchantments()) {
         d += (double)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack);
      }

      return d;
   }

   public static InventorySlot findSlotAndCount(Predicate<ItemStack> predicate, int n) {
      if (MinecraftInstance.client.player == null) {
         return new InventorySlot(0, 0);
      } else {
         int n2 = -1;
         int n3 = 0;

         for (int i = 0; i <= n; i++) {
            ItemStack stack = MinecraftInstance.client.player.getInventory().getStack(i);
            if (predicate.test(stack)) {
               if (n2 == -1) {
                  n2 = i;
               }

               n3 += stack.getCount();
            }
         }

         return new InventorySlot(n2, n3);
      }
   }

   public static boolean isItemIn(Item[] items, ItemStack itemStack) {
      for (Item item : items) {
         if (itemStack.getItem() == item) {
            return true;
         }
      }

      return false;
   }

   public static InventorySlot findSlotAndCountByPredicate(Predicate<ItemStack> predicate) {
      return MinecraftInstance.client.player == null ? new InventorySlot(0, 0) : findSlotAndCount(predicate, MinecraftInstance.client.player.getInventory().size());
   }

   public static InventorySlot findInventorySlot(Item... items) {
      return findSlotAndCountByPredicate(var1 -> isItemIn(items, var1));
   }

   public static InventoryUtil.SlotClickExecutor pickup() {
      slotClickHelper.slotActionType = SlotActionType.PICKUP;
      return slotClickHelper;
   }

   public static record ScoredItemSlot(int slotIndex, double score, ItemStack itemStack) {

      public int getSlotIndex() {
         return this.slotIndex;
      }

      public ItemStack getItemStack() {
         return this.itemStack;
      }
   }

   public static class SlotClickExecutor {
      public SlotActionType slotActionType = null;
      public boolean clickBothSlots = false;
      public int primarySlot = -1;
      public int secondarySlot = -1;
      public int button = 0;
      public boolean clickInProgress = false;
      public static long[] LONG_VALUE_ARRAY;
      public static Integer[] INTEGER_ARRAY;
      public static Map<Object, Object[]> threadLocalCipherCache;

      public void resolveAndClickBothSlots(int n, long l) {
         long l2 = 69212862482460L ^ l;
         long l3 = l2 ^ 46180462857716L;
         long l4 = 21541805479670L ^ l3;
         long l5 = l4 ^ 4518904221772L;
         long l6 = l4 ^ 57295886819934L;
         long l7 = l4 ^ 127444121809686L;
         long l8 = l4 ^ 40842985473939L;
         long l9 = l4 ^ 110411194880991L;
         long l10 = l4 ^ 84456565160466L;
         long l11 = l4 ^ 94447746673489L;
         long l12 = l4 ^ 68777116605248L;
         long l13 = l4 ^ 112479048554646L;
         long l14 = l4 ^ 13135361429292L;
         long l15 = l4 ^ 79375123894452L;
         long l16 = l4 ^ 50782651523082L;
         long l17 = l4 ^ 103382308707376L;
         long l18 = l4 ^ 116972003931822L;
         long l19 = l4 ^ 132784141681813L;
         long l20 = l4 ^ 16891691769999L;
         long l21 = l4 ^ 121893723850332L;
         int n2;
         if (ContainerSlotMapper.client.player == null) {
            n2 = -1;
         } else {
            ScreenHandler currentScreenHandler = ContainerSlotMapper.client.player.currentScreenHandler;
            if (currentScreenHandler instanceof PlayerScreenHandler) {
               n2 = ContainerSlotMapper.mapPlayerInventorySlot(l7, n);
            } else if (currentScreenHandler instanceof CreativeScreenHandler) {
               n2 = ContainerSlotMapper.mapCreativeSlot(l19, n);
            } else if (currentScreenHandler instanceof GenericContainerScreenHandler genericContainerScreenHandler) {
               n2 = ContainerSlotMapper.mapContainerSlotByRows(n, genericContainerScreenHandler.getRows(), l17);
            } else if (currentScreenHandler instanceof CraftingScreenHandler) {
               n2 = ContainerSlotMapper.mapCraftingSlot(l18, n);
            } else if (currentScreenHandler instanceof FurnaceScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof BlastFurnaceScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof SmokerScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof Generic3x3ContainerScreenHandler) {
               n2 = ContainerSlotMapper.mapGeneric3x3Slot(n, l5);
            } else if (currentScreenHandler instanceof EnchantmentScreenHandler) {
               n2 = ContainerSlotMapper.mapEnchantmentSlot(n, l15);
            } else if (currentScreenHandler instanceof BrewingStandScreenHandler) {
               n2 = ContainerSlotMapper.mapMerchantSlot(n, l10);
            } else if (currentScreenHandler instanceof MerchantScreenHandler) {
               n2 = ContainerSlotMapper.mapBeaconSlot(n, l12);
            } else if (currentScreenHandler instanceof BeaconScreenHandler) {
               n2 = ContainerSlotMapper.mapAnvilSlot(l6, n);
            } else if (currentScreenHandler instanceof AnvilScreenHandler) {
               n2 = ContainerSlotMapper.mapHopperSlot(l9, n);
            } else if (currentScreenHandler instanceof HopperScreenHandler) {
               n2 = ContainerSlotMapper.mapShulkerBoxSlot(n, l16);
            } else if (currentScreenHandler instanceof ShulkerBoxScreenHandler) {
               n2 = ContainerSlotMapper.mapContainerSlotByRows(n, 3, l17);
            } else if (currentScreenHandler instanceof HorseScreenHandler) {
               n2 = ContainerSlotMapper.mapHorseSlot(currentScreenHandler, n, l20);
            } else if (currentScreenHandler instanceof CartographyTableScreenHandler) {
               n2 = ContainerSlotMapper.mapCartographySlot(n, l21);
            } else if (currentScreenHandler instanceof GrindstoneScreenHandler) {
               n2 = ContainerSlotMapper.mapLecternSlot(l8, n);
            } else if (currentScreenHandler instanceof LecternScreenHandler) {
               n2 = -1;
            } else if (currentScreenHandler instanceof LoomScreenHandler) {
               n2 = ContainerSlotMapper.mapLoomSlot(l13, n);
            } else if (currentScreenHandler instanceof StonecutterScreenHandler) {
               n2 = ContainerSlotMapper.mapStonecutterSlot(l11, n);
            } else {
               n2 = -1;
            }
         }

         Integer integer = n2;
         this.clickSlotBoth(integer);
      }

      public void clickSlotAsSecondary(int n) {
         this.secondarySlot = n;
         this.execute();
      }

      public InventoryUtil.SlotClickExecutor resolveSlotOffset(long l, int n) {
         long l2 = 69212862482460L ^ l;
         long l3 = l2 ^ 70770114619829L;
         return this.withResolvedSlot(0 + n, l3);
      }

      public void resolveThenClickBoth(int n, long l) {
         long l2 = 69212862482460L ^ l;
         long l3 = l2 ^ 133501730695147L;
         this.resolveThenClickSecondary(0 + n, l3);
      }

      public InventoryUtil.SlotClickExecutor withResolvedSlot(int n, long l) {
         long l2 = 69212862482460L ^ l;
         long l3 = l2 ^ 80038420410293L;
         long l4 = 21541805479670L ^ l3;
         long l5 = l4 ^ 4518904221772L;
         long l6 = l4 ^ 57295886819934L;
         long l7 = l4 ^ 127444121809686L;
         long l8 = l4 ^ 40842985473939L;
         long l9 = l4 ^ 110411194880991L;
         long l10 = l4 ^ 84456565160466L;
         long l11 = l4 ^ 94447746673489L;
         long l12 = l4 ^ 68777116605248L;
         long l13 = l4 ^ 112479048554646L;
         long l14 = l4 ^ 13135361429292L;
         long l15 = l4 ^ 79375123894452L;
         long l16 = l4 ^ 50782651523082L;
         long l17 = l4 ^ 103382308707376L;
         long l18 = l4 ^ 116972003931822L;
         long l19 = l4 ^ 132784141681813L;
         long l20 = l4 ^ 16891691769999L;
         long l21 = l4 ^ 121893723850332L;
         int n2;
         if (ContainerSlotMapper.client.player == null) {
            n2 = -1;
         } else {
            ScreenHandler currentScreenHandler = ContainerSlotMapper.client.player.currentScreenHandler;
            if (currentScreenHandler instanceof PlayerScreenHandler) {
               n2 = ContainerSlotMapper.mapPlayerInventorySlot(l7, n);
            } else if (currentScreenHandler instanceof CreativeScreenHandler) {
               n2 = ContainerSlotMapper.mapCreativeSlot(l19, n);
            } else if (currentScreenHandler instanceof GenericContainerScreenHandler genericContainerScreenHandler) {
               n2 = ContainerSlotMapper.mapContainerSlotByRows(n, genericContainerScreenHandler.getRows(), l17);
            } else if (currentScreenHandler instanceof CraftingScreenHandler) {
               n2 = ContainerSlotMapper.mapCraftingSlot(l18, n);
            } else if (currentScreenHandler instanceof FurnaceScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof BlastFurnaceScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof SmokerScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof Generic3x3ContainerScreenHandler) {
               n2 = ContainerSlotMapper.mapGeneric3x3Slot(n, l5);
            } else if (currentScreenHandler instanceof EnchantmentScreenHandler) {
               n2 = ContainerSlotMapper.mapEnchantmentSlot(n, l15);
            } else if (currentScreenHandler instanceof BrewingStandScreenHandler) {
               n2 = ContainerSlotMapper.mapMerchantSlot(n, l10);
            } else if (currentScreenHandler instanceof MerchantScreenHandler) {
               n2 = ContainerSlotMapper.mapBeaconSlot(n, l12);
            } else if (currentScreenHandler instanceof BeaconScreenHandler) {
               n2 = ContainerSlotMapper.mapAnvilSlot(l6, n);
            } else if (currentScreenHandler instanceof AnvilScreenHandler) {
               n2 = ContainerSlotMapper.mapHopperSlot(l9, n);
            } else if (currentScreenHandler instanceof HopperScreenHandler) {
               n2 = ContainerSlotMapper.mapShulkerBoxSlot(n, l16);
            } else if (currentScreenHandler instanceof ShulkerBoxScreenHandler) {
               n2 = ContainerSlotMapper.mapContainerSlotByRows(n, 3, l17);
            } else if (currentScreenHandler instanceof HorseScreenHandler) {
               n2 = ContainerSlotMapper.mapHorseSlot(currentScreenHandler, n, l20);
            } else if (currentScreenHandler instanceof CartographyTableScreenHandler) {
               n2 = ContainerSlotMapper.mapCartographySlot(n, l21);
            } else if (currentScreenHandler instanceof GrindstoneScreenHandler) {
               n2 = ContainerSlotMapper.mapLecternSlot(l8, n);
            } else if (currentScreenHandler instanceof LecternScreenHandler) {
               n2 = -1;
            } else if (currentScreenHandler instanceof LoomScreenHandler) {
               n2 = ContainerSlotMapper.mapLoomSlot(l13, n);
            } else if (currentScreenHandler instanceof StonecutterScreenHandler) {
               n2 = ContainerSlotMapper.mapStonecutterSlot(l11, n);
            } else {
               n2 = -1;
            }
         }

         Integer integer = n2;
         return this.withPrimarySlot(integer);
      }

      public void execute() {
         boolean flag = MinecraftInstance.client.player.currentScreenHandler.getCursorStack().isEmpty();
         if (this.slotActionType == SlotActionType.SWAP) {
            this.button = this.primarySlot;
            this.primarySlot = this.secondarySlot;
         }

         if (this.slotActionType != null && this.primarySlot != -1 && this.secondarySlot != -1) {
            this.clickSlot(this.primarySlot);
            if (this.clickBothSlots) {
               this.clickSlot(this.secondarySlot);
            }
         }

         SlotActionType slotActionType = this.slotActionType;
         boolean clickBothSlots = this.clickBothSlots;
         int primarySlot = this.primarySlot;
         int secondarySlot = this.secondarySlot;
         this.slotActionType = null;
         this.clickBothSlots = false;
         this.primarySlot = -1;
         this.secondarySlot = -1;
         this.button = 0;
         if (!this.clickInProgress
            && flag
            && slotActionType == SlotActionType.PICKUP
            && clickBothSlots
            && primarySlot != -1
            && secondarySlot != -1
            && !MinecraftInstance.client.player.currentScreenHandler.getCursorStack().isEmpty()) {
            this.clickInProgress = true;
            InventoryUtil.pickup().clickSlotBoth(primarySlot);
            this.clickInProgress = false;
         }
      }

      public void resolveThenClickSecondary(int n, long l) {
         long l2 = 69212862482460L ^ l;
         long l3 = l2 ^ 36927723518090L;
         long l4 = 21541805479670L ^ l3;
         long l5 = l4 ^ 4518904221772L;
         long l6 = l4 ^ 57295886819934L;
         long l7 = l4 ^ 127444121809686L;
         long l8 = l4 ^ 40842985473939L;
         long l9 = l4 ^ 110411194880991L;
         long l10 = l4 ^ 84456565160466L;
         long l11 = l4 ^ 94447746673489L;
         long l12 = l4 ^ 68777116605248L;
         long l13 = l4 ^ 112479048554646L;
         long l14 = l4 ^ 13135361429292L;
         long l15 = l4 ^ 79375123894452L;
         long l16 = l4 ^ 50782651523082L;
         long l17 = l4 ^ 103382308707376L;
         long l18 = l4 ^ 116972003931822L;
         long l19 = l4 ^ 132784141681813L;
         long l20 = l4 ^ 16891691769999L;
         long l21 = l4 ^ 121893723850332L;
         int n2;
         if (ContainerSlotMapper.client.player == null) {
            n2 = -1;
         } else {
            ScreenHandler currentScreenHandler = ContainerSlotMapper.client.player.currentScreenHandler;
            if (currentScreenHandler instanceof PlayerScreenHandler) {
               n2 = ContainerSlotMapper.mapPlayerInventorySlot(l7, n);
            } else if (currentScreenHandler instanceof CreativeScreenHandler) {
               n2 = ContainerSlotMapper.mapCreativeSlot(l19, n);
            } else if (currentScreenHandler instanceof GenericContainerScreenHandler genericContainerScreenHandler) {
               n2 = ContainerSlotMapper.mapContainerSlotByRows(n, genericContainerScreenHandler.getRows(), l17);
            } else if (currentScreenHandler instanceof CraftingScreenHandler) {
               n2 = ContainerSlotMapper.mapCraftingSlot(l18, n);
            } else if (currentScreenHandler instanceof FurnaceScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof BlastFurnaceScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof SmokerScreenHandler) {
               n2 = ContainerSlotMapper.mapFurnaceLikeSlot(l14, n);
            } else if (currentScreenHandler instanceof Generic3x3ContainerScreenHandler) {
               n2 = ContainerSlotMapper.mapGeneric3x3Slot(n, l5);
            } else if (currentScreenHandler instanceof EnchantmentScreenHandler) {
               n2 = ContainerSlotMapper.mapEnchantmentSlot(n, l15);
            } else if (currentScreenHandler instanceof BrewingStandScreenHandler) {
               n2 = ContainerSlotMapper.mapMerchantSlot(n, l10);
            } else if (currentScreenHandler instanceof MerchantScreenHandler) {
               n2 = ContainerSlotMapper.mapBeaconSlot(n, l12);
            } else if (currentScreenHandler instanceof BeaconScreenHandler) {
               n2 = ContainerSlotMapper.mapAnvilSlot(l6, n);
            } else if (currentScreenHandler instanceof AnvilScreenHandler) {
               n2 = ContainerSlotMapper.mapHopperSlot(l9, n);
            } else if (currentScreenHandler instanceof HopperScreenHandler) {
               n2 = ContainerSlotMapper.mapShulkerBoxSlot(n, l16);
            } else if (currentScreenHandler instanceof ShulkerBoxScreenHandler) {
               n2 = ContainerSlotMapper.mapContainerSlotByRows(n, 3, l17);
            } else if (currentScreenHandler instanceof HorseScreenHandler) {
               n2 = ContainerSlotMapper.mapHorseSlot(currentScreenHandler, n, l20);
            } else if (currentScreenHandler instanceof CartographyTableScreenHandler) {
               n2 = ContainerSlotMapper.mapCartographySlot(n, l21);
            } else if (currentScreenHandler instanceof GrindstoneScreenHandler) {
               n2 = ContainerSlotMapper.mapLecternSlot(l8, n);
            } else if (currentScreenHandler instanceof LecternScreenHandler) {
               n2 = -1;
            } else if (currentScreenHandler instanceof LoomScreenHandler) {
               n2 = ContainerSlotMapper.mapLoomSlot(l13, n);
            } else if (currentScreenHandler instanceof StonecutterScreenHandler) {
               n2 = ContainerSlotMapper.mapStonecutterSlot(l11, n);
            } else {
               n2 = -1;
            }
         }

         Integer integer = n2;
         this.clickSlotAsSecondary(integer);
      }

      public void resolveFromZeroAndClick(long l, int n) {
         long l2 = 69212862482460L ^ l;
         long l3 = l2 ^ 7291138265006L;
         this.resolveAndClickBothSlots(0 + n, l3);
      }

      static {
         clinit$body();
      }

      public void clickSlotBoth(int n) {
         this.primarySlot = this.secondarySlot = n;
         this.execute();
      }

      public InventoryUtil.SlotClickExecutor withPrimarySlot(int n) {
         this.primarySlot = n;
         return this;
      }

      private SlotClickExecutor() {
      }

      public void clickSlot(int n) {
         MinecraftInstance.client
            .interactionManager
            .clickSlot(MinecraftInstance.client.player.currentScreenHandler.syncId, n, this.button, this.slotActionType, MinecraftInstance.client.player);
      }

      private static void clinit$body() {
         threadLocalCipherCache = new HashMap<>(13);
         LONG_VALUE_ARRAY = new long[]{
            1022510398136409795L, -3651337549187476420L, 3922829048715552715L, -8052715427113032817L, -5313186116688994991L, -6634447223116425035L
         };
         INTEGER_ARRAY = new Integer[6];
      }
   }
}
