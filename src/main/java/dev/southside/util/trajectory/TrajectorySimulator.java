package dev.southside.util.trajectory;

import dev.southside.config.ConfigurableHolder;
import dev.southside.util.MinecraftInstance;
import net.minecraft.client.network.ClientPlayerEntity;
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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public class TrajectorySimulator {
   public static final Mutable blockPosMutable = new Mutable();
   public static final Vector3d currentPos = new Vector3d(0.0, 0.0, 0.0);
   public static final Vector3d stepStart = new Vector3d(0.0, 0.0, 0.0);
   public final Vector3d position = new Vector3d();
   public final Vector3d velocity = new Vector3d();
   public double gravity;
   public double drag;
   public double waterDrag;

   public Vector3d toVector3d(Vec3d vec3d) {
      return new Vector3d(vec3d.x, vec3d.y, vec3d.z);
   }

   public Vec3d toVec3d(Vector3d vector3d) {
      return new Vec3d(vector3d.x, vector3d.y, vector3d.z);
   }

   public boolean setupFromTrackedEntity(Entity entity, boolean flag, float f) {
      if (entity instanceof PersistentProjectileEntity persistentProjectileEntity && persistentProjectileEntity.isInGround()) {
         return false;
      }

      if (entity instanceof ArrowEntity) {
         this.setupFromEntityVelocity(entity, 0.05F, 0.6, f);
      } else if (entity instanceof EnderPearlEntity || entity instanceof SnowballEntity || entity instanceof EggEntity) {
         this.setupFromEntityVelocity(entity, 0.03, 0.8, f);
      } else if (entity instanceof TridentEntity) {
         this.setupFromEntityVelocity(entity, 0.05F, 0.99, f);
      } else if (entity instanceof ExperienceBottleEntity) {
         this.setupFromEntityVelocity(entity, 0.07, 0.8, f);
      } else if (entity instanceof ThrownEntity) {
         this.setupFromEntityVelocity(entity, 0.05, 0.8, f);
      } else if (!(entity instanceof WitherSkullEntity) && !(entity instanceof FireballEntity) && !(entity instanceof DragonFireballEntity)) {
         if (!flag || !(entity instanceof TntEntity)) {
            return false;
         }

         this.setupFromEntityVelocity(entity, 0.05F, 0.8, f);
      } else {
         this.setupFromEntityVelocity(entity, 0.0, 0.8, f);
      }

      if (entity.hasNoGravity()) {
         this.gravity = 0.0;
      }

      return true;
   }

   public void setupFromRotation(Entity entity, double d, double d2, double d3, double d4, double d5, boolean flag, boolean flag2, float f) {
      ConfigurableHolder.get();
      this.position.set(this.toVector3d(entity.getLerpedPos(f))).add(0.0, (double)entity.getEyeHeight(entity.getPose()), 0.0);
      double d6 = (double)MathHelper.lerp(f, entity.prevYaw, entity.getYaw());
      double d7 = (double)MathHelper.lerp(f, entity.prevPitch, entity.getPitch());
      double d8;
      double d9;
      double d10;
      if (d3 == 0.0) {
         d8 = -Math.sin(d6 * 0.017453292) * Math.cos(d7 * 0.017453292);
         d9 = -Math.sin((d7 + d) * 0.017453292);
         d10 = Math.cos(d6 * 0.017453292) * Math.cos(d7 * 0.017453292);
      } else {
         Vec3d oppositeRotationVector = entity.getOppositeRotationVector(1.0F);
         Quaterniond quaterniond = new Quaterniond().setAngleAxis(d3, oppositeRotationVector.x, oppositeRotationVector.y, oppositeRotationVector.z);
         Vec3d rotationVec = entity.getRotationVec(1.0F);
         Vector3d vector3d = new Vector3d(rotationVec.x, rotationVec.y, rotationVec.z);
         vector3d.rotate(quaterniond);
         d8 = vector3d.x;
         d9 = vector3d.y;
         d10 = vector3d.z;
      }

      this.velocity.set(d8, d9, d10).normalize().mul(d2);
      if (flag) {
         Vector3d vector3d2;
         double d11;
         double d12;
         Vec3d vec3d;
         label22: {
            vec3d = entity.getVelocity();
            Vector3d velocity = this.velocity;
            double d13 = vec3d.x;
            Vector3d vector3d3;
            double d14;
            if (entity.isOnGround()) {
               d14 = d13;
               vector3d3 = velocity;
            } else {
               if (!flag2) {
                  double d15 = d13;
                  Vector3d vector3d4 = velocity;
                  d12 = vec3d.y;
                  d11 = d15;
                  vector3d2 = vector3d4;
                  break label22;
               }

               d14 = d13;
               vector3d3 = velocity;
            }

            d12 = 0.0;
            d11 = d14;
            vector3d2 = vector3d3;
         }

         vector3d2.add(d11, d12, vec3d.z);
      }

      this.gravity = d4;
      this.drag = 0.99;
      this.waterDrag = d5;
   }

   public void setupFishingBobber(Entity entity, float f) {
      double d = (double)MathHelper.lerp(f, entity.prevYaw, entity.getYaw());
      double d2 = (double)MathHelper.lerp(f, entity.prevPitch, entity.getPitch());
      double d3 = Math.cos(-d * (float) (Math.PI / 180.0) - (float) Math.PI);
      double d4 = Math.sin(-d * (float) (Math.PI / 180.0) - (float) Math.PI);
      ConfigurableHolder.get();
      double d5 = -Math.cos(-d2 * (float) (Math.PI / 180.0));
      double d6 = Math.sin(-d2 * (float) (Math.PI / 180.0));
      this.position.set(this.toVector3d(entity.getLerpedPos(f))).sub(d4 * 0.3, 0.0, d3 * 0.3).add(0.0, (double)entity.getEyeHeight(entity.getPose()), 0.0);
      this.velocity.set(-d4, MathHelper.clamp(-(d6 / d5), -5.0, 5.0), -d3);
      double d7 = this.velocity.length();
      this.velocity.mul(0.6 / d7 + 0.5, 0.6 / d7 + 0.5, 0.6 / d7 + 0.5);
      this.gravity = 0.03;
      this.drag = 0.92;
      this.waterDrag = 0.0;
   }

   public HitResult raycast() {
      ConfigurableHolder.get();
      Vec3d vec3d = this.toVec3d(stepStart);
      ClientWorld world = MinecraftInstance.client.world;
      Vec3d vec3d2 = this.toVec3d(currentPos);
      ClientWorld clientWorld;
      Vec3d vec3d3;
      Vec3d vec3d4;
      ShapeType shapeType;
      FluidHandling fluidHandling;
      if (this.waterDrag != 0.0) {
         ShapeType shapeType2 = ShapeType.COLLIDER;
         Vec3d vec3d5 = vec3d2;
         ClientWorld clientWorld2 = world;
         fluidHandling = FluidHandling.NONE;
         shapeType = shapeType2;
         vec3d4 = vec3d5;
         vec3d3 = vec3d;
         clientWorld = clientWorld2;
      } else {
         fluidHandling = FluidHandling.ANY;
         shapeType = ShapeType.COLLIDER;
         vec3d4 = vec3d2;
         vec3d3 = vec3d;
         clientWorld = world;
      }

      ClientPlayerEntity player = MinecraftInstance.client.player;
      HitResult hitResult = clientWorld.raycast(new RaycastContext(vec3d3, vec3d4, shapeType, fluidHandling, player));
      if (hitResult.getType() != Type.MISS) {
         vec3d = hitResult.getPos();
      }

      EntityHitResult entityHitResult = ProjectileUtil.getEntityCollision(
         MinecraftInstance.client.world,
         MinecraftInstance.client.player,
         vec3d,
         this.toVec3d(currentPos),
         new Box(this.position.x, this.position.y, this.position.z, this.position.x, this.position.y, this.position.z)
            .stretch(MinecraftInstance.client.player.getVelocity())
            .expand(1.0),
         TrajectorySimulator::isHitTarget
      );
      if (entityHitResult != null) {
         hitResult = entityHitResult;
      }

      return (HitResult)hitResult;
   }

   public boolean setupFromItem(Entity entity, ItemStack itemStack, double d, boolean flag, boolean flag2, boolean flag3, float f) {
      Item item = itemStack.getItem();
      if (item instanceof BowItem) {
         double d2 = (double)BowItem.getPullProgress(MinecraftInstance.client.player.getItemUseTime());
         if (d2 <= 0.0) {
            return false;
         }

         this.setupFromRotation(entity, 0.0, d2 * 3.0, d, 0.05F, 0.6, flag, flag3, f);
      } else if (item instanceof CrossbowItem) {
         if (!CrossbowItem.isCharged(itemStack)) {
            return false;
         }

         if (CrossbowItem.isCharged(itemStack)) {
            this.setupFromRotation(entity, 0.0, (double)CrossbowItem.getSpeed(ChargedProjectilesComponent.of(itemStack)), d, 0.0, 0.6, flag, flag3, f);
         } else {
            this.setupFromRotation(entity, 0.0, (double)CrossbowItem.getSpeed(ChargedProjectilesComponent.of(itemStack)), d, 0.05F, 0.6, flag, flag3, f);
         }
      } else if (item instanceof FishingRodItem) {
         this.setupFishingBobber(entity, f);
      } else if (item instanceof TridentItem) {
         this.setupFromRotation(entity, 0.0, 2.5, d, 0.05F, 0.99, flag, flag3, f);
      } else if (item instanceof SnowballItem || item instanceof EggItem || item instanceof EnderPearlItem) {
         this.setupFromRotation(entity, 0.0, 1.5, d, 0.03, 0.8, flag, flag3, f);
      } else if (item instanceof ExperienceBottleItem) {
         this.setupFromRotation(entity, -20.0, 0.7, d, 0.07, 0.8, flag, flag3, f);
      } else if (item instanceof ThrowablePotionItem) {
         this.setupFromRotation(entity, -20.0, 0.5, d, 0.05, 0.8, flag, flag3, f);
      } else {
         if (!flag2 || !item.equals(Items.TNT)) {
            return false;
         }

         this.setupFromRotation(entity, 0.0, 1.5, d, 0.05, 0.8, flag, flag3, f);
      }

      return true;
   }

   public static boolean isHitTarget(Entity entity) {
      boolean flag;
      if (!entity.isSpectator() && entity.isAlive() && entity.canHit()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isInWater() {
      blockPosMutable.set(this.position.x, this.position.y, this.position.z);
      FluidState fluidState = MinecraftInstance.client.world.getFluidState(blockPosMutable);
      if (fluidState.getFluid() != Fluids.WATER && fluidState.getFluid() != Fluids.FLOWING_WATER) {
         return false;
      } else {
         boolean flag;
         if (this.position.y - (double)((int)this.position.y) <= (double)fluidState.getHeight()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public void setupFromEntityVelocity(Entity entity, double d, double d2, float f) {
      this.position.set(entity.getLerpedPos(f).toVector3f());
      Vec3d velocity = entity.getVelocity();
      this.velocity.set(velocity.x, velocity.y, velocity.z);
      this.gravity = d;
      this.drag = 0.99;
      this.waterDrag = d2;
   }

   public HitResult step() {
      stepStart.set(this.position);
      this.position.add(this.velocity);
      Vector3d velocity = this.velocity;
      Vector3d vector3d;
      double d;
      if (!this.isInWater()) {
         Vector3d vector3d2 = velocity;
         d = this.drag;
         vector3d = vector3d2;
      } else {
         d = this.waterDrag;
         vector3d = velocity;
      }

      vector3d.mul(d);
      this.velocity.sub(0.0, this.gravity, 0.0);
      if (this.position.y < (double)MinecraftInstance.client.world.getBottomY()) {
         return new MissHitResult(this.toVec3d(this.position));
      } else {
         int n = (int)(this.position.x / 16.0);
         int n2 = (int)(this.position.z / 16.0);
         if (!MinecraftInstance.client.world.getChunkManager().isChunkLoaded(n, n2)) {
            return new MissHitResult(this.toVec3d(this.position));
         } else {
            currentPos.set(this.position);
            HitResult hitResult = this.raycast();
            HitResult hitResult2;
            if (hitResult.getType() == Type.MISS) {
               hitResult2 = null;
            } else {
               hitResult2 = hitResult;
            }

            return hitResult2;
         }
      }
   }
}
