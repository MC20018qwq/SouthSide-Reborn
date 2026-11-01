package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.network.PacketUtils;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AutoTotem extends Module {
   public final Slider health = new Slider("Health", 3, 0, 20);

   private int previousSlot = -1;
   private boolean swapPending;

   public AutoTotem() {
      super(Category.Player, "AutoTotem");
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (mc.player == null || mc.interactionManager == null) {
         return;
      }
      if (hasOffhandTotem()) {
         if (previousSlot != -1) {
            mc.player.getInventory().selectedSlot = previousSlot;
            previousSlot = -1;
         }
         swapPending = false;
         return;
      }
      int totemSlot = needsTotem() ? findTotemSlot() : -1;
      if (totemSlot == -1) {
         cancelSwap();
      } else {
         equipTotem(totemSlot);
      }
   }

   private boolean needsTotem() {
      float absorption = mc.player.hasStatusEffect(StatusEffects.ABSORPTION) ? mc.player.getAbsorptionAmount() : 0.0F;
      return mc.player.getHealth() + absorption <= health.getValue().doubleValue()
         || mc.player.fallDistance > 10.0F && !mc.player.isGliding();
   }

   private int findTotemSlot() {
      if (mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
         return mc.player.getInventory().selectedSlot;
      }
      for (int slot = 0; slot < 9; slot++) {
         if (mc.player.getInventory().getStack(slot).getItem() == Items.TOTEM_OF_UNDYING) {
            return slot;
         }
      }
      return -1;
   }

   private void equipTotem(int slot) {
      if (previousSlot == -1) {
         previousSlot = mc.player.getInventory().selectedSlot;
      }
      if (mc.player.getInventory().selectedSlot != slot) {
         mc.player.getInventory().selectedSlot = slot;
         mc.interactionManager.syncSelectedSlot();
      }
      if (!swapPending && mc.player.getInventory().selectedSlot == slot) {
         swapPending = true;
         PacketUtils.sendPacketNoEvent(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
      }
   }

   private boolean hasOffhandTotem() {
      return mc.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING;
   }

   private void cancelSwap() {
      if (!hasOffhandTotem()) {
         swapPending = false;
      }
      previousSlot = -1;
   }
}
