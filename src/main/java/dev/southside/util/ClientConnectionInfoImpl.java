package dev.southside.util;

import net.minecraft.client.network.ClientPlayerEntity;

public class ClientConnectionInfoImpl implements ClientConnectionInfo {
   @Override
   public boolean isOnServer(long l) {
      Object[] objs = new Object[0];
      if (l >= 0L) {
         if (MinecraftUtil.getWorld() == null) {
            return false;
         }

         Object[] objs2 = new Object[0];
      }

      return !MinecraftUtil.getClient().isInSingleplayer();
   }

   @Override
   public boolean hasPlayer() {
      boolean flag;
      if (MinecraftUtil.getClient().player != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public String getServerBrand() {
      ClientPlayerEntity clientPlayerEntity = MinecraftUtil.getClient().player;
      return clientPlayerEntity == null ? null : clientPlayerEntity.networkHandler.getBrand();
   }
}
