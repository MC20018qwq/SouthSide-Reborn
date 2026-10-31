package dev.southside.event;

public interface IEventBus {
   default void postEvent(Object obj) {
      this.post(obj);
   }

   void unregisterListener(EventListener eventListener);

   boolean hasListeners(long l, Class clazz);

   void registerClassListeners(Class clazz);

   void post(Object obj);

   default void postArray(long l, Object obj) {
      this.registerListenerObject(obj);
   }

   Object dispatch(Object obj);

   default void registerClass(Class clazz) {
      this.registerClassListeners(clazz);
   }

   void registerLambdaListener(Object[] objs);

   void unregisterClassListeners(Class clazz);

   default void postEventKeyed(EventListener eventListener) {
      this.unregisterListener(eventListener);
   }

   default Cancellable postCancellable(Cancellable cancellable) {
      return this.postCancellableEvent(cancellable);
   }

   default void postEventKeyed2(EventListener eventListener) {
      this.registerListener(eventListener);
   }

   Cancellable postCancellableEvent(Cancellable cancellable);

   default void unregisterClass(Class clazz) {
      this.unregisterClassListeners(clazz);
   }

   void registerListenerObject(Object obj);

   default Object getFromArray(Object obj) {
      return this.dispatch(obj);
   }

   void registerListener(EventListener eventListener);
}
