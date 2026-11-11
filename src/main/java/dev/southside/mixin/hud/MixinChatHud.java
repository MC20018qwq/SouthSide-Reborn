package dev.southside.mixin.hud;

import dev.southside.Southside;
import dev.southside.gui.hud.ChatRenderer;
import dev.southside.module.impl.render.Chatting;
import dev.southside.utils.MinecraftInstance;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChatHud.class})
public abstract class MixinChatHud {
   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/ChatHud;render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderHead(DrawContext drawContext, int currentTick, int mouseX, int mouseY, boolean focused, CallbackInfo callbackInfo) {
      if (MinecraftInstance.client.world != null) {
         Chatting chatting = Southside.INSTANCE.getModuleManager().getModuleByClass(Chatting.class);
         if (chatting.isEnabled()) {
            callbackInfo.cancel();
            ChatRenderer.renderChat(drawContext, currentTick, mouseX, mouseY);
         }
      }
   }

   @Shadow
   public abstract int getWidth();
}
