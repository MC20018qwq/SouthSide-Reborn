package dev.southside.mixin;

import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public interface MenuServerEntryAccessor {
    @Invoker("update") void menuUpdateStatus();
    @Invoker("method_20138") void menuPing();
}
