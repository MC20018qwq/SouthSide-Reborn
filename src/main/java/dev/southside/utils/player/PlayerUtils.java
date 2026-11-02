package dev.southside.utils.player;

import dev.southside.Southside;
import dev.southside.mixininterfaces.MutableVec3d;
import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SprintPacketEvent;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.types.Rotation;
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

   public static Block blockRelativeToPlayer(double offsetX, double offsetY, double offsetZ) {
      return client.world.getBlockState(client.player.getBlockPos().add((int)offsetX, (int)offsetY, (int)offsetZ)).getBlock();
   }

   public static boolean isForwardPressed() {
      return client.options.forwardKey.isPressed() && !client.options.backKey.isPressed();
   }

   public static float getMovementYawFromInput(float forwardInput, float sidewaysInput) {
      float yaw = MinecraftClient.getInstance().player.getYaw();
      boolean forward = forwardInput > 0.0F;

      boolean backward = forwardInput < 0.0F;

      boolean left = sidewaysInput > 0.0F;

      boolean right = sidewaysInput < 0.0F;

      boolean hasSidewaysInput = (left || right);

      boolean hasForwardInput = (forward || backward);

      if (forwardInput != 0.0F || sidewaysInput != 0.0F) {
         if (backward && !hasSidewaysInput) {
            return yaw + 180.0F;
         }

         if (forward && right) {
            return yaw + 45.0F;
         }

         if (forward && left) {
            return yaw - 45.0F;
         }

         if (!hasForwardInput && right) {
            return yaw + 90.0F;
         }

         if (!hasForwardInput && left) {
            return yaw - 90.0F;
         }

         if (backward && right) {
            return yaw + 135.0F;
         }

         if (backward) {
            return yaw - 135.0F;
         }
      }

      return yaw;
   }

   @EventHandler(
      priority = 200
   )
   public void onSprintPacket(SprintPacketEvent event) {
      if (!event.isSprinting()) {
         sprintTickCounter = 0;
      } else {
         sprintTickCounter++;
      }
   }

   public static boolean willFallIntoVoid() {
      if (client.player == null) {
         return false;
      } else {
         FallingPlayer prediction = new FallingPlayer(client.player);

         prediction.calculate(1);

         BlockPos below = new BlockPos((int)prediction.getX(), (int)(client.player.getY() - 0.1), (int)prediction.getZ());
         return client.world.getBlockState(below).getBlock() instanceof AirBlock && prediction.getMotion().y < 0.0;
      }
   }

   public static Vec3d getLastVelocity() {
      return lastPlayerVelocity;
   }

   public static float wrapDegrees(float angle) {
      float wrapped = angle % 360.0F;
      if (wrapped >= 180.0F) {
         wrapped -= 360.0F;
      }

      if (wrapped < -180.0F) {
         wrapped += 360.0F;
      }

      return wrapped;
   }

   public static double[] getMovementVector(double speed) {
      float forward = client.player.input.movementForward;
      float sideways = client.player.input.movementSideways;
      float yaw = client.player.getYaw();
      if (forward != 0.0F) {
         if (sideways > 0.0F) {
            yaw += forward > 0.0F ? -45.0F : 45.0F;
         } else if (sideways < 0.0F) {
            yaw += forward > 0.0F ? 45.0F : -45.0F;
         }

         sideways = 0.0F;
         if (forward > 0.0F) {
            forward = 1.0F;
         } else if (forward < 0.0F) {
            forward = -1.0F;
         }
      }

      double sinYaw = Math.sin(Math.toRadians((double)(yaw + 90.0F)));
      double cosYaw = Math.cos(Math.toRadians((double)(yaw + 90.0F)));
      double x = (double)forward * speed * cosYaw + (double)sideways * speed * sinYaw;
      double z = (double)forward * speed * sinYaw - (double)sideways * speed * cosYaw;
      return new double[]{x, z};
   }

   public static boolean isEntityInFov(Entity entity, double fieldOfView) {
      if (fieldOfView >= 360.0) {
         return true;
      } else {
         Vec3d cameraPosition = client.player.getCameraPosVec(1.0F);
         Vec3d center = entity.getBoundingBox().getCenter();
         Vec3d delta = center.subtract(cameraPosition);
         double horizontalDistance = MathHelper.hypot(delta.x, delta.z);
         float targetYaw = (float)(MathHelper.atan2(delta.z, delta.x) * (180.0 / Math.PI)) - 90.0F;
         float targetPitch = (float)(-(MathHelper.atan2(delta.y, horizontalDistance) * (180.0 / Math.PI)));
         Rotation rotation = new Rotation(targetYaw, targetPitch);
         double yawDifference = (double)MathHelper.angleBetween(rotation.yaw, client.player.getYaw());
         double pitchDifference = (double)MathHelper.angleBetween(rotation.pitch, client.player.getPitch());
         double angularDistance = Math.hypot(yawDifference, pitchDifference);
         return angularDistance <= fieldOfView;
      }
   }

   public static boolean hasVerticalSpaceBelow(double distance) {
      for (int offset = 0; (double)offset < distance; offset += 2) {
         Box box = client.player.getBoundingBox().offset(0.0, (double)(-offset), 0.0);
         if (!client.world.canCollide(client.player, box)) {
            return true;
         }
      }

      return false;
   }

   public static void addVelocityInMovementDirection(double speed) {
      ClientPlayerEntity player = client.player;
      if (player == null || !isMoving()) {
         return;
      }
      float sideways = client.player.input.movementSideways;
      float forward = client.player.input.movementForward;
      double yawRadians = Math.toRadians((double)getMovementYawFromInput(forward, sideways));
      double x = (double)(-MathHelper.sin((float)yawRadians)) * speed;
      double z = (double)MathHelper.cos((float)yawRadians) * speed;
      player.addVelocity(x, 0.0, z);
   }

   public static float getHorizontalSpeed(PlayerEntity player) {
      return player != null && client.world != null
         ? (float)Math.sqrt(player.getVelocity().x * player.getVelocity().x + player.getVelocity().z * player.getVelocity().z)
         : 0.0F;
   }

   public static boolean isFallingIntoVoid() {
      if (client.player == null) {
         return false;
      } else if (client.player.getY() < 0.0) {
         return true;
      } else {
         for (int y = (int)(client.player.getY() - 1.0); y >= 1; y--) {
            if (!client.world.getBlockState(BlockPos.ofFloored(client.player.getX(), (double)y, client.player.getZ())).isAir()) {
               return false;
            }
         }

         return !client.player.isOnGround();
      }
   }

   public static void setJumpCooldown(int ticks) {
      jumpCooldownTicks = ticks;
   }

   public static float getMovementYaw() {
      if (client.player == null) {
         return 0.0F;
      } else {
         float yaw = client.player.getYaw();
         float diagonalOffset = 45.0F;
         Input input = client.player.input;
         if (input.movementForward < 0.0F) {
            diagonalOffset = -45.0F;
            yaw += 180.0F;
         }

         if (input.playerInput.left()) {
            yaw -= diagonalOffset;
            if (input.movementForward == 0.0F) {
               yaw -= 45.0F;
            }
         } else if (input.playerInput.right()) {
            yaw += diagonalOffset;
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

   public void registerEvents() {
      Southside.INSTANCE.getEventBus().subscribe(this);
   }

   public static void republishEntityPositions() {
      if (client.world != null) {
         for (Entity entity : client.world.getEntities()) {
            entity.setPosition(entity.getPos());
         }
      }
   }

   public static void setAutoJumpEnabled(boolean enabled) {
      autoJumpEnabled = enabled;
   }

   public static boolean isOnClimbable() {
      BlockState state = client.world.getBlockState(client.player.getBlockPos());
      return (state.isIn(BlockTags.CLIMBABLE)
         || !client.player.isOnGround() && client.player.getVelocity().y < 0.0 && state.getBlock() instanceof LadderBlock);
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.getDirection().equals(PacketDirection.RECEIVE) && event.getPacket() instanceof PlayerPositionLookS2CPacket) {
         setbackTickCounter = 0;
      }
   }

   @EventHandler
   public void onClientTickPost(TickEvent event) {
      if (event.getState().equals(Stage.POST) && client.player != null) {
         lastPlayerVelocity = client.player.getVelocity();
      }
   }

   public static boolean canSeeEntity(Entity entity) {
      Vec3d eyes = new Vec3d(0.0, 0.0, 0.0);
      Vec3d target = new Vec3d(0.0, 0.0, 0.0);
      ((MutableVec3d)eyes).set(client.player.getX(), client.player.getY() + (double)client.player.getStandingEyeHeight(), client.player.getZ());
      ((MutableVec3d)target).set(entity.getX(), entity.getY(), entity.getZ());
      boolean feetVisible = client.world.raycast(new RaycastContext(eyes, target, ShapeType.COLLIDER, FluidHandling.NONE, client.player)).getType() == Type.MISS;

      ((MutableVec3d)target).set(entity.getX(), entity.getY() + (double)entity.getStandingEyeHeight(), entity.getZ());
      boolean headVisible = client.world.raycast(new RaycastContext(eyes, target, ShapeType.COLLIDER, FluidHandling.NONE, client.player)).getType() == Type.MISS;

      return (feetVisible || headVisible);
   }

   public static boolean isInLiquid() {
      if (client.player.isSubmergedInWater()) {
         return true;
      } else {
         boolean foundFluid = false;
         int y = (int)client.player.getBoundingBox().minY;

         for (int x = MathHelper.floor(client.player.getBoundingBox().minX); x < MathHelper.floor(client.player.getBoundingBox().maxX) + 1; x++) {
            for (int z = MathHelper.floor(client.player.getBoundingBox().minZ); z < MathHelper.floor(client.player.getBoundingBox().maxZ) + 1; z++) {
               BlockPos position = new BlockPos(x, y, z);
               BlockState state = client.world.getBlockState(position);
               Block block = state.getBlock();
               if (block != Blocks.AIR) {
                  if (!(block instanceof FluidBlock)) {
                     return false;
                  }

                  foundFluid = true;
               }
            }
         }

         return foundFluid;
      }
   }
}
