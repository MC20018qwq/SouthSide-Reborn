package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.player.FakePlayerEntity;
import dev.southside.utils.network.PacketUtils;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class Blink extends Module {
   public final Slider maxPackets = new Slider("Max Packets", 1, 1, 200, 1);
   public static final Switch slowRelease = new Switch("Slow Release", false);
   public final Switch ignoreKeepAlive = new Switch("Ignore KeepAlive", false);
   public final Switch antiAim = new Switch("Anti Aim", true);
   public final Switch arrow = new Switch("Arrow", true);
   public final Switch projectile = new Switch("Projectile", true);
   public final Switch tnt = new Switch("TNT", true);
   public final Switch player = new Switch("Player", true);

   private final LinkedList<List<Packet<?>>> packetGroups = new LinkedList<>();
   private final List<Vec3d> positionHistory = new ArrayList<>();
   private FakePlayerEntity fakePlayer;
   private int bufferedTicks;

   public Blink() {
      super(Category.Player, "Blink", "666开瞬移了。。");
   }

   @Override
   public void onEnable() {
      if (mc.player == null || mc.world == null) {
         setEnabled(false);
         return;
      }
      packetGroups.clear();
      packetGroups.add(new ArrayList<>());
      mc.player.getAbilities().allowModifyWorld = true;
      mc.player.onGameModeChanged(GameMode.SURVIVAL);
      fakePlayer = new FakePlayerEntity(mc.player, mc.player.getGameProfile().getName(), 20.0F, true);
      fakePlayer.spawned = true;
      fakePlayer.targeted = true;
      fakePlayer.spawn();
      bufferedTicks = 0;
      positionHistory.add(mc.player.getPos());
      super.onEnable();
   }

   @Override
   public void onDisable() {
      while (!packetGroups.isEmpty()) {
         releaseOldestGroup();
      }
      positionHistory.clear();
      bufferedTicks = 0;
      if (fakePlayer != null) {
         if (mc.world != null) {
            mc.world.removeEntity(fakePlayer.getId(), RemovalReason.DISCARDED);
         }
         fakePlayer = null;
      }
      super.onDisable();
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.getDirection() != PacketDirection.SEND
         || ignoreKeepAlive.getValue() && event.getPacket() instanceof KeepAliveC2SPacket) {
         return;
      }
      if (packetGroups.isEmpty()) {
         packetGroups.add(new ArrayList<>());
      }
      packetGroups.getLast().add(event.getPacket());
      event.setCancelled(true);
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (mc.player == null || mc.world == null) {
         setEnabled(false);
         return;
      }
      bufferedTicks++;
      packetGroups.add(new ArrayList<>());
      positionHistory.add(mc.player.getPos());
      if (packetGroups.size() >= maxPackets.getValue().intValue() || bufferedTicks % 10 == 0 && slowRelease.getValue()) {
         releaseOldestGroup();
      }
      if (antiAim.getValue()) {
         while (packetGroups.size() >= 3 && hasNearbyThreat()) {
            releaseOldestGroup();
         }
      }
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      setEnabled(false);
   }

   private void releaseOldestGroup() {
      if (packetGroups.isEmpty()) {
         return;
      }
      for (Packet<?> packet : packetGroups.removeFirst()) {
         PacketUtils.sendPacketNoEvent(packet);
         updateFakePlayer(packet);
      }
      if (!positionHistory.isEmpty()) {
         positionHistory.removeFirst();
      }
   }

   private boolean hasNearbyThreat() {
      if (positionHistory.isEmpty()) {
         return false;
      }
      for (Entity entity : mc.world.getEntities()) {
         if (isTrackedThreat(entity) && threatensBufferedPosition(entity)) {
            return true;
         }
      }
      return false;
   }

   private boolean isTrackedThreat(Entity entity) {
      return arrow.getValue() && entity instanceof ArrowEntity arrowEntity && !arrowEntity.isInGround()
         || projectile.getValue() && (entity instanceof SnowballEntity || entity instanceof EggEntity)
         || tnt.getValue() && entity instanceof TntEntity
         || player.getValue() && entity instanceof PlayerEntity && fakePlayer != null
            && entity.getId() != fakePlayer.getId() && entity.getId() != mc.player.getId();
   }

   private boolean threatensBufferedPosition(Entity entity) {
      if (entity instanceof ProjectileEntity flyingEntity) {
         return projectileIntersectsHistory(flyingEntity);
      }
      Vec3d serverPosition = positionHistory.getFirst();
      if (entity instanceof TntEntity explosive) {
         return explosive.squaredDistanceTo(serverPosition) <= 30.0 && explosive.getFuse() <= 10;
      }
      return entity instanceof PlayerEntity otherPlayer && otherPlayer.squaredDistanceTo(serverPosition) <= 25.0
         && !otherPlayer.getUuid().equals(mc.player.getUuid());
   }

   private boolean projectileIntersectsHistory(ProjectileEntity entity) {
      double collisionRadius = 1.2F;
      double gravity = 0.05F;
      if (!(entity instanceof ArrowEntity) && (entity instanceof SnowballEntity || entity instanceof EggEntity)) {
         collisionRadius = 0.25F;
         gravity = 1.2F;
      }
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      double velocityX = entity.getVelocity().x;
      double velocityY = entity.getVelocity().y;
      double velocityZ = entity.getVelocity().z;
      int historyIndex = 0;
      int projectedHistorySize = positionHistory.size();
      for (int tick = 0; y > -60.0 && tick < positionHistory.size() && historyIndex < positionHistory.size(); tick++) {
         Vec3d start = new Vec3d(x, y, z);
         Vec3d end = new Vec3d(x + velocityX, y + velocityY, z + velocityZ);
         BlockHitResult hit = mc.world.raycast(new RaycastContext(start, end, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
         if (hit != null && hit.getType() == Type.BLOCK) {
            return false;
         }
         Box projectileBounds = new Box(x - collisionRadius, y - collisionRadius, z - collisionRadius,
            x + collisionRadius, y + collisionRadius, z + collisionRadius);
         Vec3d bufferedPosition = positionHistory.get(historyIndex);
         float playerHeight = 2.2F;
         float playerHalfWidth = 0.6F;
         Box playerBounds = new Box(
            bufferedPosition.x - playerHalfWidth, bufferedPosition.y - playerHeight / 2.0F, bufferedPosition.z - playerHalfWidth,
            bufferedPosition.x + playerHalfWidth, bufferedPosition.y + playerHeight, bufferedPosition.z + playerHalfWidth);
         if (projectileBounds.intersects(playerBounds)) {
            return true;
         }
         x += velocityX;
         y += velocityY;
         z += velocityZ;
         BlockPos position = new BlockPos((int)x, (int)y, (int)z);
         double drag = mc.world.getBlockState(position).getBlock().getDefaultState().isLiquid() ? 0.6 : (double)0.99F;
         velocityX *= drag;
         velocityY *= drag;
         velocityZ *= drag;
         velocityY -= gravity;
         projectedHistorySize++;
         historyIndex += releaseStep(tick + 1, projectedHistorySize - historyIndex);
      }
      return false;
   }

   private static int releaseStep(int tick, int queuedPositions) {
      return queuedPositions >= 195 || slowRelease.getValue() && tick % 10 == 0 ? 1 : 0;
   }

   private void updateFakePlayer(Packet<?> packet) {
      if (fakePlayer == null) {
         return;
      }
      if (packet instanceof PositionAndOnGround movement) {
         fakePlayer.setPosition(movement.x, movement.y, movement.z);
         fakePlayer.setOnGround(movement.isOnGround());
      } else if (packet instanceof LookAndOnGround look) {
         fakePlayer.setHeadYaw(look.getYaw(fakePlayer.getYaw()));
         fakePlayer.setYaw(look.getYaw(fakePlayer.getYaw()));
         fakePlayer.setPitch(look.pitch);
         fakePlayer.setOnGround(look.isOnGround());
      } else if (packet instanceof Full movement) {
         fakePlayer.setPosition(movement.x, movement.y, movement.z);
         fakePlayer.setYaw(movement.yaw);
         fakePlayer.setHeadYaw(movement.getYaw(fakePlayer.getYaw()));
         fakePlayer.setPitch(movement.pitch);
         fakePlayer.setOnGround(movement.isOnGround());
      } else if (packet instanceof ClientCommandC2SPacket command) {
         switch (command.getMode()) {
            case START_SPRINTING -> fakePlayer.setSprinting(true);
            case STOP_SPRINTING -> fakePlayer.setSprinting(false);
            case PRESS_SHIFT_KEY -> fakePlayer.setSneaking(true);
            case RELEASE_SHIFT_KEY -> fakePlayer.setSneaking(false);
            default -> { }
         }
      } else if (packet instanceof HandSwingC2SPacket swing) {
         fakePlayer.swingHand(swing.getHand());
      }
   }
}
