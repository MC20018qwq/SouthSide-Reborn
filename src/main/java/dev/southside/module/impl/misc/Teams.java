package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import java.util.Objects;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Team;
import org.jetbrains.annotations.Nullable;

public class Teams extends Module {
   public static Dropdown colorMode;

   public Teams() {
      super(Category.Misc, "Teams", "队伍");
   }

   @Nullable
   public static String getScoreboardTeamName(Entity entity) {
      if (!(entity instanceof PlayerEntity) || Module.minecraftClient.getNetworkHandler() == null) {
         return null;
      }
      PlayerListEntry entry = Module.minecraftClient.getNetworkHandler().getPlayerListEntry(entity.getUuid());
      if (entry == null) {
         return null;
      }
      Team team = entry.getScoreboardTeam();
      return team != null ? team.getName() : null;
   }

   static {
      colorMode = new Dropdown("Mode", "Color", "Color", "Scoreboard");
   }

   public static boolean isTeammate(Entity entity) {
      if (!(entity instanceof PlayerEntity) || Module.minecraftClient.player == null) {
         return false;
      }
      if (!Southside.INSTANCE.getModuleManager().getModuleByClass(Teams.class).isEnabled()) {
         return false;
      }
      if (getColorMode() == TeamColorMode.COLOR) {
         return entity.getTeamColorValue() == Module.minecraftClient.player.getTeamColorValue();
      }
      return Objects.equals(getScoreboardTeamName(entity), getScoreboardTeamName(Module.minecraftClient.player));
   }

   public static TeamColorMode getColorMode() {
      return colorMode.getCurrentValue().equals("Color") ? TeamColorMode.COLOR : TeamColorMode.SCOREBOARD;
   }

   public enum TeamColorMode {
      SCOREBOARD,
      COLOR
   }
}
