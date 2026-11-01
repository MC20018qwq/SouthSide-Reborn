package dev.southside.event;

import java.util.function.Consumer;

public class ConsumerEventListener<T> implements EventListener {
   public final Class<T> eventClass;
   public final int priority;
   public final Consumer<T> consumer;

   public ConsumerEventListener(Class<T> eventClass, Consumer<T> consumer) {
      this.eventClass = eventClass;
      this.priority = 0;
      this.consumer = consumer;
   }

   @Override
   public Class<T> getEventClass() {
      return this.eventClass;
   }

   @Override
   public int getPriority() {
      return this.priority;
   }

   @Override
   public boolean isStatic() {
      return false;
   }

   @Override
   @SuppressWarnings("unchecked")
   public void invoke(Object event) {
      this.consumer.accept((T)event);
   }
}
