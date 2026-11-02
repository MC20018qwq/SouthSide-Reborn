package dev.southside.mixin;

import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldListWidget.WorldEntry.class)
public interface MenuWorldEntryAccessor {
    @Accessor("level") LevelSummary menuSummary();
}
