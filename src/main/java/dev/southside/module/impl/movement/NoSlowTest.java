package dev.southside.module.impl.movement;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.InteractItemEvent;
import dev.southside.event.impl.ItemUseEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.TickMovementEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.ItemUseUtil;
import dev.southside.util.TimerUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.misc.StateFlags;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import dev.southside.util.player.RotationUtil;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.SneakyThrows;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class NoSlowTest extends Module {
   public Hand hand = Hand.MAIN_HAND;
   public Hand originalHand = Hand.MAIN_HAND;
   public final TimerUtil syncTimer = new TimerUtil();
   public static boolean holding = false;
   public boolean syncing = false;
   public boolean flushPending = false;
   public boolean skipNext = false;
   public boolean swapPending = false;
   public int prevSelectedSlot = -1;
   public final BooleanSetting bowNoSlow = new BooleanSetting("BowNoSlow", true);
   public static String rotationContext = null;

   public void resyncHandIfNeeded() {
      if (Module.minecraftClient.player != null) {
         if (this.syncing
            && Module.minecraftClient.player.isUsingItem()
            && !ItemUseUtil.hasUsableBothHands()
            && !ItemUseUtil.isChargedCrossbow(Module.minecraftClient.player.getActiveItem())) {
            this.startHandSwap(Module.minecraftClient.player.getActiveHand());
         }
      }
   }

   public NoSlowTest() {
      super(Category.Movement, "NoSlowTest", "Grim NoSlow Bypass via Inventory Desync");
   }

   public void releaseUseItem() {
      PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, new BlockPos(0, 0, 0), Direction.DOWN);
      if (PacketDispatcher.client.getNetworkHandler() != null) {
         PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket, null);
         Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket));
      }
   }

   public boolean shouldApplyNoSlow(UseAction useAction) {
      if (Module.minecraftClient.player != null && this.isStewFood(Module.minecraftClient.player.getActiveItem())) {
         return false;
      } else {
         return switch (useAction) {
            case EAT, DRINK, SPEAR -> true;
            case BOW, CROSSBOW -> this.bowNoSlow.getValue();
            default -> false;
         };
      }
   }

   public static String getRotationContext() {
      return rotationContext;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.player != null && !this.skipNext) {
         this.onOutboundReleaseUseItem(packetEvent);
         this.onOutboundInteractItem(packetEvent);
      }
   }

   public void onOutboundReleaseUseItem(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof PlayerActionC2SPacket playerActionC2SPacket && playerActionC2SPacket.getAction() == Action.RELEASE_USE_ITEM && holding) {
         this.flushPending = true;
      }
   }

   @EventTarget
   public void onItemUse(ItemUseEvent itemUseEvent) {
      if (Module.minecraftClient.crosshairTarget != null && Module.minecraftClient.crosshairTarget.getType() != Type.MISS) {
         this.skipNext = true;
      }
   }

   public boolean isStewFood(ItemStack itemStack) {
      boolean flag;
      if (!itemStack.isOf(Items.MUSHROOM_STEW) && !itemStack.isOf(Items.RABBIT_STEW) && !itemStack.isOf(Items.BEETROOT_SOUP) && !itemStack.isOf(Items.SUSPICIOUS_STEW)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void sendSwapItemIfNeeded() {
      if (this.swapPending) {
         PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN);
         if (PacketDispatcher.client.getNetworkHandler() != null) {
            PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket, null);
            Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket));
         }

         StateFlags.offhandSwapPending = true;
         this.swapPending = false;
      } else if (this.hand != this.originalHand) {
         PlayerActionC2SPacket playerActionC2SPacket2 = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN);
         if (PacketDispatcher.client.getNetworkHandler() != null) {
            PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket2, null);
            Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket2));
         }

         StateFlags.offhandSwapPending = true;
      }
   }

   @EventTarget
   public void onTickMovement(TickMovementEvent tickMovementEvent) {
      if (Module.minecraftClient.player != null && !this.syncing && !this.skipNext && holding) {
         UseAction useAction = Module.minecraftClient.player.getActiveItem().getUseAction();
         if (this.shouldApplyNoSlow(useAction)) {
            tickMovementEvent.setCancelled(true);
            Module.minecraftClient.player.setSprinting(true);
         }
      }
   }

   @SneakyThrows
   public void flushQueuedPackets() {
      getRotationContext();
      this.syncing = false;
      boolean flag = true;

      try {
         if (OutboundPacketQueue.client.getNetworkHandler() == null) {
            OutboundPacketQueue.releaseAll();
         } else {
            while (true) {
               LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
               Packet packet;
               synchronized (packetQueue) {
                  Object obj = OutboundPacketQueue.packetQueue.poll();
                  if (obj instanceof Packet packet2) {
                     packet = packet2;
                  } else {
                     if (obj instanceof Runnable runnable) {
                        runnable.run();
                        continue;
                     }

                     packet = null;
                  }

                  if (packet == null) {
                     OutboundPacketQueue.holding = false;
                     OutboundPacketQueue.flushRequested = 0;
                     break;
                  }
               }

               if (!(packet instanceof KeepAliveC2SPacket)) {
                  if (flag) {
                     PacketEvent packetEvent = new PacketEvent(PacketDirection.RECEIVE, packet, OutboundPacketQueue.client.getNetworkHandler().getConnection());
                     Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
                     if (packetEvent.isCancelled()) {
                        continue;
                     }
                  }

                  FreecamBridge.onPacketReceived(packet);

                  try {
                     packet.apply(OutboundPacketQueue.client.getNetworkHandler());
                  } catch (Exception exception) {
                     exception.printStackTrace();
                  }
               }
            }
         }
      } catch (Exception exception2) {
      }

      if (holding) {
         this.sendSwapItemIfNeeded();
         holding = false;
         this.syncTimer.reset();
      }

      if (this.swapPending) {
         PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN);
         if (PacketDispatcher.client.getNetworkHandler() != null) {
            PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket, null);
            Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket));
         }

         StateFlags.offhandSwapPending = true;
         this.swapPending = false;
      }
   }

   public void onOutboundInteractItem(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof PlayerInteractItemC2SPacket playerInteractItemC2SPacket) {
         ItemStack itemStack = null;
         if (Module.minecraftClient.player != null) {
            itemStack = Module.minecraftClient.player.getStackInHand(playerInteractItemC2SPacket.getHand());
         }

         if (ItemUseUtil.isChargedCrossbow(itemStack)) {
            this.syncing = false;
            return;
         }

         UseAction useAction = null;
         if (itemStack != null) {
            useAction = itemStack.getUseAction();
         }

         if (ItemUseUtil.hasUsableBothHands()) {
            if (useAction != null && !this.isStewFood(itemStack)) {
               switch (useAction) {
                  case EAT:
                  case DRINK:
                     this.syncing = false;
                     holding = true;
                     OutboundPacketQueue.startHolding();
                     break;
                  case SPEAR:
                     this.syncing = false;
                     holding = true;
                     OutboundPacketQueue.startHolding();
                     break;
                  case BOW:
                  case CROSSBOW:
                     if (this.bowNoSlow.getValue()) {
                        this.syncing = false;
                        holding = true;
                        OutboundPacketQueue.startHolding();
                     }
               }
            }

            return;
         }

         if (useAction != null) {
            if (this.isStewFood(itemStack)) {
               return;
            }

            switch (useAction) {
               case EAT:
               case DRINK:
                  packetEvent.setCancelled(true);
                  Hand hand = playerInteractItemC2SPacket.getHand();
                  long l = 109683792646622L;
                  playerInteractItemC2SPacket.getSequence();
                  Hand hand2 = hand;
                  this.startHandSwap(hand2);
                  break;
               case SPEAR:
                  this.syncing = false;
                  holding = true;
                  OutboundPacketQueue.startHolding();
                  break;
               case BOW:
               case CROSSBOW:
                  if (this.bowNoSlow.getValue()) {
                     this.syncing = false;
                     holding = true;
                     OutboundPacketQueue.startHolding();
                  }
            }
         }
      }
   }

   public void checkHoldTimeout() {
      if (Module.minecraftClient.player != null) {
         byte b;
         if (ItemUseUtil.isRangedUseAction(Module.minecraftClient.player.getActiveItem().getUseAction())) {
            b = 35;
         } else {
            b = 32;
         }

         if (OutboundPacketQueue.holding && 0 >= b) {
            this.flushPending = true;
            Module.minecraftClient.options.useKey.setPressed(false);
         }
      }
   }

   public void startHandSwap(Hand hand) {
      if (Module.minecraftClient.player != null) {
         holding = true;
         this.syncing = false;
         this.originalHand = hand;
         this.prevSelectedSlot = Module.minecraftClient.player.getInventory().selectedSlot;
         Hand hand2;
         if (this.originalHand != Hand.MAIN_HAND) {
            hand2 = Hand.MAIN_HAND;
         } else {
            hand2 = Hand.OFF_HAND;
         }

         this.hand = hand2;
         this.add();
         this.swapPending = true;
         this.sendInteractItem(this.hand);
         OutboundPacketQueue.startHolding();
      }
   }

   public void add() {
      PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN);
      if (PacketDispatcher.client.getNetworkHandler() != null) {
         PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket, null);
         Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket));
      }

      StateFlags.offhandSwapPending = true;
   }

   public void sendInteractItem(Hand hand) {
      if (Module.minecraftClient.player != null) {
         Rotation rotation = RotationUtil.client.player == null && RotationUtil.currentRotation != null
            ? RotationUtil.currentRotation
            : (
               RotationUtil.client.player == null && RotationUtil.currentRotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtil.currentRotation == null
                        ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                        : RotationUtil.currentRotation
                  )
            );
         Hand hand2 = hand;
         Float yaw = rotation.getYaw();
         Hand hand3 = hand2;
         Rotation rotation2 = RotationUtil.client.player == null && RotationUtil.currentRotation != null
            ? RotationUtil.currentRotation
            : (
               RotationUtil.client.player == null && RotationUtil.currentRotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtil.currentRotation == null
                        ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                        : RotationUtil.currentRotation
                  )
            );
         PlayerInteractItemC2SPacket playerInteractItemC2SPacket = new PlayerInteractItemC2SPacket(hand3, 0, yaw, rotation2.getPitch());
         if (PacketDispatcher.client.getNetworkHandler() != null) {
            PacketDispatcher.client.getNetworkHandler().getConnection().send(playerInteractItemC2SPacket, null);
            Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerInteractItemC2SPacket));
         }
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.player != null && clientTickPostEvent.getPhase() != EventPhase.POST) {
         this.skipNext = false;
         if (this.flushPending) {
            this.flushQueuedPackets();
            this.flushPending = false;
         }

         this.checkHoldTimeout();
         this.resyncHandIfNeeded();
         this.undoSyncIfIdle();
      }
   }

   @EventTarget
   public void onInteractItem(InteractItemEvent interactItemEvent) {
      if (interactItemEvent.getHand().equals(Hand.MAIN_HAND)
         && !this.isConsumableStack(interactItemEvent.getItemStack())
         && this.isConsumableStack(Module.minecraftClient.player.getStackInHand(Hand.OFF_HAND))) {
         if (interactItemEvent.getItemStack().getItem().equals(Items.FIRE_CHARGE)) {
            this.skipNext = true;
            return;
         }

         ActionResult actionResult = interactItemEvent.getItemStack().copy().getItem().use(Module.minecraftClient.world, Module.minecraftClient.player, Hand.MAIN_HAND);
         if (actionResult instanceof Success) {
            this.skipNext = true;
            return;
         }

         interactItemEvent.setCancelled(true);
      }
   }

   public void undoSyncIfIdle() {
      if (Module.minecraftClient.player != null) {
         if (this.swapPending && !holding && !Module.minecraftClient.player.isUsingItem() && !OutboundPacketQueue.holding) {
            PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN);
            if (PacketDispatcher.client.getNetworkHandler() != null) {
               PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket, null);
               Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket));
            }

            StateFlags.offhandSwapPending = true;
            this.swapPending = false;
         }
      }
   }

   @Override
   public void onDisable() {
      if (holding) {
         this.flushQueuedPackets();
      }
   }

   public boolean isConsumableStack(ItemStack itemStack) {
      if (itemStack.getUseAction() != null) {
         switch (itemStack.getUseAction()) {
            case EAT:
            case DRINK:
            case SPEAR:
            case BOW:
            case CROSSBOW:
               return true;
            default:
               return false;
         }
      } else {
         return false;
      }
   }

   public void onOutboundInteractBlock(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket
         && Module.minecraftClient.player != null
         && holding
         && playerInteractBlockC2SPacket.getHand() == this.hand
         && Module.minecraftClient.player.getInventory().selectedSlot == this.prevSelectedSlot) {
         Hand hand;
         if (playerInteractBlockC2SPacket.getHand() == Hand.MAIN_HAND) {
            hand = Hand.OFF_HAND;
         } else {
            hand = Hand.MAIN_HAND;
         }

         PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket2 = new PlayerInteractBlockC2SPacket(hand, playerInteractBlockC2SPacket.getBlockHitResult(), playerInteractBlockC2SPacket.getSequence());
         if (PacketDispatcher.client.getNetworkHandler() != null) {
            PacketDispatcher.client.getNetworkHandler().getConnection().send(playerInteractBlockC2SPacket2, null);
            Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerInteractBlockC2SPacket2));
         }
      }
   }

   @EventTarget
   @SneakyThrows
   public void onUpdate(UpdateEvent updateEvent) {
      if (holding) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Scaffold> clazz = Scaffold.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Class clazz3 = clazz2;
         if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
            this.syncing = false;
            boolean flag = true;

            try {
               if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                  OutboundPacketQueue.releaseAll();
               } else {
                  while (true) {
                     LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
                     Packet packet;
                     synchronized (packetQueue) {
                        Object obj = OutboundPacketQueue.packetQueue.poll();
                        if (obj instanceof Packet packet2) {
                           packet = packet2;
                        } else {
                           if (obj instanceof Runnable runnable) {
                              runnable.run();
                              continue;
                           }

                           packet = null;
                        }

                        if (packet == null) {
                           OutboundPacketQueue.holding = false;
                           OutboundPacketQueue.flushRequested = 0;
                           break;
                        }
                     }

                     if (!(packet instanceof KeepAliveC2SPacket)) {
                        if (flag) {
                           PacketEvent packetEvent = new PacketEvent(PacketDirection.RECEIVE, packet, OutboundPacketQueue.client.getNetworkHandler().getConnection());
                           Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
                           if (packetEvent.isCancelled()) {
                              continue;
                           }
                        }

                        FreecamBridge.onPacketReceived(packet);

                        try {
                           packet.apply(OutboundPacketQueue.client.getNetworkHandler());
                        } catch (Exception exception) {
                           exception.printStackTrace();
                        }
                     }
                  }
               }
            } catch (Exception exception2) {
            }

            holding = false;
            this.syncTimer.reset();
         }
      }
   }
}
