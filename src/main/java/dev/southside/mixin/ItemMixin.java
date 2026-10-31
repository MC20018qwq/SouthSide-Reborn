package dev.southside.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.southside.util.player.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Item.class})
public class ItemMixin {
   @ModifyExpressionValue(
      method = {"Lnet/minecraft/item/Item;raycast(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/world/RaycastContext$FluidHandling;)Lnet/minecraft/util/hit/BlockHitResult;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;getYaw()F"
      )}
   )
   private static float modifyRaycast2(float f, World world, PlayerEntity playerEntity, FluidHandling fluidHandling) {
      if (playerEntity == MinecraftClient.getInstance().player) {
         float f2;
         if (RotationUtil.getCurrentRotation() != null) {
            f2 = RotationUtil.getCurrentRotation().yaw;
         } else {
            f2 = f;
         }

         return f2;
      } else {
         return f;
      }
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/item/Item;raycast(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/world/RaycastContext$FluidHandling;)Lnet/minecraft/util/hit/BlockHitResult;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;getPitch()F"
      )}
   )
   private static float modifyRaycast(float f, World world, PlayerEntity playerEntity, FluidHandling fluidHandling) {
      if (playerEntity == MinecraftClient.getInstance().player) {
         float f2;
         if (RotationUtil.getCurrentRotation() != null) {
            f2 = RotationUtil.getCurrentRotation().pitch;
         } else {
            f2 = f;
         }

         return f2;
      } else {
         return f;
      }
   }
}
