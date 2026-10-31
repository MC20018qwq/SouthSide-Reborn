package dev.southside.util.network;

import com.mojang.datafixers.util.Pair;
import dev.southside.util.obfuscation.ControlFlowState;
import java.util.ArrayList;
import java.util.Iterator;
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
   public static Packet spoofTrackerUpdate(EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket) {
      int n = ControlFlowState.deriveFlag();
      boolean flag = false;
      ArrayList arrayList = new ArrayList(entityTrackerUpdateS2CPacket.trackedValues().size());
      int n2 = n;
      Iterator<SerializedEntry<?>> serializedEntryIterator = entityTrackerUpdateS2CPacket.trackedValues().iterator();

      boolean flag2;
      while (true) {
         if (serializedEntryIterator.hasNext()) {
            SerializedEntry serializedEntry = serializedEntryIterator.next();
            Object obj = serializedEntry.value();
            boolean flag3 = obj instanceof ItemStack;
            if (n2 != 0) {
               flag2 = flag3;
               break;
            }

            label33:
            if (n2 == 0) {
               if (flag3) {
                  ItemStack itemStack = (ItemStack)obj;
                  ItemStack itemStack2 = spoofStack(itemStack);
                  if (n2 != 0) {
                     break label33;
                  }

                  if (itemStack2 != itemStack) {
                     arrayList.add(replaceEntryStack(serializedEntry, itemStack2));
                     flag = true;
                     if (n2 == 0) {
                        continue;
                     }
                  }
               }

               boolean flag4 = arrayList.add(serializedEntry);
            }

            if (n2 == 0) {
               continue;
            }
         }

         flag2 = flag;
         break;
      }

      return !flag2 ? entityTrackerUpdateS2CPacket : new EntityTrackerUpdateS2CPacket(entityTrackerUpdateS2CPacket.id(), arrayList);
   }

   public static void copyCustomName(ItemStack itemStack, ItemStack itemStack2) {
      int n = ControlFlowState.deriveFlag();
      Text customName = itemStack.getCustomName();
      Text text;
      if (n != 0) {
         text = customName;
      } else {
         if (customName == null) {
            return;
         }

         text = itemStack.getCustomName();
      }

      String string = text.getString();
      boolean flag = string.contains("1.21 Mace");
      boolean flag2;
      if (n != 0) {
         flag2 = flag;
      } else {
         if (flag) {
            return;
         }

         if (n != 0) {
            return;
         }

         flag2 = string.contains("1.21 Wind Charge");
      }

      if (!flag2) {
         Object obj = itemStack2.set(DataComponentTypes.CUSTOM_NAME, itemStack.getCustomName());
      }
   }

   public static SerializedEntry replaceEntryStack(SerializedEntry serializedEntry, ItemStack itemStack) {
      return new SerializedEntry<>(serializedEntry.id(), serializedEntry.handler(), itemStack);
   }

   public static Packet spoofEquipmentUpdate(EntityEquipmentUpdateS2CPacket entityEquipmentUpdateS2CPacket) {
      int state = ControlFlowState.getState();
      boolean flag = false;
      int n = state;
      ArrayList arrayList = new ArrayList(entityEquipmentUpdateS2CPacket.getEquipmentList().size());
      Iterator<Pair<EquipmentSlot, ItemStack>> pairIterator = entityEquipmentUpdateS2CPacket.getEquipmentList().iterator();

      boolean flag2;
      while (true) {
         if (pairIterator.hasNext()) {
            Pair<EquipmentSlot, ItemStack> pair = pairIterator.next();
            ItemStack second = (ItemStack)pair.getSecond();
            ItemStack itemStack = spoofStack(second);
            arrayList.add(Pair.of((EquipmentSlot)pair.getFirst(), itemStack));
            if (n == 0) {
               flag2 = flag;
               break;
            }

            boolean flag3;
            boolean flag4;
            if (itemStack == second) {
               flag4 = false;
               flag3 = flag;
            } else {
               flag4 = true;
               flag3 = flag;
            }

            flag = flag3 | flag4;
            if (n != 0) {
               continue;
            }
         }

         flag2 = flag;
         break;
      }

      return !flag2 ? entityEquipmentUpdateS2CPacket : new EntityEquipmentUpdateS2CPacket(entityEquipmentUpdateS2CPacket.getEntityId(), arrayList);
   }

   public static ItemStack spoofStack(ItemStack itemStack) {
      int state = ControlFlowState.getState();
      ItemStack itemStack2;
      if (state == 0) {
         itemStack2 = itemStack;
      } else {
         label42:
         if (itemStack != null) {
            boolean empty = itemStack.isEmpty();
            boolean flag;
            if (state == 0) {
               flag = empty;
            } else {
               if (empty) {
                  break label42;
               }

               flag = customDataContains(itemStack, "1.21 Mace");
            }

            boolean flag2;
            if (state == 0) {
               flag2 = flag;
            } else {
               if (flag) {
                  return createSpoofedStack(itemStack, Items.MACE);
               }

               if (state == 0) {
                  return itemStack;
               }

               flag2 = customDataContains(itemStack, "1.21 Wind Charge");
            }

            if (flag2) {
               return createSpoofedStack(itemStack, Items.WIND_CHARGE);
            }

            return itemStack;
         }

         itemStack2 = itemStack;
      }

      return itemStack2;
   }

   private ItemComponentSpoofer() {
   }

   public static boolean customDataContains(ItemStack itemStack, String str) {
      int state = ControlFlowState.getState();
      NbtComponent nbtComponent = itemStack.get(DataComponentTypes.CUSTOM_DATA);
      int n = state;
      NbtComponent nbtComponent2;
      if (n == 0) {
         nbtComponent2 = nbtComponent;
      } else {
         if (nbtComponent == null) {
            return false;
         }

         nbtComponent2 = nbtComponent;
      }

      boolean empty = nbtComponent2.isEmpty();
      boolean flag;
      if (n == 0) {
         flag = empty;
      } else {
         if (empty) {
            return false;
         }

         flag = nbtComponent.copyNbt().toString().contains(str);
      }

      return flag;
   }

   public static Packet spoofInventory(InventoryS2CPacket inventoryS2CPacket) {
      int n = ControlFlowState.deriveFlag();
      boolean flag = false;
      int n2 = n;
      List contents = inventoryS2CPacket.getContents();
      DefaultedList defaultedList = DefaultedList.ofSize(contents.size(), ItemStack.EMPTY);
      int n3 = 0;

      ItemStack itemStack;
      while (true) {
         if (n3 < contents.size()) {
            ItemStack itemStack2 = (ItemStack)contents.get(n3);
            ItemStack itemStack3 = spoofStack(itemStack2);
            if (n2 != 0) {
               itemStack = itemStack3;
               break;
            }

            ItemStack itemStack4 = itemStack3;
            defaultedList.set(n3, itemStack4);
            boolean flag2;
            boolean flag3;
            if (itemStack4 == itemStack2) {
               flag3 = false;
               flag2 = flag;
            } else {
               flag3 = true;
               flag2 = flag;
            }

            flag = flag2 | flag3;
            n3++;
            if (n2 == 0) {
               continue;
            }
         }

         itemStack = inventoryS2CPacket.getCursorStack();
         break;
      }

      ItemStack itemStack5 = spoofStack(itemStack);
      boolean flag4;
      boolean flag5;
      if (itemStack5 == itemStack) {
         flag5 = false;
         flag4 = flag;
      } else {
         flag5 = true;
         flag4 = flag;
      }

      flag = flag4 | flag5;
      return !flag ? inventoryS2CPacket : new InventoryS2CPacket(inventoryS2CPacket.getSyncId(), inventoryS2CPacket.getRevision(), defaultedList, itemStack5);
   }

   public static Packet spoofPacket(Packet packet) {
      int n = ControlFlowState.deriveFlag();
      Packet packet2;
      if (n != 0) {
         packet2 = packet;
      } else {
         if (packet == null) {
            return packet;
         }

         packet2 = packet;
      }

      boolean flag = packet2 instanceof InventoryS2CPacket;
      boolean flag2;
      if (n != 0) {
         flag2 = flag;
      } else {
         if (flag) {
            InventoryS2CPacket inventoryS2CPacket = (InventoryS2CPacket)packet;
            return spoofInventory(inventoryS2CPacket);
         }

         flag2 = packet instanceof ScreenHandlerSlotUpdateS2CPacket;
      }

      boolean flag3;
      if (n != 0) {
         flag3 = flag2;
      } else {
         Object obj;
         label92: {
            if (flag2) {
               ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket = (ScreenHandlerSlotUpdateS2CPacket)packet;
               if (n != 0) {
                  obj = screenHandlerSlotUpdateS2CPacket;
                  break label92;
               }

               ItemStack itemStack = spoofStack(screenHandlerSlotUpdateS2CPacket.getStack());
               if (itemStack != screenHandlerSlotUpdateS2CPacket.getStack()) {
                  return new ScreenHandlerSlotUpdateS2CPacket(screenHandlerSlotUpdateS2CPacket.getSyncId(), screenHandlerSlotUpdateS2CPacket.getRevision(), screenHandlerSlotUpdateS2CPacket.getSlot(), itemStack);
               }
            }

            obj = packet;
         }

         flag3 = obj instanceof SetPlayerInventoryS2CPacket;
      }

      boolean flag4;
      if (n != 0) {
         flag4 = flag3;
      } else {
         Object obj2;
         label84: {
            if (flag3) {
               SetPlayerInventoryS2CPacket setPlayerInventoryS2CPacket = (SetPlayerInventoryS2CPacket)packet;
               if (n != 0) {
                  obj2 = setPlayerInventoryS2CPacket;
                  break label84;
               }

               ItemStack itemStack2 = spoofStack(setPlayerInventoryS2CPacket.contents());
               if (itemStack2 != setPlayerInventoryS2CPacket.contents()) {
                  return new SetPlayerInventoryS2CPacket(setPlayerInventoryS2CPacket.slot(), itemStack2);
               }
            }

            obj2 = packet;
         }

         flag4 = obj2 instanceof SetCursorItemS2CPacket;
      }

      boolean flag5;
      if (n != 0) {
         flag5 = flag4;
      } else {
         Object obj3;
         label76: {
            if (flag4) {
               SetCursorItemS2CPacket setCursorItemS2CPacket = (SetCursorItemS2CPacket)packet;
               if (n != 0) {
                  obj3 = setCursorItemS2CPacket;
                  break label76;
               }

               ItemStack itemStack3 = spoofStack(setCursorItemS2CPacket.contents());
               if (itemStack3 != setCursorItemS2CPacket.contents()) {
                  return new SetCursorItemS2CPacket(itemStack3);
               }
            }

            obj3 = packet;
         }

         flag5 = obj3 instanceof EntityEquipmentUpdateS2CPacket;
      }

      boolean flag6;
      if (n != 0) {
         flag6 = flag5;
      } else {
         if (flag5) {
            EntityEquipmentUpdateS2CPacket entityEquipmentUpdateS2CPacket = (EntityEquipmentUpdateS2CPacket)packet;
            return spoofEquipmentUpdate(entityEquipmentUpdateS2CPacket);
         }

         if (n != 0) {
            return packet;
         }

         flag6 = packet instanceof EntityTrackerUpdateS2CPacket;
      }

      if (flag6) {
         EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket = (EntityTrackerUpdateS2CPacket)packet;
         return spoofTrackerUpdate(entityTrackerUpdateS2CPacket);
      } else {
         return packet;
      }
   }

   public static void copyComponents(ItemStack itemStack, ItemStack itemStack2) {
      copyComponent(itemStack, itemStack2, DataComponentTypes.CUSTOM_DATA);
      copyComponent(itemStack, itemStack2, DataComponentTypes.LORE);
      copyComponent(itemStack, itemStack2, DataComponentTypes.ENCHANTMENTS);
      copyComponent(itemStack, itemStack2, DataComponentTypes.UNBREAKABLE);
      copyComponent(itemStack, itemStack2, DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
      copyComponent(itemStack, itemStack2, DataComponentTypes.REPAIR_COST);
      copyCustomName(itemStack, itemStack2);
   }

   public static ItemStack createSpoofedStack(ItemStack itemStack, Item item) {
      ItemStack itemStack2 = new ItemStack(item, itemStack.getCount());
      copyComponents(itemStack, itemStack2);
      return itemStack2;
   }

   public static void copyComponent(ItemStack itemStack, ItemStack itemStack2, ComponentType componentType) {
      int n = ControlFlowState.deriveFlag();
      Object obj = itemStack.get(componentType);
      int n2 = n;
      if (n2 == 0 && obj != null) {
         Object obj2 = itemStack2.set(componentType, obj);
      }
   }
}
