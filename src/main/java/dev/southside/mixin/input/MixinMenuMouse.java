package dev.southside.mixin.input;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.southside.gui.menu.MenuScene;
import dev.southside.gui.menu.MenuScreens;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mouse.class)
public abstract class MixinMenuMouse {
    @WrapOperation(method = "onMouseButton", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseClicked(DDI)Z"))
    private boolean menuClick(Screen screen, double x, double y, int button, Operation<Boolean> original) {
        if (!MenuScreens.applies(screen)) return original.call(screen, x, y, button);
        var view = MenuScreens.viewport(screen);
        if (!view.contains(x, y)) return MenuScreens.clickScene(screen, x, y, button);
        return MenuScreens.page(screen).click(view.mouseX(x), view.mouseY(y), button);
    }

    @WrapOperation(method = "onMouseButton", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseReleased(DDI)Z"))
    private boolean menuRelease(Screen screen, double x, double y, int button, Operation<Boolean> original) {
        if (!MenuScreens.applies(screen)) return original.call(screen, x, y, button);
        if (MenuScene.INSTANCE.mouseReleased(button)) return true;
        var view = MenuScreens.viewport(screen);
        return MenuScreens.page(screen).release(view.mouseX(x), view.mouseY(y), button);
    }

    @WrapOperation(method = "onMouseScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDDD)Z"))
    private boolean menuScroll(Screen screen, double x, double y, double horizontal, double vertical, Operation<Boolean> original) {
        if (!MenuScreens.applies(screen)) return original.call(screen, x, y, horizontal, vertical);
        var view = MenuScreens.viewport(screen);
        if (!view.contains(x, y)) return false;
        return MenuScreens.page(screen).scroll(vertical);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseMoved(DD)V"))
    private void menuMove(Screen screen, double x, double y, Operation<Void> original) {
        if (MenuScreens.applies(screen)) {
            // Southside hit testing is performed against the displayed page layout.
        } else original.call(screen, x, y);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseDragged(DDIDD)Z"))
    private boolean menuDrag(Screen screen, double x, double y, int button, double deltaX, double deltaY, Operation<Boolean> original) {
        if (!MenuScreens.applies(screen)) return original.call(screen, x, y, button, deltaX, deltaY);
        if (MenuScene.INSTANCE.mouseDragged(deltaX, deltaY)) return true;
        var view = MenuScreens.viewport(screen);
        return MenuScreens.page(screen).drag(view.mouseX(x), view.mouseY(y), button, deltaX / view.scale(), deltaY / view.scale());
    }
}
