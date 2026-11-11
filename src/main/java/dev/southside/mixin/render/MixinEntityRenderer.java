package dev.southside.mixin.render;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.LineBreakFormatter;
import dev.southside.module.impl.render.NameTags;
import dev.southside.module.impl.render.NoRender;
import dev.southside.mixininterfaces.EntityRenderStateAccessor;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntityRenderer.class})
public abstract class MixinEntityRenderer<T extends Entity, S extends EntityRenderState> {
   @Shadow
   @Final
   protected EntityRenderDispatcher dispatcher;

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/EntityRenderer;renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderLabelIfPresentHead(S state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Entity entity = null;
      if (state instanceof EntityRenderStateAccessor accessor) {
         entity = accessor.getEntity();
      }

      NoRender noRender = moduleManager.getModuleByClass(NoRender.class);
      if (entity instanceof ArmorStandEntity && noRender.isEnabled() && noRender.noArmorStands.getValue()) {
         callbackInfo.cancel();
         return;
      }

      NameTags nameTags = moduleManager.getModuleByClass(NameTags.class);
      if (nameTags.isEnabled() && nameTags.hideVanillaName.getValue() && entity instanceof PlayerEntity) {
         callbackInfo.cancel();
         return;
      }

      LineBreakFormatter formatter = moduleManager.getModuleByClass(LineBreakFormatter.class);
      if (formatter.renderNameLabel(state, text, matrices, vertexConsumers, light)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/EntityRenderer;updateRenderState(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderStateTail(T entity, S state, float tickDelta, CallbackInfo callbackInfo) {
      if (state instanceof EntityRenderStateAccessor accessor) {
         accessor.setEntity(entity);
      }
   }
}
