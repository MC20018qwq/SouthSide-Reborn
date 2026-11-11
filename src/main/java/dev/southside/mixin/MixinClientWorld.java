package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.events.AddEntityEvent;
import dev.southside.event.events.RemoveEntityEvent;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
public class MixinClientWorld {
   @Inject(
      method = {"Lnet/minecraft/client/world/ClientWorld;removeEntity(ILnet/minecraft/entity/Entity$RemovalReason;)V"},
      at = {@At("HEAD")}
   )
   private void onRemoveEntityHead(int entityId, RemovalReason removalReason, CallbackInfo callbackInfo) {
      ClientWorld clientWorld = (ClientWorld)(Object)this;
      Entity entityById = clientWorld.getEntityById(entityId);
      Southside.INSTANCE.getEventBus().post(new RemoveEntityEvent(entityById, removalReason, clientWorld));
   }

   @Inject(
      method = {"Lnet/minecraft/client/world/ClientWorld;addEntity(Lnet/minecraft/entity/Entity;)V"},
      at = {@At("RETURN")}
   )
   private void onAddEntityReturn(Entity entity, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().post(new AddEntityEvent(entity, (ClientWorld)(Object)this));
   }
}
