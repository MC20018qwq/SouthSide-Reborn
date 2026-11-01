package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreUpdateS2CPacket;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;

public class HealthBypass extends Module {
   public final Switch smooth = new Switch("Smooth", false);

   private static final Map<String, Integer> healthScores = new HashMap<>();
   private static final Map<String, Float> smoothedHealth = new HashMap<>();

   public HealthBypass() {
      super(Category.Player, "HealthBypass", "视奸正确的血量");
   }

   @Override
   public void onDisable() {
      smoothedHealth.clear();
      super.onDisable();
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (!(event.getPacket() instanceof ScoreboardScoreUpdateS2CPacket packet)
         || mc.world == null || packet.objectiveName() == null) {
         return;
      }
      ScoreboardObjective objective = mc.world.getScoreboard().getNullableObjective(packet.objectiveName());
      if (mc.world.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME) == objective) {
         mc.execute(() -> {
            if (mc.player != null && !packet.scoreHolderName().equals(mc.player.getGameProfile().getName())) {
               healthScores.put(packet.scoreHolderName(), packet.score());
            }
         });
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (mc.world == null) {
         return;
      }
      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player == mc.player) {
            continue;
         }
         String name = player.getName().getString();
         Integer score = healthScores.get(name);
         if (score == null) {
            continue;
         }
         float health = Math.max(1, score);
         if (smooth.getValue()) {
            float previousHealth = smoothedHealth.getOrDefault(name, health);
            float nextHealth = previousHealth + (health - previousHealth) * 0.3F;
            if (Math.abs(health - nextHealth) < 0.1F) {
               nextHealth = health;
            }
            smoothedHealth.put(name, nextHealth);
            health = nextHealth;
         }
         player.setHealth(health);
      }
   }
}
