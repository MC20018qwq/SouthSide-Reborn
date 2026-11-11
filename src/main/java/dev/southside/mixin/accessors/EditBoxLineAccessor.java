package dev.southside.mixin.accessors;

import net.minecraft.client.gui.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditBox.Substring.class)
public interface EditBoxLineAccessor {
    @Accessor("beginIndex") int getBeginIndex();
}
