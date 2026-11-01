package dev.southside.module.impl.movement;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.PlayerSlowdownEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.event.events.UpdateFoVEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.misc.BlinkUtils;
import dev.southside.utils.player.PlayerUtils;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;

public class NoSlow extends Module {
   public final Switch useBlink = new Switch("Use Blink", true);
   private int lagTicks;
   private boolean bypassPrimed;
   private boolean holdingPackets;

   public NoSlow() {
      super(Category.Movement, "NoSlow", "666这个入开挂了，使用不减速。。");
   }

   @EventHandler
   public void onSlowdown(PlayerSlowdownEvent event) {
      if (mc.player == null) {
         return;
      }
      if (mc.player.getItemUseTime() % 3 == 0 || isUsingBow()) {
         bypassPrimed = false;
      } else if (!bypassPrimed) {
         bypassPrimed = true;
      } else {
         event.setCancelled(true);
         mc.player.setSprinting(true);
      }
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      if (mc.player == null || mc.world == null || !useBlink.getValue()) {
         releasePackets();
         return;
      }
      if (holdingPackets && !BlinkUtils.blinking) {
         holdingPackets = false;
         lagTicks = 0;
      }
      if (holdingPackets) {
         lagTicks++;
      }
      if (mc.player.getItemUseTime() > 16 && !isUsingBow() && BlinkUtils.startLag()) {
         holdingPackets = true;
         lagTicks = mc.player.getItemUseTime();
         mc.options.useKey.setPressed(false);
      }
      if (holdingPackets && lagTicks >= 32) {
         releasePackets();
      }
   }

   @EventHandler
   public void onFov(UpdateFoVEvent event) {
      if (mc.player != null && PlayerUtils.isMoving() && mc.player.isUsingItem()) {
         event.setFovMultiplier(1.0F);
      }
   }

   @Override
   public void onDisable() {
      releasePackets();
      bypassPrimed = false;
   }

   private boolean isUsingBow() {
      return mc.player.getActiveItem().getItem() instanceof BowItem
         || mc.player.getActiveItem().getItem() instanceof CrossbowItem;
   }

   private void releasePackets() {
      if (holdingPackets) {
         BlinkUtils.reset();
         holdingPackets = false;
      }
      lagTicks = 0;
   }
}
