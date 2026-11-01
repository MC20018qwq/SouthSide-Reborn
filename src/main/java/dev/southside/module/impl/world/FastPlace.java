package dev.southside.module.impl.world;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;

public class FastPlace extends Module {
   public Slider placementDelay = new Slider("Speed", 1, 0, 6, 1);

   public FastPlace() {
      super(Category.World, "FastPlace", "快速放方块");
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (minecraftClient.player == null) {
         return;
      }
      Item mainHandItem = minecraftClient.player.getMainHandStack().getItem();
      Item offHandItem = minecraftClient.player.getOffHandStack().getItem();
      if (mainHandItem instanceof BlockItem || offHandItem instanceof BlockItem) {
         minecraftClient.itemUseCooldown = Math.min(minecraftClient.itemUseCooldown, this.placementDelay.getValue().intValue());
      }
   }
}
