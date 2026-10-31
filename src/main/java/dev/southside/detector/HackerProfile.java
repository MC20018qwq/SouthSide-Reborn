package dev.southside.detector;

import dev.southside.Southside;
import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Notification;
import dev.southside.module.impl.misc.HackerDetector;
import dev.southside.util.ChatUtil;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class HackerProfile {
   public PlayerEntity playerEntity;
   public float violationLevel;
   public boolean reportEnabled = true;
   public float someFloat2;
   public boolean someFlag2 = true;
   public Vec3d lastPosition;
   public Vec3d vec3d2;
   public int someInt;
   public int someInt2;
   public int someInt3 = -1000;
   public int lastFastWebFlagTick = -1000;
   public float someFloat3;
   public boolean someFlag3;
   public boolean someFlag4;
   public int someInt5;
   public int blinkCounter;
   public int stutterCounter;
   public int lastBlinkTick = -1000;
   public int someInt9 = -1000;
   public Vec3d vec3d3;
   public boolean someFlag5;
   public int someInt10;
   public int someInt11;
   public int someInt12 = -1000;
   public int lastFastWebFlagAge = -1000;
   public int fastWebCounter;
   public final LinkedList<Float> yawHistory = new LinkedList<>();
   public int rotationSnapCounter;
   public int rotationSumFlags;
   public int rotationVarianceFlags;
   public int rotationSwitchCounter;
   public int towerJumpCount;
   public int towerFlags;
   public int lastTowerTick = -1000;
   public int scaffoldSampleTick = -1000;
   public final List<Long> eventTimestamps = new ArrayList<>();
   public final List<Boolean> eventFlags = new ArrayList<>();
   public BlockPos targetBlockPos;
   public int lastTargetBlockY = -1;
   public int someInt24 = -1000;
   public static String[] cachedStrings = null;

   public HackerProfile(PlayerEntity playerEntity) {
      this.playerEntity = playerEntity;
      this.lastPosition = playerEntity.getPos();
   }

   @Generated
   public int getLastBlinkTick() {
      return this.lastBlinkTick;
   }

   @Generated
   public void setSomeFloat3(float f) {
      this.someFloat3 = f;
   }

   @Generated
   public void btk(int n) {
      this.someInt11 = n;
   }

   @Generated
   public void btl(int n) {
      this.someInt12 = n;
   }

   @Generated
   public void btg(int n) {
      this.someInt9 = n;
   }

   @Generated
   public void setLastPosition(Vec3d vec3d) {
      this.lastPosition = vec3d;
   }

   @Generated
   public boolean bsn5() {
      return this.someFlag2;
   }

   @Generated
   public List getEventTimestamps() {
      return this.eventTimestamps;
   }

   @Generated
   public void setRotationSumFlags(int n) {
      this.rotationSumFlags = n;
   }

   @Generated
   public void setBlinkCounter(int n) {
      this.blinkCounter = n;
   }

   @Generated
   public boolean bsp2() {
      return this.someFlag4;
   }

   @Generated
   public int getLastTowerTick() {
      return this.lastTowerTick;
   }

   @Generated
   public Vec3d getLastPosition() {
      return this.lastPosition;
   }

   @Generated
   public int getTowerJumpCount() {
      return this.towerJumpCount;
   }

   @Generated
   public void setLastBlinkTick(int n) {
      this.lastBlinkTick = n;
   }

   @Generated
   public void setSomeFloat2(float f) {
      this.someFloat2 = f;
   }

   @Generated
   public float getSomeFloat2() {
      return this.someFloat2;
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.playerEntity;
   }

   @Generated
   public int getRotationSumFlags() {
      return this.rotationSumFlags;
   }

   @Generated
   public void setLastTowerTick(int n) {
      this.lastTowerTick = n;
   }

   @Generated
   public void setLastTargetBlockY(int n) {
      this.lastTargetBlockY = n;
   }

   @Generated
   public void setTowerFlags(int n) {
      this.towerFlags = n;
   }

   @Generated
   public void setRotationVarianceFlags(int n) {
      this.rotationVarianceFlags = n;
   }

   @Generated
   public int getLastFastWebFlagTick() {
      return this.lastFastWebFlagTick;
   }

   @Generated
   public void setViolationLevel(float f) {
      this.violationLevel = f;
   }

   @Generated
   public void setPlayer(PlayerEntity playerEntity) {
      this.playerEntity = playerEntity;
   }

   @Generated
   public boolean isLoggingEnabled() {
      return this.reportEnabled;
   }

   @Generated
   public void setTargetBlockPos(BlockPos blockPos) {
      this.targetBlockPos = blockPos;
   }

   @Generated
   public LinkedList getYawHistory() {
      return this.yawHistory;
   }

   @Generated
   public void setReportEnabled(boolean flag) {
      this.reportEnabled = flag;
   }

   @Generated
   public int getSomeInt11() {
      return this.someInt11;
   }

   public void addViolationLevel(float f) {
      this.violationLevel += f;
   }

   public void flagPlayer(float f, String str) {
      getSomeStrings();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<HackerDetector> clazz = HackerDetector.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      HackerDetector hackerDetector = (HackerDetector)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      this.violationLevel += f;
      if (hackerDetector.log.getValue()) {
         Object[] objs = new Object[]{
            "§7%s §cflagged §7%s §8(+%.1f, VL: %.1f)", 73378380643652L, new Object[]{this.playerEntity.getName().getString(), str, f, this.violationLevel}
         };
         String str2 = "§7%s §cflagged §7%s §8(+%.1f, VL: %.1f)";
         Object[] objs2 = (Object[])objs[2];
         Object[] objs3 = new Object[]{str2, 134674692530958L, objs2};
         String str3 = "§7%s §cflagged §7%s §8(+%.1f, VL: %.1f)";
         Object[] objs4 = (Object[])objs3[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            MinecraftClient.getInstance()
               .inGameHud
               .getChatHud()
               .addMessage(Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str3, objs4))));
         }
      }

      if (hackerDetector.notification.getValue()) {
         String str4 = this.playerEntity.getName().getString() + " → " + str;
         long l = 111612717158454L;
         double d = 3.0;
         Notification.NotificationType notificationType = Notification.NotificationType.INFO;
         String str5 = str4;
         String str6 = str5;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            System.currentTimeMillis();
            EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
            NotificationManager instance = NotificationManager.instance;
            Notification.NotificationType notificationType3 = notificationType2;

            instance.show("HackerDetector", str6, switch (notificationType3) {
               case INFO -> Notification.iconInfo;
               case WARN -> Notification.iconWarn;
               case ERROR -> Notification.iconError;
               case ENABLED -> Notification.iconEnabled;
               case DISABLED -> Notification.iconDisabled;
            }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
         }
      }
   }

   @Generated
   public int getRotationVarianceFlags() {
      return this.rotationVarianceFlags;
   }

   @Generated
   public float getViolationLevel() {
      return this.violationLevel;
   }

   @Generated
   public void setSomeVec(Vec3d vec3d) {
      this.vec3d2 = vec3d;
   }

   @Generated
   public void setScaffoldSampleTick(int n) {
      this.someInt10 = n;
   }

   @Generated
   public int getRotationSwitchCounter() {
      return this.rotationSwitchCounter;
   }

   @Generated
   public BlockPos getTargetBlockPos() {
      return this.targetBlockPos;
   }

   @Generated
   public int getSomeInt12() {
      return this.someInt12;
   }

   @Generated
   public int getSomeInt2() {
      return this.someInt2;
   }

   @Generated
   public void setTowerJumpCount(int n) {
      this.towerJumpCount = n;
   }

   @Generated
   public float getSomeFloat3() {
      return this.someFloat3;
   }

   @Generated
   public void setSomeVec3(Vec3d vec3d) {
      this.vec3d3 = vec3d;
   }

   @Generated
   public int getSomeInt() {
      return this.someInt;
   }

   @Generated
   public boolean getSomeFlag3() {
      return this.someFlag3;
   }

   @Generated
   public void setLastTowerFlagTick(int n) {
      this.scaffoldSampleTick = n;
   }

   @Generated
   public void setRotationSwitchCounter(int n) {
      this.rotationSwitchCounter = n;
   }

   @Generated
   public void setRotationSnapCounter(int n) {
      this.rotationSnapCounter = n;
   }

   @Generated
   public void setSomeInt11(int n) {
      this.someInt2 = n;
   }

   @Generated
   public void setLastFastWebFlagTick(int n) {
      this.lastFastWebFlagAge = n;
   }

   @Generated
   public void setSomeInt12(int n) {
      this.someInt3 = n;
   }

   @Generated
   public List<Boolean> getEventFlags() {
      return this.eventFlags;
   }

   @Generated
   public void setSomeInt(int n) {
      this.someInt = n;
   }

   @Generated
   public int getRotationSnapCounter() {
      return this.rotationSnapCounter;
   }

   @Generated
   public int getSomeInt3() {
      return this.someInt3;
   }

   @Generated
   public int getStutterCounter() {
      return this.stutterCounter;
   }

   @Generated
   public Vec3d getSomeVec3() {
      return this.vec3d3;
   }

   @Generated
   public int getLastFastWebFlagAge() {
      return this.lastFastWebFlagAge;
   }

   @Generated
   public void setSomeInt5(int n) {
      this.someInt5 = n;
   }

   @Generated
   public void setSomeFlag2(boolean flag) {
      this.someFlag2 = flag;
   }

   @Generated
   public int getLastTargetBlockY() {
      return this.lastTargetBlockY;
   }

   @Generated
   public boolean getSomeFlag5() {
      return this.someFlag5;
   }

   @Generated
   public int getBlinkCounter() {
      return this.blinkCounter;
   }

   @Generated
   public int getLastTowerFlagTick() {
      return this.scaffoldSampleTick;
   }

   @Generated
   public int getSomeInt5() {
      return this.someInt5;
   }

   @Generated
   public void setLastScaffoldSpeedFlagTick(int n) {
      this.someInt24 = n;
   }

   @Generated
   public int getScaffoldSampleTick() {
      return this.someInt24;
   }

   @Generated
   public int getSomeInt9() {
      return this.someInt9;
   }

   @Generated
   public void setSomeFlag3(boolean flag) {
      this.someFlag3 = flag;
   }

   public static String[] getSomeStrings() {
      return cachedStrings;
   }

   @Generated
   public void setFastWebCounter(int n) {
      this.fastWebCounter = n;
   }

   @Generated
   public Vec3d getSomeVec2() {
      return this.vec3d2;
   }

   public static void addViolationLevel(String[] strs) {
      cachedStrings = strs;
   }

   @Generated
   public void setStutterCounter(int n) {
      this.stutterCounter = n;
   }

   @Generated
   public int getTowerFlags() {
      return this.towerFlags;
   }

   @Generated
   public int getSomeInt10() {
      return this.someInt10;
   }

   @Generated
   public void setSomeFlag5(boolean flag) {
      this.someFlag5 = flag;
   }

   @Generated
   public int getFastWebCounter() {
      return this.fastWebCounter;
   }

   @Generated
   public void setSomeFlag4(boolean flag) {
      this.someFlag4 = flag;
   }

   @Generated
   public void setLastFastWebFlagAge(int n) {
      this.lastFastWebFlagTick = n;
   }
}
