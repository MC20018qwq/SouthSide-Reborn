package dev.southside.mixin.accessors;

import java.util.List;
import net.minecraft.client.gui.screen.world.EditGameRulesScreen;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditGameRulesScreen.NamedRuleWidget.class)
public interface RuleNameWidgetAccessor {
    @Accessor("name") List<OrderedText> name();
}
