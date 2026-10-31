package dev.southside.module.impl.misc;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.InteractItemEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.util.network.PacketDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class FuckOffHand extends Module {
   public boolean pendingSwapBack = false;
   public boolean resetCooldownFlag = false;

   public boolean isThrowableProjectile(ItemStack itemStack) {
      if (itemStack == null) {
         return false;
      } else {
         boolean flag;
         if (!itemStack.getItem().equals(Items.SNOWBALL) && !itemStack.getItem().equals(Items.EGG)) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   @EventTarget
   public void onInteractItem(InteractItemEvent interactItemEvent) {
      if (Module.minecraftClient.player != null
         && Module.minecraftClient.interactionManager != null
         && Module.minecraftClient.crosshairTarget != null
         && Module.minecraftClient.crosshairTarget.getType().equals(Type.MISS)
         && this.isThrowableProjectile(Module.minecraftClient.player.getOffHandStack())) {
         if (!interactItemEvent.getItemStack().getItem().equals(Items.FIRE_CHARGE)) {
            if (interactItemEvent.getHand().equals(Hand.MAIN_HAND) && !this.isThrowableProjectile(interactItemEvent.getItemStack())) {
               ActionResult actionResult = interactItemEvent.getItemStack().copy().getItem().use(Module.minecraftClient.world, Module.minecraftClient.player, Hand.MAIN_HAND);
               if (!(actionResult instanceof Success)) {
                  interactItemEvent.setCancelled(true);
               }
            } else {
               if (interactItemEvent.getHand().equals(Hand.OFF_HAND) && this.isThrowableProjectile(interactItemEvent.getItemStack())) {
                  interactItemEvent.setCancelled(true);
                  PacketDispatcher.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
                  ItemStack itemStack = Module.minecraftClient.player.getMainHandStack().copy();
                  Module.minecraftClient.player.setStackInHand(Hand.MAIN_HAND, Module.minecraftClient.player.getOffHandStack());
                  Module.minecraftClient.player.setStackInHand(Hand.OFF_HAND, itemStack);
                  if (Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND) instanceof Success success) {
                     if (success.swingSource() == SwingSource.CLIENT) {
                        Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                     }

                     Module.minecraftClient.gameRenderer.firstPersonRenderer.resetEquipProgress(Hand.MAIN_HAND);
                  }
               }

               this.pendingSwapBack = true;
            }
         }
      }
   }

   public FuckOffHand() {
      super(Category.Misc, "FuckOffHand");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase().equals(EventPhase.PRE)) {
         if (this.pendingSwapBack) {
            this.pendingSwapBack = false;
            if (Module.minecraftClient.player != null && !this.isThrowableProjectile(Module.minecraftClient.player.getOffHandStack())) {
               PacketDispatcher.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
            }
         }
      } else {
         this.resetCooldownFlag = false;
      }
   }
}
