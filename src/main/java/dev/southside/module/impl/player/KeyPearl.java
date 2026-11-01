package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import dev.southside.Southside;
import dev.southside.event.events.MouseButtonEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class KeyPearl extends Module {
   public final Dropdown keyModes = new Dropdown("Key Modes", "Mouse3", "Mouse3", "Mouse4", "Middle");

   private int previousSlot = -1;
   private int boundMouseButton;
   private boolean mouseDown;
   private boolean pearlSelected;
   private boolean selectPending;
   private boolean releasePending;

   public KeyPearl() {
      super(Category.Player, "KeyPearl");
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (mc.player == null || mc.world == null) {
         return;
      }
      boundMouseButton = switch (keyModes.getMode()) {
         case "Mouse3" -> 3;
         case "Mouse4" -> 4;
         case "Middle" -> GLFW.GLFW_MOUSE_BUTTON_MIDDLE;
         default -> boundMouseButton;
      };
      if (event.getButton() != boundMouseButton) {
         return;
      }
      if (event.getAction() == GLFW.GLFW_PRESS) {
         selectPending = true;
         mouseDown = true;
      } else if (event.getAction() == GLFW.GLFW_RELEASE && mouseDown) {
         releasePending = true;
         mouseDown = false;
      }
   }

   @EventHandler(priority = -7891)
   public void onRotation(RotationEvent event) {
      if (mc.player == null) {
         return;
      }
      if (selectPending) {
         selectPearl();
         event.setDisableRotation(true);
         selectPending = false;
      }
      if (mc.player.getMainHandStack().isOf(Items.ENDER_PEARL)) {
         event.setDisableRotation(true);
      }
      if (releasePending) {
         throwPearlAndRestore();
         event.setDisableRotation(true);
         releasePending = false;
      }
   }

   private void selectPearl() {
      previousSlot = mc.player.getInventory().selectedSlot;
      for (int slot = 0; slot < 9; slot++) {
         if (mc.player.getInventory().getStack(slot).getItem() == Items.ENDER_PEARL) {
            mc.player.getInventory().selectedSlot = slot;
            pearlSelected = true;
            return;
         }
      }
   }

   private void throwPearlAndRestore() {
      if (!pearlSelected || previousSlot == -1) {
         return;
      }
      try {
         ActionResult result = mc.interactionManager == null ? ActionResult.FAIL
            : mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
         if (result.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
         }
      } finally {
         mc.player.getInventory().selectedSlot = previousSlot;
         pearlSelected = false;
         previousSlot = -1;
      }
   }

   public static boolean isPearlActionPending() {
      KeyPearl module = Southside.INSTANCE.getModuleManager().getModuleByClass(KeyPearl.class);
      return module.isEnabled() && (module.pearlSelected || module.selectPending || module.releasePending);
   }
}
