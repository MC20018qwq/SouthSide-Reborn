package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;

public final class PaperDollHudElement extends Hud {
   private static final float WIDTH = 64.0F;
   private static final float HEIGHT = 60.0F;
   private static final Quaternionf GUI_ROTATION = new Quaternionf()
      .rotationZ(MathHelper.PI).rotateX(-10.0F * MathHelper.RADIANS_PER_DEGREE);

   public final Switch alwaysShow = new Switch("Always Show", true);

   private final PlayerEntityRenderState renderState = new PlayerEntityRenderState();

   public PaperDollHudElement() {
      super(8.0F, 28.0F);
      resetPosition();
   }

   @Override
   public void draw(DrawContext context, UMatrixStack matrices, float x, float y, float scale, boolean preview) {
      ClientPlayerEntity player = client.player;
      if (client.world == null || player == null || player.isSpectator() || !player.isAlive() || player.isSleeping()) {
         return;
      }
      if (!preview && (client.options.hudHidden || !alwaysShow.getValue() && !isActive(player))) {
         return;
      }
      if (!(client.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerEntityRenderer renderer)) {
         return;
      }

      float tickDelta = client.getRenderTickCounter().getTickDelta(false);
      renderer.updateRenderState(player, renderState, tickDelta);
      float lean = renderState.isGliding ? renderState.getGlidingProgress() : renderState.leaningPitch;
      float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevBodyYaw, player.bodyYaw);
      // Adjust only the preview state so the doll faces a fixed camera while its head and limbs move.
      renderState.bodyYaw = 205.0F + 40.0F * lean;
      renderState.yawDegrees = MathHelper.clamp(MathHelper.wrapDegrees(player.getYaw(tickDelta) - bodyYaw), -60.0F, 60.0F);
      renderState.pitch = MathHelper.clamp(player.getPitch(tickDelta), -65.0F, 65.0F) * (1.0F - lean);
      renderState.applyFlyingRotation = false;
      renderState.displayName = null;
      renderState.playerName = null;
      renderState.invisible = false;
      renderState.invisibleToPlayer = false;
      renderState.hasOutline = false;

      float modelScale = 24.0F * scale / renderState.baseScale;
      float centerX = x + (WIDTH / 2.0F + (renderState.isSwimming ? 0.0F : 18.0F * lean)) * scale;
      float feetY = y + (HEIGHT - 5.0F - 22.0F * lean) * scale;
      context.draw();
      MatrixStack pose = context.getMatrices();
      pose.push();
      try {
         pose.translate(centerX, feetY, 50.0F);
         pose.scale(modelScale, modelScale, -modelScale);
         pose.multiply(GUI_ROTATION);
         DiffuseLighting.method_34742();
         context.draw(consumers -> renderer.render(renderState, pose, consumers, LightmapTextureManager.MAX_LIGHT_COORDINATE));
      } finally {
         pose.pop();
         DiffuseLighting.enableGuiDepthLighting();
      }
   }

   private static boolean isActive(ClientPlayerEntity player) {
      return player.limbAnimator.isLimbMoving() || player.isSprinting() || player.isInSneakingPose()
         || player.isSwimming() || player.isGliding() || !player.isOnGround() || player.isUsingItem() || player.handSwinging;
   }

   @Override
   public float getWidth(float scale, boolean preview) {
      return WIDTH * scale;
   }

   @Override
   public float getHeight(float scale, boolean preview) {
      return HEIGHT * scale;
   }
}
