package cc.polyfrost.oneconfig.config.options;

import com.google.gson.JsonObject;
import dev.southside.config.Configurable;
import cc.polyfrost.oneconfig.config.elements.BasicOption;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

public abstract class Option<V> implements IOption {
   public final String name;
   public final V defaultValue;
   public V value;
   public transient BasicOption option = null;

   public void setValue(Object value) {
      this.value = (V)value;
      if (this.option != null) {
         this.option.fireChangeListeners();
      }
   }

   public V getValue() {
      return this.value;
   }

   public V getDefaultValue() {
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

   public Option(@NotNull String name, @NotNull Object defaultValue) {
      this.name = Objects.requireNonNull(name);
      this.defaultValue = (V)defaultValue;
      this.value = (V)defaultValue;
      this.resetToDefault();
   }

   public String getLabel() {
      return this.name;
   }

}
