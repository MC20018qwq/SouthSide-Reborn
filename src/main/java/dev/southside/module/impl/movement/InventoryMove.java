package dev.southside.module.impl.movement;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetScreenEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.util.Stopwatch;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.PlayerInput;
import org.lwjgl.glfw.GLFW;

public class InventoryMove extends Module {
   public boolean inHandledScreen = false;
   public final LinkedBlockingQueue<Packet<?>> linkedBlockingQueue = new LinkedBlockingQueue<>();
   public boolean screenClosing = false;
   public boolean interceptInputPackets = false;
   public boolean pendingScreenRestore = false;
   public final Stopwatch flushTimer = new Stopwatch();
   public final Stopwatch sprintRestoreTimer = new Stopwatch();
   public final Stopwatch screenCloseTimer = new Stopwatch();
   public boolean wasSprintingOnClose = false;
   public boolean sprintKeyHeldOnClose = false;
   public boolean unusedSlotFlag = false;
   public Screen screen;

   public InventoryMove() {
      super(Category.Movement, "InventoryMove", "在物品栏中移动");
   }

   public void sendEmptyPlayerInput() {
      try {
         PlayerInputC2SPacket playerInputC2SPacket = new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, false, false));
         if (PacketDispatcher.client.getNetworkHandler() != null) {
            PacketDispatcher.client.getNetworkHandler().getConnection().send(playerInputC2SPacket, null);
            Object obj = Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerInputC2SPacket));
         }
      } catch (Exception exception) {
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.currentScreen instanceof HandledScreen) {
         this.applyPhysicalKeyStates();
      }
   }

   @Override
   public void onEnable$k() {
      this.reset();
   }

   @EventTarget(
      priority = 200
   )
   public void onMotion(MotionEvent motionEvent) {
      if (Module.minecraftClient.currentScreen != null && !(Module.minecraftClient.currentScreen instanceof ChatScreen)) {
         boolean flag = Module.minecraftClient.currentScreen instanceof HandledScreen;
         if (motionEvent.getPhase() == EventPhase.PRE) {
            if (this.inHandledScreen && !flag) {
               this.inHandledScreen = false;
               this.interceptInputPackets = false;
            }

            if (flag) {
               this.inHandledScreen = true;
               this.screenClosing = true;
               this.interceptInputPackets = true;
            }
         } else if (motionEvent.getPhase() == EventPhase.POST && this.screenCloseTimer.hasElapsedMillis(100L) && this.screenClosing && this.pendingScreenRestore) {
            this.screenCloseTimer.reset();
            this.pendingScreenRestore = false;
            this.screenClosing = false;
            Module.minecraftClient.setScreen(this.screen);
            this.sendEmptyPlayerInput();
            this.flushClickQueue();
            this.reset();
         }
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      Packet packet = packetEvent.getPacket();
      if (!this.inHandledScreen || !(packet instanceof ClickSlotC2SPacket) && !(packet instanceof CloseHandledScreenC2SPacket)) {
         if (this.interceptInputPackets && packet instanceof PlayerInputC2SPacket playerInputC2SPacket) {
            PlayerInput playerInput = playerInputC2SPacket.input();
            PlayerInputC2SPacket playerInputC2SPacket2 = new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, playerInput.jump(), playerInput.sneak(), playerInput.sprint()));
            packetEvent.setCancelled(true);
            if (PacketDispatcher.client.getNetworkHandler() != null) {
               PacketDispatcher.client.getNetworkHandler().getConnection().send(playerInputC2SPacket2, null);
               Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerInputC2SPacket2));
            }
         }
      } else {
         packetEvent.setCancelled(true);
         this.linkedBlockingQueue.add(packet);
      }
   }

   @Override
   public void onDisable() {
      this.reset();
      this.flushClickQueue();
   }

   public void reset() {
      this.inHandledScreen = false;
      this.screenClosing = false;
      this.interceptInputPackets = false;
      this.wasSprintingOnClose = false;
      this.sprintKeyHeldOnClose = false;
      this.flushTimer.reset();
      this.sprintRestoreTimer.reset();
      this.screenCloseTimer.reset();
      this.linkedBlockingQueue.clear();
      this.unusedSlotFlag = false;
   }

   @EventTarget
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (Module.minecraftClient.currentScreen instanceof HandledScreen && this.screenClosing && setScreenEvent.screen == null) {
         this.pauseSprintOnClose();
         this.screen = null;
         setScreenEvent.setCancelled(true);
         this.screenCloseTimer.reset();
         this.pendingScreenRestore = true;
         Module.minecraftClient.options.useKey.setPressed(false);
      }
   }

   public void flushClickQueue() {
      this.sendEmptyPlayerInput();
      if (this.flushTimer.hasElapsedMillis(20L)) {
         this.flushTimer.reset();
         boolean flag = false;

         while (!this.linkedBlockingQueue.isEmpty()) {
            Packet packet = this.linkedBlockingQueue.poll();
            if (packet != null) {
               if (packet instanceof CloseHandledScreenC2SPacket) {
                  this.sendEmptyPlayerInput();
                  flag = true;
               }

               if (PacketDispatcher.client.getNetworkHandler() != null) {
                  PacketDispatcher.client.getNetworkHandler().getConnection().send(packet, null);
                  Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
               }
            }
         }

         if (flag && this.wasSprintingOnClose && Module.minecraftClient.player != null) {
            if (!this.sprintRestoreTimer.hasElapsedMillis(50L)) {
               return;
            }

            this.sprintRestoreTimer.reset();
            if (this.canRestoreSprint()) {
               Module.minecraftClient.player.setSprinting(true);
            }

            if (this.sprintKeyHeldOnClose) {
               Module.minecraftClient.options.sprintKey.setPressed(true);
            }
         }

         this.interceptInputPackets = false;
         KeyBinding useKey = Module.minecraftClient.options.useKey;
         KeyBinding keyBinding;
         boolean flag2;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.useKey.getDefaultKey().getCode()) != 1) {
            KeyBinding keyBinding2 = useKey;
            flag2 = false;
            keyBinding = keyBinding2;
         } else {
            flag2 = true;
            keyBinding = useKey;
         }

         keyBinding.setPressed(flag2);
      }
   }

   public boolean canRestoreSprint() {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         boolean flag;
         if (!Module.minecraftClient.player.isSneaking()
            && !Module.minecraftClient.player.isUsingItem()
            && !Module.minecraftClient.player.horizontalCollision
            && Module.minecraftClient.player.input.movementForward > 0.0F
            && GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.forwardKey.getDefaultKey().getCode()) == 1) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public void applyPhysicalKeyStates() {
      if (Module.minecraftClient.player != null) {
         Key defaultKey = Module.minecraftClient.options.forwardKey.getDefaultKey();
         Key key;
         boolean flag;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.forwardKey.getDefaultKey().getCode()) != 1) {
            Key key2 = defaultKey;
            flag = false;
            key = key2;
         } else {
            flag = true;
            key = defaultKey;
         }

         KeyBinding.setKeyPressed(key, flag);
         defaultKey = Module.minecraftClient.options.backKey.getDefaultKey();
         Key key3;
         boolean flag2;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.backKey.getDefaultKey().getCode()) != 1) {
            Key key4 = defaultKey;
            flag2 = false;
            key3 = key4;
         } else {
            flag2 = true;
            key3 = defaultKey;
         }

         KeyBinding.setKeyPressed(key3, flag2);
         defaultKey = Module.minecraftClient.options.leftKey.getDefaultKey();
         Key key5;
         boolean flag3;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.leftKey.getDefaultKey().getCode()) != 1) {
            Key key6 = defaultKey;
            flag3 = false;
            key5 = key6;
         } else {
            flag3 = true;
            key5 = defaultKey;
         }

         KeyBinding.setKeyPressed(key5, flag3);
         defaultKey = Module.minecraftClient.options.rightKey.getDefaultKey();
         Key key7;
         boolean flag4;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.rightKey.getDefaultKey().getCode()) != 1) {
            Key key8 = defaultKey;
            flag4 = false;
            key7 = key8;
         } else {
            flag4 = true;
            key7 = defaultKey;
         }

         KeyBinding.setKeyPressed(key7, flag4);
         defaultKey = Module.minecraftClient.options.jumpKey.getDefaultKey();
         Key key9;
         boolean flag5;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.jumpKey.getDefaultKey().getCode()) != 1) {
            Key key10 = defaultKey;
            flag5 = false;
            key9 = key10;
         } else {
            flag5 = true;
            key9 = defaultKey;
         }

         KeyBinding.setKeyPressed(key9, flag5);
         defaultKey = Module.minecraftClient.options.sprintKey.getDefaultKey();
         Key key11;
         boolean flag6;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.sprintKey.getDefaultKey().getCode()) != 1) {
            Key key12 = defaultKey;
            flag6 = false;
            key11 = key12;
         } else {
            flag6 = true;
            key11 = defaultKey;
         }

         KeyBinding.setKeyPressed(key11, flag6);
         defaultKey = Module.minecraftClient.options.useKey.getDefaultKey();
         Key key13;
         boolean flag7;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.useKey.getDefaultKey().getCode()) != 1) {
            Key key14 = defaultKey;
            flag7 = false;
            key13 = key14;
         } else {
            flag7 = true;
            key13 = defaultKey;
         }

         KeyBinding.setKeyPressed(key13, flag7);
      }
   }

   public void pauseSprintOnClose() {
      if (Module.minecraftClient.player != null) {
         boolean flag;
         if (GLFW.glfwGetKey(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.sprintKey.getDefaultKey().getCode()) != 1) {
            flag = false;
         } else {
            flag = true;
         }

         this.sprintKeyHeldOnClose = flag;
         boolean flag2;
         if (!Module.minecraftClient.player.isSprinting() && !this.sprintKeyHeldOnClose) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         this.wasSprintingOnClose = flag2;
         if (Module.minecraftClient.player.isSprinting()) {
            Module.minecraftClient.player.setSprinting(false);
         }

         Module.minecraftClient.options.sprintKey.setPressed(false);
         Module.minecraftClient.options.useKey.setPressed(false);
      }
   }
}
