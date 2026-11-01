package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.orbit.EventHandler;
import net.minecraft.block.AirBlock;

public class Eagle extends Module {
   public final Dropdown sneakMode = new Dropdown("Sneak Mode", "Always", "Always", "Hold");

   private boolean shouldSneak;

   public Eagle() {
      super(Category.Player, "Eagle", "适合蹲搭");
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (event.getPhase() != Stage.PRE || mc.world == null || mc.player == null) {
         return;
      }
      shouldSneak = mc.player.isOnGround() && mc.player.getPitch() > 70.0F
         && mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock() instanceof AirBlock;
      if ("Hold".equals(sneakMode.getMode()) && mc.options.sneakKey.isPressed()) {
         shouldSneak = false;
      }
   }

   @EventHandler
   public void onMovementInput(MovementInputEvent event) {
      Scaffold scaffold = Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class);
      if (shouldSneak && (!scaffold.isEnabled() || !scaffold.eagle.getValue())) {
         event.setSneak(true);
      }
   }
}
