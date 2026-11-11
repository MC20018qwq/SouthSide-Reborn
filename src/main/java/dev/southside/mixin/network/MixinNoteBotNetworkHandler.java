package dev.southside.mixin.network;

import dev.southside.Southside;
import dev.southside.utils.notebot.NoteBotTransport;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class MixinNoteBotNetworkHandler {
    @Inject(method = "onBlockUpdate", at = @At("TAIL"))
    private void appliedBlock(BlockUpdateS2CPacket packet, CallbackInfo ci) {
        if (!NoteBotTransport.isTracking()) return;
        Southside.INSTANCE.getEventBus().post(new NoteBotTransport.Applied(packet));
    }

    @Inject(method = "onChunkDeltaUpdate", at = @At("TAIL"))
    private void appliedBlocks(ChunkDeltaUpdateS2CPacket packet, CallbackInfo ci) {
        if (!NoteBotTransport.isTracking()) return;
        Southside.INSTANCE.getEventBus().post(new NoteBotTransport.Applied(packet));
    }

    @Inject(method = "onPlayerActionResponse", at = @At("TAIL"))
    private void appliedSequence(PlayerActionResponseS2CPacket packet, CallbackInfo ci) {
        if (!NoteBotTransport.isTracking()) return;
        Southside.INSTANCE.getEventBus().post(new NoteBotTransport.Applied(packet));
    }

    @Inject(method = "onPlayerPositionLook", at = @At("TAIL"))
    private void appliedCorrection(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        if (!NoteBotTransport.isTracking()) return;
        NoteBotTransport.invalidate();
        Southside.INSTANCE.getEventBus().post(new NoteBotTransport.Applied(packet));
    }
}
