package dev.southside.module.impl.movement;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.EntityCollisionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.util.player.MovementUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class FastWeb extends Module {
   @EventTarget
   public void onEntityCollision(EntityCollisionEvent entityCollisionEvent) {
      if (entityCollisionEvent.getEntity().getId() == Module.minecraftClient.player.getId()) {
         boolean flag;
         if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
            flag = false;
         } else {
            flag = true;
         }

         if (!flag) {
            if (MovementUtil.groundTicks >= 2) {
               Float floatValue = 0.5F;
               Float floatValue2 = floatValue;
               if (MovementUtil.client.player != null) {
                  boolean flag2;
                  if (MovementUtil.client.player == null) {
                     flag2 = false;
                  } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
                     flag2 = false;
                  } else {
                     flag2 = true;
                  }

                  if (flag2) {
                     double d = Math.toRadians((double)MovementUtil.getMovementYaw());
                     double d2 = -Math.sin(d);
                     double d3 = Math.cos(d);
                     double d4 = Math.sqrt(d2 * d2 + d3 * d3);
                     if (d4 > 0.0) {
                        d2 /= d4;
                        d3 /= d4;
                     }

                     MovementUtil.client
                        .player
                        .setVelocity(d2 * (double)floatValue2.floatValue(), MovementUtil.client.player.getVelocity().y, d3 * (double)floatValue2.floatValue());
                  } else {
                     MovementUtil.resetMotion();
                  }
               }
            } else {
               Float floatValue3 = 0.35F;
               Float floatValue4 = floatValue3;
               if (MovementUtil.client.player != null) {
                  boolean flag3;
                  if (MovementUtil.client.player == null) {
                     flag3 = false;
                  } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
                     flag3 = false;
                  } else {
                     flag3 = true;
                  }

                  if (flag3) {
                     double d5 = Math.toRadians((double)MovementUtil.getMovementYaw());
                     double d6 = -Math.sin(d5);
                     double d7 = Math.cos(d5);
                     double d8 = Math.sqrt(d6 * d6 + d7 * d7);
                     if (d8 > 0.0) {
                        d6 /= d8;
                        d7 /= d8;
                     }

                     MovementUtil.client
                        .player
                        .setVelocity(d6 * (double)floatValue4.floatValue(), MovementUtil.client.player.getVelocity().y, d7 * (double)floatValue4.floatValue());
                  } else {
                     MovementUtil.resetMotion();
                  }
               }
            }

            ClientPlayerEntity player = Module.minecraftClient.player;
            double d9 = Module.minecraftClient.player.getVelocity().x;
            ClientPlayerEntity clientPlayerEntity;
            double d10;
            double d11;
            if (!Module.minecraftClient.options.jumpKey.isPressed()) {
               double d12 = d9;
               ClientPlayerEntity clientPlayerEntity2 = player;
               d11 = -3.6;
               d10 = d12;
               clientPlayerEntity = clientPlayerEntity2;
            } else {
               d11 = 1.4;
               d10 = d9;
               clientPlayerEntity = player;
            }

            clientPlayerEntity.setVelocity(d10, d11, Module.minecraftClient.player.getVelocity().z);
         }
      }
   }

   public FastWeb() {
      super(Category.Movement, "FastWeb", "Fast Web");
   }
}
