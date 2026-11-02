package dev.southside.mixin;

import java.util.List;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WorldListWidget.class)
public interface MenuWorldListAccessor {
    @Invoker("tryGet") List<LevelSummary> menuLoadedWorlds();
    @Accessor("levels") List<LevelSummary> menuVisibleWorlds();
    @Invoker("show") void menuShowWorlds(List<LevelSummary> worlds);
}
