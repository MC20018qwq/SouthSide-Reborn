package dev.southside.util;

import dev.southside.config.ConfigurableHolder;
import dev.southside.util.player.PlayerInputState;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.math.Vec3d;

public class ItemUseUtil {
   public static Vec3d applyHorizontalFriction(Vec3d vec3d, double d, double d2, boolean flag, float f) {
      if (!flag) {
         return new Vec3d(0.0, vec3d.y, 0.0);
      } else {
         double d3 = vec3d.x * (1.0 - d2);
         double d4 = vec3d.z * (1.0 - d2);
         double d5 = d * d2;
         double d6 = Math.toRadians((double)f);
         double d7 = -Math.sin(d6) * d5 + d3;
         double d8 = Math.cos(d6) * d5 + d4;
         return new Vec3d(d7, vec3d.y, d8);
      }
   }

   public static boolean isConsumableAction(UseAction useAction) {
      boolean flag;
      if (useAction != UseAction.EAT && useAction != UseAction.DRINK && useAction != UseAction.BOW && useAction != UseAction.CROSSBOW) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static boolean isChargedCrossbow(ItemStack itemStack) {
      return itemStack != null && itemStack.getItem() instanceof CrossbowItem ? CrossbowItem.isCharged(itemStack) : false;
   }

   public static float applyMovementYaw(float f, PlayerInputState playerInputState) {
      ConfigurableHolder.get();
      boolean flag;
      if (playerInputState.isForward() && !playerInputState.isBackward()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag2;
      if (playerInputState.isBackward() && !playerInputState.isForward()) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      boolean flag3;
      if (playerInputState.isLeft() && !playerInputState.isRight()) {
         flag3 = true;
      } else {
         flag3 = false;
      }

      boolean flag4;
      if (playerInputState.isRight() && !playerInputState.isLeft()) {
         flag4 = true;
      } else {
         flag4 = false;
      }

      float f2 = f;
      float f3 = 1.0F;
      if (flag2) {
         f2 = f + 180.0F;
         f3 = -0.5F;
      } else if (flag) {
         f3 = 0.5F;
      }

      if (flag3) {
         f2 -= 90.0F * f3;
      }

      if (flag4) {
         f2 += 90.0F * f3;
      }

      return f2;
   }

   public static boolean hasUsableBothHands() {
      if (MinecraftInstance.client.player == null) {
         return false;
      } else {
         ItemStack mainHandStack = MinecraftInstance.client.player.getMainHandStack();
         ItemStack offHandStack = MinecraftInstance.client.player.getOffHandStack();
         if (!mainHandStack.isEmpty() && !offHandStack.isEmpty()) {
            boolean flag;
            if (mainHandStack.getItem() != offHandStack.getItem() && (!isConsumableAction(mainHandStack.getUseAction()) || !isConsumableAction(offHandStack.getUseAction()))) {
               flag = false;
            } else {
               flag = true;
            }

            return flag;
         } else {
            return false;
         }
      }
   }

   public static boolean isRangedUseAction(UseAction useAction) {
      boolean flag;
      if (useAction != UseAction.BOW && useAction != UseAction.CROSSBOW && useAction != UseAction.SPEAR) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }
}
