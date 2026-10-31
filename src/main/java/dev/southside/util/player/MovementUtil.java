package dev.southside.util.player;

import dev.southside.Southside;
import dev.southside.accessor.MutableVec3d;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SprintPacketEvent;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.math.Rotation;
import lombok.Generated;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class MovementUtil implements MinecraftInstance {
   public static int jumpCooldownTicks = 0;
   public static int airTicks = 0;
   public static int groundTicks = 0;
   public static int lastGroundTicks = 0;
   public static int setbackTickCounter = 0;
   public static int sprintTickCounter = 0;
   public static double lastPitchDelta = Double.MIN_VALUE;
   public static double previousPitchDelta = Double.MIN_VALUE;
   public static boolean sprinting = false;
   public static Vec3d lastPlayerVelocity = new Vec3d(0.0, 0.0, 0.0);
   public static boolean autoJumpEnabled = false;

   public static Block getRelativeBlock(double d, double d2, double d3) {
      return client.world.getBlockState(client.player.getBlockPos().add((int)d, (int)d2, (int)d3)).getBlock();
   }

   public static boolean isForwardPressed() {
      boolean flag;
      if (client.options.forwardKey.isPressed() && !client.options.backKey.isPressed()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float getMovementYawFromInput(float f, float f2) {
      float yaw = MinecraftClient.getInstance().player.getYaw();
      boolean flag;
      if (f > 0.0F) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag2;
      if (f < 0.0F) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      boolean flag3;
      if (f2 > 0.0F) {
         flag3 = true;
      } else {
         flag3 = false;
      }

      boolean flag4;
      if (f2 < 0.0F) {
         flag4 = true;
      } else {
         flag4 = false;
      }

      boolean flag5;
      if (!flag3 && !flag4) {
         flag5 = false;
      } else {
         flag5 = true;
      }

      boolean flag6;
      if (!flag && !flag2) {
         flag6 = false;
      } else {
         flag6 = true;
      }

      if (f != 0.0F || f2 != 0.0F) {
         if (flag2 && !flag5) {
            return yaw + 180.0F;
         }

         if (flag && flag4) {
            return yaw + 45.0F;
         }

         if (flag && flag3) {
            return yaw - 45.0F;
         }

         if (!flag6 && flag4) {
            return yaw + 90.0F;
         }

         if (!flag6 && flag3) {
            return yaw - 90.0F;
         }

         if (flag2 && flag4) {
            return yaw + 135.0F;
         }

         if (flag2) {
            return yaw - 135.0F;
         }
      }

      return yaw;
   }

   @EventTarget(
      priority = 200
   )
   public void onSprintPacket(SprintPacketEvent sprintPacketEvent) {
      if (!sprintPacketEvent.isSprinting()) {
         sprintTickCounter = 0;
      } else {
         sprintTickCounter++;
      }
   }

   public static boolean willFallIntoVoid() {
      if (client.player == null) {
         return false;
      } else {
         MovementPredictor movementPredictor = new MovementPredictor(client.player);
         MovementPredictor movementPredictor2 = movementPredictor;

         for (int i = 0; i < 1; i++) {
            float f = 0.91F;
            float f2 = 0.98F;
            float acceleration = movementPredictor2.acceleration;
            movementPredictor2.applyMovementInput(acceleration, new Vec3d((double)movementPredictor2.movementSideways, 0.0, (double)movementPredictor2.movementForward));
            movementPredictor2.posX = movementPredictor2.posX + movementPredictor2.velocity.x;
            movementPredictor2.posY = movementPredictor2.posY + movementPredictor2.velocity.y;
            movementPredictor2.posZ = movementPredictor2.posZ + movementPredictor2.velocity.z;
            movementPredictor2.updateOnGround();
            double d = 0.08;
            movementPredictor2.velocity = movementPredictor2.velocity.add(0.0, -d, 0.0);
            movementPredictor2.eyePos = new Vec3d(movementPredictor2.posX, movementPredictor2.posY + (double)movementPredictor2.minecraftClient.player.dimensions.eyeHeight(), movementPredictor2.posZ);
            movementPredictor2.velocity = new Vec3d(movementPredictor2.velocity.x * (double)f, movementPredictor2.velocity.y * (double)f2, movementPredictor2.velocity.z * (double)f);
         }

         BlockPos blockPos = new BlockPos((int)movementPredictor.getX(), (int)(client.player.getY() - 0.1), (int)movementPredictor.getZ());
         boolean flag;
         if (client.world.getBlockState(blockPos).getBlock() instanceof AirBlock && movementPredictor.getVelocity().y < 0.0) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   @Generated
   public static Vec3d getLastVelocity() {
      return lastPlayerVelocity;
   }

   public static float wrapDegrees(float f) {
      float f2 = f % 360.0F;
      if (f2 >= 180.0F) {
         f2 -= 360.0F;
      }

      if (f2 < -180.0F) {
         f2 += 360.0F;
      }

      return f2;
   }

   public static double[] getMovementVector(double d) {
      float movementForward = client.player.input.movementForward;
      float movementSideways = client.player.input.movementSideways;
      float yaw = client.player.getYaw();
      if (movementForward != 0.0F) {
         if (movementSideways > 0.0F) {
            float f;
            byte b;
            if (!(movementForward > 0.0F)) {
               b = 45;
               f = yaw;
            } else {
               b = -45;
               f = yaw;
            }

            yaw = f + (float)b;
         } else if (movementSideways < 0.0F) {
            float f2;
            byte b2;
            if (!(movementForward > 0.0F)) {
               b2 = -45;
               f2 = yaw;
            } else {
               b2 = 45;
               f2 = yaw;
            }

            yaw = f2 + (float)b2;
         }

         movementSideways = 0.0F;
         if (movementForward > 0.0F) {
            movementForward = 1.0F;
         } else if (movementForward < 0.0F) {
            movementForward = -1.0F;
         }
      }

      double d2 = Math.sin(Math.toRadians((double)(yaw + 90.0F)));
      double d3 = Math.cos(Math.toRadians((double)(yaw + 90.0F)));
      double d4 = (double)movementForward * d * d3 + (double)movementSideways * d * d2;
      double d5 = (double)movementForward * d * d2 - (double)movementSideways * d * d3;
      return new double[]{d4, d5};
   }

   public static boolean isEntityInFov(Entity entity, double d) {
      if (d >= 360.0) {
         return true;
      } else {
         Vec3d cameraPosVec = client.player.getCameraPosVec(1.0F);
         Vec3d center = entity.getBoundingBox().getCenter();
         Vec3d vec3d = cameraPosVec;
         Vec3d vec3d2 = vec3d;
         Vec3d vec3d3 = center;
         Vec3d vec3d4 = vec3d3.subtract(vec3d2);
         double d2 = MathHelper.hypot(vec3d4.x, vec3d4.z);
         float f = (float)(MathHelper.atan2(vec3d4.z, vec3d4.x) * (180.0 / Math.PI)) - 90.0F;
         float f2 = (float)(-(MathHelper.atan2(vec3d4.y, d2) * (180.0 / Math.PI)));
         Rotation rotation = new Rotation(f, f2);
         double d3 = (double)MathHelper.angleBetween(rotation.yaw, client.player.getYaw());
         double d4 = (double)MathHelper.angleBetween(rotation.pitch, client.player.getPitch());
         double d5 = Math.hypot(d3, d4);
         boolean flag;
         if (d5 <= d) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public static boolean hasVerticalSpaceBelow(double d) {
      for (byte b = 0; (double)b < d; b += 2) {
         Box box = client.player.getBoundingBox().offset(0.0, (double)(-b), 0.0);
         if (!client.world.canCollide(client.player, box)) {
            return true;
         }
      }

      return false;
   }

   public static void addVelocityInMovementDirection(double d) {
      ClientPlayerEntity player = client.player;
      if (player != null) {
         boolean flag;
         if (client.player == null) {
            flag = false;
         } else if (client.player.sidewaysSpeed == 0.0F && client.player.forwardSpeed == 0.0F) {
            flag = false;
         } else {
            flag = true;
         }

         if (flag) {
            long l = 112330439639024L;
            float movementSideways = client.player.input.movementSideways;
            float movementForward = client.player.input.movementForward;
            double d2 = Math.toRadians((double)getMovementYawFromInput(movementForward, movementSideways));
            double d3 = (double)(-MathHelper.sin((float)d2)) * d;
            double d4 = (double)MathHelper.cos((float)d2) * d;
            player.addVelocity(d3, 0.0, d4);
            return;
         }
      }
   }

   public static float getHorizontalSpeed(PlayerEntity playerEntity) {
      return playerEntity != null && client.world != null
         ? (float)Math.sqrt(playerEntity.getVelocity().x * playerEntity.getVelocity().x + playerEntity.getVelocity().z * playerEntity.getVelocity().z)
         : 0.0F;
   }

   public static boolean isFallingIntoVoid() {
      if (client.player == null) {
         return false;
      } else if (client.player.getY() < 0.0) {
         return true;
      } else {
         for (int i = (int)(client.player.getY() - 1.0); i >= 1; i--) {
            if (!client.world.getBlockState(BlockPos.ofFloored(client.player.getX(), (double)i, client.player.getZ())).isAir()) {
               return false;
            }
         }

         boolean flag;
         if (!client.player.isOnGround()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public static void setJumpCooldown(int n) {
      jumpCooldownTicks = n;
   }

   public static float getMovementYaw() {
      if (client.player == null) {
         return 0.0F;
      } else {
         float yaw = client.player.getYaw();
         float f = 45.0F;
         Input input = client.player.input;
         if (input.movementForward < 0.0F) {
            f = -45.0F;
            yaw += 180.0F;
         }

         if (input.playerInput.left()) {
            yaw -= f;
            if (input.movementForward == 0.0F) {
               yaw -= 45.0F;
            }
         } else if (input.playerInput.right()) {
            yaw += f;
            if (input.movementForward == 0.0F) {
               yaw += 45.0F;
            }
         }

         return (yaw % 360.0F + 360.0F) % 360.0F;
      }
   }

   public static void resetMotion() {
      if (client.player != null) {
         client.player.setVelocity(0.0, client.player.getVelocity().y, 0.0);
         client.player.input.movementForward = 0.0F;
         client.player.input.movementSideways = 0.0F;
      }
   }

   public void resetToDefaults() {
      Southside.INSTANCE.getEventBus().postArray(124473450299830L, this);
   }

   public static void republishEntityPositions() {
      if (client.world != null) {
         for (Entity entity : client.world.getEntities()) {
            entity.setPosition(entity.getPos());
         }
      }
   }

   public static void setAutoJumpEnabled(boolean flag) {
      autoJumpEnabled = flag;
   }

   public static boolean isOnClimbable() {
      BlockState blockState = client.world.getBlockState(client.player.getBlockPos());
      boolean flag;
      if (!blockState.isIn(BlockTags.CLIMBABLE)
         && (client.player.isOnGround() || !(client.player.getVelocity().y < 0.0) || !(blockState.getBlock() instanceof LadderBlock))) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getDirection().equals(PacketDirection.RECEIVE) && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
         setbackTickCounter = 0;
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase().equals(EventPhase.POST) && client.player != null) {
         lastPlayerVelocity = client.player.getVelocity();
      }
   }

   public static boolean canSeeEntity(Entity entity) {
      Vec3d vec3d = new Vec3d(0.0, 0.0, 0.0);
      Vec3d vec3d2 = new Vec3d(0.0, 0.0, 0.0);
      ((MutableVec3d)vec3d).set(client.player.getX(), client.player.getY() + (double)client.player.getStandingEyeHeight(), client.player.getZ());
      ((MutableVec3d)vec3d2).set(entity.getX(), entity.getY(), entity.getZ());
      boolean flag;
      if (client.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, client.player)).getType() == Type.MISS) {
         flag = true;
      } else {
         flag = false;
      }

      ((MutableVec3d)vec3d2).set(entity.getX(), entity.getY() + (double)entity.getStandingEyeHeight(), entity.getZ());
      boolean flag2;
      if (client.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, client.player)).getType() == Type.MISS) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      boolean flag3;
      if (!flag && !flag2) {
         flag3 = false;
      } else {
         flag3 = true;
      }

      return flag3;
   }

   public static boolean isInLiquid() {
      if (client.player.isSubmergedInWater()) {
         return true;
      } else {
         boolean flag = false;
         int n = (int)client.player.getBoundingBox().minY;

         for (int i = MathHelper.floor(client.player.getBoundingBox().minX); i < MathHelper.floor(client.player.getBoundingBox().maxX) + 1; i++) {
            for (int j = MathHelper.floor(client.player.getBoundingBox().minZ); j < MathHelper.floor(client.player.getBoundingBox().maxZ) + 1; j++) {
               BlockPos blockPos = new BlockPos(i, n, j);
               BlockState blockState = client.world.getBlockState(blockPos);
               Block block = blockState.getBlock();
               if (block != Blocks.AIR && blockState.getBlock() != Blocks.AIR) {
                  if (!(block instanceof FluidBlock)) {
                     return false;
                  }

                  flag = true;
               }
            }
         }

         return flag;
      }
   }
}
