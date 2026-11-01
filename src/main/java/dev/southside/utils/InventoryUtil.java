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
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class InventoryUtil {
   private static final SlotClickExecutor SLOT_CLICK_EXECUTOR = new SlotClickExecutor();

   public static boolean isFullBlock(ItemStack stack) {
      return stack.getItem() instanceof BlockItem;
   }

   public static void swap(int slot, int hotbarSlot) {
      MinecraftInstance.client.interactionManager.clickSlot(
         MinecraftInstance.client.player.currentScreenHandler.syncId, slot, hotbarSlot,
         SlotActionType.SWAP, MinecraftInstance.client.player
      );
   }

   public static boolean isGodSlimeBall(ItemStack stack) {
      return stack.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, stack) == 3;
   }

   public static double getBowScore(ItemStack stack) {
      return stack.getItem() instanceof BowItem && stack.hasEnchantments() ? EnchantmentUtil.getLevel(Enchantments.POWER, stack) : 0.0;
   }

   public static double getCrossbowScore(ItemStack stack) {
      return stack.getItem() instanceof CrossbowItem && stack.hasEnchantments() ? EnchantmentUtil.getLevel(Enchantments.POWER, stack) : 0.0;
   }

   public static boolean isInventoryFull(PlayerInventory inventory) {
      for (ItemStack stack : inventory.main) {
         if (stack.isEmpty()) {
            return false;
         }
      }
      return true;
   }

   public static boolean isBestWeapon(ScreenHandler screenHandler, ItemStack candidate, boolean comparePlayerInventory) {
      // The recovered source compares the last scanned score, which can replace the candidate score.
      double lastWeaponScore = getWeaponScore(candidate);
      double bestScreenScore = 0.0;
      ItemStack bestScreenWeapon = ItemStack.EMPTY;

      for (int slot = 9; slot < 45; slot++) {
         ItemStack stack = screenHandler.getSlot(slot).getStack();
         if (isWeapon(stack)) {
            lastWeaponScore = getWeaponScore(stack);
            if (lastWeaponScore > bestScreenScore) {
               bestScreenScore = lastWeaponScore;
               bestScreenWeapon = stack;
            }
         }
      }

      if (comparePlayerInventory && MinecraftInstance.client.player != null) {
         double bestInventoryScore = 0.0;
         for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = MinecraftInstance.client.player.getInventory().getStack(slot);
            if (isWeapon(stack)) {
               lastWeaponScore = getWeaponScore(stack);
               if (lastWeaponScore > bestInventoryScore) {
                  bestInventoryScore = lastWeaponScore;
               }
            }
         }
         return lastWeaponScore > bestInventoryScore;
      }
      return bestScreenWeapon.equals(candidate) || lastWeaponScore > bestScreenScore;
   }

   private static boolean isWeapon(ItemStack stack) {
      return !stack.isEmpty() && (stack.getItem() instanceof SwordItem || stack.getItem() instanceof TridentItem);
   }

   private static double getWeaponScore(ItemStack stack) {
      double baseDamage = MinecraftInstance.client.player.getAttributes().hasAttribute(EntityAttributes.ATTACK_DAMAGE)
         ? MinecraftInstance.client.player.getAttributeBaseValue(EntityAttributes.ATTACK_DAMAGE) : 0.0;
      AttributeModifiersComponent modifiers = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
      double score = modifiers.applyOperations(baseDamage, EquipmentSlot.MAINHAND);
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      if (sharpness > 0) {
         score += 1.0 + (sharpness - 1) * 0.5;
      }
      return score;
   }

   public static InventorySlot findSlotAndCount(Predicate<ItemStack> predicate, int lastSlotInclusive) {
      if (MinecraftInstance.client.player == null) {
         return new InventorySlot(0, 0);
      }

      int firstSlot = -1;
      int count = 0;
      for (int slot = 0; slot <= lastSlotInclusive; slot++) {
         ItemStack stack = MinecraftInstance.client.player.getInventory().getStack(slot);
         if (predicate.test(stack)) {
            if (firstSlot == -1) {
               firstSlot = slot;
            }
            count += stack.getCount();
         }
      }
      return new InventorySlot(firstSlot, count);
   }

   public static boolean isItemIn(Item[] items, ItemStack stack) {
      for (Item item : items) {
         if (stack.getItem() == item) {
            return true;
         }
      }
      return false;
   }

   public static InventorySlot findSlotAndCountByPredicate(Predicate<ItemStack> predicate) {
      return MinecraftInstance.client.player == null
         ? new InventorySlot(0, 0)
         : findSlotAndCount(predicate, MinecraftInstance.client.player.getInventory().size());
   }

   public static InventorySlot findInventorySlot(Item... items) {
      return findSlotAndCountByPredicate(stack -> isItemIn(items, stack));
   }

   public static SlotClickExecutor pickup() {
      SLOT_CLICK_EXECUTOR.slotActionType = SlotActionType.PICKUP;
      return SLOT_CLICK_EXECUTOR;
   }

   public record ScoredItemSlot(int slotIndex, double score, ItemStack itemStack) {
      public int getSlotIndex() {
         return this.slotIndex;
      }

      public ItemStack getItemStack() {
         return this.itemStack;
      }
   }

   public static class SlotClickExecutor {
      public SlotActionType slotActionType;
      public boolean clickBothSlots;
      public int primarySlot = -1;
      public int secondarySlot = -1;
      public int button;
      public boolean clickInProgress;

      private SlotClickExecutor() {
      }

      public SlotClickExecutor withPrimarySlot(int screenSlot) {
         this.primarySlot = screenSlot;
         return this;
      }

      public SlotClickExecutor withResolvedSlot(int inventorySlot) {
         return this.withPrimarySlot(SlotUtils.toScreenSlot(inventorySlot));
      }

      public void clickSlotAsSecondary(int screenSlot) {
         this.secondarySlot = screenSlot;
         this.execute();
      }

      public void resolveThenClickSecondary(int inventorySlot) {
         this.clickSlotAsSecondary(SlotUtils.toScreenSlot(inventorySlot));
      }

      public void clickSlotBoth(int screenSlot) {
         this.primarySlot = this.secondarySlot = screenSlot;
         this.execute();
      }

      public void resolveAndClickBothSlots(int inventorySlot) {
         this.clickSlotBoth(SlotUtils.toScreenSlot(inventorySlot));
      }

      public void clickSlot(int screenSlot) {
         MinecraftInstance.client.interactionManager.clickSlot(
            MinecraftInstance.client.player.currentScreenHandler.syncId, screenSlot, this.button, this.slotActionType, MinecraftInstance.client.player
         );
      }

      public void execute() {
         boolean cursorWasEmpty = MinecraftInstance.client.player.currentScreenHandler.getCursorStack().isEmpty();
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

         SlotActionType completedAction = this.slotActionType;
         boolean clickedBothSlots = this.clickBothSlots;
         int completedPrimarySlot = this.primarySlot;
         int completedSecondarySlot = this.secondarySlot;
         this.slotActionType = null;
         this.clickBothSlots = false;
         this.primarySlot = -1;
         this.secondarySlot = -1;
         this.button = 0;

         if (!this.clickInProgress
            && cursorWasEmpty
            && completedAction == SlotActionType.PICKUP
            && clickedBothSlots
            && completedPrimarySlot != -1
            && completedSecondarySlot != -1
            && !MinecraftInstance.client.player.currentScreenHandler.getCursorStack().isEmpty()) {
            this.clickInProgress = true;
            InventoryUtil.pickup().clickSlotBoth(completedPrimarySlot);
            this.clickInProgress = false;
         }
      }
   }
}
