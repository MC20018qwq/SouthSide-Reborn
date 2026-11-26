package dev.southside.module.impl.movement;

import dev.southside.event.PacketDirection;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SetScreenEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.player.InvManager;
import dev.southside.orbit.EventHandler;
import cc.polyfrost.oneconfig.internal.config.core.KeyBindHandler;
import dev.southside.utils.misc.TimerUtil;
import dev.southside.utils.network.PacketUtils;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.PlayerInput;

public class InventoryMove extends Module {
   private final LinkedBlockingQueue<Packet<?>> clickQueue = new LinkedBlockingQueue<>();
   private final TimerUtil screenCloseTimer = new TimerUtil();
   private final TimerUtil sprintRestoreTimer = new TimerUtil();
   private boolean inHandledScreen;
   private boolean closeIntercepted;
   private boolean closePending;
   private boolean interceptInputPackets;
   private boolean wasSprintingOnClose;
   private boolean sprintKeyHeldOnClose;

   public InventoryMove() {
      super(Category.Movement, "InventoryMove", "在物品栏中移动");
   }

   @Override
   public void onEnable() {
      resetInventoryState();
   }

   @Override
   public void onDisable() {
      flushClickQueue();
      resetInventoryState();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      resetInventoryState();
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (mc.player != null && mc.currentScreen instanceof HandledScreen<?>) {
         updateKey(mc.options.forwardKey);
         updateKey(mc.options.backKey);
         updateKey(mc.options.leftKey);
         updateKey(mc.options.rightKey);
         updateKey(mc.options.jumpKey);
         updateKey(mc.options.sprintKey);
         updateKey(mc.options.useKey);
      }
   }

   @EventHandler(priority = 200)
   public void onMotion(MotionEvent event) {
      if (mc.currentScreen == null || mc.currentScreen instanceof ChatScreen) {
         return;
      }
      if (event.getPhase() == Stage.PRE) {
         boolean handledScreen = mc.currentScreen instanceof HandledScreen<?>;
         if (inHandledScreen && !handledScreen) {
            inHandledScreen = false;
            interceptInputPackets = false;
         }
         if (handledScreen) {
            inHandledScreen = true;
            closeIntercepted = true;
            interceptInputPackets = true;
         }
      } else if (event.getPhase() == Stage.POST && closeIntercepted && closePending
         && screenCloseTimer.hasElapsedMillis(100L)) {
         closePending = false;
         closeIntercepted = false;
         mc.setScreen(null);
         sendEmptyPlayerInput();
         flushClickQueue();
         resetInventoryState();
      }
   }

   @EventHandler
   public void onSetScreen(SetScreenEvent event) {
      if (mc.player != null && mc.currentScreen instanceof HandledScreen<?>
         && closeIntercepted && event.screen == null) {
         sprintKeyHeldOnClose = KeyBindHandler.isPhysicallyPressed(mc.options.sprintKey);
         wasSprintingOnClose = mc.player.isSprinting() || sprintKeyHeldOnClose;
         mc.player.setSprinting(false);
         mc.options.sprintKey.setPressed(false);
         mc.options.useKey.setPressed(false);
         event.setCancelled(true);
         screenCloseTimer.reset();
         closePending = true;
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.getDirection() != PacketDirection.SEND || InvManager.isSilentClickInProgress()) {
         return;
      }
      Packet<?> packet = event.getPacket();
      if (inHandledScreen && (packet instanceof ClickSlotC2SPacket || packet instanceof CloseHandledScreenC2SPacket)) {
         event.setCancelled(true);
         clickQueue.add(packet);
      } else if (interceptInputPackets && packet instanceof PlayerInputC2SPacket inputPacket) {
         PlayerInput input = inputPacket.input();
         event.setCancelled(true);
         PacketUtils.sendPacketNoEvent(new PlayerInputC2SPacket(
            new PlayerInput(false, false, false, false, input.jump(), input.sneak(), input.sprint())));
      }
   }

   private void flushClickQueue() {
      sendEmptyPlayerInput();
      boolean closedScreen = false;
      Packet<?> packet;
      while ((packet = clickQueue.poll()) != null) {
         if (packet instanceof CloseHandledScreenC2SPacket) {
            sendEmptyPlayerInput();
            closedScreen = true;
         }
         PacketUtils.sendPacketNoEvent(packet);
      }
      if (closedScreen && wasSprintingOnClose && mc.player != null
         && sprintRestoreTimer.hasElapsedMillis(50L)) {
         sprintRestoreTimer.reset();
         if (canRestoreSprint()) {
            mc.player.setSprinting(true);
         }
         if (sprintKeyHeldOnClose) {
            mc.options.sprintKey.setPressed(true);
         }
      }
      interceptInputPackets = false;
      updateKey(mc.options.useKey);
   }

   private boolean canRestoreSprint() {
      return mc.player != null && !mc.player.isSneaking() && !mc.player.isUsingItem()
         && !mc.player.horizontalCollision && mc.player.input.movementForward > 0.0F
         && KeyBindHandler.isPhysicallyPressed(mc.options.forwardKey);
   }

   private void sendEmptyPlayerInput() {
      PacketUtils.sendPacketNoEvent(new PlayerInputC2SPacket(
         new PlayerInput(false, false, false, false, false, false, false)));
   }

   private void updateKey(KeyBinding binding) {
      binding.setPressed(KeyBindHandler.isPhysicallyPressed(binding));
   }

   private void resetInventoryState() {
      inHandledScreen = false;
      closeIntercepted = false;
      closePending = false;
      interceptInputPackets = false;
      wasSprintingOnClose = false;
      sprintKeyHeldOnClose = false;
      sprintRestoreTimer.reset();
      screenCloseTimer.reset();
      clickQueue.clear();
   }
}
