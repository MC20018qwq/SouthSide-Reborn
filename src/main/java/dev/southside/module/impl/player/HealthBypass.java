package dev.southside.module.impl.player;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreUpdateS2CPacket;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;

public class HealthBypass extends Module {
   public final BooleanSetting smooth = new BooleanSetting("Smooth", false);
   public static final Map<String, AtomicInteger> nameToScore = new HashMap<>();
   public static final Map<String, Float> smoothHealth = new HashMap<>();

   public static void recordHealthScore(ScoreboardScoreUpdateS2CPacket scoreboardScoreUpdateS2CPacket) {
      if (Module.minecraftClient.player != null && !scoreboardScoreUpdateS2CPacket.scoreHolderName().equals(Module.minecraftClient.player.getGameProfile().getName())) {
         if (!nameToScore.containsKey(scoreboardScoreUpdateS2CPacket.scoreHolderName())) {
            AtomicInteger atomicInteger = new AtomicInteger();
            nameToScore.put(scoreboardScoreUpdateS2CPacket.scoreHolderName(), atomicInteger);
         }

         nameToScore.get(scoreboardScoreUpdateS2CPacket.scoreHolderName()).set(scoreboardScoreUpdateS2CPacket.score());
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof ScoreboardScoreUpdateS2CPacket scoreboardScoreUpdateS2CPacket) {
         if (Module.minecraftClient.world == null || scoreboardScoreUpdateS2CPacket.objectiveName() == null) {
            return;
         }

         ScoreboardObjective scoreboardObjective = Module.minecraftClient.world.getScoreboard().getNullableObjective(scoreboardScoreUpdateS2CPacket.objectiveName());
         if (Module.minecraftClient.world.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME) == scoreboardObjective) {
            Module.minecraftClient.execute(() -> recordHealthScore(scoreboardScoreUpdateS2CPacket));
         }
      }
   }

   public HealthBypass() {
      super(Category.Player, "HealthBypass", "视奸正确的血量");
   }

   @Override
   public void onDisable() {
      smoothHealth.clear();
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      if (Module.minecraftClient.world != null) {
         for (PlayerEntity playerEntity : Module.minecraftClient.world.getPlayers()) {
            if (playerEntity != Module.minecraftClient.player && nameToScore.containsKey(playerEntity.getName().getString())) {
               String string = playerEntity.getName().getString();
               float f = (float)Math.max(1, nameToScore.get(string).get());
               if (this.smooth.getValue()) {
                  float orDefault = smoothHealth.getOrDefault(string, f);
                  float f2 = f - orDefault;
                  orDefault += f2 * 0.3F;
                  if (Math.abs(f - orDefault) < 0.1F) {
                     orDefault = f;
                  }

                  smoothHealth.put(string, orDefault);
                  playerEntity.setHealth(orDefault);
               } else {
                  playerEntity.setHealth(f);
               }
            }
         }
      }
   }
}
