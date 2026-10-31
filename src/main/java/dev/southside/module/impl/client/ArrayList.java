package dev.southside.module.impl.client;

import dev.southside.hud.ArrayListHud;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;

public class ArrayList extends Module {
   public final HudSetting hudSetting = new HudSetting("ArrayList", new ArrayListHud(0.0F, 0.0F, 1.0F));

   public Boolean isCustomColorMode() {
      boolean flag;
      if (!((ArrayListHud)this.hudSetting.getValue()).color.getCurrentValue().equals("Custom")) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public ArrayList() {
      super(Category.Client, "ArrayList", true);
   }

   public Boolean isNotCustomColorMode() {
      boolean flag;
      if (!((ArrayListHud)this.hudSetting.getValue()).color.getCurrentValue().equals("Custom")) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, ((ArrayListHud)this.hudSetting.getValue()).customColorA.getName(), this::isNotCustomColorMode);
      this.addOptionVisibilitySupplier(24850799458744L, ((ArrayListHud)this.hudSetting.getValue()).customColorB.getName(), this::isCustomColorModeB);
      this.addOptionVisibilitySupplier(24850799458744L, ((ArrayListHud)this.hudSetting.getValue()).customSpeed.getName(), this::isCustomColorMode);
      this.addOptionVisibilitySupplier(24850799458744L, ArrayListHud.booleanSetting.getName(), ArrayList::isSigmaJelloMode);
      this.addOptionVisibilitySupplier(24850799458744L, ArrayListHud.showSuffix.getName(), ArrayList::isSigmaJelloModeB);
      this.addOptionVisibilitySupplier(24850799458744L, ArrayListHud.background.getName(), ArrayList::isSigmaJelloModeC);
      this.addOptionVisibilitySupplier(24850799458744L, ArrayListHud.roundBackground.getName(), this::isClassicMode);
      this.addOptionChangeListener(
         ((ArrayListHud)this.hudSetting.getValue()).customColorA.getName(), ((ArrayListHud)this.hudSetting.getValue())::updateGradient
      );
      this.addOptionChangeListener(
         ((ArrayListHud)this.hudSetting.getValue()).customColorB.getName(), ((ArrayListHud)this.hudSetting.getValue())::updateGradient
      );
   }

   public Boolean isClassicMode() {
      this.hudSetting.getValue();
      if (ArrayListHud.background.getValue()) {
         ModeSetting modeSetting = ArrayListHud.modeSetting;
         (new Object[1])[0] = "SigmaJello";
         ModeSetting modeSetting2 = modeSetting;
         String str = "SigmaJello";
         if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public Boolean isCustomColorModeB() {
      boolean flag;
      if (!((ArrayListHud)this.hudSetting.getValue()).color.getCurrentValue().equals("Custom")) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Boolean isSigmaJelloMode() {
      ModeSetting modeSetting = ArrayListHud.modeSetting;
      (new Object[1])[0] = "SigmaJello";
      ModeSetting modeSetting2 = modeSetting;
      String str = "SigmaJello";
      return modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str);
   }

   public static Boolean isSigmaJelloModeB() {
      ModeSetting modeSetting = ArrayListHud.modeSetting;
      (new Object[1])[0] = "SigmaJello";
      ModeSetting modeSetting2 = modeSetting;
      String str = "SigmaJello";
      return modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str);
   }

   public static Boolean isSigmaJelloModeC() {
      ModeSetting modeSetting = ArrayListHud.modeSetting;
      (new Object[1])[0] = "SigmaJello";
      ModeSetting modeSetting2 = modeSetting;
      String str = "SigmaJello";
      return modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str);
   }
}
