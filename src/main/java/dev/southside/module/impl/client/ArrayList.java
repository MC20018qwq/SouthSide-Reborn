package dev.southside.module.impl.client;

import dev.southside.hud.ArrayListHud;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;

public class ArrayList extends Module {
   public final HudSetting hudSetting = new HudSetting("ArrayList", new ArrayListHud(0.0F, 0.0F, 1.0F));

   public Boolean isCustomColorMode() {
      boolean flag = !((ArrayListHud)this.hudSetting.getValue()).color.getCurrentValue().equals("Custom");

      return flag;
   }

   public ArrayList() {
      super(Category.Client, "ArrayList", true);
   }

   public Boolean isNotCustomColorMode() {
      boolean flag = !((ArrayListHud)this.hudSetting.getValue()).color.getCurrentValue().equals("Custom");

      return flag;
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      this.hideIf(((ArrayListHud)this.hudSetting.getValue()).customColorA.getLabel(), this::isNotCustomColorMode);
      this.hideIf(((ArrayListHud)this.hudSetting.getValue()).customColorB.getLabel(), this::isCustomColorModeB);
      this.hideIf(((ArrayListHud)this.hudSetting.getValue()).customSpeed.getLabel(), this::isCustomColorMode);
      this.hideIf(ArrayListHud.booleanSetting.getLabel(), ArrayList::isSigmaJelloMode);
      this.hideIf(ArrayListHud.showSuffix.getLabel(), ArrayList::isSigmaJelloModeB);
      this.hideIf(ArrayListHud.background.getLabel(), ArrayList::isSigmaJelloModeC);
      this.hideIf(ArrayListHud.roundBackground.getLabel(), this::isClassicMode);
      this.addOptionChangeListener(
         ((ArrayListHud)this.hudSetting.getValue()).customColorA.getLabel(), ((ArrayListHud)this.hudSetting.getValue())::updateGradient
      );
      this.addOptionChangeListener(
         ((ArrayListHud)this.hudSetting.getValue()).customColorB.getLabel(), ((ArrayListHud)this.hudSetting.getValue())::updateGradient
      );
   }

   public Boolean isClassicMode() {
      this.hudSetting.getValue();
      if (ArrayListHud.background.getValue()) {
         Dropdown modeSetting = ArrayListHud.modeSetting;
         String str = "SigmaJello";
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public Boolean isCustomColorModeB() {
      boolean flag = !((ArrayListHud)this.hudSetting.getValue()).color.getCurrentValue().equals("Custom");

      return flag;
   }

   public static Boolean isSigmaJelloMode() {
      Dropdown modeSetting = ArrayListHud.modeSetting;
      String str = "SigmaJello";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public static Boolean isSigmaJelloModeB() {
      Dropdown modeSetting = ArrayListHud.modeSetting;
      String str = "SigmaJello";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public static Boolean isSigmaJelloModeC() {
      Dropdown modeSetting = ArrayListHud.modeSetting;
      String str = "SigmaJello";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }
}
