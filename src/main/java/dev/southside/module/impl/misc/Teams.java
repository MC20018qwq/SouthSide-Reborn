package dev.southside.module.impl.misc;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Team;
import org.jetbrains.annotations.Nullable;

public class Teams extends Module {
   public static ModeSetting modeSetting;
   public static final String[] STRING_ARRAY = new String[]{"队伍", "Color", "Mode", "Scoreboard", "Teams", "Color"};

   public Teams() {
      super(Category.Misc, "Teams", "队伍");
   }

   @Nullable
   public static String getScoreboardTeamName(Entity entity) {
      if (!(entity instanceof PlayerEntity)) {
         return null;
      } else if (Module.minecraftClient.getNetworkHandler() == null) {
         return null;
      } else {
         PlayerListEntry playerListEntry = Module.minecraftClient.getNetworkHandler().getPlayerListEntry(entity.getUuid());
         if (playerListEntry == null) {
            return null;
         } else {
            Team scoreboardTeam = playerListEntry.getScoreboardTeam();
            String str;
            if (scoreboardTeam != null) {
               str = scoreboardTeam.getName();
            } else {
               str = null;
            }

            return str;
         }
      }
   }

   static {
      String[] strs = STRING_ARRAY;
      modeSetting = new ModeSetting(strs[2], strs[1], strs[1], strs[3]);
   }

   public static Teams.TeamColorMode getColorMode() {
      String currentValue = modeSetting.getCurrentValue();
      byte b = -1;
      switch (currentValue.hashCode()) {
         case 65290051:
            if (currentValue.equals("Color")) {
               b = 0;
            }
         default:
            return switch (b) {
               case 0 -> Teams.TeamColorMode.COLOR;
               default -> Teams.TeamColorMode.SCOREBOARD;
            };
      }
   }

   public static enum TeamColorMode {
      SCOREBOARD,
      COLOR;

      public static final Teams.TeamColorMode[] cachedValues = getAll();

      public static Teams.TeamColorMode[] getAll() {
         return new Teams.TeamColorMode[]{SCOREBOARD, COLOR};
      }

      public static Teams.TeamColorMode fromName(String str) {
         return Enum.valueOf(Teams.TeamColorMode.class, str);
      }
   }
}
