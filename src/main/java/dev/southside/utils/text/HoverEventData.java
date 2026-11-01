package dev.southside.utils.text;

import com.google.gson.JsonObject;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent.Action;
import net.minecraft.text.Text;

public class HoverEventData {
   public HoverEventData.HoverEventAction action;
   public TextComponent content;

   public HoverEventData(HoverEventData.HoverEventAction action, TextComponent content) {
      this.action = action;
      this.content = content;
   }

   public HoverEvent toHoverEvent() {
      return new HoverEvent(this.action.getHoverAction(), this.content.toText());
   }

   public static HoverEventData fromJson(JsonObject jsonObject) {
      HoverEventData.HoverEventAction hoverEventAction = HoverEventData.HoverEventAction.fromId(jsonObject.get("1").getAsInt());
      TextComponent textComponent = TextComponent.fromJson(jsonObject.get("2").getAsJsonObject());
      return new HoverEventData(hoverEventAction, textComponent);
   }

   public static enum HoverEventAction {
      SHOW_TEXT(true, Action.SHOW_TEXT);

      public final String name;
      public final int id;
      public final boolean enabled;
      public final Action<Text> hoverEventAction;

      public static HoverEventData.HoverEventAction fromId(int id) {
         for (HoverEventData.HoverEventAction hoverEventAction : values()) {
            if (hoverEventAction.id == id) {
               return hoverEventAction;
            }
         }

         return null;
      }

      public String getName() {
         return this.name;
      }

      public static HoverEventData.HoverEventAction fromName(String name) {
         return Enum.valueOf(HoverEventData.HoverEventAction.class, name);
      }

      public boolean isEnabled() {
         return this.enabled;
      }

      private HoverEventAction(boolean enabled, Action<Text> action) {
         this.name = "SHOW_TEXT";
         this.id = 0;
         this.enabled = enabled;
         this.hoverEventAction = action;
      }

      public Action<Text> getHoverAction() {
         return this.hoverEventAction;
      }

      @Override
      public String toString() {
         return "<action " + this.name + ">";
      }

   }
}
