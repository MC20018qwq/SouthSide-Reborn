package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AutoTotem extends Module {
   public NumberSetting health = new NumberSetting("Health", 3, 80422696680799L, 0, 20);
   public int previousSlot = -1;
   public boolean swapRequested = false;

   public boolean shouldSwapTotem() {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         float f;
         if (Module.minecraftClient.player.hasStatusEffect(StatusEffects.ABSORPTION)) {
            f = Module.minecraftClient.player.getAbsorptionAmount();
         } else {
            f = 0.0F;
         }

         if ((double)(Module.minecraftClient.player.getHealth() + f) <= this.health.getValue().doubleValue()) {
            return true;
         } else {
            boolean flag;
            if (Module.minecraftClient.player.fallDistance > 10.0F && !Module.minecraftClient.player.isGliding()) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }
      }
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.interactionManager != null) {
         if (this.hasTotemInOffhand()) {
            if (this.previousSlot != -1) {
               Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
               this.previousSlot = -1;
            }

            this.swapRequested = false;
         } else {
            if (this.shouldSwapTotem()) {
               int totemSlot = this.findTotemSlot();
               if (totemSlot == -1) {
                  this.cancelSwap();
                  return;
               }

               this.swapTotemToOffhand(totemSlot);
            } else {
               this.cancelSwap();
            }
         }
      }
   }

   public void cancelSwap() {
      if (this.swapRequested && !this.hasTotemInOffhand()) {
         this.swapRequested = false;
      }

      this.previousSlot = -1;
   }

   public AutoTotem() {
      super(Category.Player, "AutoTotem");
   }

   public void swapTotemToOffhand(int n) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.interactionManager != null) {
         if (this.previousSlot == -1) {
            this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
         }

         if (Module.minecraftClient.player.getInventory().selectedSlot != n) {
            Module.minecraftClient.player.getInventory().selectedSlot = n;
            Module.minecraftClient.interactionManager.syncSelectedSlot();
         }

         if (!this.swapRequested && Module.minecraftClient.player.getInventory().selectedSlot == n) {
            this.swapRequested = true;
            PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN);
            if (PacketDispatcher.client.getNetworkHandler() != null) {
               PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket, null);
               Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket));
            }
         }
      }
   }

   public boolean hasTotemInOffhand() {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         boolean flag;
         if (Module.minecraftClient.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public int findTotemSlot() {
      if (Module.minecraftClient.player == null) {
         return -1;
      } else if (this.hasTotemInMainHand()) {
         return Module.minecraftClient.player.getInventory().selectedSlot;
      } else {
         for (int i = 0; i < 9; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
               return i;
            }
         }

         return -1;
      }
   }

   public boolean hasTotemInMainHand() {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         boolean flag;
         if (Module.minecraftClient.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }
}
