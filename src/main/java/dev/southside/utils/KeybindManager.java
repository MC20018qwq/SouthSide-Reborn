package dev.southside.utils;

import dev.southside.orbit.EventHandler;
import dev.southside.event.events.KeyInputEvent;
import dev.southside.event.events.MouseButtonEvent;
import dev.southside.module.Keybind;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeybindManager {
   public static final KeybindManager instance = new KeybindManager();
   private final ConcurrentHashMap<FieldBinding, Keybind> bindings = new ConcurrentHashMap<>();

   public static boolean isPhysicallyPressed(KeyBinding binding) {
      InputUtil.Key key = InputUtil.fromTranslationKey(binding.getBoundKeyTranslationKey());
      long window = MinecraftClient.getInstance().getWindow().getHandle();
      int code = key.getCode();
      if (key.getCategory() == InputUtil.Type.MOUSE) {
         return code >= 0 && code <= GLFW.GLFW_MOUSE_BUTTON_LAST
            && GLFW.glfwGetMouseButton(window, code) == GLFW.GLFW_PRESS;
      }
      if (key.getCategory() == InputUtil.Type.KEYSYM) {
         return code >= GLFW.GLFW_KEY_SPACE && code <= GLFW.GLFW_KEY_LAST
            && GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS;
      }
      return binding.isPressed();
   }

   public void register(Field field, Object receiver, Keybind keybind) {
      this.bindings.put(new FieldBinding(field, receiver), keybind);
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (event.getAction() == 1) {
         this.triggerHeldBindings();
      }
   }

   public void refresh() {
      for (FieldBinding binding : this.bindings.keySet()) {
         if (binding.owner != null) {
            try {
               this.bindings.put(binding, (Keybind)binding.field.get(binding.owner));
            } catch (IllegalAccessException ignored) {
            }
         }
      }
   }

   public void clear() {
      this.bindings.clear();
   }

   @EventHandler
   public void onKeyInput(KeyInputEvent event) {
      this.triggerHeldBindings();
   }

   private void triggerHeldBindings() {
      for (Keybind keybind : this.bindings.values()) {
         if (keybind.isHeld()) {
            keybind.trigger();
         }
      }
   }

   private static final class FieldBinding {
      private final Field field;
      private final Object owner;

      private FieldBinding(Field field, Object receiver) {
         this.field = field;
         this.owner = receiver;
      }
   }
}
