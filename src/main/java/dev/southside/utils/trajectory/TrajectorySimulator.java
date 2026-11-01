package dev.southside.utils.trajectory;

import dev.southside.utils.MinecraftInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.ThrowablePotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public class TrajectorySimulator {
   public static final Mutable blockPosMutable = new Mutable();
   public static final Vector3d currentPos = new Vector3d();
   public static final Vector3d stepStart = new Vector3d();
   public final Vector3d position = new Vector3d();
   public final Vector3d velocity = new Vector3d();
   public double gravity;
   public double drag;
   public double waterDrag;

   public Vector3d toVector3d(Vec3d vector) {
      return new Vector3d(vector.x, vector.y, vector.z);
   }

   public Vec3d toVec3d(Vector3d vector) {
      return new Vec3d(vector.x, vector.y, vector.z);
   }

   public boolean setupFromTrackedEntity(Entity entity, boolean includeTnt, float tickDelta) {
      if (entity instanceof PersistentProjectileEntity projectile && projectile.isInGround()) {
         return false;
      }
      if (entity instanceof ArrowEntity) {
         setupFromEntityVelocity(entity, 0.05F, 0.6, tickDelta);
      } else if (entity instanceof EnderPearlEntity || entity instanceof SnowballEntity || entity instanceof EggEntity) {
         setupFromEntityVelocity(entity, 0.03, 0.8, tickDelta);
      } else if (entity instanceof TridentEntity) {
         setupFromEntityVelocity(entity, 0.05F, 0.99, tickDelta);
      } else if (entity instanceof ExperienceBottleEntity) {
         setupFromEntityVelocity(entity, 0.07, 0.8, tickDelta);
      } else if (entity instanceof ThrownEntity) {
         setupFromEntityVelocity(entity, 0.05, 0.8, tickDelta);
      } else if (entity instanceof WitherSkullEntity || entity instanceof FireballEntity || entity instanceof DragonFireballEntity) {
         setupFromEntityVelocity(entity, 0.0, 0.8, tickDelta);
      } else if (includeTnt && entity instanceof TntEntity) {
         setupFromEntityVelocity(entity, 0.05F, 0.8, tickDelta);
      } else {
         return false;
      }
      if (entity.hasNoGravity()) {
         gravity = 0.0;
      }
      return true;
   }

   public void setupFromRotation(Entity entity, double pitchOffset, double speed, double spreadRadians,
      double gravity, double waterDrag, boolean inheritVelocity, boolean ignoreVerticalVelocity, float tickDelta) {
      position.set(toVector3d(entity.getLerpedPos(tickDelta))).add(0.0, (double) entity.getEyeHeight(entity.getPose()), 0.0);
      double yaw = (double) MathHelper.lerp(tickDelta, entity.prevYaw, entity.getYaw());
      double pitch = (double) MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch());
      double directionX;
      double directionY;
      double directionZ;
      if (spreadRadians == 0.0) {
         directionX = -Math.sin(yaw * 0.017453292) * Math.cos(pitch * 0.017453292);
         directionY = -Math.sin((pitch + pitchOffset) * 0.017453292);
         directionZ = Math.cos(yaw * 0.017453292) * Math.cos(pitch * 0.017453292);
      } else {
         Vec3d axis = entity.getOppositeRotationVector(1.0F);
         Quaterniond spread = new Quaterniond().setAngleAxis(spreadRadians, axis.x, axis.y, axis.z);
         Vec3d look = entity.getRotationVec(1.0F);
         Vector3d direction = new Vector3d(look.x, look.y, look.z);
         direction.rotate(spread);
         directionX = direction.x;
         directionY = direction.y;
         directionZ = direction.z;
      }
      velocity.set(directionX, directionY, directionZ).normalize().mul(speed);
      if (inheritVelocity) {
         Vec3d movement = entity.getVelocity();
         double verticalVelocity = entity.isOnGround() || ignoreVerticalVelocity ? 0.0 : movement.y;
         velocity.add(movement.x, verticalVelocity, movement.z);
      }
      this.gravity = gravity;
      drag = 0.99;
      this.waterDrag = waterDrag;
   }

   public void setupFishingBobber(Entity entity, float tickDelta) {
      double yaw = (double) MathHelper.lerp(tickDelta, entity.prevYaw, entity.getYaw());
      double pitch = (double) MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch());
      double yawCos = Math.cos(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      double yawSin = Math.sin(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      double pitchCos = -Math.cos(-pitch * (float) (Math.PI / 180.0));
      double pitchSin = Math.sin(-pitch * (float) (Math.PI / 180.0));
      position.set(toVector3d(entity.getLerpedPos(tickDelta)))
         .sub(yawSin * 0.3, 0.0, yawCos * 0.3).add(0.0, (double) entity.getEyeHeight(entity.getPose()), 0.0);
      velocity.set(-yawSin, MathHelper.clamp(-(pitchSin / pitchCos), -5.0, 5.0), -yawCos);
      double length = velocity.length();
      velocity.mul(0.6 / length + 0.5, 0.6 / length + 0.5, 0.6 / length + 0.5);
      gravity = 0.03;
      drag = 0.92;
      waterDrag = 0.0;
   }

   public boolean setupFromItem(Entity entity, ItemStack stack, double spreadRadians,
      boolean inheritVelocity, boolean includeTnt, boolean ignoreVerticalVelocity, float tickDelta) {
      Item item = stack.getItem();
      if (item instanceof BowItem) {
         double pull = (double) BowItem.getPullProgress(MinecraftInstance.client.player.getItemUseTime());
         if (pull <= 0.0) {
            return false;
         }
         setupFromRotation(entity, 0.0, pull * 3.0, spreadRadians, 0.05F, 0.6, inheritVelocity, ignoreVerticalVelocity, tickDelta);
      } else if (item instanceof CrossbowItem) {
         if (!CrossbowItem.isCharged(stack)) {
            return false;
         }
         double projectileGravity = CrossbowItem.isCharged(stack) ? 0.0 : (double) 0.05F;
         setupFromRotation(entity, 0.0, (double) CrossbowItem.getSpeed(ChargedProjectilesComponent.of(stack)),
            spreadRadians, projectileGravity, 0.6, inheritVelocity, ignoreVerticalVelocity, tickDelta);
      } else if (item instanceof FishingRodItem) {
         setupFishingBobber(entity, tickDelta);
      } else if (item instanceof TridentItem) {
         setupFromRotation(entity, 0.0, 2.5, spreadRadians, 0.05F, 0.99, inheritVelocity, ignoreVerticalVelocity, tickDelta);
      } else if (item instanceof SnowballItem || item instanceof EggItem || item instanceof EnderPearlItem) {
         setupFromRotation(entity, 0.0, 1.5, spreadRadians, 0.03, 0.8, inheritVelocity, ignoreVerticalVelocity, tickDelta);
      } else if (item instanceof ExperienceBottleItem) {
         setupFromRotation(entity, -20.0, 0.7, spreadRadians, 0.07, 0.8, inheritVelocity, ignoreVerticalVelocity, tickDelta);
      } else if (item instanceof ThrowablePotionItem) {
         setupFromRotation(entity, -20.0, 0.5, spreadRadians, 0.05, 0.8, inheritVelocity, ignoreVerticalVelocity, tickDelta);
      } else if (includeTnt && item.equals(Items.TNT)) {
         setupFromRotation(entity, 0.0, 1.5, spreadRadians, 0.05, 0.8, inheritVelocity, ignoreVerticalVelocity, tickDelta);
      } else {
         return false;
      }
      return true;
   }

   public void setupFromEntityVelocity(Entity entity, double gravity, double waterDrag, float tickDelta) {
      // Tracked entities use the original float-precision position sample.
      position.set(entity.getLerpedPos(tickDelta).toVector3f());
      Vec3d movement = entity.getVelocity();
      velocity.set(movement.x, movement.y, movement.z);
      this.gravity = gravity;
      drag = 0.99;
      this.waterDrag = waterDrag;
   }

   public boolean isInWater() {
      blockPosMutable.set(position.x, position.y, position.z);
      FluidState fluid = MinecraftInstance.client.world.getFluidState(blockPosMutable);
      if (fluid.getFluid() != Fluids.WATER && fluid.getFluid() != Fluids.FLOWING_WATER) {
         return false;
      }
      return position.y - (double) ((int) position.y) <= (double) fluid.getHeight();
   }

   public HitResult raycast() {
      Vec3d entityRayStart = toVec3d(stepStart);
      ClientWorld world = MinecraftInstance.client.world;
      Vec3d end = toVec3d(currentPos);
      FluidHandling fluids = waterDrag != 0.0 ? FluidHandling.NONE : FluidHandling.ANY;
      HitResult hit = world.raycast(new RaycastContext(entityRayStart, end, ShapeType.COLLIDER, fluids, MinecraftInstance.client.player));
      if (hit.getType() != Type.MISS) {
         entityRayStart = hit.getPos();
      }
      EntityHitResult entityHit = ProjectileUtil.getEntityCollision(
         MinecraftInstance.client.world, MinecraftInstance.client.player, entityRayStart, toVec3d(currentPos),
         new Box(position.x, position.y, position.z, position.x, position.y, position.z)
            .stretch(MinecraftInstance.client.player.getVelocity()).expand(1.0),
         TrajectorySimulator::isHitTarget
      );
      return entityHit == null ? hit : entityHit;
   }

   public static boolean isHitTarget(Entity entity) {
      return !entity.isSpectator() && entity.isAlive() && entity.canHit();
   }

   public HitResult step() {
      stepStart.set(position);
      position.add(velocity);
      velocity.mul(isInWater() ? waterDrag : drag);
      velocity.sub(0.0, gravity, 0.0);
      if (position.y < (double) MinecraftInstance.client.world.getBottomY()) {
         return new MissHitResult(toVec3d(position));
      }
      int chunkX = (int) (position.x / 16.0);
      int chunkZ = (int) (position.z / 16.0);
      if (!MinecraftInstance.client.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
         return new MissHitResult(toVec3d(position));
      }
      currentPos.set(position);
      HitResult hit = raycast();
      return hit.getType() == Type.MISS ? null : hit;
   }
}
