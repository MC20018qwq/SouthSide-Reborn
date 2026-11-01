package dev.southside.utils;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

public class FabricPlatform implements ClientPlatform {
   @Override
   public ClientPlatform.ModLoaderType getModLoader() {
      return ClientPlatform.ModLoaderType.FABRIC;
   }

   @Override
   public boolean isOnClientThread() {
      return MinecraftClient.getInstance().isOnThread();
   }

   @Override
   public int getBuildNumber() {
      return 12040;
   }

   @Override
   public boolean isDevelopmentEnvironment() {
      return FabricLoader.getInstance().isDevelopmentEnvironment();
   }
}
