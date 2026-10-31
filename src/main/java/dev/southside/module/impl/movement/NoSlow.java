package dev.southside.module.impl.movement;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GetFovMultiplierEvent;
import dev.southside.event.impl.TickMovementEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.network.BlinkPacketQueue;
import dev.southside.util.player.MovementUtil;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;

public class NoSlow extends Module {
   public BooleanSetting useBlink = new BooleanSetting("Use Blink", true);
   public int lagTicks = 0;
   public boolean wasUsingItem = false;
   public boolean graceActive = false;
   public int graceTicks = 0;
   public final int unusedConst = 0;

   public NoSlow() {
      super(Category.Movement, "NoSlow", "666这个入开挂了，使用不减速。。");
   }

   @EventTarget
   public void onTickMovement(TickMovementEvent tickMovementEvent) {
      boolean flag;
      if (Module.minecraftClient.player.getItemUseTime() % 3 != 0
         && !(Module.minecraftClient.player.getActiveItem().getItem() instanceof BowItem)
         && !(Module.minecraftClient.player.getActiveItem().getItem() instanceof CrossbowItem)) {
         flag = true;
      } else {
         flag = false;
      }

      if (flag) {
         if (!this.wasUsingItem) {
            this.graceActive = true;
            this.graceTicks = 0;
            this.wasUsingItem = true;
            return;
         }

         if (this.graceActive) {
            this.graceTicks--;
            if (this.graceTicks <= 0) {
               this.graceActive = false;
               tickMovementEvent.setCancelled(true);
               Module.minecraftClient.player.setSprinting(true);
            }

            return;
         }

         tickMovementEvent.setCancelled(true);
         Module.minecraftClient.player.setSprinting(true);
      } else {
         this.wasUsingItem = false;
         this.graceActive = false;
         this.graceTicks = 0;
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      boolean flag;
      if (this.useBlink.getValue()
         && Module.minecraftClient.player.getItemUseTime() > 16
         && !(Module.minecraftClient.player.getActiveItem().getItem() instanceof BowItem)
         && !(Module.minecraftClient.player.getActiveItem().getItem() instanceof CrossbowItem)) {
         flag = true;
      } else {
         flag = false;
      }

      if (BlinkPacketQueue.lagging) {
         this.lagTicks++;
      }

      if (flag && !BlinkPacketQueue.lagging) {
         BlinkPacketQueue.startLag();
         this.lagTicks = Module.minecraftClient.player.getItemUseTime();
         Module.minecraftClient.options.useKey.setPressed(false);
      }

      if (this.lagTicks >= 32) {
         BlinkPacketQueue.reset();
         this.lagTicks = 0;
      }
   }

   @EventTarget
   public void onGetFovMultiplier(GetFovMultiplierEvent getFovMultiplierEvent) {
      boolean flag;
      if (MovementUtil.client.player == null) {
         flag = false;
      } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
         flag = false;
      } else {
         flag = true;
      }

      if (flag && Module.minecraftClient.player.isUsingItem()) {
         getFovMultiplierEvent.setFovMultiplier(1.0F);
      }
   }
}
