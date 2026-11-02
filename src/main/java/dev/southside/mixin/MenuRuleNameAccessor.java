package dev.southside.mixin;

import java.util.List;
import net.minecraft.client.gui.screen.world.EditGameRulesScreen;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditGameRulesScreen.NamedRuleWidget.class)
public interface MenuRuleNameAccessor {
    @Accessor("name") List<OrderedText> menuName();
}
