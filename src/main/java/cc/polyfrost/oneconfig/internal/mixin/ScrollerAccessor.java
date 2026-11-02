package cc.polyfrost.oneconfig.internal.mixin;

import net.minecraft.client.input.Scroller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Scroller.class})
public interface ScrollerAccessor {
   @Accessor("cumulVertical")
   double getCumulVertical();

   @Accessor("cumulHorizontal")
   double getCumulHorizontal();
}
