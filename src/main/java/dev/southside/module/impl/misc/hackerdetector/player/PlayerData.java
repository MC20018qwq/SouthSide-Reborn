package dev.southside.module.impl.misc.hackerdetector.player;

import cc.polyfrost.oneconfig.gui.animations.EaseInOutQuad;
import cc.polyfrost.oneconfig.utils.Notifications;
import dev.southside.Southside;
import cc.polyfrost.oneconfig.utils.gui.OneUIScreen;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.module.impl.misc.HackerDetector;
import dev.southside.utils.ChatUtils;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class PlayerData {
   private final PlayerEntity player;
   private float violationLevel;
   private boolean flagAnnouncementReady = true;

   private Vec3d lastPosition;
   private int blinkCounter;
   private int stutterCounter;
   private int lastBlinkTick = -1000;
   private int fastWebCounter;
   private int lastFastWebFlagTick = -1000;

   private final LinkedList<Float> yawHistory = new LinkedList<>();
   private int rotationSnapCounter;
   private int rotationSumFlags;
   private int rotationVarianceFlags;
   private int rotationSwitchCounter;

   private int towerJumpCount;
   private int towerDecayTicks;
   private int lastTowerRiseTick = -1000;
   private int lastTowerFlagTick = -1000;

   private final List<Long> placementTimestamps = new ArrayList<>();
   private final List<Boolean> placementSneaking = new ArrayList<>();
   private BlockPos targetBlockPos;
   private int lastTargetBlockY = -1;
   private int lastScaffoldSpeedFlagTick = -1000;

   public PlayerData(PlayerEntity player) {
      this.player = player;
      lastPosition = player.getPos();
   }

   public PlayerEntity getPlayer() {
      return player;
   }

   public float getViolationLevel() {
      return violationLevel;
   }

   public void setViolationLevel(float violationLevel) {
      this.violationLevel = violationLevel;
   }

   public boolean isFlagAnnouncementReady() {
      return flagAnnouncementReady;
   }

   public void setFlagAnnouncementReady(boolean ready) {
      flagAnnouncementReady = ready;
   }

   public Vec3d getLastPosition() {
      return lastPosition;
   }

   public void setLastPosition(Vec3d position) {
      lastPosition = position;
   }

   public int getBlinkCounter() {
      return blinkCounter;
   }

   public void setBlinkCounter(int count) {
      blinkCounter = count;
   }

   public int getStutterCounter() {
      return stutterCounter;
   }

   public void setStutterCounter(int count) {
      stutterCounter = count;
   }

   public int getLastBlinkTick() {
      return lastBlinkTick;
   }

   public void setLastBlinkTick(int tick) {
      lastBlinkTick = tick;
   }

   public int getFastWebCounter() {
      return fastWebCounter;
   }

   public void setFastWebCounter(int count) {
      fastWebCounter = count;
   }

   public int getLastFastWebFlagTick() {
      return lastFastWebFlagTick;
   }

   public void setLastFastWebFlagTick(int tick) {
      lastFastWebFlagTick = tick;
   }

   public LinkedList<Float> getYawHistory() {
      return yawHistory;
   }

   public int getRotationSnapCounter() {
      return rotationSnapCounter;
   }

   public void setRotationSnapCounter(int count) {
      rotationSnapCounter = count;
   }

   public int getRotationSumFlags() {
      return rotationSumFlags;
   }

   public void setRotationSumFlags(int count) {
      rotationSumFlags = count;
   }

   public int getRotationVarianceFlags() {
      return rotationVarianceFlags;
   }

   public void setRotationVarianceFlags(int count) {
      rotationVarianceFlags = count;
   }

   public int getRotationSwitchCounter() {
      return rotationSwitchCounter;
   }

   public void setRotationSwitchCounter(int count) {
      rotationSwitchCounter = count;
   }

   public int getTowerJumpCount() {
      return towerJumpCount;
   }

   public void setTowerJumpCount(int count) {
      towerJumpCount = count;
   }

   public int getTowerDecayTicks() {
      return towerDecayTicks;
   }

   public void setTowerDecayTicks(int ticks) {
      towerDecayTicks = ticks;
   }

   public int getLastTowerRiseTick() {
      return lastTowerRiseTick;
   }

   public void setLastTowerRiseTick(int tick) {
      lastTowerRiseTick = tick;
   }

   public int getLastTowerFlagTick() {
      return lastTowerFlagTick;
   }

   public void setLastTowerFlagTick(int tick) {
      lastTowerFlagTick = tick;
   }

   public List<Long> getPlacementTimestamps() {
      return placementTimestamps;
   }

   public List<Boolean> getPlacementSneaking() {
      return placementSneaking;
   }

   public BlockPos getTargetBlockPos() {
      return targetBlockPos;
   }

   public void setTargetBlockPos(BlockPos position) {
      targetBlockPos = position;
   }

   public int getLastTargetBlockY() {
      return lastTargetBlockY;
   }

   public void setLastTargetBlockY(int y) {
      lastTargetBlockY = y;
   }

   public int getLastScaffoldSpeedFlagTick() {
      return lastScaffoldSpeedFlagTick;
   }

   public void setLastScaffoldSpeedFlagTick(int tick) {
      lastScaffoldSpeedFlagTick = tick;
   }

   public void flagPlayer(float amount, String checkName) {
      HackerDetector detector = Southside.INSTANCE.getModuleManager().getModuleByClass(HackerDetector.class);
      violationLevel += amount;
      if (detector.log.getValue() && MinecraftClient.getInstance().inGameHud != null) {
         String message = String.format("§7%s §cflagged §7%s §8(+%.1f, VL: %.1f)",
            player.getName().getString(), checkName, amount, violationLevel);
         MinecraftClient.getInstance().inGameHud.getChatHud()
            .addMessage(Text.empty().append(ChatUtils.chatPrefix).append(Text.literal(message)));
      }
      if (detector.notification.getValue()
         && (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof OneUIScreen)) {
         EaseInOutQuad progress = new EaseInOutQuad(3000, 0.0F, 1.0F, false);
         Notifications.INSTANCE.send("HackerDetector", player.getName().getString() + " → " + checkName,
            Notification.iconInfo, 3000.0F, () -> Notification.getAnimationProgress(progress));
      }
   }
}
