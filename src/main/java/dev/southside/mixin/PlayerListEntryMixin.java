package dev.southside.mixin;

import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.PlayerAppearance;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.SkinTextures.Model;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListEntry.class})
public abstract class PlayerListEntryMixin {
   private static boolean A() {
      if (MinecraftClient.getInstance().isInSingleplayer()) {
         return false;
      } else if (MinecraftClient.getInstance().world == null) {
         return false;
      } else {
         PlayerListHud playerListHud = MinecraftClient.getInstance().inGameHud.getPlayerListHud();
         if (playerListHud == null) {
            return false;
         } else {
            Text header = playerListHud.header;
            return header == null ? false : header.getString().toLowerCase(Locale.ROOT).contains("布吉岛");
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/PlayerListEntry;getSkinTextures()Lnet/minecraft/client/util/SkinTextures;"},
      at = {@At("TAIL")},
      cancellable = true
   )
   private void onGetSkinTexturesTail(CallbackInfoReturnable<SkinTextures> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<PlayerAppearance> clazz = PlayerAppearance.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         PlayerAppearance playerAppearance = (PlayerAppearance)moduleManager2.modules
            .stream()
            .filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x))
            .findFirst()
            .orElseThrow();
         if (playerAppearance.isEnabled()) {
            PlayerListEntry playerListEntry = (PlayerListEntry)(Object)this;
            if (playerListEntry.getProfile().getId().equals(MinecraftClient.getInstance().player.getGameProfile().getId())) {
               if (playerAppearance.getCapeTexture() == null && playerAppearance.getCapeTexture() == null) {
                  return;
               }

               SkinTextures returnValue = (SkinTextures)callbackInfoReturnable.getReturnValue();
               Identifier identifier;
               if (playerAppearance.playerSkin.getValue()) {
                  identifier = playerAppearance.getSkinTexture();
               } else {
                  identifier = returnValue.texture();
               }

               String str = returnValue.textureUrl();
               Identifier identifier2;
               String str2;
               Identifier identifier3;
               if (!playerAppearance.clientCape.getValue()) {
                  String str3 = str;
                  identifier3 = returnValue.capeTexture();
                  str2 = str3;
                  identifier2 = identifier;
               } else {
                  identifier3 = playerAppearance.getCapeTexture();
                  str2 = str;
                  identifier2 = identifier;
               }

               Identifier identifier4;
               String str4;
               Identifier identifier5;
               Identifier identifier6;
               if (!playerAppearance.clientCape.getValue()) {
                  identifier6 = returnValue.capeTexture();
                  identifier5 = identifier3;
                  str4 = str2;
                  identifier4 = identifier2;
               } else {
                  identifier6 = playerAppearance.getCapeTexture();
                  identifier5 = identifier3;
                  str4 = str2;
                  identifier4 = identifier2;
               }

               Identifier identifier7;
               String str5;
               Identifier identifier8;
               Identifier identifier9;
               Model model;
               if (!playerAppearance.playerSkin.getValue()) {
                  model = returnValue.model();
                  identifier9 = identifier6;
                  identifier8 = identifier5;
                  str5 = str4;
                  identifier7 = identifier4;
               } else {
                  model = Model.SLIM;
                  identifier9 = identifier6;
                  identifier8 = identifier5;
                  str5 = str4;
                  identifier7 = identifier4;
               }

               boolean flag = returnValue.secure();
               SkinTextures skinTextures = new SkinTextures(identifier7, str5, identifier8, identifier9, model, flag);
               callbackInfoReturnable.setReturnValue(skinTextures);
            }
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/PlayerListEntry;texturesSupplier(Lcom/mojang/authlib/GameProfile;)Ljava/util/function/Supplier;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onTexturesSupplierHead(GameProfile gameProfile, CallbackInfoReturnable<Supplier<SkinTextures>> callbackInfoReturnable) {
      if (A()) {
         SkinTextures skinTextures = DefaultSkinHelper.getSkinTextures(gameProfile);
         callbackInfoReturnable.setReturnValue(() -> skinTextures);
         callbackInfoReturnable.cancel();
      }
   }
}
