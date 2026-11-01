package dev.southside.utils;

import dev.southside.utils.inventory.InventorySlot;
import dev.southside.utils.player.SlotUtils;
import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BowItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class InventoryUtil {
   public static final InventoryUtil.SlotClickExecutor slotClickHelper = new InventoryUtil.SlotClickExecutor();

   public static boolean isFullBlock(ItemStack stack) {
      return stack.getItem() instanceof BlockItem;
   }

   public static void swap(int slot, int hotbarSlot) {
      MinecraftInstance.client.interactionManager.clickSlot(
         MinecraftInstance.client.player.currentScreenHandler.syncId, slot, hotbarSlot,
         SlotActionType.SWAP, MinecraftInstance.client.player);
   }

   public static boolean isGodSlimeBall(ItemStack itemStack) {
      return itemStack.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack) == 3;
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
      EquipmentSlot equipmentSlot = hand2.equals(Hand.MAIN_HAND) ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;

      double d = MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2) ? MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2) : 0.0;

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
            itemStack2 = stack;
            Hand hand3 = Hand.MAIN_HAND;
            RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
            itemStack3 = itemStack2;
            registryEntry2 = registryEntry3;
            hand2 = hand3;
            EquipmentSlot equipmentSlot2 = hand2.equals(Hand.MAIN_HAND) ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;

            double d4 = MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2) ? MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2) : 0.0;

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
               itemStack2 = stack2;
               Hand hand4 = Hand.MAIN_HAND;
               RegistryEntry registryEntry4 = EntityAttributes.ATTACK_DAMAGE;
               itemStack3 = itemStack2;
               registryEntry2 = registryEntry4;
               hand2 = hand4;
               EquipmentSlot equipmentSlot3 = hand2.equals(Hand.MAIN_HAND) ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;

               double d6 = MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2) ? MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2) : 0.0;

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

         return d2 > d5;
      } else {
         return (itemStack4.equals(itemStack) || d2 > d3);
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

      public void resolveAndClickBothSlots(int inventorySlot) {
         this.clickSlotBoth(SlotUtils.toScreenSlot(inventorySlot));
      }

      public void clickSlotAsSecondary(int n) {
         this.secondarySlot = n;
         this.execute();
      }

      public InventoryUtil.SlotClickExecutor resolveSlotOffset(int hotbarSlot) {
         return this.withResolvedSlot(hotbarSlot);
      }

      public void resolveThenClickBoth(int hotbarSlot) {
         this.resolveThenClickSecondary(hotbarSlot);
      }

      public InventoryUtil.SlotClickExecutor withResolvedSlot(int inventorySlot) {
         return this.withPrimarySlot(SlotUtils.toScreenSlot(inventorySlot));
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

      public void resolveThenClickSecondary(int inventorySlot) {
         this.clickSlotAsSecondary(SlotUtils.toScreenSlot(inventorySlot));
      }

      public void resolveFromZeroAndClick(int hotbarSlot) {
         this.resolveAndClickBothSlots(hotbarSlot);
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

   }
}
