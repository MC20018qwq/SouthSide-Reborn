package dev.southside.event;

import dev.southside.Southside;
import dev.southside.event.impl.Event_gq;
import dev.southside.event.impl.InitEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class EventManager {
   public static final EventManager instance = new EventManager();
   public static final Logger logger;
   public final IEventBus bus = Southside.INSTANCE.getEventBus();
   public static boolean direct;

   public void postDirect(Object obj) {
      this.bus.unsubscribe(obj);
   }

   static {
      String str = "OneConfig/EventManager";
      logger = LogManager.getLogger(str);
   }

   public static void setDirect(boolean flag) {
      direct = flag;
   }

   public IEventBus getBus() {
      return this.bus;
   }

   public void postInitEvent() {
      this.postEvent(new InitEvent());
   }

   public void postArray(Object obj) {
      this.bus.subscribe(82029067489848L, obj);
   }

   public EventManager() {
      this.bus.registerListenerObject(this);
   }

   public void postEvent(Object obj) {
      this.bus.dispatch(obj);
   }

   public void postShutdownEvent() {
      this.postEvent(new Event_gq());
   }
}
