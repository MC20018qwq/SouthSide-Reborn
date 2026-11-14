package dev.southside.mixin.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.Southside;
import dev.southside.event.events.Render2DEvent;
import dev.southside.event.events.Render3DEvent;
import dev.southside.module.impl.render.MotionBlur;
import dev.southside.module.impl.render.NoRender;
import dev.southside.module.impl.render.RainLove;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.raytrace.RayCastUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.render.GlStateManagerUtil;
import dev.southside.utils.render.MultisampleFramebuffer;
import dev.southside.utils.render.WorldRenderBatch;
import dev.southside.utils.render.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11C;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GameRenderer.class},
   priority = 4514
)
public abstract class MixinGameRenderer {
   @Shadow
   @Final
   MinecraftClient client;
   @Shadow
   private long lastWindowFocusedTime;
   @Shadow
   private boolean postProcessorEnabled;
   @Shadow
   @Final
   private BufferBuilderStorage buffers;
   @Shadow
   @Final
   private Camera camera;
   @Unique
   private Matrix4f worldRenderMatrix;

   @Inject(method = "render", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/client/gl/Framebuffer;beginWrite(Z)V",
      shift = Shift.AFTER))
   private void blurWorld(RenderTickCounter tickCounter, boolean renderWorld, CallbackInfo ci) {
      Southside southside = Southside.INSTANCE;
      if (southside != null && southside.getModuleManager() != null) {
         southside.getModuleManager().getModuleByClass(MotionBlur.class).render();
      }
   }

   @Inject(method = {"reset", "close"}, at = @At("HEAD"))
   private void releaseMotionBlur(CallbackInfo ci) {
      Southside southside = Southside.INSTANCE;
      if (southside != null && southside.getModuleManager() != null) {
         southside.getModuleManager().getModuleByClass(MotionBlur.class).release();
      }
   }

   @Shadow
   protected abstract void tiltViewWhenHurt(MatrixStack matrices, float tickDelta);

   @Redirect(
      method = {"Lnet/minecraft/client/render/GameRenderer;findCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;raycast(DFZ)Lnet/minecraft/util/hit/HitResult;"
      )
   )
   private HitResult redirectFindCrosshairTarget(Entity entity, double range, float tickDelta, boolean includeFluids) {
      if (entity != this.client.player) {
         return entity.raycast(range, tickDelta, includeFluids);
      }
      Rotation rotation = RotationUtils.getRotation();
      if (rotation == null) {
         rotation = new Rotation(entity.getYaw(tickDelta), entity.getPitch(tickDelta));
      }
      Entity cameraEntity = RayCastUtils.client.cameraEntity;
      if (cameraEntity == null) {
         return null;
      }
      Vec3d cameraPosition = RayCastUtils.client.player.getCameraPosVec(tickDelta);
      float cosYaw = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
      float sinYaw = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
      float cosPitch = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
      float sinPitch = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
      Vec3d direction = new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
      Vec3d end = cameraPosition.add(direction.x * range, direction.y * range, direction.z * range);
      FluidHandling fluidHandling = includeFluids ? FluidHandling.ANY : FluidHandling.NONE;
      return RayCastUtils.client.world.raycast(
         new RaycastContext(cameraPosition, end, ShapeType.OUTLINE, fluidHandling, cameraEntity)
      );
   }

   @Redirect(
      method = {"Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F"
      )
   )
   private float suppressNauseaInterpolation(float delta, float start, float end) {
      NoRender noRender = Southside.INSTANCE.getModuleManager().getModuleByClass(NoRender.class);
      return noRender.isEnabled() && noRender.nausea.getValue() ? 0.0F : MathHelper.lerp(delta, start, end);
   }

   @Redirect(
      method = {"Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"
      )
   )
   private void captureWorldRenderMatrix(
      WorldRenderer worldRenderer, ObjectAllocator allocator, RenderTickCounter tickCounter,
      boolean renderFlag, Camera camera, GameRenderer gameRenderer, Matrix4f worldMatrix, Matrix4f projectionMatrix
   ) {
      this.worldRenderMatrix = worldMatrix;
      RainLove rainLove = Southside.INSTANCE.getModuleManager().getModuleByClass(RainLove.class);
      rainLove.setRenderingWorld(true);
      try {
         worldRenderer.render(allocator, tickCounter, renderFlag, camera, gameRenderer, worldMatrix, projectionMatrix);
      } finally {
         rainLove.setRenderingWorld(false);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
         args = {"ldc=hand"}
      )}
   )
   private void renderWorldOverlays(RenderTickCounter tickCounter, CallbackInfo callbackInfo) {
      GlStateManagerUtil.currentSnapshot = null;
      GlStateManagerUtil.rootSnapshot.depthTestEnabled = GL11C.glIsEnabled(GL11C.GL_DEPTH_TEST);
      GlStateManagerUtil.rootSnapshot.blendEnabled = GL11C.glIsEnabled(GL11C.GL_BLEND);
      GlStateManagerUtil.rootSnapshot.cullEnabled = GL11C.glIsEnabled(GL11C.GL_CULL_FACE);
      GlStateManagerUtil.rootSnapshot.scissorEnabled = GL11C.glIsEnabled(GL11C.GL_SCISSOR_TEST);
      MatrixStack matrices = new MatrixStack();
      MultisampleFramebuffer.runWithMsaa(() -> {
         matrices.push();
         WorldRenderBatch.begin(matrices);
         Render3DEvent event = new Render3DEvent(this.camera, matrices, tickCounter.getTickDelta(false));
         Southside.INSTANCE.getEventBus().post(event);
         WorldRenderBatch.end();
         matrices.pop();
      });
      GlStateManagerUtil.currentSnapshot = null;
      if (GlStateManagerUtil.rootSnapshot.depthTestEnabled) {
         GlStateManager._enableDepthTest();
      } else {
         GlStateManager._disableDepthTest();
      }
      if (GlStateManagerUtil.rootSnapshot.blendEnabled) {
         GlStateManager._enableBlend();
      } else {
         GlStateManager._disableBlend();
      }
      if (GlStateManagerUtil.rootSnapshot.cullEnabled) {
         GlStateManager._enableCull();
      } else {
         GlStateManager._disableCull();
      }
      if (GlStateManagerUtil.rootSnapshot.scissorEnabled) {
         GlStateManager._enableScissorTest();
      } else {
         GlStateManager._disableScissorTest();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/GameRenderer;render(Lnet/minecraft/client/render/RenderTickCounter;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderSystem;clear(I)V",
         shift = Shift.BEFORE,
         ordinal = 1
      )}
   )
   public void renderScreenOverlays(RenderTickCounter tickCounter, boolean renderFlag, CallbackInfo callbackInfo) {
      DrawContext drawContext = new DrawContext(this.client, this.buffers.getEntityVertexConsumers());
      Render2DEvent event = new Render2DEvent(drawContext, tickCounter.getTickDelta(false));
      Southside.INSTANCE.getEventBus().post(event);
      drawContext.draw();
   }

   @Inject(
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z",
         opcode = 180,
         ordinal = 0
      )},
      method = {"Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"}
   )
   void onRenderWorldField(RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      WorldToScreen.updateMatrices(this.worldRenderMatrix, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix());
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/GameRenderer;tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onTiltViewWhenHurtHead(MatrixStack matrices, float tickDelta, CallbackInfo callbackInfo) {
      NoRender noRender = Southside.INSTANCE.getModuleManager().getModuleByClass(NoRender.class);
      if (noRender.isEnabled() && noRender.hurtCam.getValue()) {
         callbackInfo.cancel();
      }
   }

   @Shadow
   protected abstract void bobView(MatrixStack matrices, float tickDelta);

   @Shadow
   public abstract void tick();
}
