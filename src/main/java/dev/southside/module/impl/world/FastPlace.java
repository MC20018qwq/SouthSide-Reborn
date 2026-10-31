package dev.southside.module.impl.world;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class FastPlace extends Module {
   public NumberSetting speed = new NumberSetting("Speed", 1, 0, 6, 1);

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      if (Module.minecraftClient.player != null) {
         Item item = Module.minecraftClient.player.getMainHandStack().getItem();
         Item item2 = Module.minecraftClient.player.getOffHandStack().getItem();
         if (item instanceof BlockItem && item != Items.ENDER_PEARL && item != Items.EGG && item != Items.SNOWBALL && item != Items.EXPERIENCE_BOTTLE
            || item2 instanceof BlockItem && item2 != Items.ENDER_PEARL && item2 != Items.EGG && item2 != Items.SNOWBALL && item2 != Items.EXPERIENCE_BOTTLE) {
            Module.minecraftClient.itemUseCooldown = Math.min(Module.minecraftClient.itemUseCooldown, this.speed.getValue().intValue());
         }
      }
   }

   public FastPlace() {
      super(Category.World, "FastPlace", "快速放方块");
   }
}
