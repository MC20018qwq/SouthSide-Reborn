package dev.southside.mixin.render;

import dev.southside.module.impl.render.BrokenClouds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.CloudRenderer;
import net.minecraft.client.render.CloudRenderer.CloudCells;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CloudRenderer.class)
public abstract class MixinCloudRenderer {
   @Shadow private CloudCells cells;

   @Shadow
   private static int unpackColor(long cell) {
      throw new AssertionError();
   }

   @Inject(method = "buildCloudCells", at = @At("HEAD"), cancellable = true)
   private void buildBrokenClouds(@Coerce Object viewMode, BufferBuilder buffer, int centerX, int centerZ,
                                  int bottomColor, int topColor, int sideColor, int darkSideColor,
                                  boolean fancy, CallbackInfo ci) {
      if (fancy || cells == null || !BrokenClouds.shouldRender()) {
         return;
      }

      float cellSize = 12.0F;
      float segmentSize = 4.0F * cellSize;
      float farPlane = MinecraftClient.getInstance().gameRenderer.getFarPlaneDistance();
      int radius = Math.max(32, MathHelper.ceil(farPlane / cellSize));
      float stretch = segmentSize * MathHelper.ceil(2.0F * farPlane / segmentSize);
      stretch = Math.max(stretch, radius * cellSize);
      long[] pattern = cells.cells();
      int width = cells.width();
      int height = cells.height();
      for (int z = -radius; z <= radius; z++) {
         // The old float UVs stopped varying along X. Reuse one column all the way across.
         long cell = pattern[Math.floorMod(centerZ + z, height) * width];
         if (cell == 0L) {
            continue;
         }
         int color = ColorHelper.mix(topColor, unpackColor(cell));
         float nearZ = z * cellSize;
         float farZ = nearZ + cellSize;
         // Subdivide the strips so the vanilla shader still interpolates fog near the camera.
         for (float x = -stretch; x < stretch; x += segmentSize) {
            float nextX = Math.min(x + segmentSize, stretch);
            buffer.vertex(x, 0.0F, nearZ).color(color);
            buffer.vertex(x, 0.0F, farZ).color(color);
            buffer.vertex(nextX, 0.0F, farZ).color(color);
            buffer.vertex(nextX, 0.0F, nearZ).color(color);
         }
      }
      ci.cancel();
   }
}
