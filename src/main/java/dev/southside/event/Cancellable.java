package dev.southside.event;

public interface Cancellable {
   boolean isCancelled();

   void setCancelled(boolean flag);

   default void cancel() {
      this.setCancelled(true);
   }
}
