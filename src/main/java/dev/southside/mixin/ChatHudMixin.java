package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.hud.ChatRenderer;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.Chatting;
import dev.southside.util.MinecraftInstance;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChatHud.class})
public abstract class ChatHudMixin {
   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/ChatHud;render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderHead(DrawContext drawContext, int n, int n2, int n3, boolean flag, CallbackInfo callbackInfo) {
      if (MinecraftInstance.client.world != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Chatting> clazz = Chatting.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (((Chatting)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
            callbackInfo.cancel();
            ChatRenderer.renderChat(drawContext, n, n2, n3);
         }
      }
   }

   @Shadow
   public abstract int getWidth();
}
