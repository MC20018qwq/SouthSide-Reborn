package dev.southside.event;

import dev.southside.Southside;
import dev.southside.event.events.ShutdownEvent;
import dev.southside.event.events.InitEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class EventManager {
   public static final EventManager instance = new EventManager();
   public static final Logger logger = LogManager.getLogger("OneConfig/EventManager");
   public final IEventBus eventBus = Southside.INSTANCE.getEventBus();

   public void unregister(Object obj) {
      this.eventBus.unsubscribe(obj);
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
      this.post(new ShutdownEvent());
   }
}
