package dev.southside.module.impl.misc;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;

public class AntiBot extends Module {
   public static final Switch booleanSetting;
   public static final Switch checkInvisible;
   public static final Switch checkLatestBot;
   public static final List<Entity> latestBotList = new ArrayList<>();

   static {
      booleanSetting = new Switch("Check Shop", true);
      checkInvisible = new Switch("Check Invisible", true);
      checkLatestBot = new Switch("Check LatestBot", true);
   }

   @Override
   public void onDisable() {
      latestBotList.clear();
   }

   public AntiBot() {
      super(Category.Misc, "AntiBot");
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      latestBotList.clear();
   }
}
