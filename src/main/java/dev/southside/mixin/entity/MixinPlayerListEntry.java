package dev.southside.mixin.entity;

import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import dev.southside.netease.skin.NelSkins;
import dev.southside.mixininterfaces.PlayerSkinAccess;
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
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListEntry.class})
public abstract class MixinPlayerListEntry implements PlayerSkinAccess {
   @Shadow @Final @Mutable
   private Supplier<SkinTextures> texturesSupplier;

   @Override
   public void southside$setSkinTextures(Supplier<SkinTextures> textures) {
      this.texturesSupplier = textures;
   }

   @Unique
   private static boolean shouldUseDefaultSkins() {
      if (MinecraftClient.getInstance().isInSingleplayer() || MinecraftClient.getInstance().world == null) {
         return false;
      }
      PlayerListHud playerListHud = MinecraftClient.getInstance().inGameHud.getPlayerListHud();
      if (playerListHud == null) {
         return false;
      }
      Text header = playerListHud.header;
      return header != null && header.getString().toLowerCase(Locale.ROOT).contains("布吉岛");
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/PlayerListEntry;getSkinTextures()Lnet/minecraft/client/util/SkinTextures;"},
      at = {@At("TAIL")},
      cancellable = true
   )
   private void onGetSkinTexturesTail(CallbackInfoReturnable<SkinTextures> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == null) {
         return;
      }
      PlayerAppearance appearance = Southside.INSTANCE.getModuleManager().getModuleByClass(PlayerAppearance.class);
      if (!appearance.isEnabled()) {
         return;
      }
      PlayerListEntry entry = (PlayerListEntry)(Object)this;
      if (!entry.getProfile().getId().equals(MinecraftClient.getInstance().player.getGameProfile().getId())) {
         return;
      }
      if (appearance.getCapeTexture() == null) {
         return;
      }

      SkinTextures original = callbackInfoReturnable.getReturnValue();
      Identifier skinTexture = appearance.playerSkin.getValue() ? appearance.getSkinTexture() : original.texture();
      String textureUrl = original.textureUrl();
      Identifier capeTexture = appearance.clientCape.getValue() ? appearance.getCapeTexture() : original.capeTexture();
      Identifier elytraTexture = appearance.clientCape.getValue() ? appearance.getCapeTexture() : original.capeTexture();
      Model model = appearance.playerSkin.getValue() ? Model.SLIM : original.model();
      boolean secure = original.secure();
      callbackInfoReturnable.setReturnValue(new SkinTextures(skinTexture, textureUrl, capeTexture, elytraTexture, model, secure));
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/PlayerListEntry;texturesSupplier(Lcom/mojang/authlib/GameProfile;)Ljava/util/function/Supplier;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onTexturesSupplierHead(GameProfile profile, CallbackInfoReturnable<Supplier<SkinTextures>> callbackInfoReturnable) {
      Supplier<SkinTextures> nelSkins = NelSkins.texturesSupplier(profile);
      if (nelSkins != null) {
         callbackInfoReturnable.setReturnValue(nelSkins);
         return;
      }
      if (shouldUseDefaultSkins()) {
         SkinTextures defaultSkin = DefaultSkinHelper.getSkinTextures(profile);
         callbackInfoReturnable.setReturnValue(() -> defaultSkin);
         callbackInfoReturnable.cancel();
      }
   }
}
