package dev.southside.event;

public interface EventListener {
   int getPriority();

   Class<?> getEventClass();

   @Deprecated
   boolean isStatic();

   void invoke(Object event);
}
