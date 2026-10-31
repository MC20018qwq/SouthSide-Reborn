package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.player.FakePlayerEntity;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class Blink extends Module {
   public LinkedList<List<Packet<?>>> linkedList = new LinkedList<>();
   public FakePlayerEntity fakePlayer;
   public final NumberSetting maxPackets = new NumberSetting("Max Packets", 1, 1, 200, 1);
   public static final BooleanSetting booleanSetting = new BooleanSetting("Slow Release", false);
   public final BooleanSetting ignoreKeepAlive = new BooleanSetting("Ignore KeepAlive", false);
   public final BooleanSetting antiAim = new BooleanSetting("Anti Aim", true);
   public final BooleanSetting arrow = new BooleanSetting("Arrow", true);
   public final BooleanSetting projectile = new BooleanSetting("Projectile", true);
   public final BooleanSetting TNT = new BooleanSetting("TNT", true);
   public final BooleanSetting player = new BooleanSetting("Player", true);
   public int ticks;
   public List<Vec3d> positionHistory = new ArrayList<>();

   public void sendPacket(Packet packet) {
      if (PacketDispatcher.client.getNetworkHandler() != null) {
         PacketDispatcher.client.getNetworkHandler().getConnection().send(packet, null);
         Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
      }

      this.syncFakePlayer(packet);
   }

   @Override
   public void onEnable$k() {
      long l = 0L ^ 89524600627006L;
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         this.linkedList.clear();
         this.linkedList.add(new ArrayList<>());
         Module.minecraftClient.player.getAbilities().allowModifyWorld = true;
         Module.minecraftClient.player.onGameModeChanged(GameMode.SURVIVAL);
         this.fakePlayer = new FakePlayerEntity(Module.minecraftClient.player, l, Module.minecraftClient.player.getGameProfile().getName(), 20.0F, true);
         this.fakePlayer.spawned = true;
         this.fakePlayer.targeted = true;
         this.fakePlayer.spawn();
         this.ticks = 0;
         this.positionHistory.add(new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ()));
         super.onEnable$k();
      } else {
         this.setEnabledSilently(false);
      }
   }

   public void flushPacketList(List<Packet<?>> packets) {
      if (Objects.requireNonNull(Module.minecraftClient.getNetworkHandler()).getConnection() != null) {
         packets.forEach(this::sendPacket);
      }

      if (!this.positionHistory.isEmpty()) {
         this.positionHistory.remove(0);
      }
   }

   @Override
   public void onDisable() {
      this.linkedList.forEach(this::flushPacketList);
      this.linkedList.clear();
      this.positionHistory.clear();
      this.ticks = 0;
      if (this.fakePlayer != null) {
         if (Module.minecraftClient.world != null) {
            Module.minecraftClient.world.removeEntity(this.fakePlayer.getId(), RemovalReason.DISCARDED);
         }

         this.fakePlayer = null;
      }

      super.onDisable();
   }

   public boolean isEntityThreat(Entity entity) {
      float f = 1.2F;
      f = 2.2F;
      if (entity instanceof ProjectileEntity projectileEntity) {
         float f2 = 0.99F;
         float f3 = 1.2F;
         float f4 = 0.05F;
         if (!(projectileEntity instanceof ArrowEntity) && (projectileEntity instanceof SnowballEntity || projectileEntity instanceof EggEntity)) {
            f4 = 1.2F;
            f3 = 0.25F;
         }

         double x = entity.getX();
         double y = entity.getY();
         double z = entity.getZ();
         double d = entity.getVelocity().x;
         double d2 = entity.getVelocity().y;
         double d3 = (double)f2;
         double d4 = (double)f3;
         double d5 = (double)f4;
         float f5 = 2.2F;
         float f6 = 0.6F;
         List positionHistory = this.positionHistory;
         double d6 = d5;
         double d7 = d4;
         double d8 = d3;
         double d9 = entity.getVelocity().z;
         double d10 = d2;
         double d11 = d;
         double d12 = z;
         double d13 = y;
         double d14 = x;
         BlockHitResult blockHitResult = null;
         int n = 0;
         int n2 = 0;
         int n3 = positionHistory.size();

         boolean flag;
         while (true) {
            if (!(d13 > -60.0) || n >= positionHistory.size()) {
               flag = false;
               break;
            }

            Vec3d vec3d = new Vec3d(d14, d13, d12);
            Vec3d vec3d2 = new Vec3d(d14 + d11, d13 + d10, d12 + d9);
            RaycastContext raycastContext = new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, MinecraftInstance.client.player);
            if (MinecraftInstance.client.world != null) {
               blockHitResult = MinecraftInstance.client.world.raycast(raycastContext);
            }

            new Vec3d(d14, d13, d12);
            new Vec3d(d14 + d11, d13 + d10, d12 + d9);
            if (blockHitResult != null) {
               flag = false;
               break;
            }

            Box box = new Box(d14 - d7, d13 - d7, d12 - d7, d14 + d7, d13 + d7, d12 + d7);
            Vec3d vec3d3 = (Vec3d)positionHistory.get(n2);
            if (box.intersects(
               new Box(
                  vec3d3.x - (double)f6,
                  vec3d3.y - (double)(f5 / 2.0F),
                  vec3d3.z - (double)f6,
                  vec3d3.x + (double)f6,
                  vec3d3.y + (double)f5,
                  vec3d3.z + (double)f6
               )
            )) {
               flag = true;
               break;
            }

            d14 += d11;
            d13 += d10;
            d12 += d9;
            BlockPos blockPos = new BlockPos((int)d14, (int)d13, (int)d12);
            Block block = MinecraftInstance.client.world.getBlockState(blockPos).getBlock();
            if (block.getDefaultState().isLiquid()) {
               d11 *= 0.6;
               d10 *= 0.6;
               d9 *= 0.6;
            } else {
               d11 *= d8;
               d10 *= d8;
               d9 *= d8;
            }

            d10 -= d6;
            n++;
            n3++;
            n2 += resolveSlowReleaseStep(n, n3 - n2);
         }

         return flag;
      } else if (entity instanceof TntEntity tntEntity) {
         Vec3d vec3d4 = this.positionHistory.get(0);
         boolean flag2;
         if (tntEntity.squaredDistanceTo(vec3d4.x, vec3d4.y, vec3d4.z) <= 30.0 && tntEntity.getFuse() <= 10) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         return flag2;
      } else if (!(entity instanceof PlayerEntity playerEntity)) {
         return false;
      } else {
         Vec3d vec3d5 = this.positionHistory.get(0);
         boolean flag3;
         if (playerEntity.squaredDistanceTo(vec3d5.x, vec3d5.y, vec3d5.z) <= 25.0 && playerEntity.getUuid() != Module.minecraftClient.player.getUuid()) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         return flag3;
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      Packet packet = packetEvent.getPacket();
      if (!this.ignoreKeepAlive.getValue() || !(packet instanceof KeepAliveC2SPacket)) {
         if (packetEvent.getDirection() == PacketDirection.SEND) {
            if (this.linkedList.isEmpty()) {
               this.linkedList.add(new LinkedList<>());
            }

            this.linkedList.getLast().add(packet);
            packetEvent.setCancelled(true);
         }
      }
   }

   public void flushOnePacketGroup() {
      if (!this.linkedList.isEmpty()) {
         this.flushPacketList(this.linkedList.getFirst());
         this.linkedList.removeFirst();
      }
   }

   public Blink() {
      super(Category.Player, "Blink", "666开瞬移了。。");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      this.ticks++;
      this.linkedList.add(new ArrayList<>());
      if (Module.minecraftClient.player != null) {
         this.positionHistory.add(new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ()));
      }

      if (this.linkedList.size() >= this.maxPackets.getValue().intValue() || this.ticks % 10 == 0 && booleanSetting.getValue()) {
         this.flushOnePacketGroup();
      }

      if (this.antiAim.getValue()) {
         while (true) {
            boolean flag = false;
            if (Module.minecraftClient.world != null) {
               for (Entity entity : Module.minecraftClient.world.getEntities()) {
                  if (Module.minecraftClient.player != null
                     && (
                        this.arrow.getValue() && entity instanceof ArrowEntity arrowEntity && !arrowEntity.isInGround()
                           || this.projectile.getValue() && entity instanceof SnowballEntity
                           || entity instanceof EggEntity
                           || this.TNT.getValue() && entity instanceof TntEntity
                           || this.player.getValue()
                              && entity instanceof PlayerEntity playerEntity
                              && this.fakePlayer != null
                              && entity.getId() != this.fakePlayer.getId()
                              && playerEntity.getId() != Module.minecraftClient.player.getId()
                     )
                     && this.isEntityThreat(entity)) {
                     flag = true;
                     break;
                  }
               }
            }

            if (!flag || this.linkedList.size() < 3) {
               break;
            }

            this.flushOnePacketGroup();
         }
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.setEnabledSilently(false);
   }

   public void syncFakePlayer(Packet packet) {
      if (packet instanceof PositionAndOnGround positionAndOnGround) {
         this.fakePlayer.setPosition(positionAndOnGround.x, positionAndOnGround.y, positionAndOnGround.z);
         this.fakePlayer.setYaw(this.fakePlayer.getYaw());
         this.fakePlayer.setPitch(this.fakePlayer.getPitch());
         this.fakePlayer.setOnGround(positionAndOnGround.isOnGround());
      } else if (packet instanceof LookAndOnGround lookAndOnGround) {
         this.fakePlayer.setPosition(this.fakePlayer.getX(), this.fakePlayer.getY(), this.fakePlayer.getZ());
         this.fakePlayer.setHeadYaw(lookAndOnGround.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setPitch(lookAndOnGround.getPitch(this.fakePlayer.getPitch()));
         this.fakePlayer.setOnGround(lookAndOnGround.isOnGround());
         this.fakePlayer.setHeadYaw(lookAndOnGround.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setYaw(lookAndOnGround.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setPitch(lookAndOnGround.pitch);
      } else if (packet instanceof Full full) {
         this.fakePlayer.setPosition(full.x, full.y, full.z);
         this.fakePlayer.setYaw(full.yaw);
         this.fakePlayer.setPitch(full.pitch);
         this.fakePlayer.setOnGround(full.isOnGround());
         this.fakePlayer.setHeadYaw(full.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setYaw(full.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setPitch(full.pitch);
      } else if (packet instanceof ClientCommandC2SPacket clientCommandC2SPacket) {
         if (clientCommandC2SPacket.getMode() == Mode.START_SPRINTING) {
            this.fakePlayer.setSprinting(true);
         } else if (clientCommandC2SPacket.getMode() == Mode.STOP_SPRINTING) {
            this.fakePlayer.setSprinting(false);
         } else if (clientCommandC2SPacket.getMode() == Mode.PRESS_SHIFT_KEY) {
            this.fakePlayer.setSneaking(true);
         } else if (clientCommandC2SPacket.getMode() == Mode.RELEASE_SHIFT_KEY) {
            this.fakePlayer.setSneaking(false);
         }
      } else if (packet instanceof HandSwingC2SPacket handSwingC2SPacket) {
         this.fakePlayer.swingHand(handSwingC2SPacket.getHand());
      }
   }

   public static int resolveSlowReleaseStep(int n, int n2) {
      if (n2 >= 195) {
         return 1;
      } else {
         byte b;
         if (booleanSetting.getValue()) {
            if (n % 10 == 0) {
               b = 1;
            } else {
               b = 0;
            }
         } else {
            b = 0;
         }

         return b;
      }
   }
}
