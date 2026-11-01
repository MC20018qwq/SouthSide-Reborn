package dev.southside.render;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public class WingModel extends EntityModel<PlayerEntityRenderState> {
   public final ModelPart wing = this.root.getChild("wing");
   public final ModelPart wingTip = this.wing.getChild("wingtip");

   @Override
   public void setAngles(PlayerEntityRenderState state) {
   }

   public WingModel() {
      super(getTexturedModelData().createModel());
   }

   public void applyWingAnimation(float animationPhase) {
      this.wing.pitch = (float)Math.toRadians(-80.0) - (float)Math.cos((double)animationPhase) * 0.2F;
      this.wing.yaw = (float)Math.toRadians(20.0) + (float)Math.sin((double)animationPhase) * 0.4F;
      this.wing.roll = (float)Math.toRadians(20.0);
      this.wingTip.roll = -((float)(Math.sin((double)(animationPhase + 2.0F)) + 0.5)) * 0.75F;
   }

   public static TexturedModelData getTexturedModelData() {
      ModelData modelData = new ModelData();
      ModelPartData root = modelData.getRoot();
      ModelPartData wingPart = root.addChild(
         "wing",
         ModelPartBuilder.create().uv(0, 0).cuboid(-10.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F).uv(-10, 8).cuboid(-10.0F, 0.0F, 0.5F, 10.0F, 0.0F, 10.0F),
         ModelTransform.pivot(-2.0F, 0.0F, 0.0F)
      );
      wingPart.addChild(
         "wingtip",
         ModelPartBuilder.create().uv(0, 5).cuboid(-10.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F).uv(-10, 18).cuboid(-10.0F, 0.0F, 0.5F, 10.0F, 0.0F, 10.0F),
         ModelTransform.pivot(-10.0F, 0.0F, 0.0F)
      );
      return TexturedModelData.of(modelData, 30, 30);
   }
}
