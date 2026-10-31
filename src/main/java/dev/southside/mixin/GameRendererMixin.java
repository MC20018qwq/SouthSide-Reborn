package dev.southside.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.Southside;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.NoRender;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RaytraceUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.GlStateManagerUtil;
import dev.southside.util.render.SampleFramebuffer;
import dev.southside.util.render.ScissorBatcher;
import dev.southside.util.render.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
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
public abstract class GameRendererMixin {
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
   private Matrix4f M;

   @Shadow
   protected abstract void tiltViewWhenHurt(MatrixStack matrixStack, float f);

   @Redirect(
      method = {"Lnet/minecraft/client/render/GameRenderer;findCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;raycast(DFZ)Lnet/minecraft/util/hit/HitResult;"
      )
   )
   private HitResult redirectFindCrosshairTarget(Entity entity, double d, float f, boolean flag) {
      if (entity != this.client.player) {
         return entity.raycast(d, f, flag);
      } else {
         Rotation rotation = RotationUtil.getCurrentRotation() != null ? RotationUtil.getCurrentRotation() : new Rotation(entity.getYaw(f), entity.getPitch(f));
         Rotation rotation2 = rotation;
         Entity cameraEntity = RaytraceUtil.client.cameraEntity;
         BlockHitResult blockHitResult;
         if (cameraEntity == null) {
            blockHitResult = null;
         } else {
            Vec3d cameraPosVec = RaytraceUtil.client.player.getCameraPosVec(f);
            float f2 = MathHelper.cos(-rotation2.yaw * (float) (Math.PI / 180.0));
            float f3 = MathHelper.sin(-rotation2.yaw * (float) (Math.PI / 180.0));
            Rotation.getMarker();
            float f4 = MathHelper.cos(rotation2.pitch * (float) (Math.PI / 180.0));
            float f5 = MathHelper.sin(rotation2.pitch * (float) (Math.PI / 180.0));
            Vec3d vec3d = new Vec3d((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
            Vec3d vec3d2 = cameraPosVec.add(vec3d.x * d, vec3d.y * d, vec3d.z * d);
            ClientWorld clientWorld;
            Vec3d vec3d3;
            Vec3d vec3d4;
            ShapeType shapeType;
            FluidHandling fluidHandling;
            if (!flag) {
               ShapeType shapeType2 = ShapeType.OUTLINE;
               ClientWorld world = RaytraceUtil.client.world;
               fluidHandling = FluidHandling.NONE;
               shapeType = shapeType2;
               vec3d4 = vec3d2;
               vec3d3 = cameraPosVec;
               clientWorld = world;
            } else {
               fluidHandling = FluidHandling.ANY;
               shapeType = ShapeType.OUTLINE;
               vec3d4 = vec3d2;
               vec3d3 = cameraPosVec;
               clientWorld = RaytraceUtil.client.world;
            }

            blockHitResult = clientWorld.raycast(new RaycastContext(vec3d3, vec3d4, shapeType, fluidHandling, cameraEntity));
         }

         return blockHitResult;
      }
   }

   @Redirect(
      method = {"Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F"
      )
   )
   private float redirectRenderWorld(float f, float f2, float f3) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoRender> clazz = NoRender.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<NoRender> clazz3 = NoRender.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).nausea.getValue()) {
            return 0.0F;
         }
      }

      return MathHelper.lerp(f, f2, f3);
   }

   @Redirect(
      method = {"Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"
      )
   )
   private void redirectRenderWorld(
      WorldRenderer worldRenderer, ObjectAllocator objectAllocator, RenderTickCounter renderTickCounter, boolean flag, Camera camera, GameRenderer gameRenderer, Matrix4f matrix4f, Matrix4f matrix4f2
   ) {
      this.M = matrix4f;
      worldRenderer.render(objectAllocator, renderTickCounter, flag, camera, gameRenderer, matrix4f, matrix4f2);
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
         args = {"ldc=hand"}
      )}
   )
   private void onRenderWorldInvoke_string(RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      GlStateManagerUtil.currentSnapshot = null;
      GlStateManagerUtil.rootSnapshot.depthTestEnabled = GL11C.glIsEnabled(2929);
      GlStateManagerUtil.rootSnapshot.blendEnabled = GL11C.glIsEnabled(3042);
      GlStateManagerUtil.rootSnapshot.cullEnabled = GL11C.glIsEnabled(2884);
      GlStateManagerUtil.rootSnapshot.scissorEnabled = GL11C.glIsEnabled(3089);
      MatrixStack matrixStack = new MatrixStack();
      SampleFramebuffer.runWithMsaa(() -> {
         matrixStack.push();
         ScissorBatcher.begin(matrixStack);
         Render3DEvent render3DEvent = new Render3DEvent(this.camera, matrixStack, renderTickCounter.getTickDelta(false));
         Southside.INSTANCE.getEventBus().getFromArray(render3DEvent);
         ScissorBatcher.end();
         matrixStack.pop();
      });
      GlStateManagerUtil.currentSnapshot = null;
      boolean depthTestEnabled = GlStateManagerUtil.rootSnapshot.depthTestEnabled;
      if (depthTestEnabled) {
         GlStateManager._enableDepthTest();
      } else {
         GlStateManager._disableDepthTest();
      }

      depthTestEnabled = GlStateManagerUtil.rootSnapshot.blendEnabled;
      if (depthTestEnabled) {
         GlStateManager._enableBlend();
      } else {
         GlStateManager._disableBlend();
      }

      depthTestEnabled = GlStateManagerUtil.rootSnapshot.cullEnabled;
      if (depthTestEnabled) {
         GlStateManager._enableCull();
      } else {
         GlStateManager._disableCull();
      }

      depthTestEnabled = GlStateManagerUtil.rootSnapshot.scissorEnabled;
      if (depthTestEnabled) {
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
   public void onRenderInvoke(RenderTickCounter renderTickCounter, boolean flag, CallbackInfo callbackInfo) {
      DrawContext drawContext = new DrawContext(this.client, this.buffers.getEntityVertexConsumers());
      GameRendererRenderEvent gameRendererRenderEvent = new GameRendererRenderEvent(drawContext, renderTickCounter.getTickDelta(false));
      Southside.INSTANCE.getEventBus().getFromArray(gameRendererRenderEvent);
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
      WorldToScreen.updateMatrices(this.M, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix());
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/GameRenderer;tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onTiltViewWhenHurtHead(MatrixStack matrixStack, float f, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoRender> clazz = NoRender.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<NoRender> clazz3 = NoRender.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).hurtCam.getValue()) {
            callbackInfo.cancel();
         }
      }
   }

   @Shadow
   protected abstract void bobView(MatrixStack matrixStack, float f);

   @Shadow
   public abstract void tick();
}
