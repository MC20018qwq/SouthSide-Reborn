package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.Render3DEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.manager.IrcManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.player.Blink;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.player.FriendManager;
import dev.southside.render.ProgressBarOverlay;
import dev.southside.utils.TimerUtil;
import dev.southside.utils.misc.BlinkUtils;
import dev.southside.render.Render3D;
import java.awt.Color;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class FakeLag extends Module {
   public final Slider startRange = new Slider("StartRange", 6.0, 1.0, 8.0, 0.01);
   public final Slider releaseRange = new Slider("ReleaseRange", 6.0, 1.0, 8.0, 0.01);
   public final Slider delay = new Slider("Delay", 300, 50, 1000, 10);
   public final Switch renderPos = new Switch("RenderPos", true);
   public final cc.polyfrost.oneconfig.config.options.impl.Color boxColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Box Color", new OneColor(64, 176, 255, 80));
   public final Switch antiBow = new Switch("AntiBow", false);
   public final Slider antiBowRange = new Slider("AntiBow Range", 30.0, 5.0, 50.0, 1.0);
   public final Switch hitLog = new Switch("HitLog", false);
   public final Switch progressBar = new Switch("ProgressBar", true);
   private final TimerUtil inputTimer = new TimerUtil();
   private final TimerUtil lagTimer = new TimerUtil();
   private boolean heldLagActive;
   private boolean blinkLagActive;
   private Vec3d blinkPosition;
   private float startHealth = -1.0F;
   private Entity lastArrowOwner;
   private Vec3d previousPathPoint;
   private Vec3d currentPathPoint;
   private long lastPathPointTime;
   private ProgressBarOverlay.ProgressHandle progressBarHandle;

   public FakeLag() {
      super(Category.Misc, "FakeLag");
   }

   @Override
   public void onEnable() {
      this.resetHeldLagState();
      this.blinkLagActive = false;
      this.blinkPosition = null;
      this.previousPathPoint = null;
      this.currentPathPoint = null;
      this.dismissProgressBar();
   }

   @Override
   public void onDisable() {
      this.stopHeldLag();
      this.stopBlinkLag();
      this.dismissProgressBar();
   }

   private boolean isPlayerTargetValid(PlayerEntity player) {
      if (AntiBot.isBot(player) || player.isSpectator() || player.isSleeping()) {
         return false;
      }
      if (IrcManager.findOnlineUser(player.getUuid().toString()) != null) {
         return false;
      }

      Teams teams = Southside.INSTANCE.getModuleManager().getModuleByClass(Teams.class);
      FriendManager friendManager = Southside.INSTANCE != null ? Southside.INSTANCE.getFriendManager() : null;
      if (teams.isEnabled() && Teams.isTeammate(player)) {
         return false;
      }
      if (friendManager != null) {
         String name = player.getGameProfile() != null ? player.getGameProfile().getName() : player.getName().getString();
         if (name != null && friendManager.friends.contains(name)) {
            return false;
         }
      }
      return true;
   }

   private boolean isLagTarget(Entity entity) {
      return entity instanceof PlayerEntity player && player != Module.minecraftClient.player
         && player.isAlive() && !player.isInvisible() && this.isPlayerTargetValid(player);
   }

   private boolean hasLagTarget() {
      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (this.isLagTarget(entity) && Module.minecraftClient.player.distanceTo(entity) <= this.startRange.getValue().floatValue()) {
            return true;
         }
      }
      return false;
   }

   private boolean shouldReleaseLag() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      return !moduleManager.getModuleByClass(KillAura.class).isEnabled()
         || moduleManager.getModuleByClass(Scaffold.class).isEnabled()
         || moduleManager.getModuleByClass(Blink.class).isEnabled();
   }

   private void beginHeldLag() {
      if (BlinkUtils.startLag()) {
         this.heldLagActive = true;
         Vec3d position = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
         this.previousPathPoint = position;
         this.currentPathPoint = position;
         this.lastPathPointTime = System.currentTimeMillis();
      }
   }

   private void stopHeldLag() {
      if (this.heldLagActive) {
         this.resetHeldLagState();
         BlinkUtils.reset();
      }
   }

   private void resetHeldLagState() {
      this.inputTimer.reset();
      this.heldLagActive = false;
      this.previousPathPoint = null;
      this.currentPathPoint = null;
      this.dismissProgressBar();
   }

   private void startBlinkLag() {
      if (this.blinkLagActive || BlinkUtils.blinking) {
         return;
      }
      if (BlinkUtils.startLag()) {
         this.blinkLagActive = true;
         this.lagTimer.reset();
         this.blinkPosition = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
         this.startHealth = Module.minecraftClient.player.getHealth();
         this.previousPathPoint = this.blinkPosition;
         this.currentPathPoint = this.blinkPosition;
         this.lastPathPointTime = System.currentTimeMillis();
      }
      this.updateProgressBar();
   }

   private void stopBlinkLag() {
      if (this.blinkLagActive) {
         this.blinkLagActive = false;
         this.blinkPosition = null;
         this.startHealth = -1.0F;
         this.lastArrowOwner = null;
         this.previousPathPoint = null;
         this.currentPathPoint = null;
         BlinkUtils.reset();
         this.dismissProgressBar();
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      this.updateProgressBar();
      if (!this.antiBow.getValue() || Module.minecraftClient.player == null || Module.minecraftClient.world == null) {
         this.stopBlinkLag();
         return;
      }
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      if (moduleManager.getModuleByClass(Blink.class).isEnabled()) {
         return;
      }
      if (moduleManager.getModuleByClass(Scaffold.class).isEnabled() || KillAura.target != null) {
         this.stopBlinkLag();
         return;
      }

      boolean arrowInRange = false;
      ArrowEntity nearestArrow = null;
      double nearestDistance = Double.MAX_VALUE;
      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (entity instanceof ArrowEntity arrow && !arrow.isInGround() && arrow.getOwner() != Module.minecraftClient.player) {
            double distance = Module.minecraftClient.player.distanceTo(arrow);
            if (!(distance > this.antiBowRange.getValue().floatValue())) {
               arrowInRange = true;
               if (distance < nearestDistance) {
                  nearestDistance = distance;
                  nearestArrow = arrow;
               }
            }
         }
      }

      if (arrowInRange && !this.blinkLagActive) {
         if (this.heldLagActive) {
            this.stopHeldLag();
         }
         this.startBlinkLag();
      }
      if (!this.blinkLagActive) {
         return;
      }
      if (this.lagTimer.hasElapsed(this.delay.getValue().longValue())) {
         BlinkUtils.flush();
         if (this.hitLog.getValue()) {
            this.logHitResult("§etimeout");
         }
         this.stopBlinkLag();
         return;
      }

      if (nearestArrow != null) {
         Entity owner = nearestArrow.getOwner();
         if (owner != null) {
            this.lastArrowOwner = owner;
         }
         if (this.isArrowApproaching(nearestArrow, nearestDistance)) {
            BlinkUtils.flush();
            this.blinkPosition = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
            this.recordPathPoint(this.blinkPosition);
         }
      }
      if (!arrowInRange) {
         if (this.hitLog.getValue()) {
            this.logHitResult(null);
         }
         this.stopBlinkLag();
      }
   }

   private boolean isArrowApproaching(ArrowEntity arrow, double distance) {
      Vec3d position = arrow.getPos();
      Vec3d velocity = arrow.getVelocity();
      Vec3d offset = this.blinkPosition.subtract(position);
      double approachDot = velocity.dotProduct(offset);
      if (approachDot > 0.0) {
         double speed = velocity.length();
         if (speed > 0.01) {
            double travelTicks = offset.length() / speed;
            if (travelTicks <= 3.0) {
               return true;
            }
         }
         return distance <= 3.0;
      }
      return false;
   }

   @EventHandler(priority = 100)
   public void onUpdate(RotationEvent event) {
      if (Module.minecraftClient.player == null || Module.minecraftClient.world == null || this.blinkLagActive) {
         return;
      }
      if (this.shouldReleaseLag()) {
         this.stopHeldLag();
      } else if (KillAura.target != null && Module.minecraftClient.player.distanceTo(KillAura.target) <= this.releaseRange.getValue().floatValue()) {
         this.stopHeldLag();
      } else if (this.hasLagTarget()) {
         if (!this.heldLagActive) {
            this.beginHeldLag();
         }
         if (this.heldLagActive) {
            this.resendPathAfterInput();
         }
      } else {
         this.stopHeldLag();
      }
   }

   private void resendPathAfterInput() {
      if (this.inputTimer.hasElapsed((long)this.delay.getValue().intValue())
         || Module.minecraftClient.options.attackKey.isPressed()
         || Module.minecraftClient.options.useKey.isPressed()) {
         this.recordPathPoint(new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ()));
         BlinkUtils.flush();
         this.inputTimer.reset();
      }
   }

   private void recordPathPoint(Vec3d position) {
      this.previousPathPoint = this.currentPathPoint == null ? position : this.currentPathPoint;
      this.currentPathPoint = position;
      this.lastPathPointTime = System.currentTimeMillis();
   }

   private void updateProgressBar() {
      if (!this.progressBar.getValue() || !this.heldLagActive && !this.blinkLagActive) {
         this.dismissProgressBar();
         return;
      }
      ProgressBarOverlay overlay = Southside.INSTANCE.getProgressBarOverlay();
      if (overlay == null) {
         return;
      }
      long duration = this.delay.getValue().longValue();
      if (duration <= 0L) {
         this.dismissProgressBar();
         return;
      }
      if (this.progressBarHandle == null || !this.progressBarHandle.isActive()) {
         this.progressBarHandle = overlay.show((int)duration, "FakeLag");
      }
      long elapsed = this.blinkLagActive ? this.lagTimer.getElapsedMillis() : this.inputTimer.getElapsedMillis();
      this.progressBarHandle.update((int)Math.min(duration, Math.max(0L, elapsed)));
   }

   private void dismissProgressBar() {
      if (this.progressBarHandle != null) {
         this.progressBarHandle.cancel();
         this.progressBarHandle = null;
      }
   }

   private void logHitResult(String resultOverride) {
      if (Module.minecraftClient.player == null) {
         return;
      }
      String targetName = "Unknown";
      if (this.lastArrowOwner instanceof PlayerEntity player) {
         targetName = player.getGameProfile() != null ? player.getGameProfile().getName() : player.getName().getString();
      } else if (this.lastArrowOwner != null) {
         targetName = this.lastArrowOwner.getName().getString();
      }

      float health = Module.minecraftClient.player.getHealth();
      float damage = this.startHealth > 0.0F ? this.startHealth - health : 0.0F;
      if (damage < 0.0F) {
         damage = 0.0F;
      }
      int latency = 0;
      PlayerListEntry entry = Module.minecraftClient.player.networkHandler.getPlayerListEntry(Module.minecraftClient.player.getUuid());
      if (entry != null) {
         latency = entry.getLatency();
      }
      String result = resultOverride != null ? resultOverride : damage <= 0.0F ? "§amiss" : "§cfailed";
      String message = String.format("Target: §f%s §7| Dmg: §f%.1f §7| Ping: §f%dms §7| Type: %s", targetName, damage, latency, result);
      this.sendChatInfo(message);
   }

   private boolean shouldRenderLagBox() {
      return this.renderPos.getValue()
         && Module.minecraftClient.player != null
         && this.currentPathPoint != null
         && this.isEnabled()
         && !Southside.INSTANCE.getModuleManager().getModuleByClass(Blink.class).isEnabled();
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.shouldRenderLagBox()) {
         return;
      }
      Vec3d position;
      if (this.previousPathPoint != null && this.currentPathPoint != null) {
         long elapsed = System.currentTimeMillis() - this.lastPathPointTime;
         float duration = this.blinkLagActive ? 50.0F : this.delay.getValue().floatValue();
         float progress = Math.min(1.0F, (float)elapsed / duration);
         position = this.previousPathPoint.lerp(this.currentPathPoint, progress);
      } else {
         if (this.currentPathPoint == null) {
            return;
         }
         position = this.currentPathPoint;
      }

      float halfWidth = 0.3F;
      float height = 1.8F;
      Box box = new Box(position.x - halfWidth, position.y, position.z - halfWidth, position.x + halfWidth, position.y + height, position.z + halfWidth).expand(0.2);
      Color color = this.boxColor.getValue().toJavaColor();
      Render3D.boxSides(box, color);
   }
}
