package dev.southside.event;

public interface EventListener {
   int invoke();

   Class getEventClass();

   @Deprecated
   boolean isCancelled();

   void invoke(Object obj);
}
