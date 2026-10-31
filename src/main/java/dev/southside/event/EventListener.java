package dev.southside.event;

public interface EventListener {
   int getPriority();

   Class getEventClass();

   @Deprecated
   boolean isCancelled();

   void invoke(Object obj);
}
