package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ElapsedTimer;
import dev.southside.utils.ItemUtil;
import dev.southside.utils.network.PacketUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AutoSoup extends Module {
   public final Slider health = new Slider("Health", 15, 0, 20, 1);
   public final Slider minDelay = new Slider("Min Delay", 300, 0, 1000, 1);
   public final Slider maxDelay = new Slider("Max Delay", 500, 0, 1000, 1);
   public final Switch autoRefill = new Switch("Auto Refill", false);

   private final ElapsedTimer useTimer = new ElapsedTimer();
   private final ElapsedTimer refillTimer = new ElapsedTimer();

   public AutoSoup() {
      super(Category.Player, "AutoSoup", "自动喝汤");
   }

   @EventHandler
   public void onRotationApplied(RotationAppliedEvent event) {
      if (mc.player == null || mc.interactionManager == null) {
         return;
      }
      if (autoRefill.getValue() && !mc.player.lastSprinting && refillTimer.hasElapsed(50L)) {
         refillHotbar();
         refillTimer.reset();
      }
      if (useTimer.hasElapsed(randomDelay()) && mc.player.age > 10 && mc.player.getHealth() < health.getValue().floatValue()) {
         int soupSlot = findSoupSlot();
         if (soupSlot != -1) {
            consumeSoup(soupSlot);
         }
         useTimer.reset();
      }
   }

   private void consumeSoup(int soupSlot) {
      int previousSlot = mc.player.getInventory().selectedSlot;
      mc.player.getInventory().selectedSlot = soupSlot;
      try {
         if (mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND) instanceof Success success
            && success.swingSource() == SwingSource.CLIENT) {
            PacketUtils.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         }
         ItemStack remaining = mc.player.getInventory().getStack(soupSlot);
         if (remaining.getItem() == Items.BOWL || remaining.getItem() == Items.MUSHROOM_STEW) {
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.DROP_ITEM, BlockPos.ORIGIN, Direction.DOWN));
            mc.player.getInventory().setStack(soupSlot, ItemStack.EMPTY);
         }
      } finally {
         mc.player.getInventory().selectedSlot = previousSlot;
         mc.interactionManager.syncSelectedSlot();
      }
   }

   private void refillHotbar() {
      int sourceSlot = ItemUtil.findItemInSlots(9, 36, Items.MUSHROOM_STEW);
      if (sourceSlot == -1) {
         return;
      }
      for (int slot = 0; slot < 9; slot++) {
         if (mc.player.getInventory().getStack(slot).isEmpty()) {
            mc.interactionManager.clickSlot(0, sourceSlot, slot, SlotActionType.SWAP, mc.player);
            return;
         }
      }
   }

   private int findSoupSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (mc.player.getInventory().getStack(slot).getItem() == Items.MUSHROOM_STEW) {
            return slot;
         }
      }
      return -1;
   }

   private long randomDelay() {
      double minimum = minDelay.getValue().doubleValue();
      double maximum = maxDelay.getValue().doubleValue();
      return (long)(minimum + Math.random() * (maximum - minimum));
   }
}
