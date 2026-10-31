package dev.southside.event;

import dev.southside.config.Configurable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import lombok.SneakyThrows;

public class EventBus implements IEventBus {
   public final Map<Object, List<EventListener>> listenersByTarget = new ConcurrentHashMap<>();
   public final Map<Class<?>, List<EventListener>> sharedListenersByClass = new ConcurrentHashMap<>();
   public final Map<Class<?>, List<EventListener>> listenersByEventClass = new ConcurrentHashMap<>();
   public final List<EventBus.LambdaListenerEntry> lambdaEntries = new ArrayList<>();
   public static Configurable[] configurableArray;

   public void addOrRemoveListener(EventListener eventListener, boolean flag) {
      if (flag) {
         if (eventListener.isCancelled()) {
            this.insertByPriority(this.listenersByEventClass.computeIfAbsent(eventListener.getEventClass(), EventBus::newListenerList), eventListener);
         }
      } else {
         this.insertByPriority(this.listenersByEventClass.computeIfAbsent(eventListener.getEventClass(), EventBus::newMarkerListenerList), eventListener);
      }
   }

   @Override
   public void registerClassListeners(Class clazz) {
      this.removeListeners(this.getListeners(clazz, null), true);
   }

   @Override
   public void registerListener(EventListener eventListener) {
      this.addOrRemoveListener(eventListener, false);
   }

   public void registerMethods(List list, Class clazz, Object obj) {
      getConfigurables();

      for (Method method : clazz.getDeclaredMethods()) {
         if (this.isEventListenerMethod(method)) {
            list.add(new MethodListener(75667948233303L, this.findLambdaLookupProvider(clazz), clazz, obj, method));
         }
      }

      if (clazz.getSuperclass() != null) {
         Class superclass = clazz.getSuperclass();
         this.registerMethods(list, superclass, obj);
      }
   }

   @SneakyThrows
   @Override
   public void registerLambdaListener(Object[] objs) {
      String str = "";
      MethodListener.LambdaLookupProvider lambdaLookupProvider = (MethodListener.LambdaLookupProvider)objs[1];
      List lambdaEntries = this.lambdaEntries;
      synchronized (lambdaEntries) {
         this.lambdaEntries.add(new EventBus.LambdaListenerEntry(str, lambdaLookupProvider));
      }
   }

   @Override
   public boolean hasListeners(long l, Class clazz) {
      List list = this.listenersByEventClass.get(clazz);
      List list2;
      if (l <= 0L) {
         list2 = list;
      } else {
         if (list == null) {
            return false;
         }

         list2 = list;
      }

      return !list2.isEmpty();
   }

   public List getListeners(Class clazz, Object obj) {
      getConfigurables();
      Function istMap = var3 -> this.buildListenerList(clazz, obj, var3);
      if (obj == null) {
         return this.sharedListenersByClass.computeIfAbsent(clazz, istMap);
      } else {
         for (Object obj2 : this.listenersByTarget.keySet()) {
            if (obj2 == obj) {
               return this.listenersByTarget.get(obj);
            }
         }

         List list = (List)istMap.apply(obj);
         this.listenersByTarget.put(obj, list);
         return list;
      }
   }

   public boolean isEventListenerMethod(Method method) {
      getConfigurables();
      if (!method.isAnnotationPresent(EventTarget.class)) {
         return false;
      } else if (method.getReturnType() != void.class) {
         return false;
      } else if (method.getParameterCount() != 1) {
         return false;
      } else {
         boolean flag;
         if (!method.getParameters()[0].getType().isPrimitive()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   @SneakyThrows
   public MethodListener.LambdaLookupProvider findLambdaLookupProvider(Class clazz) {
      List lambdaEntries = this.lambdaEntries;
      synchronized (lambdaEntries) {
         for (EventBus.LambdaListenerEntry lambdaListenerEntry : this.lambdaEntries) {
            if (clazz.getName().startsWith(lambdaListenerEntry.classPrefix)) {
               return lambdaListenerEntry.lookupProvider;
            }
         }
      }

      throw new NoLambdaListenerException(clazz);
   }

   public static List newMarkerListenerList(Class clazz) {
      return new CopyOnWriteArrayList<>();
   }

   @Override
   public void unregisterClassListeners(Class clazz) {
      this.registerListenerList(this.getListeners(clazz, null), true);
   }

   public List buildListenerList(Class clazz, Object obj, Object obj2) {
      CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
      this.registerMethods(copyOnWriteArrayList, clazz, obj);
      return copyOnWriteArrayList;
   }

   @Override
   public Object dispatch(Object obj) {
      getConfigurables();
      List<EventListener> eventListeners = this.listenersByEventClass.get(obj.getClass());
      if (eventListeners != null) {
         for (EventListener eventListener : eventListeners) {
            eventListener.invoke(obj);
         }
      }

      return obj;
   }

   @Override
   public void registerListenerObject(Object obj) {
      this.registerListenerList(this.getListeners(obj.getClass(), obj), false);
   }

   public static List newListenerList(Class clazz) {
      return new CopyOnWriteArrayList<>();
   }

   public static Configurable[] getConfigurables() {
      return configurableArray;
   }

   public void removeListeners(List<EventListener> eventListeners, boolean flag) {
      for (EventListener eventListener : eventListeners) {
         EventListener eventListener2 = eventListener;
         List list = this.listenersByEventClass.get(eventListener2.getEventClass());
         if (list != null) {
            if (flag) {
               if (eventListener2.isCancelled()) {
                  list.remove(eventListener2);
               }
            } else {
               list.remove(eventListener2);
            }
         }
      }
   }

   public static void setConfigurables(Configurable[] configurables) {
      configurableArray = configurables;
   }

   @Override
   public Cancellable postCancellableEvent(Cancellable cancellable) {
      List<EventListener> eventListeners = this.listenersByEventClass.get(cancellable.getClass());
      if (eventListeners != null) {
         cancellable.setCancelled(false);

         for (EventListener eventListener : eventListeners) {
            eventListener.invoke(cancellable);
            if (cancellable.isCancelled()) {
               break;
            }
         }
      }

      return cancellable;
   }

   @Override
   public void unregisterListener(EventListener eventListener) {
      EventListener eventListener2 = eventListener;
      boolean flag = false;
      List list = this.listenersByEventClass.get(eventListener2.getEventClass());
      if (list != null) {
         if (flag) {
            if (eventListener2.isCancelled()) {
               list.remove(eventListener2);
            }
         } else {
            list.remove(eventListener2);
         }
      }
   }

   @Override
   public void post(Object obj) {
      this.removeListeners(this.getListeners(obj.getClass(), obj), false);
   }

   public void registerListenerList(List<EventListener> eventListeners, boolean flag) {
      for (EventListener eventListener : eventListeners) {
         this.addOrRemoveListener(eventListener, flag);
      }
   }

   public void insertByPriority(List list, EventListener eventListener) {
      int n = 0;

      while (n < list.size() && eventListener.invoke() <= ((EventListener)list.get(n)).invoke()) {
         n++;
      }

      list.add(n, eventListener);
   }

   public static class LambdaListenerEntry {
      public final String classPrefix;
      public final MethodListener.LambdaLookupProvider lookupProvider;

      public LambdaListenerEntry(String str, MethodListener.LambdaLookupProvider lambdaLookupProvider) {
         this.classPrefix = str;
         this.lookupProvider = lambdaLookupProvider;
      }
   }
}
