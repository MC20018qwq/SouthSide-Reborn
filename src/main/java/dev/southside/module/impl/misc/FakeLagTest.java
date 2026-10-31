package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.player.Blink;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.render.MeshBuffers;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.item.consume.UseAction;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class FakeLagTest extends Module {
   public final NumberSetting maxPackets;
   public final BooleanSetting slowRelease;
   public final BooleanSetting ignoreKeepAlive;
   public final BooleanSetting antiAim;
   public final BooleanSetting skipConsumables;
   public final BooleanSetting teams;
   public final NumberSetting dangerRange;
   public final NumberSetting attackSyncDistance;
   public final ColorSetting boxColor;
   public final LinkedList<List<Packet<?>>> linkedList;
   public int tickCounter;
   public final List<Vec3d> positionHistory;
   public Vec3d vec3d;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCacheByThread;

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      this.tickCounter++;
      this.linkedList.add(new ArrayList<>());
      if (Module.minecraftClient.player != null) {
         Vec3d vec3d = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
         this.positionHistory.add(vec3d);
         if (this.vec3d == null) {
            this.vec3d = vec3d;
         }
      }

      if (this.linkedList.size() > this.maxPackets.getValue().intValue()) {
         this.releaseOldestPacketGroup();
      } else if (this.slowRelease.getValue() && this.tickCounter % 10 == 0) {
         this.releaseIfDangerous();
      }

      if (this.antiAim.getValue()) {
         while (true) {
            boolean flag = false;
            if (Module.minecraftClient.world != null) {
               for (Entity entity : Module.minecraftClient.world.getEntities()) {
                  if (entity instanceof ArrowEntity arrowEntity && !arrowEntity.isInGround() && this.isProjectileHeadingToPath(arrowEntity)) {
                     flag = true;
                     break;
                  }
               }
            }

            if (!flag || this.linkedList.size() < 3) {
               break;
            }

            this.releaseOldestPacketGroup();
         }
      }

      this.releaseIfDangerous();
   }

   static {
      clinit$body();
   }

   public boolean isHoldingConsumable() {
      if (!this.skipConsumables.getValue() || Module.minecraftClient.player == null) {
         return false;
      } else if (!Module.minecraftClient.player.isUsingItem()) {
         return false;
      } else {
         ItemStack activeItem = Module.minecraftClient.player.getActiveItem();
         if (activeItem.isEmpty()) {
            return false;
         } else {
            ItemStack itemStack = activeItem;
            UseAction useAction = itemStack.getUseAction();
            boolean flag;
            if (!useAction.equals(UseAction.NONE)) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag2;
            if (!flag && activeItem.getItem() != Items.MILK_BUCKET && !(activeItem.getItem() instanceof PotionItem)) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            return flag2;
         }
      }
   }

   public void releaseOldestPacketGroup() {
      if (!this.linkedList.isEmpty()) {
         this.flushPacketGroup(this.linkedList.getFirst());
         this.linkedList.removeFirst();
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.isEnabled() && Module.minecraftClient.player != null) {
         Vec3d oldestPosition = this.getOldestPosition();
         if (oldestPosition != null) {
            if (this.vec3d == null) {
               this.vec3d = oldestPosition;
            } else {
               Vec3d vec3d = oldestPosition.subtract(this.vec3d);
               double d = 0.35;
               double d2 = vec3d.length();
               if (d2 > d) {
                  Vec3d vec3d2 = vec3d.normalize().multiply(d);
                  this.vec3d = this.vec3d.add(vec3d2);
               } else {
                  this.vec3d = oldestPosition;
               }
            }

            double d3 = (double)Module.minecraftClient.player.getWidth() / 2.0;
            Box box = new Box(
               this.vec3d.x - d3,
               this.vec3d.y,
               this.vec3d.z - d3,
               this.vec3d.x + d3,
               this.vec3d.y + (double)Module.minecraftClient.player.getHeight(),
               this.vec3d.z + d3
            );
            Color color = this.boxColor.getValue().toAwtColor();
            double maxZ = box.maxZ;
            double maxY = box.maxY;
            double maxX = box.maxX;
            double minZ = box.minZ;
            double minY = box.minY;
            double minX = box.minX;
            int n = MeshBuffers.quadBatch.addVertex(minX, minY, minZ).color(color).vertex();
            int n2 = MeshBuffers.quadBatch.addVertex(minX, minY, maxZ).color(color).vertex();
            int n3 = MeshBuffers.quadBatch.addVertex(maxX, minY, minZ).color(color).vertex();
            int n4 = MeshBuffers.quadBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
            int n5 = MeshBuffers.quadBatch.addVertex(minX, maxY, minZ).color(color).vertex();
            int n6 = MeshBuffers.quadBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
            int n7 = MeshBuffers.quadBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
            int n8 = MeshBuffers.quadBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
            MeshBuffers.quadBatch.addQuad(n, n2, n6, n5);
            MeshBuffers.quadBatch.addQuad(n3, n7, n8, n4);
            MeshBuffers.quadBatch.addQuad(n, n5, n7, n3);
            MeshBuffers.quadBatch.addQuad(n2, n4, n8, n6);
            MeshBuffers.quadBatch.addQuad(n, n3, n4, n2);
            MeshBuffers.quadBatch.addQuad(n5, n6, n8, n7);
         }
      }
   }

   @Override
   public void onEnable$k() {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         this.linkedList.clear();
         this.linkedList.add(new ArrayList<>());
         this.tickCounter = 0;
         this.positionHistory.clear();
         this.vec3d = null;
         Vec3d vec3d = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
         this.positionHistory.add(vec3d);
         this.vec3d = vec3d;
         Module.minecraftClient.player.getAbilities().allowModifyWorld = true;
         Module.minecraftClient.player.onGameModeChanged(GameMode.SURVIVAL);
         super.onEnable$k();
      } else {
         this.setEnabledSilently(false);
      }
   }

   public void flushPacketGroup(List<Packet<?>> packets) {
      if (Objects.requireNonNull(Module.minecraftClient.getNetworkHandler()).getConnection() != null) {
         packets.forEach(PacketDispatcher::sendImmediately);
      }

      if (!this.positionHistory.isEmpty()) {
         this.positionHistory.remove(0);
      }
   }

   public void syncPositionOnAttack(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      if (Module.minecraftClient.world != null && !this.positionHistory.isEmpty()) {
         if (Module.minecraftClient.world.getEntityById(playerInteractEntityC2SPacket.entityId) instanceof PlayerEntity playerEntity) {
            Vec3d pos = playerEntity.getPos();
            Vec3d oldestPosition = this.getOldestPosition();
            if (oldestPosition != null) {
               double d = this.attackSyncDistance.getValue().doubleValue();
               double d2 = oldestPosition.distanceTo(pos);

               while (d2 > d && !this.linkedList.isEmpty()) {
                  this.releaseOldestPacketGroup();
                  oldestPosition = this.getOldestPosition();
                  if (oldestPosition == null) {
                     break;
                  }

                  d2 = oldestPosition.distanceTo(pos);
               }
            }
         }
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.setEnabledSilently(false);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      Packet packet = packetEvent.getPacket();
      if (!this.ignoreKeepAlive.getValue() || !(packet instanceof KeepAliveC2SPacket)) {
         if (packetEvent.getDirection() == PacketDirection.SEND) {
            if (this.isHoldingConsumable()) {
               return;
            }

            if (this.linkedList.isEmpty()) {
               this.linkedList.add(new LinkedList<>());
            }

            this.linkedList.getLast().add(packet);
            packetEvent.setCancelled(true);
            if (packet instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket && playerInteractEntityC2SPacket.type == PlayerInteractEntityC2SPacket.ATTACK) {
               this.syncPositionOnAttack(playerInteractEntityC2SPacket);
            }
         }
      }
   }

   public Vec3d getOldestPosition() {
      return this.positionHistory.isEmpty() ? null : this.positionHistory.get(0);
   }

   public void releaseIfDangerous() {
      if (this.isDangerousPlayerNearby()) {
         while (!this.linkedList.isEmpty() && this.isDangerousPlayerNearby()) {
            this.releaseOldestPacketGroup();
         }
      }
   }

   @Override
   public void onDisable() {
      this.linkedList.forEach(this::flushPacketGroup);
      this.linkedList.clear();
      this.positionHistory.clear();
      this.tickCounter = 0;
      super.onDisable();
   }

   public boolean isProjectileHeadingToPath(Entity entity) {
      float f = 1.2F;
      f = 2.2F;
      if (!(entity instanceof ProjectileEntity)) {
         return false;
      } else {
         float f2 = 0.99F;
         float f3 = 1.2F;
         float f4 = 0.05F;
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
            n2 += Blink.resolveSlowReleaseStep(n, n3 - n2);
         }

         return flag;
      }
   }

   public FakeLagTest(char c, int n, short s) {
      super(Category.Misc, "FakeLagTest", "Blink-style fake lag");
      int n2 = (int)((((long)c << 48 | (long)n << 32 >>> 16 | (long)s << 48 >>> 48) ^ 85498267165767L ^ 40887162814385L) << 32 >>> 48);
      int n3 = (int)((((long)c << 48 | (long)n << 32 >>> 16 | (long)s << 48 >>> 48) ^ 85498267165767L ^ 40887162814385L) << 48 >>> 48);
      int n4 = (int)((((long)c << 48 | (long)n << 32 >>> 16 | (long)s << 48 >>> 48) ^ 85498267165767L ^ 81389655028933L) >>> 48);
      long l = (((long)c << 48 | (long)n << 32 >>> 16 | (long)s << 48 >>> 48) ^ 85498267165767L ^ 81389655028933L) << 16 >>> 16;
      long l2 = ((long)c << 48 | (long)n << 32 >>> 16 | (long)s << 48 >>> 48) ^ 85498267165767L;
      int n5 = (int)((((long)c << 48 | (long)n << 32 >>> 16 | (long)s << 48 >>> 48) ^ 85498267165767L ^ 40887162814385L) >>> 32);
      this.maxPackets = new NumberSetting(
         "Max Packets", decodeNumber(14789, 8680094343079551855L ^ l2), 1, decodeNumber(22470, 3150610934918614383L ^ l2), 1
      );
      this.slowRelease = new BooleanSetting("Slow Release", false);
      this.ignoreKeepAlive = new BooleanSetting("Ignore KeepAlive", false);
      this.antiAim = new BooleanSetting("Anti Aim", true);
      this.skipConsumables = new BooleanSetting("Skip Consumables", true);
      this.teams = new BooleanSetting("Teams", false);
      this.dangerRange = new NumberSetting("Danger Range", 4.0, 1.0, n5, n2, n3, 8.0, 0.1);
      this.attackSyncDistance = new NumberSetting("Attack Sync Distance", 3.0, 1.0, n5, n2, n3, 6.0, 0.1);
      this.boxColor = new ColorSetting(
         "Box Color",
         new OneColor(
            decodeNumber(6995, 1915856665145131512L ^ l2),
            (char)n4,
            decodeNumber(26804, 1714983320288997913L ^ l2),
            decodeNumber(20843, 4583277562639027141L ^ l2),
            decodeNumber(21010, 3038929927989594302L ^ l2),
            l
         )
      );
      this.linkedList = new LinkedList<>();
      this.positionHistory = new ArrayList<>();
   }

   public static int decodeNumber(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 20467;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCacheByThread.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCacheByThread.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/MO", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public boolean isDangerousPlayerNearby() {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         Vec3d oldestPosition = this.getOldestPosition();
         if (oldestPosition == null) {
            return false;
         } else {
            double d = this.dangerRange.getValue().doubleValue();
            Vec3d vec3d = oldestPosition.subtract(Module.minecraftClient.player.getPos());
            Box box = Module.minecraftClient.player.getBoundingBox().offset(vec3d);
            Iterator<? extends PlayerEntity> playerEntityIterator = Module.minecraftClient.world.getPlayers().iterator();

            while (true) {
               PlayerEntity playerEntity;
               while (true) {
                  if (!playerEntityIterator.hasNext()) {
                     return false;
                  }

                  playerEntity = playerEntityIterator.next();
                  if (playerEntity != Module.minecraftClient.player && playerEntity.isAlive() && !playerEntity.isSpectator()) {
                     if (this.teams.getValue()) {
                        break;
                     }

                     Entity entity = playerEntity;
                     boolean flag;
                     if (!(entity instanceof PlayerEntity)) {
                        flag = false;
                     } else if (Module.minecraftClient.player == null) {
                        flag = false;
                     } else {
                        ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                        Class<Teams> clazz = Teams.class;
                        ModuleManager moduleManager2 = moduleManager;
                        Class clazz2 = clazz;
                        Class clazz3 = clazz2;
                        if (!moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()) {
                           flag = false;
                        } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                           int teamColorValue = entity.getTeamColorValue();
                           int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                           boolean flag2;
                           if (teamColorValue == teamColorValue2) {
                              flag2 = true;
                           } else {
                              flag2 = false;
                           }

                           flag = flag2;
                        } else {
                           String scoreboardTeamName = Teams.getScoreboardTeamName(entity);
                           String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                           flag = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                        }
                     }

                     if (!flag) {
                        break;
                     }
                  }
               }

               if (!(playerEntity.squaredDistanceTo(Module.minecraftClient.player) > d * d)) {
                  boolean flag3 = box.intersects(playerEntity.getBoundingBox());
                  double d2 = playerEntity.squaredDistanceTo(oldestPosition.x, oldestPosition.y, oldestPosition.z);
                  double d3 = playerEntity.squaredDistanceTo(Module.minecraftClient.player);
                  if (flag3 || d2 < d3) {
                     return true;
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   private static void clinit$body() {
      cipherCacheByThread = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         369637739563113427L,
         8811779655262296681L,
         -1344816711211910119L,
         7354815501999442185L,
         -2154382166681164285L,
         7247522741245922070L,
         3312003266063292924L
      };
      INTEGER_ARRAY = new Integer[7];
   }
}
