package dev.southside.mixin.render;

import dev.southside.module.impl.world.EntityEditor;
import java.util.Map;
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
public abstract class MixinEntityRenderDispatcherEditor {
   @Shadow
   private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;
   @Shadow
   public Camera camera;

   @Unique
   private LivingEntityRenderState createReplacementRenderState() {
      int modelModeIndex = EntityEditor.getModelModeIndex();

      return switch (modelModeIndex) {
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
      };
   }

   @Shadow
   public abstract <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T entity);

   @Unique
   private void renderReplacementEntity(
      Entity entity, double renderX, double renderY, double renderZ, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, EntityRenderer renderer
   ) {
      LivingEntityRenderState renderState = this.createReplacementRenderState();
      renderState.x = MathHelper.lerp((double)tickDelta, entity.lastRenderX, entity.getX());
      renderState.y = MathHelper.lerp((double)tickDelta, entity.lastRenderY, entity.getY());
      renderState.z = MathHelper.lerp((double)tickDelta, entity.lastRenderZ, entity.getZ());
      renderState.invisible = entity.isInvisible();
      renderState.age = (float)entity.age + tickDelta;
      renderState.width = entity.getWidth();
      renderState.height = entity.getHeight();
      renderState.standingEyeHeight = entity.getStandingEyeHeight();
      renderState.squaredDistanceToCamera = entity.squaredDistanceTo(MinecraftClient.getInstance().gameRenderer.getCamera().getPos());
      renderState.sneaking = entity.isSneaky();
      renderState.onFire = entity.doesRenderOnFire();
      if (entity instanceof LivingEntity livingEntity) {
         renderState.bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, livingEntity.prevBodyYaw, livingEntity.bodyYaw);
         renderState.yawDegrees = MathHelper.lerpAngleDegrees(tickDelta, livingEntity.prevYaw, livingEntity.getYaw());
         renderState.pitch = MathHelper.lerp(tickDelta, livingEntity.prevPitch, livingEntity.getPitch());
         renderState.baseScale = livingEntity.getScale();
         renderState.ageScale = 1.0F;
         renderState.baby = livingEntity.isBaby();
         renderState.hurt = livingEntity.hurtTime > 0;
         renderState.deathTime = (float)livingEntity.deathTime;
         renderState.limbFrequency = livingEntity.limbAnimator.getSpeed(tickDelta);
         renderState.limbAmplitudeMultiplier = livingEntity.limbAnimator.getPos(tickDelta);
         renderState.touchingWater = livingEntity.isTouchingWater();
      } else {
         renderState.bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevYaw, entity.getYaw());
         renderState.yawDegrees = renderState.bodyYaw;
         renderState.pitch = MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch());
         renderState.baseScale = 1.0F;
         renderState.ageScale = 1.0F;
      }

      if (entity instanceof PlayerEntity playerEntity) {
         String displayName = playerEntity.getGameProfile() != null ? playerEntity.getGameProfile().getName() : playerEntity.getDisplayName().getString();

         renderState.displayName = Text.literal(displayName);
      } else {
         renderState.displayName = entity.getType().getName();
      }

      Vec3d nameLabelPosition = entity.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, entity.getLerpedYaw(tickDelta));
      renderState.nameLabelPos = nameLabelPosition;
      matrices.push();

      try {
         Vec3d positionOffset = renderer.getPositionOffset(renderState);
         double x = renderX + positionOffset.getX();
         double y = renderY + positionOffset.getY();
         double z = renderZ + positionOffset.getZ();
         matrices.translate(x, y, z);
         renderer.render(renderState, matrices, vertexConsumers, light);
         matrices.translate(-positionOffset.getX(), -positionOffset.getY(), -positionOffset.getZ());
      } finally {
         matrices.pop();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/EntityRenderDispatcher;render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private <E extends Entity> void onRenderHead(
      E entity, double renderX, double renderY, double renderZ, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo callbackInfo
   ) {
      if (EntityEditor.shouldReplaceEntity(entity)) {
         EntityType<?> modelEntityType = EntityEditor.getModelEntityType();
         EntityRenderer renderer = this.renderers.get(modelEntityType);
         if (renderer != null) {
            try {
               this.renderReplacementEntity(entity, renderX, renderY, renderZ, tickDelta, matrices, vertexConsumers, light, renderer);
               callbackInfo.cancel();
            } catch (Exception exception) {
            }
         }
      }
   }
}
