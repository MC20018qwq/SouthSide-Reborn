package dev.southside.module.impl.movement;

import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import dev.southside.util.player.MoveFixMode;
import net.minecraft.client.MinecraftClient;

public class StrafeFix extends Module {
   public Dropdown mode = new Dropdown("Mode", "Silent", "Silent", "Strict", "Off");
   public Switch targetStrafe = new Switch("Target Strafe", false);

   public StrafeFix() {
      super(Category.Movement, "StrafeFix", "MOVEFIX ", true);
   }

   public MoveFixMode resolveMoveFixMode() {
      String currentValue = this.mode.getCurrentValue();
      if (currentValue.equals("Silent") && this.targetStrafe.getValue()) {
         MinecraftClient minecraftClient = MinecraftClient.getInstance();
         if (minecraftClient != null && minecraftClient.options != null && minecraftClient.options.jumpKey.isPressed()) {
            return MoveFixMode.Strict;
         }
      }
      return switch (currentValue) {
         case "Silent" -> MoveFixMode.Silent;
         case "Strict" -> MoveFixMode.Strict;
         default -> MoveFixMode.Off;
      };
   }
}
