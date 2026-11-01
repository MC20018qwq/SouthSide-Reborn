package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.math.RayBoxIntersection;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.player.AimRotationUtil;
import dev.southside.utils.rotation.MoveFixMode;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class AutoCrystal extends Module {
   public Slider range = new Slider("Range", 3.0, 1.0, 8.0, 0.01);

   public AutoCrystal() {
      super(Category.Combat, "AutoCrystal", "自动打水晶(无搜索/放置)");
   }

   @Override
   public int getRotationPriorityOffset() {
      return 500;
   }

   @Override
   public int rotationPriority() {
      return 2 + this.getRotationPriorityOffset();
   }

   @EventHandler(priority = 200)
   public void onUpdate(RotationEvent event) {
      if (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null) {
         return;
      }
      for (Entity entity : minecraftClient.world.getEntities()) {
         if (entity instanceof EndCrystalEntity) {
            Vec3d closestPoint = RayBoxIntersection.clampToBox(minecraftClient.player.getEyePos(), entity.getBoundingBox());
            if (minecraftClient.player.getEyePos().distanceTo(closestPoint) <= this.range.asDouble()) {
               Rotation aim = AimRotationUtil.toRotation(AimRotationUtil.findBestRotation(minecraftClient.player, entity, 1.0F));
               if (ClientRayTraceUtil.overBox(aim.yaw, aim.pitch, 3.0, entity.getBoundingBox())) {
                  Rotation rotation = RotationUtils.getRotationByVector(minecraftClient.player.getEyePos(), closestPoint, false);
                  RotationUtils.rotationList.add(new Pair<>(rotation, this.rotationPriority()));
                  RotationUtils.strafeFixMode = MoveFixMode.Silent;
                  PacketUtils.sendPacketNoEvent(PlayerInteractEntityC2SPacket.attack(entity, minecraftClient.player.isSneaking()));
                  PacketUtils.sendPacketNoEvent(new HandSwingC2SPacket(Hand.MAIN_HAND));
               }
               break;
            }
         }
      }
   }
}
