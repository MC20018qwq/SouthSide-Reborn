package dev.southside.mixin;

import com.mojang.authlib.GameProfile;
import dev.southside.utils.player.PositionAccess;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({OtherClientPlayerEntity.class})
public abstract class OtherClientPlayerEntityMixin extends Entity implements PositionAccess {
   @Unique
   private int W;
   @Unique
   private Vec3d d;
   @Unique
   private Vec3d c;

   @Override
   public Vec3d getPrevPosition() {
      return this.d;
   }

   @Override
   public void setPrevPosition(Vec3d vec3d) {
      this.c = vec3d;
   }

   @Unique
   public void setPositionVec(Vec3d vec3d) {
      this.d = vec3d;
   }

   public OtherClientPlayerEntityMixin() {
      super(null, null);
   }

   @Override
   public Vec3d getPosition() {
      return this.c;
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/OtherClientPlayerEntity;tickMovement()V"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/network/OtherClientPlayerEntity;headTrackingIncrements:I",
         opcode = 180,
         ordinal = 0,
         shift = Shift.BEFORE
      )}
   )
   private void onTickMovementField(CallbackInfo callbackInfo) {
      if (this.W > 0) {
         double d = 1.0 / (double)this.W;
         double d2 = MathHelper.lerp(d, this.d.x, this.c.x);
         double d3 = MathHelper.lerp(d, this.d.y, this.c.y);
         double d4 = MathHelper.lerp(d, this.d.z, this.c.z);
         this.d = new Vec3d(d2, d3, d4);
         this.setBoundingBox(this.dimensions.getBoxAt(this.d));
         this.W--;
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/OtherClientPlayerEntity;<init>(Lnet/minecraft/client/world/ClientWorld;Lcom/mojang/authlib/GameProfile;)V"},
      at = {@At("TAIL")}
   )
   private void onInitTail(ClientWorld clientWorld, GameProfile gameProfile, CallbackInfo callbackInfo) {
      this.d = this.c = Vec3d.ZERO;
   }

   @Redirect(
      method = {"Lnet/minecraft/client/network/OtherClientPlayerEntity;tickMovement()V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/OtherClientPlayerEntity;lerpPosAndRotation(IDDDDD)V"
      )
   )
   private void redirectTickMovement(OtherClientPlayerEntity otherClientPlayerEntity, int n, double d, double d2, double d3, double d4, double d5) {
      double d6 = 1.0 / (double)n;
      double d7 = MathHelper.lerp(d6, this.getX(), d);
      double d8 = MathHelper.lerp(d6, this.getY(), d2);
      double d9 = MathHelper.lerp(d6, this.getZ(), d3);
      float f = (float)MathHelper.lerpAngleDegrees(d6, (double)this.getYaw(), d4);
      float f2 = (float)MathHelper.lerp(d6, (double)this.getPitch(), d5);
      this.setPos(d7, d8, d9);
      this.setRotation(f, f2);
   }

   @Override
   public void setTicks(int n) {
      this.W = n;
   }

   @Override
   public int getTicks() {
      return this.W;
   }
}
