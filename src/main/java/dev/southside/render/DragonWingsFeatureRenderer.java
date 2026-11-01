package dev.southside.render;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.PlayerAppearance;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class DragonWingsFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
   public final WingModel wingsModel = new WingModel();
   public static final Identifier WINGS_TEXTURE = Identifier.of(Southside.NAME.toLowerCase(), "textures/wings/wings.png");

   public void renderWingsModel(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
      Color wingColor = Color.getHSBColor((float)(System.currentTimeMillis() % 1000L) / 1000.0F, 0.8F, 1.0F);
      VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WINGS_TEXTURE));
      float animationPhase = (float)(System.currentTimeMillis() % 1000L) / 1000.0F * (float) Math.PI * 2.0F;
      this.wingsModel.applyWingAnimation(animationPhase);
      matrices.push();
      this.wingsModel.render(matrices, vertices, light, OverlayTexture.DEFAULT_UV, wingColor.getRGB());
      matrices.pop();
      matrices.push();
      matrices.scale(-1.0F, 1.0F, 1.0F);
      this.wingsModel.render(matrices, vertices, light, OverlayTexture.DEFAULT_UV, wingColor.getRGB());
      matrices.pop();
   }

   @Override
   public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntityRenderState state, float yawDegrees, float pitch) {
      this.renderWings(matrices, vertexConsumers, light, state, yawDegrees, pitch);
   }

   public DragonWingsFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
      super(context);
   }

   public void renderWings(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntityRenderState state, float yawDegrees, float pitch) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<PlayerAppearance> appearanceClass = PlayerAppearance.class;
      Class filterClass = appearanceClass;
      PlayerAppearance appearance = (PlayerAppearance)moduleManager.modules.stream().filter(module -> ModuleManager.hasExactClass(filterClass, module)).findFirst().orElseThrow();
      if (appearance.dragonWings.getValue() && appearance.isEnabled() && !state.invisible && state.id == MinecraftClient.getInstance().player.getId()) {
         matrices.push();
         this.getContextModel().body.rotate(matrices);
         matrices.translate(0.0, 0.1F, 0.125);
         float modelScale = 1.2F;
         matrices.scale(modelScale, modelScale, modelScale);
         this.renderWingsModel(matrices, vertexConsumers, light);
         matrices.pop();
      }
   }

   public void applyWingTransform(MatrixStack matrices, PlayerEntity player, float tickDelta) {
      double modelScale = 1.4;
      float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevBodyYaw, player.bodyYaw);
      matrices.scale((float)(-modelScale), (float)(-modelScale), (float)modelScale);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F + bodyYaw));
      matrices.translate(0.0, -1.25 / modelScale, 0.0);
      matrices.translate(0.0, 0.0, 0.2 / modelScale);
      if (player.isInSneakingPose()) {
         matrices.translate(0.0, 0.125 / modelScale, 0.0);
      }
   }
}
