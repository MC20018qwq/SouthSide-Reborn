package dev.southside.event;

public interface IEventBus {
   default void unsubscribe(Object obj) {
      this.unregisterListenerObject(obj);
   }

   void unregisterListener(EventListener eventListener);

   boolean hasListeners(long l, Class clazz);

   void unregisterClassListeners(Class clazz);

   void unregisterListenerObject(Object obj);

   default void subscribe(Object obj) {
      this.registerListenerObject(obj);
   }

   Object dispatch(Object obj);

   default Object call(Object event) {
      return this.dispatch(event);
   }

   default void unsubscribeClass(Class clazz) {
      this.unregisterClassListeners(clazz);
   }

   void registerLambdaLookup(MethodListener.LambdaLookupProvider lookupProvider);

   void registerClassListeners(Class clazz);

   default void unsubscribeListener(EventListener eventListener) {
      this.unregisterListener(eventListener);
   }

   default Cancellable postCancellable(Cancellable cancellable) {
      return this.postCancellableEvent(cancellable);
   }

   default void subscribeListener(EventListener eventListener) {
      this.registerListener(eventListener);
   }

   Cancellable postCancellableEvent(Cancellable cancellable);

   default void subscribeClass(Class clazz) {
      this.registerClassListeners(clazz);
   }

   void registerListenerObject(Object obj);

   default Object post(Object obj) {
      return this.dispatch(obj);
   }

   void registerListener(EventListener eventListener);
}
