package dev.southside.utils.network;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SetCursorItemS2CPacket;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;

public final class ItemComponentSpoofer {
   private ItemComponentSpoofer() {
   }

   public static Packet<?> spoofPacket(Packet<?> packet) {
      if (packet instanceof InventoryS2CPacket inventory) {
         return spoofInventory(inventory);
      }
      if (packet instanceof ScreenHandlerSlotUpdateS2CPacket slotUpdate) {
         ItemStack replacement = spoofStack(slotUpdate.getStack());
         if (replacement != slotUpdate.getStack()) {
            return new ScreenHandlerSlotUpdateS2CPacket(
               slotUpdate.getSyncId(), slotUpdate.getRevision(), slotUpdate.getSlot(), replacement
            );
         }
      }
      if (packet instanceof SetPlayerInventoryS2CPacket inventorySlot) {
         ItemStack replacement = spoofStack(inventorySlot.contents());
         if (replacement != inventorySlot.contents()) {
            return new SetPlayerInventoryS2CPacket(inventorySlot.slot(), replacement);
         }
      }
      if (packet instanceof SetCursorItemS2CPacket cursorUpdate) {
         ItemStack replacement = spoofStack(cursorUpdate.contents());
         if (replacement != cursorUpdate.contents()) {
            return new SetCursorItemS2CPacket(replacement);
         }
      }
      if (packet instanceof EntityEquipmentUpdateS2CPacket equipment) {
         return spoofEquipmentUpdate(equipment);
      }
      if (packet instanceof EntityTrackerUpdateS2CPacket trackedData) {
         return spoofTrackerUpdate(trackedData);
      }
      return packet;
   }

   public static Packet<?> spoofTrackerUpdate(EntityTrackerUpdateS2CPacket packet) {
      boolean changed = false;
      List<SerializedEntry<?>> entries = new ArrayList<>(packet.trackedValues().size());
      for (SerializedEntry<?> entry : packet.trackedValues()) {
         if (entry.value() instanceof ItemStack original) {
            ItemStack replacement = spoofStack(original);
            if (replacement != original) {
               entries.add(replaceEntryStack(entry, replacement));
               changed = true;
               continue;
            }
         }
         entries.add(entry);
      }
      return changed ? new EntityTrackerUpdateS2CPacket(packet.id(), entries) : packet;
   }

   @SuppressWarnings("unchecked")
   public static SerializedEntry<ItemStack> replaceEntryStack(SerializedEntry<?> entry, ItemStack stack) {
      SerializedEntry<ItemStack> itemEntry = (SerializedEntry<ItemStack>)entry;
      return new SerializedEntry<>(itemEntry.id(), itemEntry.handler(), stack);
   }

   public static Packet<?> spoofEquipmentUpdate(EntityEquipmentUpdateS2CPacket packet) {
      boolean changed = false;
      List<Pair<EquipmentSlot, ItemStack>> equipment = new ArrayList<>(packet.getEquipmentList().size());
      for (Pair<EquipmentSlot, ItemStack> entry : packet.getEquipmentList()) {
         ItemStack original = entry.getSecond();
         ItemStack replacement = spoofStack(original);
         equipment.add(Pair.of(entry.getFirst(), replacement));
         changed |= replacement != original;
      }
      return changed ? new EntityEquipmentUpdateS2CPacket(packet.getEntityId(), equipment) : packet;
   }

   public static Packet<?> spoofInventory(InventoryS2CPacket packet) {
      boolean changed = false;
      List<ItemStack> contents = packet.getContents();
      DefaultedList<ItemStack> replacements = DefaultedList.ofSize(contents.size(), ItemStack.EMPTY);
      for (int slot = 0; slot < contents.size(); slot++) {
         ItemStack original = contents.get(slot);
         ItemStack replacement = spoofStack(original);
         replacements.set(slot, replacement);
         changed |= replacement != original;
      }
      ItemStack cursor = packet.getCursorStack();
      ItemStack replacementCursor = spoofStack(cursor);
      changed |= replacementCursor != cursor;
      return changed
         ? new InventoryS2CPacket(packet.getSyncId(), packet.getRevision(), replacements, replacementCursor)
         : packet;
   }

   public static ItemStack spoofStack(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return stack;
      }
      if (customDataContains(stack, "1.21 Mace")) {
         return createSpoofedStack(stack, Items.MACE);
      }
      if (customDataContains(stack, "1.21 Wind Charge")) {
         return createSpoofedStack(stack, Items.WIND_CHARGE);
      }
      return stack;
   }

   public static boolean customDataContains(ItemStack stack, String text) {
      NbtComponent customData = stack.get(DataComponentTypes.CUSTOM_DATA);
      return customData != null && !customData.isEmpty() && customData.copyNbt().toString().contains(text);
   }

   public static ItemStack createSpoofedStack(ItemStack original, Item item) {
      ItemStack replacement = new ItemStack(item, original.getCount());
      copyComponents(original, replacement);
      return replacement;
   }

   public static void copyComponents(ItemStack source, ItemStack destination) {
      copyComponent(source, destination, DataComponentTypes.CUSTOM_DATA);
      copyComponent(source, destination, DataComponentTypes.LORE);
      copyComponent(source, destination, DataComponentTypes.ENCHANTMENTS);
      copyComponent(source, destination, DataComponentTypes.UNBREAKABLE);
      copyComponent(source, destination, DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
      copyComponent(source, destination, DataComponentTypes.REPAIR_COST);
      copyCustomName(source, destination);
   }

   public static <T> void copyComponent(ItemStack source, ItemStack destination, ComponentType<T> type) {
      T value = source.get(type);
      if (value != null) {
         destination.set(type, value);
      }
   }

   public static void copyCustomName(ItemStack source, ItemStack destination) {
      Text customName = source.getCustomName();
      if (customName == null) {
         return;
      }
      String name = customName.getString();
      if (!name.contains("1.21 Mace") && !name.contains("1.21 Wind Charge")) {
         destination.set(DataComponentTypes.CUSTOM_NAME, customName);
      }
   }
}
