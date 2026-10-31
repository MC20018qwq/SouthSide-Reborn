package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;

public class Targets extends Module {
   public static Targets targets;
   public BooleanSetting players = new BooleanSetting("Players", true);
   public BooleanSetting mobs = new BooleanSetting("Mobs", false);
   public BooleanSetting animals = new BooleanSetting("Animals", false);
   public BooleanSetting villagers = new BooleanSetting("Villagers", false);

   @Override
   public void onEnable$k() {
      this.setEnabledSilently(false);
   }

   public Targets() {
      super(Category.Client, "Targets", "目标");
      targets = this;
   }
}
