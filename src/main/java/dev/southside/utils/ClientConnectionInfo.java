package dev.southside.utils;

public interface ClientConnectionInfo {
   boolean hasPlayer();

   boolean isOnServer(long l);

   String getServerBrand();
}
