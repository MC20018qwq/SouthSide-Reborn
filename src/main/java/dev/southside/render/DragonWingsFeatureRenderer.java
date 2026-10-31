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
   public static final Identifier identifier = Identifier.of(Southside.NAME.toLowerCase(), "textures/wings/wings.png");

   public void renderWingsModel(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n) {
      Color color = Color.getHSBColor((float)(System.currentTimeMillis() % 1000L) / 1000.0F, 0.8F, 1.0F);
      VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayer.getEntityCutoutNoCull(identifier));
      float f = (float)(System.currentTimeMillis() % 1000L) / 1000.0F * (float) Math.PI * 2.0F;
      this.wingsModel.applyWingAnimation(f);
      matrixStack.push();
      this.wingsModel.render(matrixStack, vertexConsumer, n, OverlayTexture.DEFAULT_UV, color.getRGB());
      matrixStack.pop();
      matrixStack.push();
      matrixStack.scale(-1.0F, 1.0F, 1.0F);
      this.wingsModel.render(matrixStack, vertexConsumer, n, OverlayTexture.DEFAULT_UV, color.getRGB());
      matrixStack.pop();
   }

   @Override
   public void render(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, PlayerEntityRenderState playerEntityRenderState, float f, float f2) {
      this.renderWings(matrixStack, vertexConsumerProvider, n, playerEntityRenderState, f, f2);
   }

   public DragonWingsFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> featureRendererContext) {
      super(featureRendererContext);
   }

   public void renderWings(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, PlayerEntityRenderState playerEntityRenderState, float f, float f2) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<PlayerAppearance> clazz = PlayerAppearance.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      PlayerAppearance playerAppearance = (PlayerAppearance)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (playerAppearance.dragonWings.getValue() && playerAppearance.isEnabled() && !playerEntityRenderState.invisible && playerEntityRenderState.id == MinecraftClient.getInstance().player.getId()) {
         matrixStack.push();
         this.getContextModel().body.rotate(matrixStack);
         matrixStack.translate(0.0, 0.1F, 0.125);
         float f3 = 1.2F;
         matrixStack.scale(f3, f3, f3);
         this.renderWingsModel(matrixStack, vertexConsumerProvider, n);
         matrixStack.pop();
      }
   }

   public void applyWingTransform(MatrixStack matrixStack, PlayerEntity playerEntity, float f) {
      double d = 1.4;
      float f2 = MathHelper.lerpAngleDegrees(f, playerEntity.prevBodyYaw, playerEntity.bodyYaw);
      matrixStack.scale((float)(-d), (float)(-d), (float)d);
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F + f2));
      matrixStack.translate(0.0, -1.25 / d, 0.0);
      matrixStack.translate(0.0, 0.0, 0.2 / d);
      if (playerEntity.isInSneakingPose()) {
         matrixStack.translate(0.0, 0.125 / d, 0.0);
      }
   }
}
