package dev.southside.mixin.block;

import dev.southside.Southside;
import dev.southside.event.events.EntityCollisionEvent;
import net.minecraft.block.BlockState;
import net.minecraft.block.CobwebBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({CobwebBlock.class})
public class MixinCobwebBlock {
   @Inject(
      method = {"Lnet/minecraft/block/CobwebBlock;onEntityCollision(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onOnEntityCollisionHead(BlockState blockState, World world, BlockPos blockPos, Entity entity, CallbackInfo callbackInfo) {
      EntityCollisionEvent entityCollisionEvent = new EntityCollisionEvent(blockState, world, blockPos, entity);
      Southside.INSTANCE.getEventBus().postCancellableEvent(entityCollisionEvent);
      if (entityCollisionEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
