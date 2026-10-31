package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.impl.AddEntityEvent;
import dev.southside.event.impl.RemoveEntityEvent;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
public class ClientWorldMixin {
   @Inject(
      method = {"Lnet/minecraft/client/world/ClientWorld;removeEntity(ILnet/minecraft/entity/Entity$RemovalReason;)V"},
      at = {@At("HEAD")}
   )
   private void onRemoveEntityHead(int n, RemovalReason removalReason, CallbackInfo callbackInfo) {
      ClientWorld clientWorld = (ClientWorld)(Object)this;
      Entity entityById = clientWorld.getEntityById(n);
      Southside.INSTANCE.getEventBus().getFromArray(new RemoveEntityEvent(entityById, removalReason, clientWorld));
   }

   @Inject(
      method = {"Lnet/minecraft/client/world/ClientWorld;addEntity(Lnet/minecraft/entity/Entity;)V"},
      at = {@At("RETURN")}
   )
   private void onAddEntityReturn(Entity entity, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new AddEntityEvent(entity, (ClientWorld)(Object)this));
   }
}
