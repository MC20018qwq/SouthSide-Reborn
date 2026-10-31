package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.GrimFly;
import dev.southside.module.impl.player.NoFall;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.RandomUtil;
import dev.southside.util.math.DeltaThreshold;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.SlotChangedStateC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class Disabler extends Module {
   public static boolean sprintingStarted = false;
   public boolean duplicateCommandSeen = false;
   public int previousSelectedSlot;
   public int lastSelectedSlot;
   public final BooleanSetting badPacketsA = new BooleanSetting("BadPackets A", true);
   public final BooleanSetting badPacketsB = new BooleanSetting("BadPackets B", true);
   public final BooleanSetting badPacketsD = new BooleanSetting("BadPackets D", true);
   public final BooleanSetting badPacketsF = new BooleanSetting("BadPackets F", true);
   public final BooleanSetting badPacketsP = new BooleanSetting("BadPackets P", true);
   public final BooleanSetting badPacketsW = new BooleanSetting("BadPackets W", true);
   public final BooleanSetting badPacketsX = new BooleanSetting("BadPackets X", true);
   public final BooleanSetting badPacketsY = new BooleanSetting("BadPackets Y", true);
   public final BooleanSetting inventory = new BooleanSetting("Inventory", false);
   public final BooleanSetting aimDuplicateLook = new BooleanSetting("AimDuplicateLook", true);
   public final BooleanSetting fastSwitch = new BooleanSetting("FastSwitch", false);
   public final BooleanSetting aimStep = new BooleanSetting("AimStep", true);
   public final BooleanSetting equalRotation = new BooleanSetting("equalRotation", true);
   public static final BooleanSetting booleanSetting = new BooleanSetting("GrimPost", true);
   public final BooleanSetting showLogging = new BooleanSetting("ShowLogging", true);
   public final BooleanSetting loggingLag = new BooleanSetting("LoggingLag", false);
   public final ConcurrentLinkedQueue<Packet<?>> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
   public long longValue = 0L;
   public float lastYaw = 0.0F;
   public float lastPitch = 0.0F;
   public double doubleValue;
   public float floatValue3;
   public float floatValue4;
   public float floatValue5;
   public boolean pendingBlockInteract = false;
   public boolean lastOnGround = false;
   public static float lastSentYaw;
   public static boolean disableActive = false;
   public static List<Packet> bufferedPackets = new CopyOnWriteArrayList<>();
   public static boolean flag6 = false;
   public boolean pendingPositionLook = false;
   public Queue<Mode> queue = new LinkedBlockingQueue<>();

   public static float wrapAngleTo(float f, float f2) {
      float f3 = f;

      float f4;
      for (f4 = f - f2; f4 > 180.0F; f4 = f3 - f2) {
         f3 -= 360.0F;
      }

      while (f4 < -180.0F) {
         f3 += 360.0F;
         f4 = f3 - f2;
      }

      return f3;
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
   }

   @Override
   public void onDisable() {
      this.queue.clear();
   }

   public static boolean shouldDisable() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoFall> clazz = NoFall.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      NoFall noFall = (NoFall)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      moduleManager = Southside.INSTANCE.getModuleManager();
      Class<GrimFly> clazz3 = GrimFly.class;
      moduleManager2 = moduleManager;
      Class clazz4 = clazz3;
      GrimFly grimFly = (GrimFly)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz4, var1)).findFirst().orElseThrow();
      moduleManager = Southside.INSTANCE.getModuleManager();
      Class<Disabler> clazz5 = Disabler.class;
      moduleManager2 = moduleManager;
      Class clazz6 = clazz5;
      boolean flag;
      if (!((Disabler)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz6, var1)).findFirst().orElseThrow()).isEnabled()
         || !booleanSetting.getValue()
         || grimFly.isEnabled() && grimFly.tickCounter % 2 == 0 && (grimFly.tickCounter >= 20 || grimFly.tickCounter % 4 == 0)
         || noFall.isEnabled() && noFall.resetSprintNextTick) {
         flag = false;
      } else {
         flag = true;
      }

      if (disableActive && !flag) {
         disableActive = false;
         Module.minecraftClient.execute(Disabler::flushBufferedPackets);
      }

      disableActive = flag;
      return flag;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      sprintingStarted = false;
      this.lastSelectedSlot = -1;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.player != null) {
         Packet packet = packetEvent.getPacket();
         if (packetEvent.getDirection() != PacketDirection.SEND) {
            if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
               this.pendingPositionLook = true;
               if (this.loggingLag.getValue()) {
                  PlayerPosition playerPosition = playerPositionLookS2CPacket.change();
                  Vec3d vec3d = playerPosition.position();
                  Vec3d vec3d2 = playerPosition.deltaMovement();
                  Object[] objs = new Object[]{
                     "§fPos §7%.1f %.1f %.1f §7| §fVel §7%.2f %.2f %.2f §7| §fYaw §7%.1f §fPitch §7%.1f",
                     73378380643652L,
                     new Object[]{vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z, playerPosition.yaw(), playerPosition.pitch()}
                  };
                  String str = "§fPos §7%.1f %.1f %.1f §7| §fVel §7%.2f %.2f %.2f §7| §fYaw §7%.1f §fPitch §7%.1f";
                  Object[] objs2 = (Object[])objs[2];
                  Object[] objs3 = new Object[]{str, 134674692530958L, objs2};
                  String str2 = "§fPos §7%.1f %.1f %.1f §7| §fVel §7%.2f %.2f %.2f §7| §fYaw §7%.1f §fPitch §7%.1f";
                  Object[] objs4 = (Object[])objs3[2];
                  if (MinecraftClient.getInstance().inGameHud != null) {
                     MinecraftClient.getInstance()
                        .inGameHud
                        .getChatHud()
                        .addMessage(Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str2, objs4))));
                  }
               }
            }
         } else {
            label400: {
               if (packet instanceof PlayerMoveC2SPacket playerMoveC2SPacket && !flag6) {
                  if (!playerMoveC2SPacket.changesLook()) {
                     return;
                  }

                  if (this.badPacketsD.getValue() && (playerMoveC2SPacket.pitch > 90.0F || playerMoveC2SPacket.pitch < -90.0F)) {
                     if (this.showLogging.getValue()) {
                        this.sendChatPrefix(24451319280204L, "§7BadPacketD detected!", new Object[0]);
                     }

                     packetEvent.setCancelled(true);
                  }

                  if (this.aimStep.getValue()) {
                     double d = (double)lastSentYaw;
                     double yaw = (double)playerMoveC2SPacket.yaw;
                     double d2 = d;
                     double d3 = d2 - yaw;
                     double d4 = Math.abs(((d3 + 180.0) % 360.0 + 360.0) % 360.0 - 180.0);
                     long l = 106333153549736L;
                     float pitch = playerMoveC2SPacket.pitch;
                     float lastPitch = this.lastPitch;
                     RandomUtil.getString();
                     double d5;
                     if (lastPitch > pitch) {
                        d5 = (double)(lastPitch - pitch);
                     } else {
                        d5 = (double)(pitch - lastPitch);
                     }

                     if (DeltaThreshold.isSuspicious(d4, d5)) {
                        playerMoveC2SPacket.yaw += 1.0E-4F;
                        if (this.showLogging.getValue()) {
                           this.sendChatPrefix(24451319280204L, "§7AimStep detected!", new Object[0]);
                        }
                     }

                     if (DeltaThreshold.isSuspicious(d5, d4)) {
                        if (playerMoveC2SPacket.pitch == 90.0F) {
                           playerMoveC2SPacket.pitch -= 1.0E-4F;
                        } else {
                           playerMoveC2SPacket.pitch += 1.0E-4F;
                        }
                     }
                  }

                  if (this.equalRotation.getValue() && this.lastYaw - playerMoveC2SPacket.yaw == 0.0F && this.lastPitch - playerMoveC2SPacket.pitch == 0.0F) {
                     playerMoveC2SPacket.yaw += 0.001F;
                     if (playerMoveC2SPacket.pitch == 90.0F) {
                        playerMoveC2SPacket.pitch -= 1.0E-4F;
                     } else {
                        playerMoveC2SPacket.pitch += 1.0E-4F;
                     }

                     if (this.showLogging.getValue()) {
                        this.sendChatPrefix(24451319280204L, "§7equalRotation detected!", new Object[0]);
                     }
                  }

                  if (this.aimDuplicateLook.getValue() && playerMoveC2SPacket.yaw == this.lastYaw && playerMoveC2SPacket.pitch == this.lastPitch && playerMoveC2SPacket.yaw != 0.0F) {
                     playerMoveC2SPacket.yaw = playerMoveC2SPacket.yaw + RandomUtil.randomOffset(1.0E-4F, 0.001F);
                  }

                  if (this.pendingPositionLook) {
                     this.pendingPositionLook = false;
                  }

                  if (playerMoveC2SPacket.changeLook) {
                     this.lastPitch = playerMoveC2SPacket.pitch;
                     lastSentYaw = playerMoveC2SPacket.yaw;
                  }

                  this.lastYaw = playerMoveC2SPacket.yaw;
                  this.lastOnGround = playerMoveC2SPacket.onGround;
                  break label400;
               }

               if (packetEvent.getPacket() instanceof PlayerInteractBlockC2SPacket && this.pendingBlockInteract) {
                  this.floatValue3 = this.floatValue5;
                  this.pendingBlockInteract = false;
               }
            }

            if (packet instanceof ClickSlotC2SPacket clickSlotC2SPacket && this.badPacketsP.getValue()) {
               SlotActionType actionType = clickSlotC2SPacket.getActionType();
               int button = clickSlotC2SPacket.getButton();

               if (switch (actionType) {
                  case PICKUP, QUICK_MOVE, CLONE -> {
                     if (button <= 2 && button >= 0) {
                        yield false;
                     }

                     yield true;
                  }
                  case SWAP -> {
                     if ((button > 8 || button < 0) && button != 40) {
                        yield true;
                     } else {
                        yield false;
                     }
                  }
                  case THROW -> {
                     if (button != 0 && button != 1) {
                        yield true;
                     }

                     yield false;
                  }
                  case QUICK_CRAFT -> {
                     if (button != 3 && button != 7 && button <= 10 && button >= 0) {
                        yield false;
                     }

                     yield true;
                  }
                  case PICKUP_ALL -> {
                     if (button != 0) {
                        yield true;
                     } else {
                        yield false;
                     }
                  }
                  default -> false;
               }) {
                  if (this.showLogging.getValue()) {
                     this.sendChatCaution(104986827456796L, "§7BadPacketP detected!", new Object[0]);
                  }

                  packetEvent.setCancelled(true);
               }
            }

            if (packet instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
               int entityId = playerInteractEntityC2SPacket.entityId;
               if (entityId == Module.minecraftClient.player.getId() && this.badPacketsB.getValue()) {
                  if (this.showLogging.getValue()) {
                     this.sendChatCaution(104986827456796L, "§7BadPacketB detected!", new Object[0]);
                  }

                  packetEvent.setCancelled(true);
               }

               if (this.badPacketsW.getValue() && Module.minecraftClient.world != null && Module.minecraftClient.world.getEntityById(entityId) == null) {
                  if (this.showLogging.getValue()) {
                     this.sendChatCaution(104986827456796L, "§7BadPacketsW detected!", new Object[0]);
                  }

                  packetEvent.setCancelled(true);
               }
            }

            if (packet instanceof SlotChangedStateC2SPacket slotChangedStateC2SPacket && this.badPacketsY.getValue() && (slotChangedStateC2SPacket.slotId() < 0 || slotChangedStateC2SPacket.slotId() > 8)) {
               if (this.showLogging.getValue()) {
                  this.sendChatCaution(104986827456796L, "§7BadPacketsY detected!", new Object[0]);
               }

               packetEvent.setCancelled(true);
            }

            if (packet instanceof UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket && (this.badPacketsA.getValue() || this.fastSwitch.getValue())) {
               if (this.lastSelectedSlot == updateSelectedSlotC2SPacket.getSelectedSlot() && !this.fastSwitch.getValue()) {
                  packetEvent.setCancelled(true);
               }

               this.lastSelectedSlot = updateSelectedSlotC2SPacket.getSelectedSlot();
            }

            if (packet instanceof UpdateSelectedSlotS2CPacket updateSelectedSlotS2CPacket) {
               UpdateSelectedSlotS2CPacket updateSelectedSlotS2CPacket2 = updateSelectedSlotS2CPacket;

               int n;
               try {
                  n = updateSelectedSlotS2CPacket2.slot();
               } catch (Throwable throwable) {
                  throw new MatchException(throwable.toString(), throwable);
               }

               if (this.badPacketsA.getValue() || this.fastSwitch.getValue()) {
                  this.lastSelectedSlot = n;
               }
            }

            if (packet instanceof UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket2 && this.fastSwitch.getValue()) {
               this.lastSelectedSlot = this.previousSelectedSlot;
               this.previousSelectedSlot = updateSelectedSlotC2SPacket2.getSelectedSlot();
               if ((this.lastSelectedSlot != 0 || this.previousSelectedSlot != 8) && (this.lastSelectedSlot != 8 || this.previousSelectedSlot != 0)) {
                  int lastSelectedSlot = this.lastSelectedSlot;
                  if (this.lastSelectedSlot < this.previousSelectedSlot) {
                     packetEvent.cancel();

                     while (lastSelectedSlot != this.previousSelectedSlot - 1) {
                        UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket3 = new UpdateSelectedSlotC2SPacket(++lastSelectedSlot);
                        if (PacketDispatcher.client.getNetworkHandler() != null) {
                           PacketDispatcher.client.getNetworkHandler().getConnection().send(updateSelectedSlotC2SPacket3, null);
                           Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(updateSelectedSlotC2SPacket3));
                        }
                     }

                     if (PacketDispatcher.client.getNetworkHandler() != null) {
                        PacketDispatcher.client.getNetworkHandler().getConnection().send(packet, null);
                        Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
                     }
                  }

                  if (this.lastSelectedSlot > this.previousSelectedSlot) {
                     packetEvent.cancel();

                     while (lastSelectedSlot != this.previousSelectedSlot + 1) {
                        UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket4 = new UpdateSelectedSlotC2SPacket(--lastSelectedSlot);
                        if (PacketDispatcher.client.getNetworkHandler() != null) {
                           PacketDispatcher.client.getNetworkHandler().getConnection().send(updateSelectedSlotC2SPacket4, null);
                           Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(updateSelectedSlotC2SPacket4));
                        }
                     }

                     if (PacketDispatcher.client.getNetworkHandler() != null) {
                        PacketDispatcher.client.getNetworkHandler().getConnection().send(packet, null);
                        Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
                     }
                  }
               }
            }

            if (this.inventory.getValue()
               && (
                  packet instanceof ClickSlotC2SPacket clickSlotC2SPacket2 && clickSlotC2SPacket2.getSyncId() == Module.minecraftClient.player.playerScreenHandler.syncId
                     || packet instanceof CloseHandledScreenC2SPacket closeHandledScreenC2SPacket && closeHandledScreenC2SPacket.getSyncId() == Module.minecraftClient.player.playerScreenHandler.syncId
               )) {
               packetEvent.setCancelled(true);
               if (Module.minecraftClient.player.lastSprinting) {
                  PacketDispatcher.sendPacket(new ClientCommandC2SPacket(Module.minecraftClient.player, Mode.STOP_SPRINTING));
               }

               if (PacketDispatcher.client.getNetworkHandler() != null) {
                  PacketDispatcher.client.getNetworkHandler().getConnection().send(packet, null);
                  Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
               }

               if (Module.minecraftClient.player.lastSprinting && Module.minecraftClient.player.isSprinting()) {
                  PacketDispatcher.sendPacket(new ClientCommandC2SPacket(Module.minecraftClient.player, Mode.START_SPRINTING));
               }
            }

            if (packet instanceof ClientCommandC2SPacket clientCommandC2SPacket) {
               if (clientCommandC2SPacket.getMode() == Mode.START_SPRINTING) {
                  if (this.badPacketsF.getValue()) {
                     if (sprintingStarted) {
                        packetEvent.setCancelled(true);
                        if (this.showLogging.getValue()) {
                           this.sendChatCaution(104986827456796L, "§7BadPacketF(BadSprintingPacket) detected!", new Object[0]);
                        }

                        return;
                     }

                     sprintingStarted = true;
                  }

                  if (this.badPacketsX.getValue()) {
                     if (this.duplicateCommandSeen) {
                        if (this.showLogging.getValue()) {
                           this.sendChatCaution(104986827456796L, "§7BadPacketX detected!", new Object[0]);
                        }

                        this.enqueueCommandMode(Mode.START_SPRINTING);
                        packetEvent.setCancelled(true);
                     }

                     this.duplicateCommandSeen = true;
                  }
               } else if (clientCommandC2SPacket.getMode() == Mode.STOP_SPRINTING) {
                  if (this.badPacketsF.getValue()) {
                     if (!sprintingStarted) {
                        if (this.showLogging.getValue()) {
                           this.sendChatCaution(104986827456796L, "§7BadPacketF(BadStopSprintingPacket) detected!", new Object[0]);
                        }

                        packetEvent.setCancelled(true);
                        return;
                     }

                     sprintingStarted = false;
                  }

                  if (this.badPacketsX.getValue()) {
                     if (this.duplicateCommandSeen) {
                        if (this.showLogging.getValue()) {
                           this.sendChatCaution(104986827456796L, "§7BadPacketX detected!", new Object[0]);
                        }

                        this.enqueueCommandMode(Mode.STOP_SPRINTING);
                        packetEvent.setCancelled(true);
                     }

                     this.duplicateCommandSeen = true;
                  }
               }
            }

            if (this.inventory.getValue()
               && (
                  packet instanceof ClickSlotC2SPacket clickSlotC2SPacket3 && clickSlotC2SPacket3.getSyncId() == Module.minecraftClient.player.playerScreenHandler.syncId
                     || packet instanceof CloseHandledScreenC2SPacket closeHandledScreenC2SPacket2 && closeHandledScreenC2SPacket2.getSyncId() == Module.minecraftClient.player.playerScreenHandler.syncId
               )) {
               packetEvent.setCancelled(true);
               if (Module.minecraftClient.player.lastSprinting) {
                  PacketDispatcher.sendPacket(new ClientCommandC2SPacket(Module.minecraftClient.player, Mode.STOP_SPRINTING));
               }

               if (PacketDispatcher.client.getNetworkHandler() != null) {
                  PacketDispatcher.client.getNetworkHandler().getConnection().send(packet, null);
                  Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
               }

               if (Module.minecraftClient.player.lastSprinting && Module.minecraftClient.player.isSprinting()) {
                  PacketDispatcher.sendPacket(new ClientCommandC2SPacket(Module.minecraftClient.player, Mode.START_SPRINTING));
               }
            }
         }
      }
   }

   public static boolean isGameplayScreen() {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         boolean flag;
         if (!(Module.minecraftClient.currentScreen instanceof DownloadingTerrainScreen) && !(Module.minecraftClient.currentScreen instanceof DeathScreen)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public Disabler() {
      super(Category.Misc, "Disabler", "ABCDEFG");
   }

   public static void flushBufferedPackets() {
      if (!bufferedPackets.isEmpty()) {
         for (Packet packet2 : bufferedPackets) {
            if (Module.minecraftClient.getNetworkHandler() != null && !OutboundPacketQueue.queuePacket(packet2)) {
               PacketEvent packetEvent = new PacketEvent(PacketDirection.RECEIVE, packet2, Module.minecraftClient.getNetworkHandler().getConnection());
               Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
               if (!packetEvent.isCancelled()) {
                  try {
                     PacketDispatcher.sendOrQueuePacket(packet2);
                  } catch (IllegalStateException illegalStateException) {
                     Southside.LOGGER.warn("Failed to handle packet (likely team-related): {}", illegalStateException.getMessage());
                  }
               }
            }
         }

         bufferedPackets.clear();
      }
   }

   public void enqueueCommandMode(Mode mode) {
      this.queue.add(mode);
   }
}
