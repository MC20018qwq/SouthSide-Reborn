package dev.southside.mixin.gui;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.input.TextInputManager;
import dev.southside.gui.menu.MenuScreens;
import net.minecraft.client.gui.DrawContext;
import dev.southside.utils.ChatUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent.Action;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class MixinScreen {
   @Inject(method = "renderWithTooltip", at = @At("TAIL"))
   private void renderPreedit(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
      if (!MenuScreens.renderingPage()) TextInputManager.INSTANCE.renderPreedit(context);
   }

   @Inject(
      method = "Lnet/minecraft/client/gui/screen/Screen;handleTextClick(Lnet/minecraft/text/Style;)Z",
      at = @At("HEAD"),
      cancellable = true
   )
   private void onHandleTextClickHead(Style style, CallbackInfoReturnable<Boolean> callback) {
      if (style == null || style.getClickEvent() == null) {
         return;
      }
      ClickEvent click = style.getClickEvent();
      if (click.getAction() != Action.RUN_COMMAND || !click.getValue().startsWith(".")) {
         return;
      }
      try {
         Southside.INSTANCE.getCommandManager().executeCommand(click.getValue().substring(1));
      } catch (CommandSyntaxException exception) {
         String message = exception.getMessage();
         if (message != null && MinecraftClient.getInstance().inGameHud != null) {
            MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
               Text.empty().append(ChatUtils.chatPrefix)
                  .append(Text.literal(message).setStyle(Style.EMPTY.withColor(Formatting.RED)))
            );
         }
      }
      callback.setReturnValue(true);
   }
}
