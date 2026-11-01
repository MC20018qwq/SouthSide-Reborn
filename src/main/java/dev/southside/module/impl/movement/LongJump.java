package dev.southside.module.impl.movement;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.event.events.Render2DEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.player.PlayerUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.types.Rotation;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class LongJump extends Module {
   private final Object packetLock = new Object();
   private final ArrayDeque<BufferedPacket> bufferedPackets = new ArrayDeque<>();
   private final List<Double> knockbackMagnitudes = new ArrayList<>();
   private boolean intercepting;
   private boolean captureReady;
   private int releasedCount;
   private Rotation rotation;
   private boolean checkInitialMovement;
   private boolean startedWithoutMovement;
   private boolean mouse4WasPressed;
   private boolean mouse5WasPressed;
   private boolean usingFireCharge;
   private int previousHotbarSlot = -1;
   private FireChargeStage fireChargeStage = FireChargeStage.IDLE;
   private int fireChargesBeforeUse;

   public LongJump() {
      super(Category.Movement, "LongJump", "Allows you to jump higher");
   }

   @Override
   public int rotationPriority() {
      return 1;
   }

   @Override
   public void onEnable() {
      resetState();
      if (mc.inGameHud != null) {
         mc.inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix)
            .append(Text.literal("Press Mouse4 Start && Mouse5 to release")));
      }
   }

   @Override
   public void onDisable() {
      flushPackets();
      restoreHotbarSlot();
      finishUsingFireCharge();
      resetState();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      finishUsingFireCharge();
      resetState();
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.getDirection() != PacketDirection.RECEIVE || mc.player == null) {
         return;
      }
      synchronized (packetLock) {
         Packet<?> packet = event.getPacket();
         boolean playerVelocity = packet instanceof EntityVelocityUpdateS2CPacket velocity
            && velocity.getEntityId() == mc.player.getId();
         if (!intercepting && !(captureReady && playerVelocity)) {
            return;
         }
         event.setCancelled(true);
         if (packet instanceof PlayerPositionLookS2CPacket) {
            return;
         }
         if (playerVelocity) {
            EntityVelocityUpdateS2CPacket velocity = (EntityVelocityUpdateS2CPacket)packet;
            double x = velocity.getVelocityX();
            double y = velocity.getVelocityY();
            double z = velocity.getVelocityZ();
            knockbackMagnitudes.add(Math.sqrt(x * x + y * y + z * z));
         }
         bufferedPackets.addLast(new BufferedPacket(packet, playerVelocity));
         intercepting = true;
      }
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (mc.player == null) {
         return;
      }
      if (event.getPhase() == Stage.PRE) {
         if (fireChargeStage == FireChargeStage.AIMING) {
            synchronized (packetLock) {
               captureReady = true;
            }
            mc.options.jumpKey.setPressed(true);
            rotation = startedWithoutMovement
               ? new Rotation(mc.player.getYaw(), 90.0F)
               : new Rotation(mc.player.getYaw() - 180.0F, 88.0F);
            fireChargeStage = FireChargeStage.USING;
         } else if (fireChargeStage == FireChargeStage.USING) {
            fireChargeStage = FireChargeStage.IDLE;
            int slot = findFireChargeSlot();
            if (slot == -1) {
               setEnabled(false);
               return;
            }
            mc.player.getInventory().selectedSlot = slot;
            fireChargesBeforeUse = countFireCharges();
            mc.options.useKey.setPressed(true);
            usingFireCharge = true;
         }
      } else if (usingFireCharge) {
         if (countFireCharges() < fireChargesBeforeUse) {
            finishUsingFireCharge();
         } else if (findFireChargeSlot() == -1) {
            finishUsingFireCharge();
            restoreHotbarSlot();
         }
      }
      if (rotation != null) {
         RotationUtils.setRotation(rotation, 0, Southside.INSTANCE.getModuleManager()
            .getModuleByClass(StrafeFix.class).resolveMoveFixMode());
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (mc.player == null) {
         return;
      }
      synchronized (packetLock) {
         captureReady = true;
      }
      if (checkInitialMovement) {
         startedWithoutMovement = !PlayerUtils.isMoving();
         checkInitialMovement = false;
      }
      long window = mc.getWindow().getHandle();
      boolean mouse4 = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_4) == GLFW.GLFW_PRESS;
      if (mouse4 && !mouse4WasPressed && !usingFireCharge && fireChargeStage == FireChargeStage.IDLE) {
         int slot = findFireChargeSlot();
         if (slot == -1) {
            setEnabled(false);
            return;
         }
         previousHotbarSlot = mc.player.getInventory().selectedSlot;
         mc.player.getInventory().selectedSlot = slot;
         fireChargeStage = FireChargeStage.AIMING;
      }
      mouse4WasPressed = mouse4;
      boolean mouse5 = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_5) == GLFW.GLFW_PRESS;
      if (mouse5 && !mouse5WasPressed) {
         releaseNextKnockback();
      }
      mouse5WasPressed = mouse5;
   }

   private void releaseNextKnockback() {
      List<Packet<?>> released = new ArrayList<>();
      boolean finished;
      synchronized (packetLock) {
         if (intercepting && releasedCount < knockbackMagnitudes.size()) {
            BufferedPacket queued;
            while ((queued = bufferedPackets.pollFirst()) != null) {
               released.add(queued.packet());
               if (queued.playerVelocity()) {
                  break;
               }
            }
            releasedCount++;
            finished = releasedCount >= knockbackMagnitudes.size();
            if (finished) {
               intercepting = false;
               captureReady = false;
            }
         } else {
            finished = !intercepting;
         }
      }
      released.forEach(PacketUtils::sendOrApplyPacket);
      if (finished) {
         setEnabled(false);
      }
   }

   private void flushPackets() {
      List<Packet<?>> released = new ArrayList<>();
      synchronized (packetLock) {
         intercepting = false;
         captureReady = false;
         BufferedPacket packet;
         while ((packet = bufferedPackets.pollFirst()) != null) {
            released.add(packet.packet());
         }
      }
      released.forEach(PacketUtils::sendOrApplyPacket);
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      renderer.beginFrame(true, context -> renderKnockbackHud(renderer, context));
   }

   private void renderKnockbackHud(NanoVGHelper renderer, long context) {
      double strength;
      int count;
      synchronized (packetLock) {
         strength = knockbackMagnitudes.stream().skip(releasedCount).mapToDouble(Double::doubleValue).sum() / 1000.0;
         count = knockbackMagnitudes.size();
      }
      String text = String.format("Knockback strength: %.2f (%d)", strength, count);
      double intensity = Math.sqrt(Math.min(strength / 50.0, 1.0));
      int color = Color.HSBtoRGB((float)((1.0 - intensity) * 120.0 / 360.0), 1.0F, 1.0F);
      float width = renderer.getTextWidth(context, text, 10.0F, Fonts.wqyMicrohei);
      float x = (mc.getWindow().getScaledWidth() - width) / 2.0F;
      float y = mc.getWindow().getScaledHeight() / 2.0F + 50.0F;
      renderer.drawTextCenteredTop(context, text, x, y, color, 10.0F, Fonts.wqyMicrohei);
   }

   private int findFireChargeSlot() {
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (!stack.isEmpty() && stack.isOf(Items.FIRE_CHARGE)) {
            return slot;
         }
      }
      return -1;
   }

   private int countFireCharges() {
      int count = 0;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (stack.isOf(Items.FIRE_CHARGE)) {
            count += stack.getCount();
         }
      }
      return count;
   }

   private void restoreHotbarSlot() {
      if (previousHotbarSlot != -1 && mc.player != null) {
         mc.player.getInventory().selectedSlot = previousHotbarSlot;
      }
      previousHotbarSlot = -1;
   }

   private void finishUsingFireCharge() {
      mc.options.useKey.setPressed(false);
      mc.options.jumpKey.setPressed(false);
      rotation = null;
      usingFireCharge = false;
   }

   private void resetState() {
      synchronized (packetLock) {
         bufferedPackets.clear();
         knockbackMagnitudes.clear();
         intercepting = false;
         captureReady = false;
         releasedCount = 0;
      }
      rotation = null;
      fireChargeStage = FireChargeStage.IDLE;
      previousHotbarSlot = -1;
      usingFireCharge = false;
      checkInitialMovement = true;
      startedWithoutMovement = false;
      fireChargesBeforeUse = 0;
      mouse4WasPressed = false;
      mouse5WasPressed = false;
   }

   private record BufferedPacket(Packet<?> packet, boolean playerVelocity) {}

   private enum FireChargeStage {
      IDLE, AIMING, USING
   }
}
