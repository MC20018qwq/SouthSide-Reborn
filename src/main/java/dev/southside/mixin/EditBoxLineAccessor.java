package dev.southside.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.gui.EditBox$Substring")
public interface EditBoxLineAccessor {
    @Accessor("beginIndex") int getBeginIndex();
}
