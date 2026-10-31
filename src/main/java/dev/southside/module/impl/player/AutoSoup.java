package dev.southside.module.impl.player;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ElapsedTimer;
import dev.southside.util.ItemUtil;
import dev.southside.util.network.PacketDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AutoSoup extends Module {
   public NumberSetting health = new NumberSetting("Health", 15, 0, 20, 1);
   public NumberSetting minDelay = new NumberSetting("Min Delay", 300, 0, 1000, 1);
   public NumberSetting maxDelay = new NumberSetting("Max Delay", 500, 0, 1000, 1);
   public BooleanSetting autoRefill = new BooleanSetting("Auto Refill", false);
   public ElapsedTimer clickTimer = new ElapsedTimer();
   public ElapsedTimer refillTimer = new ElapsedTimer();
   public int soupSlot = -1;
   public int previousSlot;

   @Override
   public void onDisable() {
      this.soupSlot = -1;
   }

   public void refillSoupToHotbar() {
      StealerB.getObfuscatedState();
      int n = ItemUtil.findItemInSlots(9, 36, Items.MUSHROOM_STEW);
      if (n != -1) {
         int emptyHotbarSlot = this.findEmptyHotbarSlot();
         if (emptyHotbarSlot != -1) {
            Module.minecraftClient.interactionManager.clickSlot(0, n, emptyHotbarSlot, SlotActionType.SWAP, Module.minecraftClient.player);
         }
      }
   }

   public int findSoupInHotbar() {
      for (int i = 0; i < 9; i++) {
         if (Module.minecraftClient.player.getInventory().getStack(i).getItem() == Items.MUSHROOM_STEW) {
            return i;
         }
      }

      return -1;
   }

   public AutoSoup() {
      super(Category.Player, "AutoSoup", "自动喝汤");
   }

   public int findEmptyHotbarSlot() {
      for (int i = 0; i < 9; i++) {
         if (Module.minecraftClient.player.getInventory().getStack(i).isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   public long nextRandomDelay() {
      double d = this.minDelay.getValue().doubleValue();
      double d2 = this.maxDelay.getValue().doubleValue();
      return (long)(d + Math.random() * (d2 - d));
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (this.autoRefill.getValue() && !Module.minecraftClient.player.lastSprinting && this.refillTimer.hasElapsed(50L)) {
         this.refillSoupToHotbar();
         this.refillTimer.reset();
      }

      if (this.clickTimer.hasElapsed(this.nextRandomDelay())
         && Module.minecraftClient.player.age > 10
         && Module.minecraftClient.player.getHealth() < this.health.getValue().floatValue()) {
         this.soupSlot = this.findSoupInHotbar();
         if (this.soupSlot != -1) {
            this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
            Module.minecraftClient.player.getInventory().selectedSlot = this.soupSlot;
            if (Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND) instanceof Success success
               && success.swingSource() == SwingSource.CLIENT) {
               PacketDispatcher.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
            }

            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(this.soupSlot);
            if (stack.getItem() == Items.BOWL || stack.getItem() == Items.MUSHROOM_STEW) {
               Module.minecraftClient.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.DROP_ITEM, BlockPos.ORIGIN, Direction.DOWN));
               Module.minecraftClient.player.getInventory().setStack(this.soupSlot, ItemStack.EMPTY);
            }

            Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
            Module.minecraftClient.interactionManager.syncSelectedSlot();
         }

         this.clickTimer.reset();
      }
   }
}
