package dev.southside.player;

import com.mojang.authlib.GameProfile;
import dev.southside.util.MinecraftInstance;
import java.util.UUID;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.player.PlayerEntity;

public class FakePlayerEntity extends OtherClientPlayerEntity {
   public boolean spawned;
   public boolean targeted;

   public FakePlayerEntity(PlayerEntity playerEntity, long l, String str, float f, boolean flag) {
      super(MinecraftInstance.client.world, new GameProfile(UUID.randomUUID(), str));
      this.copyPositionAndRotation(playerEntity);
      this.prevYaw = this.getYaw();
      this.prevPitch = this.getPitch();
      this.headYaw = playerEntity.headYaw;
      this.prevHeadYaw = this.headYaw;
      this.bodyYaw = playerEntity.bodyYaw;
      this.prevBodyYaw = this.bodyYaw;
      Byte byteValue = playerEntity.getDataTracker().get(PlayerEntity.PLAYER_MODEL_PARTS);
      this.dataTracker.set(PlayerEntity.PLAYER_MODEL_PARTS, byteValue);
      this.getAttributes().setFrom(playerEntity.getAttributes());
      this.setPose(playerEntity.getPose());
      this.capeX = this.getX();
      this.capeY = this.getY();
      this.capeZ = this.getZ();
      if (f <= 20.0F) {
         this.setHealth(f);
      } else {
         this.setHealth(f);
         this.setAbsorptionAmount(f - 20.0F);
      }

      if (flag) {
         this.getInventory().clone(playerEntity.getInventory());
      }
   }

   public void spawn() {
      if (MinecraftInstance.client.world != null) {
         this.unsetRemoved();
         MinecraftInstance.client.world.addEntity(this);
      }
   }

   public void despawn() {
      if (MinecraftInstance.client.world != null) {
         MinecraftInstance.client.world.removeEntity(this.getId(), RemovalReason.DISCARDED);
         this.setRemoved(RemovalReason.DISCARDED);
      }
   }
}
