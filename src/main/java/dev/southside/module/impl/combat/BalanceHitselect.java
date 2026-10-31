package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.misc.Teams;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.network.PacketDispatcher;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class BalanceHitselect extends Module {
   public long hitselectStartTime;
   public boolean holdingPackets;
   public NumberSetting startReach;
   public NumberSetting attackReach;
   public BooleanSetting FOVCheck;
   public BooleanSetting distanceCheck;
   public BooleanSetting debug;
   public final BalanceHitselect.PacketQueue packetQueue;

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (attackEntityEvent.fmv$1 == EventPhase.POST && this.holdingPackets) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null && this.debug.getValue()) {
            this.sendChatPrefix(24451319280204L, "§4[BHS] Release | Attack", new Object[0]);
         }

         this.packetQueue.flush();
         this.holdingPackets = false;
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.fdx$0 == EventPhase.PRE) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.player.isAlive() && !Module.minecraftClient.player.isDead()) {
            PlayerEntity playerEntity = findNearestPlayer();
            if (playerEntity != null) {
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
                  if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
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
                  double d = this.startReach.getValue().doubleValue();
                  double d2 = this.attackReach.getValue().doubleValue();
                  double d3 = (double)Module.minecraftClient.player.distanceTo(playerEntity);
                  boolean flag3;
                  if (this.FOVCheck.getValue() && !this.isWithinFov(playerEntity, 180.0)) {
                     flag3 = false;
                  } else {
                     flag3 = true;
                  }

                  boolean flag4;
                  if (d3 < d && flag3) {
                     flag4 = true;
                  } else {
                     flag4 = false;
                  }

                  boolean flag5 = flag4;
                  if (this.distanceCheck.getValue()) {
                     boolean flag6;
                     if (flag4 && d3 >= d2) {
                        flag6 = true;
                     } else {
                        flag6 = false;
                     }

                     flag5 = flag6;
                  }

                  if (flag5) {
                     if (!this.holdingPackets) {
                        if (Module.minecraftClient.world != null && Module.minecraftClient.player != null && this.debug.getValue()) {
                           this.sendChatPrefix(24451319280204L, String.format("§2[BHS] Cache | Distance: %s", d3), new Object[0]);
                        }

                        this.holdingPackets = true;
                        this.hitselectStartTime = System.currentTimeMillis();
                     }
                  } else if (this.holdingPackets) {
                     String str = "Condition not met";
                     if (this.distanceCheck.getValue() && d3 < d2) {
                        str = "Too Close";
                     } else if (d3 >= d) {
                        str = "Too Far";
                     } else if (this.FOVCheck.getValue() && !this.isWithinFov(playerEntity, 180.0)) {
                        str = "Out of FOV";
                     }

                     if (Module.minecraftClient.world != null && Module.minecraftClient.player != null && this.debug.getValue()) {
                        this.sendChatPrefix(24451319280204L, String.format("§4[BHS] Release | %s | Distance: %s", str, d3), new Object[0]);
                     }

                     this.packetQueue.flush();
                     this.holdingPackets = false;
                  }

                  if (this.holdingPackets && System.currentTimeMillis() - this.hitselectStartTime >= 750L) {
                     if (Module.minecraftClient.world != null && Module.minecraftClient.player != null && this.debug.getValue()) {
                        this.sendChatPrefix(24451319280204L, "§4[BHS] Release | Timeout", new Object[0]);
                     }

                     this.packetQueue.flush();
                     this.holdingPackets = false;
                  }

                  return;
               }
            }

            if (this.holdingPackets) {
               if (Module.minecraftClient.world != null && Module.minecraftClient.player != null && this.debug.getValue()) {
                  this.sendChatPrefix(24451319280204L, "§4[BHS] Release | No Player", new Object[0]);
               }

               this.packetQueue.flush();
               this.holdingPackets = false;
            }
         } else {
            this.packetQueue.flush();
         }
      }
   }

   public boolean isWithinFov(PlayerEntity playerEntity, double d) {
      if (Module.minecraftClient.player != null && playerEntity != null) {
         double x = playerEntity.getX() - Module.minecraftClient.player.getX();
         double z = playerEntity.getZ() - Module.minecraftClient.player.getZ();
         double d2 = Math.toDegrees(Math.atan2(z, x)) - (double)Module.minecraftClient.player.getYaw() - 90.0;
         d2 = MathHelper.wrapDegrees(d2);
         boolean flag;
         if (Math.abs(d2) <= d / 2.0) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return false;
      }
   }

   public static PlayerEntity findNearestPlayer() {
      PlayerEntity playerEntity = null;
      double d = Double.MAX_VALUE;
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      if (minecraftClient.world != null) {
         for (PlayerEntity playerEntity2 : minecraftClient.world.getPlayers()) {
            if (playerEntity2 != minecraftClient.player) {
               double d2 = 0.0;
               if (minecraftClient.player != null) {
                  d2 = (double)minecraftClient.player.distanceTo(playerEntity2);
               }

               if (d2 < d) {
                  d = d2;
                  playerEntity = playerEntity2;
               }
            }
         }
      }

      return playerEntity;
   }

   public BalanceHitselect() {
      super(Category.Combat, "Balance Hitselect", "Balance hit select with blink");
      int n = (int)((0L ^ 56950933645354L) >>> 32);
      int n2 = (int)((0L ^ 56950933645354L) << 32 >>> 48);
      int n3 = (int)((0L ^ 56950933645354L) << 48 >>> 48);
      this.hitselectStartTime = 0L;
      this.holdingPackets = false;
      this.startReach = new NumberSetting("Start Reach", 4.0, 0.5, n, n2, n3, 10.0, 0.01);
      this.attackReach = new NumberSetting("Attack Reach", 3.0, 1.0, n, n2, n3, 6.0, 0.01);
      this.FOVCheck = new BooleanSetting("FOV Check", true);
      this.distanceCheck = new BooleanSetting("Distance Check", true);
      this.debug = new BooleanSetting("Debug", true);
      this.packetQueue = new BalanceHitselect.PacketQueue(PacketDispatcher::sendImmediately);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.isSend() && this.holdingPackets) {
         this.packetQueue.enqueue(packetEvent.packet);
         packetEvent.setCancelled(true);
      }
   }

   public static class PacketQueue {
      public final List<Packet<?>> packets = new CopyOnWriteArrayList<>();
      public final BalanceHitselect.PacketSender sender;

      public void flush() {
         for (Packet packet : this.packets) {
            this.sender.send(packet);
         }

         this.packets.clear();
      }

      public void clear() {
         this.packets.clear();
      }

      public PacketQueue(BalanceHitselect.PacketSender packetSender) {
         this.sender = packetSender;
      }

      public void enqueue(Packet packet) {
         this.packets.add(packet);
      }
   }

   public interface PacketSender {
      void send(Packet<?> packet);
   }
}
