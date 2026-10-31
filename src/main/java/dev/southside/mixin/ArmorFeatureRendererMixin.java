package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.NoRender;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ArmorFeatureRenderer.class})
public class ArmorFeatureRendererMixin<S extends BipedEntityRenderState, M extends BipedEntityModel<S>, A extends BipedEntityModel<S>> {
   @Inject(
      method = {"Lnet/minecraft/client/render/entity/feature/ArmorFeatureRenderer;renderArmor(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EquipmentSlot;ILnet/minecraft/client/render/entity/model/BipedEntityModel;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderArmorHead(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, ItemStack itemStack, EquipmentSlot equipmentSlot, int n, A a, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoRender> clazz = NoRender.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<NoRender> clazz3 = NoRender.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).armor.getValue()) {
            callbackInfo.cancel();
         }
      }
   }
}
