package dev.southside.event;

import java.util.function.Consumer;

public class ConsumerEventListener<T> implements EventListener {
   public final Class<T> class_;
   public final int priority;
   public final Consumer<T> consumer;

   public ConsumerEventListener(long l, Class clazz, Consumer consumer) {
      this(clazz, consumer);
   }

   @Override
   public void invoke(Object obj) {
      this.consumer.accept((T)obj);
   }

   @Override
   public boolean isCancelled() {
      return false;
   }

   @Override
   public Class getEventClass() {
      return this.class_;
   }

   public ConsumerEventListener(Class clazz, Consumer consumer) {
      this.class_ = clazz;
      this.priority = 0;
      this.consumer = consumer;
   }

   @Override
   public int invoke() {
      return this.priority;
   }
}
