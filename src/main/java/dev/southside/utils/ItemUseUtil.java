package dev.southside.utils;

import dev.southside.utils.player.PlayerInputState;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.math.Vec3d;

public class ItemUseUtil {
   public static Vec3d applyHorizontalFriction(Vec3d velocity, double speed, double blendFactor, boolean moving, float yaw) {
      if (!moving) {
         return new Vec3d(0.0, velocity.y, 0.0);
      }
      double retainedX = velocity.x * (1.0 - blendFactor);
      double retainedZ = velocity.z * (1.0 - blendFactor);
      double acceleration = speed * blendFactor;
      double yawRadians = Math.toRadians((double)yaw);
      double x = -Math.sin(yawRadians) * acceleration + retainedX;
      double z = Math.cos(yawRadians) * acceleration + retainedZ;
      return new Vec3d(x, velocity.y, z);
   }

   public static boolean isConsumableAction(UseAction action) {
      return action == UseAction.EAT || action == UseAction.DRINK || action == UseAction.BOW || action == UseAction.CROSSBOW;
   }

   public static boolean isChargedCrossbow(ItemStack stack) {
      return stack != null && stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack);
   }

   public static float applyMovementYaw(float yaw, PlayerInputState input) {
      boolean forward = input.isForward() && !input.isBackward();
      boolean backward = input.isBackward() && !input.isForward();
      boolean left = input.isLeft() && !input.isRight();
      boolean right = input.isRight() && !input.isLeft();

      float movementYaw = yaw;
      float sidewaysFactor = 1.0F;
      if (backward) {
         movementYaw = yaw + 180.0F;
         sidewaysFactor = -0.5F;
      } else if (forward) {
         sidewaysFactor = 0.5F;
      }
      if (left) {
         movementYaw -= 90.0F * sidewaysFactor;
      }
      if (right) {
         movementYaw += 90.0F * sidewaysFactor;
      }
      return movementYaw;
   }

   public static boolean hasUsableBothHands() {
      if (MinecraftInstance.client.player == null) {
         return false;
      }
      ItemStack mainHand = MinecraftInstance.client.player.getMainHandStack();
      ItemStack offHand = MinecraftInstance.client.player.getOffHandStack();
      return !mainHand.isEmpty() && !offHand.isEmpty()
         && (mainHand.getItem() == offHand.getItem()
            || isConsumableAction(mainHand.getUseAction()) && isConsumableAction(offHand.getUseAction()));
   }

   public static boolean isRangedUseAction(UseAction action) {
      return action == UseAction.BOW || action == UseAction.CROSSBOW || action == UseAction.SPEAR;
   }
}
