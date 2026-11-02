package dev.southside.mixin;

import net.minecraft.client.gui.screen.world.EditGameRulesScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditGameRulesScreen.RuleCategoryWidget.class)
public interface MenuRuleCategoryAccessor {
    @Accessor("name") Text menuName();
}
