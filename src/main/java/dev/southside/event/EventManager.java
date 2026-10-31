package dev.southside.event;

import dev.southside.Southside;
import dev.southside.event.impl.Event_gq;
import dev.southside.event.impl.InitEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class EventManager {
   public static final EventManager instance = new EventManager();
   public static final Logger logger;
   public final IEventBus eventBus = Southside.INSTANCE.getEventBus();
   public static boolean direct;

   public void unregister(Object obj) {
      this.eventBus.unsubscribe(obj);
   }

   static {
      String str = "OneConfig/EventManager";
      logger = LogManager.getLogger(str);
   }

   public static void setDirect(boolean flag) {
      direct = flag;
   }

   public IEventBus getEventBus() {
      return this.eventBus;
   }

   public void postInitEvent() {
      this.post(new InitEvent());
   }

   public void register(Object obj) {
      this.eventBus.subscribe(obj);
   }

   public EventManager() {
      this.eventBus.registerListenerObject(this);
   }

   public void post(Object obj) {
      this.eventBus.dispatch(obj);
   }

   public void postShutdownEvent() {
      this.post(new Event_gq());
   }
}
