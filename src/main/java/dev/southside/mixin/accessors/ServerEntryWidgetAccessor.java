package dev.southside.mixin.accessors;

import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public interface ServerEntryWidgetAccessor {
    @Invoker("update") void updateStatus();
    @Invoker("method_20138") void ping();
}
