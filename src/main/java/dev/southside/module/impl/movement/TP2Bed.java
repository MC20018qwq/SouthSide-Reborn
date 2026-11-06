package dev.southside.module.impl.movement;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.world.BedTeamColor;
import dev.southside.utils.world.BlockEntityIterator;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public class TP2Bed extends Module {
   private static final int POSITION_GRACE_TICKS = 5;
   private static TP2Bed activeInstance;

   public final Switch autoDisable = new Switch("Auto Disable", true);
   public final Switch ignoreOwnBed = new Switch("Ignore Own Bed", true);
   public final Switch debug = new Switch("Debug", false);

   private Session session;
   private Vec3d targetPosition;
   private int graceTicks;
   private boolean wasFlying;
   private boolean wasSpectating;
   private boolean awaitingRespawnPosition;
   private int skippedOwnBeds;
   private BedTeamColor lastOwnTeam;

   public TP2Bed() {
      super(Category.Movement, "TP2Bed", "旁观或飞行结束后传送到已加载区块中最近的床");
   }

   @Override
   public void onEnable() {
      activeInstance = this;
      resetTeleportState();
      bindSession();
      awaitingRespawnPosition = minecraftClient.player == null || minecraftClient.player.isDead();
   }

   @Override
   public void onDisable() {
      if (activeInstance == this) {
         activeInstance = null;
      }
      resetTeleportState();
   }

   private void resetTeleportState() {
      session = null;
      targetPosition = null;
      graceTicks = 0;
      wasFlying = false;
      wasSpectating = false;
   }

   private void bindSession() {
      ClientPlayNetworkHandler connection = minecraftClient.getNetworkHandler();
      if (connection != null && minecraftClient.player != null && minecraftClient.world != null) {
         wasFlying = minecraftClient.player.getAbilities().flying;
         wasSpectating = minecraftClient.player.isSpectator();
         session = new Session(connection, minecraftClient.player, minecraftClient.world);
      }
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      resetTeleportState();
      awaitingRespawnPosition = true;
   }

   public BlockPos findNearestBed() {
      Session current = session;
      if (current == null || !current.isCurrent()) {
         return null;
      }

      boolean filterOwn = this.ignoreOwnBed.getValue();
      BedTeamColor ownTeam = filterOwn ? BedTeamColor.ownTeam() : null;
      this.lastOwnTeam = ownTeam;
      this.skippedOwnBeds = 0;

      Vec3d playerPosition = current.player.getPos();
      BlockPos nearestBed = null;
      double nearestDistanceSquared = Double.POSITIVE_INFINITY;
      BlockEntityIterator blockEntities = new BlockEntityIterator();
      while (blockEntities.hasNext()) {
         BlockEntity blockEntity = blockEntities.next();
         if (!(blockEntity instanceof BedBlockEntity)) {
            continue;
         }

         BlockState state = current.world.getBlockState(blockEntity.getPos());
         if (!(state.getBlock() instanceof BedBlock)) {
            continue;
         }

         BlockPos head = state.get(BedBlock.PART) == BedPart.HEAD
            ? blockEntity.getPos().toImmutable()
            : blockEntity.getPos().offset(state.get(BedBlock.FACING));
         BlockState headState = current.world.getBlockState(head);
         int targetY = head.getY() + 1;
         if (!(headState.getBlock() instanceof BedBlock) || headState.get(BedBlock.PART) != BedPart.HEAD
            || targetY < current.world.getBottomY() || targetY >= current.world.getBottomY() + current.world.getHeight()
            || !current.world.getWorldBorder().contains(head)) {
            continue;
         }

         // 与本方队伍同色的床跳过
         if (ownTeam != null && BedTeamColor.fromState(headState) == ownTeam) {
            this.skippedOwnBeds++;
            continue;
         }

         double distanceSquared = playerPosition.squaredDistanceTo(Vec3d.ofCenter(head));
         if (distanceSquared < nearestDistanceSquared) {
            nearestDistanceSquared = distanceSquared;
            nearestBed = head;
         }
      }
      return nearestBed;
   }

   public void teleportToBed() {
      Session current = session;
      if (current == null || !current.isCurrent() || awaitingRespawnPosition || graceTicks > 0 || current.player.isDead()) {
         return;
      }

      BlockPos bed = findNearestBed();
      if (bed == null) {
         if (this.skippedOwnBeds > 0) {
            ChatUtils.sendError(Text.literal("[TP2Bed] 只找到本方队伍颜色的床, 已跳过 " + this.skippedOwnBeds + " 张"));
         } else {
            ChatUtils.sendError(Text.literal("[TP2Bed] 已加载区块中未找到床"));
         }
         return;
      }

      if (this.debug.getValue()) {
         String ownName = this.lastOwnTeam == null ? "未知" : this.lastOwnTeam.getChineseName();
         int armorRgb = BedTeamColor.armorRgb();
         String armorText = armorRgb < 0 ? "无" : String.format("#%06X", armorRgb & 0xFFFFFF);
         BedTeamColor targetColor = BedTeamColor.fromState(current.world.getBlockState(bed));
         String targetName = targetColor == null ? "未知" : targetColor.getChineseName();
         debugMessage("本方床色: " + ownName + "(皮甲 " + armorText + ") / 目标床色: " + targetName);
      }

      Vec3d destination = new Vec3d(bed.getX() + 0.5, bed.getY() + 1.0, bed.getZ() + 0.5);
      targetPosition = destination;
      graceTicks = POSITION_GRACE_TICKS;
      sendPosition(destination);
      holdPosition(current, destination);
      debugMessage("传送到 " + bed.getX() + ", " + (bed.getY() + 1) + ", " + bed.getZ());
   }

   // 在原版收包方法切回客户端线程后调用，保持状态包和定位包的处理顺序。
   public static void onServerAbilities(ClientPlayNetworkHandler connection, boolean flying) {
      TP2Bed module = activeFor(connection);
      if (module == null) {
         return;
      }
      boolean flightEnded = module.wasFlying && !flying;
      module.wasFlying = flying;
      if (flightEnded) {
         module.debugMessage("服务器结束飞行，尝试传送");
         module.teleportToBed();
      }
   }

   public static void onServerGameMode(ClientPlayNetworkHandler connection, GameStateChangeS2CPacket packet) {
      if (packet.getReason() != GameStateChangeS2CPacket.GAME_MODE_CHANGED) {
         return;
      }
      TP2Bed module = activeFor(connection);
      if (module == null) {
         return;
      }
      boolean spectating = (int)packet.getValue() == GameMode.SPECTATOR.getId();
      boolean spectatorEnded = module.wasSpectating && !spectating;
      module.wasSpectating = spectating;
      if (spectatorEnded) {
         module.debugMessage("服务器结束旁观，尝试传送");
         module.teleportToBed();
      }
   }

   public static void beforeServerRespawn(ClientPlayNetworkHandler connection) {
      TP2Bed module = activeFor(connection);
      if (module != null) {
         module.resetTeleportState();
         module.awaitingRespawnPosition = true;
      }
   }

   public static boolean onServerPosition(ClientPlayNetworkHandler connection, PlayerPositionLookS2CPacket packet) {
      TP2Bed module = activeFor(connection);
      if (module == null || module.graceTicks <= 0 || module.targetPosition == null || module.session.player.isDead()) {
         return false;
      }
      PacketUtils.sendPacketNoEvent(new TeleportConfirmC2SPacket(packet.teleportId()));
      sendPosition(module.targetPosition);
      holdPosition(module.session, module.targetPosition);
      module.debugMessage("保持目标位置，确认传送 " + packet.teleportId());
      return true;
   }

   public static void afterServerPosition(ClientPlayNetworkHandler connection) {
      TP2Bed module = activeFor(connection);
      if (module != null) {
         module.awaitingRespawnPosition = false;
      }
   }

   private static TP2Bed activeFor(ClientPlayNetworkHandler connection) {
      TP2Bed module = activeInstance;
      if (module == null || !module.isEnabled() || !minecraftClient.isOnThread()
         || minecraftClient.getNetworkHandler() != connection) {
         return null;
      }
      if (module.session == null || !module.session.isCurrent()) {
         module.resetTeleportState();
         module.bindSession();
      }
      return module.session != null && module.session.isCurrent() ? module : null;
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      Session current = session;
      if (current == null || !current.isCurrent()) {
         resetTeleportState();
         bindSession();
         return;
      }
      if (current.player.isDead()) {
         awaitingRespawnPosition = true;
         targetPosition = null;
         graceTicks = 0;
         wasFlying = false;
         wasSpectating = false;
         return;
      }
      if (graceTicks <= 0 || targetPosition == null) {
         return;
      }

      holdPosition(current, targetPosition);
      if (--graceTicks == 0) {
         targetPosition = null;
         debugMessage("位置保持结束");
         if (autoDisable.getValue()) {
            setEnabled(false);
         }
      }
   }

   private static void sendPosition(Vec3d position) {
      PacketUtils.sendPacketNoEvent(new PositionAndOnGround(position.x, position.y, position.z, true, false));
   }

   private static void holdPosition(Session current, Vec3d position) {
      current.player.setPosition(position);
      current.player.setVelocity(Vec3d.ZERO);
   }

   private void debugMessage(String message) {
      if (debug.getValue()) {
         ChatUtils.sendInfo(Text.literal("[TP2Bed] " + message));
      }
   }

   private record Session(ClientPlayNetworkHandler connection, ClientPlayerEntity player, ClientWorld world) {
      private boolean isCurrent() {
         return connection == minecraftClient.getNetworkHandler() && connection.getConnection().isOpen()
            && player == minecraftClient.player && world == minecraftClient.world;
      }
   }
}
