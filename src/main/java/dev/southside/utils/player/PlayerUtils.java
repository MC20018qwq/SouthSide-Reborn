package dev.southside.utils.player;


import dev.southside.Southside;
import dev.southside.accessor.MutableVec3d;
import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SprintPacketEvent;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.types.Rotation;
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
import net.minecraft.entity.effect.StatusEffects;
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

public class PlayerUtils implements MinecraftInstance {
   public static int jumpCooldownTicks = 0;
   public static int offGroundTicks = 0;
   public static int onGroundTicks = 0;
   public static int lastGroundTicks = 0;
   public static int setbackTickCounter = 0;
   public static int sprintTickCounter = 0;
   public static double lastPitchDiff = Double.MIN_VALUE;
   public static double lastPlacePitchDiff = Double.MIN_VALUE;
   public static boolean sprinting = false;
   public static Vec3d lastPlayerVelocity = new Vec3d(0.0, 0.0, 0.0);
   public static boolean autoJumpEnabled = false;

   public static boolean isMoving() {
      return client.player != null && (client.player.sidewaysSpeed != 0.0F || client.player.forwardSpeed != 0.0F);
   }

   public static int getMoveSpeedEffectAmplifier() {
      return client.player != null && client.player.hasStatusEffect(StatusEffects.SPEED)
         ? client.player.getStatusEffect(StatusEffects.SPEED).getAmplifier() + 1 : 0;
   }

   public static Block blockRelativeToPlayer(double d, double d2, double d3) {
      return client.world.getBlockState(client.player.getBlockPos().add((int)d, (int)d2, (int)d3)).getBlock();
   }

   public static boolean isForwardPressed() {
      return client.options.forwardKey.isPressed() && !client.options.backKey.isPressed();
   }

   public static float getMovementYawFromInput(float f, float f2) {
      float yaw = MinecraftClient.getInstance().player.getYaw();
      boolean flag = f > 0.0F;

      boolean flag2 = f < 0.0F;

      boolean flag3 = f2 > 0.0F;

      boolean flag4 = f2 < 0.0F;

      boolean flag5 = (flag3 || flag4);

      boolean flag6 = (flag || flag2);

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

   @EventHandler(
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
         FallingPlayer movementPredictor = new FallingPlayer(client.player);

         movementPredictor.calculate(1);

         BlockPos blockPos = new BlockPos((int)movementPredictor.getX(), (int)(client.player.getY() - 0.1), (int)movementPredictor.getZ());
         return client.world.getBlockState(blockPos).getBlock() instanceof AirBlock && movementPredictor.getMotion().y < 0.0;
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
         Vec3d vec3d4 = center.subtract(cameraPosVec);
         double d2 = MathHelper.hypot(vec3d4.x, vec3d4.z);
         float f = (float)(MathHelper.atan2(vec3d4.z, vec3d4.x) * (180.0 / Math.PI)) - 90.0F;
         float f2 = (float)(-(MathHelper.atan2(vec3d4.y, d2) * (180.0 / Math.PI)));
         Rotation rotation = new Rotation(f, f2);
         double d3 = (double)MathHelper.angleBetween(rotation.yaw, client.player.getYaw());
         double d4 = (double)MathHelper.angleBetween(rotation.pitch, client.player.getPitch());
         double d5 = Math.hypot(d3, d4);
         return d5 <= d;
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

         return !client.player.isOnGround();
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
      Southside.INSTANCE.getEventBus().subscribe(this);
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
      return (blockState.isIn(BlockTags.CLIMBABLE)
         || !client.player.isOnGround() && client.player.getVelocity().y < 0.0 && blockState.getBlock() instanceof LadderBlock);
   }

   @EventHandler
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getDirection().equals(PacketDirection.RECEIVE) && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
         setbackTickCounter = 0;
      }
   }

   @EventHandler
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      if (clientTickPostEvent.getState().equals(Stage.POST) && client.player != null) {
         lastPlayerVelocity = client.player.getVelocity();
      }
   }

   public static boolean canSeeEntity(Entity entity) {
      Vec3d vec3d = new Vec3d(0.0, 0.0, 0.0);
      Vec3d vec3d2 = new Vec3d(0.0, 0.0, 0.0);
      ((MutableVec3d)vec3d).set(client.player.getX(), client.player.getY() + (double)client.player.getStandingEyeHeight(), client.player.getZ());
      ((MutableVec3d)vec3d2).set(entity.getX(), entity.getY(), entity.getZ());
      boolean flag = client.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, client.player)).getType() == Type.MISS;

      ((MutableVec3d)vec3d2).set(entity.getX(), entity.getY() + (double)entity.getStandingEyeHeight(), entity.getZ());
      boolean flag2 = client.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, client.player)).getType() == Type.MISS;

      return (flag || flag2);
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
