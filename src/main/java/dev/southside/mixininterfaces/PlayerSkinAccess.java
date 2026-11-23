package dev.southside.mixininterfaces;

import java.util.function.Supplier;
import net.minecraft.client.util.SkinTextures;

/** Refresh an existing player-list entry without losing its game/chat/TAB state. */
public interface PlayerSkinAccess {
    void southside$setSkinTextures(Supplier<SkinTextures> textures);
}
