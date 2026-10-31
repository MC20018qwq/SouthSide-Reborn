package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.ModeSetting;
import net.minecraft.block.AirBlock;
import net.minecraft.util.math.BlockPos;

public class Eagle extends Module {
   public ModeSetting sneakMode = new ModeSetting("Sneak Mode", "Always", "Always", "Hold");
   public boolean shouldSneak = false;

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase() == EventPhase.PRE && Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         if (!Module.minecraftClient.player.isOnGround()) {
            this.shouldSneak = false;
         } else {
            float pitch = Module.minecraftClient.player.getPitch();
            boolean flag = pitch > 70.0F;

            boolean flag2 = Module.minecraftClient
               .world
               .getBlockState(
                  new BlockPos(
                     Module.minecraftClient.player.getBlockX(), Module.minecraftClient.player.getBlockY() - 1, Module.minecraftClient.player.getBlockZ()
                  )
               )
               .getBlock() instanceof AirBlock;
            boolean flag3 = flag2 && flag;

            if (this.sneakMode.getCurrentValue().equals("Hold")) {
               boolean pressed = Module.minecraftClient.options.sneakKey.isPressed();
               boolean flag4 = !pressed && flag3;

               this.shouldSneak = flag4;
            } else {
               this.shouldSneak = flag3;
            }
         }
      }
   }

   public Eagle() {
      super(Category.Player, "Eagle", "适合蹲搭");
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      StealerB.getObfuscatedState();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<Scaffold> clazz = Scaffold.class;
      Class clazz2 = clazz;
      Scaffold scaffold = (Scaffold)moduleManager.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (scaffold == null || !scaffold.eagle.getValue() || !scaffold.isEnabled()) {
         if (this.shouldSneak) {
            keyboardInputTickEvent.setSneak(true);
         }
      }
   }
}
