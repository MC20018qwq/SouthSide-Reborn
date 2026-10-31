package dev.southside.mixin;

import dev.southside.netease.NelScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TitleScreen.class})
public abstract class TitleScreenMixin extends Screen {
   @Unique
   private static final int t = 24;
   @Unique
   private static final List<Text> x = List.of();

   protected TitleScreenMixin(Text text) {
      super(text);
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/screen/TitleScreen;init()V"},
      at = {@At("TAIL")}
   )
   private void onInitTail(CallbackInfo callbackInfo) {
      ButtonWidget buttonWidget = null;
      ArrayList<ButtonWidget> buttonWidgets = new ArrayList<>();

      for (Drawable drawable : this.drawables) {
         if (drawable instanceof ButtonWidget) {
            ButtonWidget buttonWidget2 = (ButtonWidget)drawable;
            Text message = buttonWidget2.getMessage();
            if (x.contains(message)) {
               buttonWidget2.setPosition(buttonWidget2.getX(), buttonWidget2.getY() + 12);
            } else if (message.equals(Text.translatable("menu.online"))) {
               buttonWidgets.add(buttonWidget2);
            } else if (message.equals(Text.translatable("menu.multiplayer"))) {
               buttonWidget = buttonWidget2;
            }
         }
      }

      for (ButtonWidget buttonWidget3 : buttonWidgets) {
         this.remove(buttonWidget3);
      }

      if (buttonWidget != null) {
         int y = buttonWidget.getY();
         this.addDrawableChild(
            ButtonWidget.builder(Text.literal("NEL"), this::lambda$modifyAll$0).dimensions(this.width / 2 - 100, y + 24, 200, 20).build()
         );
      }
   }

   private void lambda$modifyAll$0(ButtonWidget buttonWidget) {
      this.client.setScreen(NelScreen.getInstance());
   }
}
