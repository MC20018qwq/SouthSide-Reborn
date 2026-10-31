package dev.southside.util;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.KeyboardKeyPreEvent2;
import dev.southside.event.impl.MouseButtonEvent;
import dev.southside.module.Keybind;
import java.lang.reflect.Field;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class KeybindManager {
   public static final KeybindManager instance = new KeybindManager();
   public final ConcurrentHashMap<Entry<Field, Object>, Keybind> bindings = new ConcurrentHashMap<>();

   public void register(Field field, Object obj, Keybind keybind) {
      this.bindings.put(new KeybindManager.FieldEntry(this, field, obj), keybind);
   }

   @EventTarget
   public void onMouseButton(MouseButtonEvent mouseButtonEvent) {
      if (mouseButtonEvent.getAction() == 1) {
         for (Keybind keybind : this.bindings.values()) {
            if (keybind.isHeld()) {
               keybind.trigger();
            }
         }
      }
   }

   public void refresh() {
      for (Entry entry : this.bindings.keySet()) {
         if (entry.getValue() != null) {
            try {
               this.bindings.put(entry, (Keybind)((Field)entry.getKey()).get(entry.getValue()));
            } catch (IllegalAccessException illegalAccessException) {
            }
         }
      }
   }

   public void clear() {
      this.bindings.clear();
   }

   @EventTarget
   public void onKeyboardKeyPreEvent2(KeyboardKeyPreEvent2 keyboardKeyPreEvent2) {
      for (Keybind keybind : this.bindings.values()) {
         if (keybind.isHeld()) {
            keybind.trigger();
         }
      }
   }

   public static class FieldEntry implements Entry<Field, Object> {
      public final Field field;
      public final Object owner;

      @Override
      public Object getValue() {
         return this.owner;
      }

      @Override
      public Object setValue(Object obj) {
         return null;
      }

      FieldEntry(KeybindManager keybindManager, Field field, Object obj) {
         this.field = field;
         this.owner = obj;
      }

      public Field getKey() {
         return this.field;
      }
   }
}
