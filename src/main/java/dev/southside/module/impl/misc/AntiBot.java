package dev.southside.module.impl.misc;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;

public class AntiBot extends Module {
   public static final BooleanSetting booleanSetting;
   public static final BooleanSetting checkInvisible;
   public static final BooleanSetting checkLatestBot;
   public static final List<Entity> latestBotList = new ArrayList<>();

   static {
      booleanSetting = new BooleanSetting("Check Shop", true);
      checkInvisible = new BooleanSetting("Check Invisible", true);
      checkLatestBot = new BooleanSetting("Check LatestBot", true);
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
