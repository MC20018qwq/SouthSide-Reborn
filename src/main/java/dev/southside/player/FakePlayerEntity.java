package dev.southside.player;

import com.mojang.authlib.GameProfile;
import dev.southside.utils.MinecraftInstance;
import java.util.UUID;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.player.PlayerEntity;

public class FakePlayerEntity extends OtherClientPlayerEntity {
   public boolean spawned;
   public boolean targeted;

   public FakePlayerEntity(PlayerEntity sourcePlayer, String name, float health, boolean copyInventory) {
      super(MinecraftInstance.client.world, new GameProfile(UUID.randomUUID(), name));
      this.copyPositionAndRotation(sourcePlayer);
      this.prevYaw = this.getYaw();
      this.prevPitch = this.getPitch();
      this.headYaw = sourcePlayer.headYaw;
      this.prevHeadYaw = this.headYaw;
      this.bodyYaw = sourcePlayer.bodyYaw;
      this.prevBodyYaw = this.bodyYaw;
      Byte modelParts = sourcePlayer.getDataTracker().get(PlayerEntity.PLAYER_MODEL_PARTS);
      this.dataTracker.set(PlayerEntity.PLAYER_MODEL_PARTS, modelParts);
      this.getAttributes().setFrom(sourcePlayer.getAttributes());
      this.setPose(sourcePlayer.getPose());
      this.capeX = this.getX();
      this.capeY = this.getY();
      this.capeZ = this.getZ();
      if (health <= 20.0F) {
         this.setHealth(health);
      } else {
         this.setHealth(health);
         this.setAbsorptionAmount(health - 20.0F);
      }

      if (copyInventory) {
         this.getInventory().clone(sourcePlayer.getInventory());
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
