package dev.southside.mixin.misc;

import dev.southside.world.MenuIslandWorld;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer {
    /**
     * @author Southside
     * @reason Skip spawn region preparation for the throwaway menu island world
     */
    @Inject(method = "prepareStartRegion", at = @At("HEAD"), cancellable = true)
    private void skipPrepareStartRegionForIsland(CallbackInfo ci) {
        if (MenuIslandWorld.isJoining()) {
            ci.cancel();
        }
    }
}
