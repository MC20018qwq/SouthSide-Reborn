package dev.southside.setting;

public enum OptionPlacement {
   TOP,
   BOTTOM;

   public static final OptionPlacement[] values = getAll();

   public static OptionPlacement fromName(String str) {
      return Enum.valueOf(OptionPlacement.class, str);
   }

   public static OptionPlacement[] getAll() {
      return new OptionPlacement[]{TOP, BOTTOM};
   }
}
