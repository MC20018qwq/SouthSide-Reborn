package dev.southside.data;

import com.google.gson.JsonObject;
import net.minecraft.text.ClickEvent.Action;

public class ClickEvent {
   public final ClickEvent.ClickAction clickAction;
   public final String value;

   public ClickEvent.ClickAction getClickAction() {
      return this.clickAction;
   }

   public ClickEvent(ClickEvent.ClickAction clickAction, String str) {
      this.clickAction = clickAction;
      this.value = str;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         ClickEvent clickEvent = (ClickEvent)obj;
         boolean flag;
         if (this.clickAction == clickEvent.clickAction && this.value.equals(clickEvent.value)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return false;
      }
   }

   public static ClickEvent fromJson(JsonObject jsonObject) {
      ClickEvent.ClickAction clickAction = ClickEvent.ClickAction.fromNumericId(jsonObject.get("1").getAsInt());
      String asString = jsonObject.get("2").getAsString();
      return new ClickEvent(clickAction, asString);
   }

   @Override
   public String toString() {
      return "ClickEvent{action=" + this.clickAction.toString() + ", value='" + this.value + "'}";
   }

   public String getValue() {
      return this.value;
   }

   public net.minecraft.text.ClickEvent toMinecraftClickEvent() {
      return new net.minecraft.text.ClickEvent(this.clickAction.clickEventAction, this.value);
   }

   @Override
   public int hashCode() {
      int n = this.clickAction.hashCode();
      return 31 * n + this.value.hashCode();
   }

   public static enum ClickAction {
      OPEN_URL("open_url", true, 0, Action.OPEN_URL),
      OPEN_FILE("open_file", false, 1, Action.OPEN_FILE),
      RUN_COMMAND("run_command", true, 2, Action.RUN_COMMAND),
      SUGGEST_COMMAND("suggest_command", true, 3, Action.SUGGEST_COMMAND),
      CHANGE_PAGE("change_page", true, 4, Action.CHANGE_PAGE),
      COPY_TO_CLIPBOARD("copy_to_clipboard", true, 5, Action.COPY_TO_CLIPBOARD);

      public final boolean allowedInVanilla;
      public final String id;
      public final int numericId;
      public final Action clickEventAction;
      public static final ClickEvent.ClickAction[] VALUES = valuesArray();

      public static ClickEvent.ClickAction[] valuesArray() {
         return new ClickEvent.ClickAction[]{OPEN_URL, OPEN_FILE, RUN_COMMAND, SUGGEST_COMMAND, CHANGE_PAGE, COPY_TO_CLIPBOARD};
      }

      public boolean isAllowedInVanilla() {
         return this.allowedInVanilla;
      }

      public static ClickEvent.ClickAction fromNumericId(int n) {
         for (ClickEvent.ClickAction clickAction : values()) {
            if (clickAction.numericId == n) {
               return clickAction;
            }
         }

         return null;
      }

      public static ClickEvent.ClickAction fromName(String str) {
         return Enum.valueOf(ClickEvent.ClickAction.class, str);
      }

      private ClickAction(String str, boolean flag, int n, Action action) {
         this.id = str;
         this.allowedInVanilla = flag;
         this.numericId = n;
         this.clickEventAction = action;
      }

      public String getId() {
         return this.id;
      }
   }
}
