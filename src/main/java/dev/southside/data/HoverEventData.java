package dev.southside.data;

import com.google.gson.JsonObject;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent.Action;

public class HoverEventData {
   public HoverEventData.HoverEventAction action;
   public TextComponent content;

   public HoverEventData(HoverEventData.HoverEventAction hoverEventAction, TextComponent textComponent) {
      this.action = hoverEventAction;
      this.content = textComponent;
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
      public final Action hoverEventAction;
      public static final HoverEventData.HoverEventAction[] VALUES = valuesArray();
      public static final String[] STRING_ARRAY = new String[]{"<action ", "show_text", "SHOW_TEXT"};

      public static HoverEventData.HoverEventAction fromId(int n) {
         for (HoverEventData.HoverEventAction hoverEventAction : values()) {
            if (hoverEventAction.id == n) {
               return hoverEventAction;
            }
         }

         return null;
      }

      public static HoverEventData.HoverEventAction[] valuesArray() {
         return new HoverEventData.HoverEventAction[]{SHOW_TEXT};
      }

      public String getName() {
         return this.name;
      }

      public static HoverEventData.HoverEventAction fromName(String str) {
         return Enum.valueOf(HoverEventData.HoverEventAction.class, str);
      }

      public boolean isEnabled() {
         return this.enabled;
      }

      private HoverEventAction(boolean flag, Action action) {
         this.name = "SHOW_TEXT";
         this.id = 0;
         this.enabled = flag;
         this.hoverEventAction = action;
      }

      public Action getHoverAction() {
         return this.hoverEventAction;
      }

      @Override
      public String toString() {
         return "<action " + this.name + ">";
      }

      // $VF: Failed to inline enum fields
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      static {
         String[] strs = STRING_ARRAY;
      }
   }
}
