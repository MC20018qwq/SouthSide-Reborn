package dev.southside.mixin.accessors;

import net.minecraft.client.gui.screen.pack.PackListWidget;
import net.minecraft.client.gui.screen.pack.ResourcePackOrganizer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PackListWidget.ResourcePackEntry.class)
public interface PackEntryAccessor {
    @Accessor("pack") ResourcePackOrganizer.Pack pack();
}
