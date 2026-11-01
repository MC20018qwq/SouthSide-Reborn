package dev.southside.event;

public interface IEventBus {
   void registerLambdaLookup(MethodListener.LambdaLookupProvider lookupProvider);

   boolean hasListeners(Class<?> eventClass);

   Object dispatch(Object event);

   Cancellable postCancellableEvent(Cancellable event);

   void registerListenerObject(Object receiver);

   void registerClassListeners(Class<?> listenerClass);

   void registerListener(EventListener listener);

   void unregisterListenerObject(Object receiver);

   void unregisterClassListeners(Class<?> listenerClass);

   void unregisterListener(EventListener listener);

   default Object post(Object event) {
      return this.dispatch(event);
   }

   default Object call(Object event) {
      return this.dispatch(event);
   }

   default Cancellable postCancellable(Cancellable event) {
      return this.postCancellableEvent(event);
   }

   default void subscribe(Object receiver) {
      this.registerListenerObject(receiver);
   }

   default void subscribeClass(Class<?> listenerClass) {
      this.registerClassListeners(listenerClass);
   }

   default void subscribeListener(EventListener listener) {
      this.registerListener(listener);
   }

   default void unsubscribe(Object receiver) {
      this.unregisterListenerObject(receiver);
   }

   default void unsubscribeClass(Class<?> listenerClass) {
      this.unregisterClassListeners(listenerClass);
   }

   default void unsubscribeListener(EventListener listener) {
      this.unregisterListener(listener);
   }
}
