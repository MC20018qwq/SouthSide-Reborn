package dev.southside.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.util.ChatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent.Action;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Screen.class})
public class ScreenMixin {
   @Inject(
      method = {"Lnet/minecraft/client/gui/screen/Screen;handleTextClick(Lnet/minecraft/text/Style;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onHandleTextClickHead(Style style, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (style != null && style.getClickEvent() != null) {
         ClickEvent clickEvent = style.getClickEvent();
         if (clickEvent.getAction() == Action.RUN_COMMAND && clickEvent.getValue().startsWith(".")) {
            try {
               Southside.INSTANCE.getCommandManager().executeCommand(clickEvent.getValue().substring(1));
            } catch (CommandSyntaxException commandSyntaxException) {
               String message = commandSyntaxException.getMessage();
               long l = 110596345490130L;
               Object[] objs = new Object[0];
               String str = message;
               String str2 = str;
               Object[] objs2 = objs;
               if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                  ChatHud chatHud2 = chatHud;
                  String str3 = str2;
                  Object[] objs3 = objs2;
                  String str4 = str3;

                  for (Object obj : objs3) {
                     String str5;
                     String str6;
                     String str7;
                     if (obj != null) {
                        String str8 = "\\{}";
                        str7 = obj.toString();
                        str6 = str8;
                        str5 = str4;
                     } else {
                        str7 = "null";
                        str6 = "\\{}";
                        str5 = str4;
                     }

                     str4 = str5.replaceFirst(str6, str7);
                  }

                  chatHud2.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.RED))));
               }
            }

            callbackInfoReturnable.setReturnValue(true);
         }
      }
   }
}
