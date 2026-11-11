package dev.southside.mixin.misc;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.southside.utils.rotation.RotationUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Item.class})
public class MixinItem {
   @ModifyExpressionValue(
      method = {"Lnet/minecraft/item/Item;raycast(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/world/RaycastContext$FluidHandling;)Lnet/minecraft/util/hit/BlockHitResult;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;getYaw()F"
      )}
   )
   private static float modifyRaycastYaw(float originalYaw, World world, PlayerEntity playerEntity, FluidHandling fluidHandling) {
      if (playerEntity == MinecraftClient.getInstance().player) {
         return RotationUtils.getRotation() != null ? RotationUtils.getRotation().yaw : originalYaw;
      } else {
         return originalYaw;
      }
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/item/Item;raycast(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/world/RaycastContext$FluidHandling;)Lnet/minecraft/util/hit/BlockHitResult;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;getPitch()F"
      )}
   )
   private static float modifyRaycastPitch(float originalPitch, World world, PlayerEntity playerEntity, FluidHandling fluidHandling) {
      if (playerEntity == MinecraftClient.getInstance().player) {
         return RotationUtils.getRotation() != null ? RotationUtils.getRotation().pitch : originalPitch;
      } else {
         return originalPitch;
      }
   }
}
