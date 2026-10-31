package dev.southside.util;

public interface ClientConnectionInfo {
   boolean hasPlayer();

   boolean isOnServer(long l);

   String getServerBrand();
}
