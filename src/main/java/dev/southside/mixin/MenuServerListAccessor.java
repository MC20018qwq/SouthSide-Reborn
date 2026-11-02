package dev.southside.mixin;

import java.util.concurrent.ThreadPoolExecutor;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MultiplayerServerListWidget.class)
public interface MenuServerListAccessor {
    @Accessor("SERVER_PINGER_THREAD_POOL")
    static ThreadPoolExecutor menuPinger() { throw new AssertionError(); }
}
