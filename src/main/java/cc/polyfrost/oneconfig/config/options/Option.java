package cc.polyfrost.oneconfig.config.options;

import dev.southside.setting.SettingValue;

import com.google.gson.JsonObject;
import dev.southside.config.Configurable;
import cc.polyfrost.oneconfig.config.elements.BasicOption;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

public abstract class Option<V> implements IOption {
   public final String name;
   public final V defaultValue;
   @SettingValue
   public V value;
   public transient BasicOption option = null;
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

   public Option(@NotNull String str, @NotNull Object obj) {
      this.name = Objects.requireNonNull(str);
      this.defaultValue = (V)obj;
      this.value = (V)obj;
      this.resetToDefault();
   }

   public String getLabel() {
      return this.name;
   }

   public static void setGlobalFlag(boolean flag) {
      globalFlag = flag;
   }
}
