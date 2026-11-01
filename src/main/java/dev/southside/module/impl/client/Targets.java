package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;

public class Targets extends Module {
   public static Targets targets;
   public Switch players = new Switch("Players", true);
   public Switch mobs = new Switch("Mobs", false);
   public Switch animals = new Switch("Animals", false);
   public Switch villagers = new Switch("Villagers", false);

   @Override
   public void onEnable() {
      this.setEnabled(false);
   }

   public Targets() {
      super(Category.Client, "Targets", "目标");
      targets = this;
   }
}
