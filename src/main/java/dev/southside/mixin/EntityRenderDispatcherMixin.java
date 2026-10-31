package dev.southside.mixin;

import dev.southside.module.impl.world.EntityEditor;
import java.util.Map;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.CamelEntityRenderState;
import net.minecraft.client.render.entity.state.CreeperEntityRenderState;
import net.minecraft.client.render.entity.state.DonkeyEntityRenderState;
import net.minecraft.client.render.entity.state.IronGolemEntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PigEntityRenderState;
import net.minecraft.client.render.entity.state.SheepEntityRenderState;
import net.minecraft.client.render.entity.state.SkeletonEntityRenderState;
import net.minecraft.client.render.entity.state.WolfEntityRenderState;
import net.minecraft.client.render.entity.state.ZombieEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntityRenderDispatcher.class})
public abstract class EntityRenderDispatcherMixin {
   @Shadow
   private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;
   @Shadow
   public Camera camera;

   @Unique
   private LivingEntityRenderState v() {
      int modelModeIndex = EntityEditor.getModelModeIndex();

      return (LivingEntityRenderState)(switch (modelModeIndex) {
         case 1 -> new SheepEntityRenderState();
         case 2 -> new WolfEntityRenderState();
         case 3 -> new CamelEntityRenderState();
         case 4 -> new DonkeyEntityRenderState();
         case 5 -> new CreeperEntityRenderState();
         case 6 -> new SkeletonEntityRenderState();
         case 7 -> new ZombieEntityRenderState();
         case 8 -> new LivingEntityRenderState();
         case 9 -> new IronGolemEntityRenderState();
         default -> new PigEntityRenderState();
      });
   }

   @Shadow
   public abstract <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T t);

   @Unique
   @SneakyThrows
   private void S(
      Entity entity, double d, double d2, double d3, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, EntityRenderer entityRenderer
   ) {
      LivingEntityRenderState livingEntityRenderState = this.v();
      livingEntityRenderState.x = MathHelper.lerp((double)f, entity.lastRenderX, entity.getX());
      livingEntityRenderState.y = MathHelper.lerp((double)f, entity.lastRenderY, entity.getY());
      livingEntityRenderState.z = MathHelper.lerp((double)f, entity.lastRenderZ, entity.getZ());
      livingEntityRenderState.invisible = entity.isInvisible();
      livingEntityRenderState.age = (float)entity.age + f;
      livingEntityRenderState.width = entity.getWidth();
      livingEntityRenderState.height = entity.getHeight();
      livingEntityRenderState.standingEyeHeight = entity.getStandingEyeHeight();
      livingEntityRenderState.squaredDistanceToCamera = entity.squaredDistanceTo(MinecraftClient.getInstance().gameRenderer.getCamera().getPos());
      livingEntityRenderState.sneaking = entity.isSneaky();
      livingEntityRenderState.onFire = entity.doesRenderOnFire();
      if (entity instanceof LivingEntity livingEntity) {
         livingEntityRenderState.bodyYaw = MathHelper.lerpAngleDegrees(f, livingEntity.prevBodyYaw, livingEntity.bodyYaw);
         livingEntityRenderState.yawDegrees = MathHelper.lerpAngleDegrees(f, livingEntity.prevYaw, livingEntity.getYaw());
         livingEntityRenderState.pitch = MathHelper.lerp(f, livingEntity.prevPitch, livingEntity.getPitch());
         livingEntityRenderState.baseScale = livingEntity.getScale();
         livingEntityRenderState.ageScale = 1.0F;
         livingEntityRenderState.baby = livingEntity.isBaby();
         LivingEntityRenderState livingEntityRenderState2;
         boolean flag;
         if (livingEntity.hurtTime <= 0) {
            flag = false;
            livingEntityRenderState2 = livingEntityRenderState;
         } else {
            flag = true;
            livingEntityRenderState2 = livingEntityRenderState;
         }

         livingEntityRenderState2.hurt = flag;
         livingEntityRenderState.deathTime = (float)livingEntity.deathTime;
         livingEntityRenderState.limbFrequency = livingEntity.limbAnimator.getSpeed(f);
         livingEntityRenderState.limbAmplitudeMultiplier = livingEntity.limbAnimator.getPos(f);
         livingEntityRenderState.touchingWater = livingEntity.isTouchingWater();
      } else {
         livingEntityRenderState.bodyYaw = MathHelper.lerpAngleDegrees(f, entity.prevYaw, entity.getYaw());
         livingEntityRenderState.yawDegrees = livingEntityRenderState.bodyYaw;
         livingEntityRenderState.pitch = MathHelper.lerp(f, entity.prevPitch, entity.getPitch());
         livingEntityRenderState.baseScale = 1.0F;
         livingEntityRenderState.ageScale = 1.0F;
      }

      if (entity instanceof PlayerEntity playerEntity) {
         String str;
         if (playerEntity.getGameProfile() != null) {
            str = playerEntity.getGameProfile().getName();
         } else {
            str = playerEntity.getDisplayName().getString();
         }

         livingEntityRenderState.displayName = Text.literal(str);
      } else {
         livingEntityRenderState.displayName = entity.getType().getName();
      }

      Vec3d vec3d = entity.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, entity.getLerpedYaw(f));
      livingEntityRenderState.nameLabelPos = vec3d;
      matrixStack.push();

      try {
         Vec3d positionOffset = entityRenderer.getPositionOffset(livingEntityRenderState);
         double x = d + positionOffset.getX();
         double y = d2 + positionOffset.getY();
         double z = d3 + positionOffset.getZ();
         matrixStack.translate(x, y, z);
         entityRenderer.render(livingEntityRenderState, matrixStack, vertexConsumerProvider, n);
         matrixStack.translate(-positionOffset.getX(), -positionOffset.getY(), -positionOffset.getZ());
      } finally {
         matrixStack.pop();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/EntityRenderDispatcher;render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private <E extends Entity> void onRenderHead(
      E e, double d, double d2, double d3, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, CallbackInfo callbackInfo
   ) {
      if (EntityEditor.shouldReplaceEntity(e)) {
         EntityType modelEntityType = EntityEditor.getModelEntityType();
         EntityRenderer entityRenderer = this.renderers.get(modelEntityType);
         if (entityRenderer != null) {
            try {
               this.S(e, d, d2, d3, f, matrixStack, vertexConsumerProvider, n, entityRenderer);
               callbackInfo.cancel();
            } catch (Exception exception) {
            }
         }
      }
   }
}
