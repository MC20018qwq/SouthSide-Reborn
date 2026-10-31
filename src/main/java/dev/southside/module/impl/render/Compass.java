package dev.southside.module.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.render.SampleFramebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class Compass extends Module {
   public BooleanSetting compassOnly = new BooleanSetting("Compass Only", true);
   public BooleanSetting noPlayerOnly = new BooleanSetting("No Player Only", true);
   public boolean hasCompass = false;
   public BlockPos blockPos;
   public float lerpedYaw;
   public double lerpedX;
   public double lerpedZ;

   public Compass() {
      super(Category.Render, "Compass");
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      this.renderCompass(gameRendererRenderEvent.getDrawContext().getMatrices());
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         this.lerpedX = MathHelper.lerp((double)render3DEvent.tickDelta, Module.minecraftClient.player.lastRenderX, Module.minecraftClient.player.getX());
         this.lerpedZ = MathHelper.lerp((double)render3DEvent.tickDelta, Module.minecraftClient.player.lastRenderZ, Module.minecraftClient.player.getZ());
         this.lerpedYaw = MathHelper.lerp(render3DEvent.tickDelta, Module.minecraftClient.player.lastRenderYaw, Module.minecraftClient.player.renderYaw);
      }
   }

   public static void drawTriangle(MatrixStack matrixStack, float f, float f2, float f3, float f4, float f5) {
      Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
      float f6 = (float)255 / 255.0F;
      float f7 = (float)255 / 255.0F;
      float f8 = (float)255 / 255.0F;
      float f9 = (float)255 / 255.0F;
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      BufferBuilder bufferBuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(positionMatrix, f, f2, 0.0F).color(f7, f8, f9, f6);
      bufferBuilder.vertex(positionMatrix, f - f3 / f4, f2 + f3, 0.0F).color(f7, f8, f9, f6);
      bufferBuilder.vertex(positionMatrix, f, f2 + f3 / f5, 0.0F).color(f7, f8, f9, f6);
      bufferBuilder.vertex(positionMatrix, f + f3 / f4, f2 + f3, 0.0F).color(f7, f8, f9, f6);
      bufferBuilder.vertex(positionMatrix, f, f2, 0.0F).color(f7, f8, f9, f6);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public boolean hasOtherPlayers() {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (flag) {
         return false;
      } else {
         for (Entity entity : Module.minecraftClient.world.getEntities()) {
            if (entity != Module.minecraftClient.player && entity instanceof PlayerEntity) {
               return true;
            }
         }

         return false;
      }
   }

   public void renderCompass(MatrixStack matrixStack) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (this.hasCompass || !this.compassOnly.getValue()) {
            if (!this.hasOtherPlayers() || !this.noPlayerOnly.getValue()) {
               if (this.blockPos != null) {
                  float f = (float)(
                     Math.toDegrees(Math.atan2((double)this.blockPos.getZ() - this.lerpedZ, (double)this.blockPos.getX() - this.lerpedX))
                        - 90.0
                        - (double)this.lerpedYaw
                  );
                  float f2 = (float)Module.minecraftClient.getWindow().getScaledWidth() / 2.0F;
                  float f3 = (float)Module.minecraftClient.getWindow().getScaledHeight() / 2.0F;
                  SampleFramebuffer.runWithMsaa(() -> renderRotatedPointer(matrixStack, f2, f3, f));
               }
            }
         }
      }
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         this.blockPos = this.getWorldSpawnPos(Module.minecraftClient.world);

         for (int i = 0; i <= 44; i++) {
            if (Module.minecraftClient.player.getInventory().getStack(i).getItem() == Items.COMPASS) {
               this.hasCompass = true;
               return;
            }
         }

         this.hasCompass = false;
      }
   }

   public BlockPos getWorldSpawnPos(ClientWorld clientWorld) {
      return new BlockPos(clientWorld.getSpawnPos().getX(), clientWorld.getSpawnPos().getY(), clientWorld.getSpawnPos().getZ());
   }

   public static void renderRotatedPointer(MatrixStack matrixStack, float f, float f2, float f3) {
      matrixStack.push();
      matrixStack.translate(f, f2, 0.0F);
      matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f3));
      matrixStack.translate(-f, -f2, 0.0F);
      float f4 = f2 - 45.0F;
      long l = 38785637577964L;
      float f5 = 1.0F;
      float f6 = 2.0F;
      float f7 = 10.0F;
      float f8 = f4;
      drawTriangle(matrixStack, f, f8, f7, f6, f5);
      matrixStack.translate(f, f2, 0.0F);
      matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-f3));
      matrixStack.translate(-f, -f2, 0.0F);
      matrixStack.pop();
   }
}
