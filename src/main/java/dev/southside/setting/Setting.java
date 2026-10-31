package dev.southside.setting;

import com.google.gson.JsonObject;
import dev.southside.config.Configurable;
import dev.southside.config.Option;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

public abstract class Setting<V> implements SettingDescriptor {
   public final String name;
   public final V defaultValue;
   @SettingValue
   public V value;
   public transient Option option = null;
   public static boolean globalFlag;

   public void setValue(Object obj) {
      this.value = (V)obj;
      if (this.option != null) {
         this.option.fireChangeListeners();
      }
   }

   public V getValue() {
      return this.value;
   }

   public Object getDefaultValue() {
      return this.defaultValue;
   }

   public void resetToDefault() {

      try {
         this.value = this.defaultValue;
         Configurable.readFromJson(Configurable.writeToJson(new JsonObject(), this), this);
      } catch (Exception exception) {
         throw new RuntimeException(exception);
      }
   }

   public Setting(@NotNull String str, @NotNull Object obj) {
      this.name = Objects.requireNonNull(str);
      this.defaultValue = (V)obj;
      this.value = (V)obj;
      this.resetToDefault();
   }

   public String getName() {
      return this.name;
   }

   public static void setGlobalFlag(boolean flag) {
      globalFlag = flag;
   }
}
