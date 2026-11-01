package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.event.events.Render2DEvent;
import dev.southside.event.events.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.render.MultisampleFramebuffer;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class Compass extends Module {
   public final Switch compassOnly = new Switch("Compass Only", true);
   public final Switch noPlayerOnly = new Switch("No Player Only", true);
   private boolean hasCompass;
   private BlockPos spawnPosition;
   private float interpolatedYaw;
   private double interpolatedX;
   private double interpolatedZ;

   public Compass() {
      super(Category.Render, "Compass");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player != null && mc.world != null) {
         interpolatedX = MathHelper.lerp(event.tickDelta, mc.player.lastRenderX, mc.player.getX());
         interpolatedZ = MathHelper.lerp(event.tickDelta, mc.player.lastRenderZ, mc.player.getZ());
         interpolatedYaw = MathHelper.lerp(event.tickDelta, mc.player.lastRenderYaw, mc.player.renderYaw);
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (mc.player == null || mc.world == null) {
         hasCompass = false;
         spawnPosition = null;
         return;
      }
      spawnPosition = mc.world.getSpawnPos().toImmutable();
      hasCompass = false;
      for (int slot = 0; slot < mc.player.getInventory().size(); slot++) {
         if (mc.player.getInventory().getStack(slot).isOf(Items.COMPASS)) {
            hasCompass = true;
            break;
         }
      }
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      if (mc.player == null || mc.world == null || spawnPosition == null || compassOnly.getValue() && !hasCompass
         || noPlayerOnly.getValue() && mc.world.getPlayers().stream().anyMatch(player -> player != mc.player)) {
         return;
      }
      float angle = (float)(Math.toDegrees(Math.atan2(spawnPosition.getZ() - interpolatedZ,
         spawnPosition.getX() - interpolatedX)) - 90.0 - interpolatedYaw);
      float centerX = mc.getWindow().getScaledWidth() / 2.0F;
      float centerY = mc.getWindow().getScaledHeight() / 2.0F;
      MultisampleFramebuffer.runWithMsaa(() -> drawPointer(event.getDrawContext().getMatrices(), centerX, centerY, angle));
   }

   private void drawPointer(MatrixStack matrices, float centerX, float centerY, float angle) {
      matrices.push();
      try {
         matrices.translate(centerX, centerY, 0.0F);
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
         matrices.translate(-centerX, -centerY, 0.0F);
         Matrix4f matrix = matrices.peek().getPositionMatrix();
         float top = centerY - 45.0F;
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
         buffer.vertex(matrix, centerX, top, 0.0F).color(-1);
         buffer.vertex(matrix, centerX - 5.0F, top + 10.0F, 0.0F).color(-1);
         buffer.vertex(matrix, centerX, top + 10.0F, 0.0F).color(-1);
         buffer.vertex(matrix, centerX + 5.0F, top + 10.0F, 0.0F).color(-1);
         BufferRenderer.drawWithGlobalProgram(buffer.end());
      } finally {
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         matrices.pop();
      }
   }
}
