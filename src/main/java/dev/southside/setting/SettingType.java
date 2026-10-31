package dev.southside.setting;

public enum SettingType {
   SWITCH,
   CHECKBOX,
   DUAL_OPTION,
   TEXT,
   SLIDER,
   NUMBER,
   COLOR,
   DROPDOWN,
   INFO,
   HEADER,
   BUTTON,
   KEYBIND;

   public static final SettingType[] values = getAll();

   public static SettingType[] getAll() {
      return new SettingType[]{SWITCH, CHECKBOX, DUAL_OPTION, TEXT, SLIDER, NUMBER, COLOR, DROPDOWN, INFO, HEADER, BUTTON, KEYBIND};
   }

   public static void setIntValues(int[] ns) {
   }

   public static SettingType fromName(String str) {
      return Enum.valueOf(SettingType.class, str);
   }
}
