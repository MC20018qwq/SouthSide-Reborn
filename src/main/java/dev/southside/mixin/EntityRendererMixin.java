package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.LineBreakFormattor;
import dev.southside.module.impl.render.NameTags;
import dev.southside.module.impl.render.NoRender;
import dev.southside.util.render.EntityRenderStateAccessor;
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
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
   @Shadow
   @Final
   protected EntityRenderDispatcher dispatcher;

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/EntityRenderer;renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderLabelIfPresentHead(S s, Text text, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Entity entity = null;
      if (s instanceof EntityRenderStateAccessor entityRenderStateAccessor) {
         entity = entityRenderStateAccessor.getEntity();
      }

      Class<NoRender> clazz = NoRender.class;
      Class clazz2 = clazz;
      NoRender noRender = (NoRender)moduleManager.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (entity instanceof ArmorStandEntity && noRender != null && noRender.isEnabled() && noRender.noArmorStands.getValue()) {
         callbackInfo.cancel();
      } else {
         Class<NameTags> clazz3 = NameTags.class;
         Class clazz4 = clazz3;
         NameTags nameTags = (NameTags)moduleManager.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow();
         if (nameTags != null && nameTags.isEnabled() && nameTags.hideVanillaName.getValue() && entity instanceof PlayerEntity) {
            callbackInfo.cancel();
         } else {
            Class<LineBreakFormattor> clazz5 = LineBreakFormattor.class;
            Class clazz6 = clazz5;
            LineBreakFormattor lineBreakFormattor = (LineBreakFormattor)moduleManager.modules
               .stream()
               .filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x))
               .findFirst()
               .orElseThrow();
            if (lineBreakFormattor != null && lineBreakFormattor.renderNameLabel(s, text, matrixStack, vertexConsumerProvider, n)) {
               callbackInfo.cancel();
            }
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/EntityRenderer;updateRenderState(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderStateTail(T t, S s, float f, CallbackInfo callbackInfo) {
      if (s instanceof EntityRenderStateAccessor entityRenderStateAccessor) {
         entityRenderStateAccessor.setEntity(t);
      }
   }
}
