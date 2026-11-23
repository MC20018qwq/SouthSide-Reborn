package dev.southside.mixin.accessors;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Reuse vanilla's legacy skin layout and opacity conversion for local NEL PNGs. */
@Mixin(PlayerSkinTextureDownloader.class)
public interface PlayerSkinTextureDownloaderAccessor {
    @Invoker("remapTexture")
    static NativeImage southside$remapTexture(NativeImage image, String name) {
        throw new AssertionError();
    }
}
