package dev.southside.util.player;

import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ChannelRead0Event;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.EntityUpdateVelocityInvokeEvent;
import dev.southside.event.impl.JumpEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.Pair;
import dev.southside.util.RandomUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.math.Vec2f;
import dev.southside.util.math.Vec3;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

public class RotationUtil implements MinecraftInstance {
   public static Rotation currentRotation;
   public static Rotation previousRotation;
   public static Rotation serverRotation;
   public static MoveFixMode ddr$3;
   public static List<Pair> rotationCandidates = new ArrayList<>();
   public static UpdateEvent updateEvent = new UpdateEvent(false);
   public static ThreadLocalRandom random = ThreadLocalRandom.current();
   public static Object desKeySchedule = new long[]{7248311862244474724L, 2949014768758422214L};
   public static Object decryptedLongs = new Integer[2];
   public static Object stringDecryptCache = new HashMap(13);

   public static void applyYawToRenderState(PlayerEntityRenderState playerEntityRenderState, float f) {
      applyBodyYawToRenderState(playerEntityRenderState, f);
   }

   public static void applyYawToBlendArgs(Args args) {
      applyYawToBlendArgs2(args);
   }

   public static boolean isValidEntityTarget(Entity entity) {
      boolean flag;
      if (!entity.isSpectator() && entity.isCollidable()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static List<Vec3d> cgo(Box box) {
      ArrayList<Vec3d> vec3ds = new ArrayList<>();
      vec3ds.add(box.getCenter());
      vec3ds.add(new Vec3d(box.getCenter().x, box.maxY, box.getCenter().z));
      vec3ds.add(new Vec3d(box.getCenter().x, box.minY, box.getCenter().z));

      for (double d : new double[]{box.minX, box.maxX}) {
         for (double d2 : new double[]{box.minY, box.maxY}) {
            for (double d3 : new double[]{box.minZ, box.maxZ}) {
               vec3ds.add(new Vec3d(d, d2, d3));
            }
         }
      }

      for (int i = 0; i < 10; i++) {
         double d4 = box.minX + Math.random() * (box.maxX - box.minX);
         double d5 = box.minY + Math.random() * (box.maxY - box.minY);
         double d6 = box.minZ + Math.random() * (box.maxZ - box.minZ);
         vec3ds.add(new Vec3d(d4, d5, d6));
      }

      return vec3ds;
   }

   public static AimPoint findBestAimPoint(BlockPos blockPos) {
      if (blockPos == null) {
         return null;
      } else {
         AimPoint aimPoint = null;

         for (double d = 0.1; d < 0.9; d += 0.1) {
            for (double d2 = 0.1; d2 < 0.9; d2 += 0.1) {
               for (double d3 = 0.1; d3 < 0.9; d3 += 0.1) {
                  Vec3d vec3d = new Vec3d(
                     client.player.getX(),
                     client.player.getBoundingBox().minY + (double)client.player.getEyeHeight(client.player.getPose()),
                     client.player.getZ()
                  );
                  Vec3d vec3d2 = new Vec3d((double)blockPos.getX() + d, (double)blockPos.getY() + d2, (double)blockPos.getZ() + d3);
                  double d4 = vec3d.distanceTo(vec3d2);
                  double d5 = vec3d2.x - vec3d.x;
                  double d6 = vec3d2.y - vec3d.y;
                  double d7 = vec3d2.z - vec3d.z;
                  double d8 = Math.sqrt(d5 * d5 + d7 * d7);
                  Rotation rotation = new Rotation(
                     MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(d7, d5)) - 90.0F),
                     MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(d6, d8))))
                  );
                  Rotation rotation2 = rotation;
                  float pitch = rotation2.pitch;
                  float yaw = rotation2.yaw;
                  float f = pitch * (float) (Math.PI / 180.0);
                  float f2 = -yaw * (float) (Math.PI / 180.0);
                  float f3 = MathHelper.cos(f2);
                  float f4 = MathHelper.sin(f2);
                  float f5 = MathHelper.cos(f);
                  float f6 = MathHelper.sin(f);
                  Vec3d vec3d3 = new Vec3d((double)(f4 * f5), (double)(-f6), (double)(f3 * f5));
                  Vec3d vec3d4 = vec3d.add(vec3d3.x * d4, vec3d3.y * d4, vec3d3.z * d4);
                  BlockHitResult blockHitResult = client.world.raycast(new RaycastContext(vec3d, vec3d4, ShapeType.COLLIDER, FluidHandling.NONE, client.player));
                  if (blockHitResult.getType() == Type.BLOCK) {
                     AimPoint aimPoint2 = new AimPoint(vec3d2, rotation);
                     if (aimPoint != null) {
                        Rotation rotation3 = aimPoint2.rotation();
                        long l = 81303623654669L;
                        Rotation rotation4 = rotation3;
                        rotation2 = rotation4;
                        double d9;
                        if (previousRotation == null) {
                           d9 = 0.0;
                        } else {
                           Rotation rotation5 = previousRotation;
                           Rotation rotation6 = rotation2;
                           Rotation rotation7 = rotation5;
                           float yaw2 = rotation6.yaw;
                           float pitch2 = rotation7.getPitch();
                           float f7 = yaw2;
                           d9 = Math.hypot((double)(((f7 - pitch2) % 360.0F + 540.0F) % 360.0F - 180.0F), (double)(rotation6.pitch - rotation7.getYaw()));
                        }

                        Rotation rotation8 = aimPoint.rotation();
                        long l2 = 81303623654669L;
                        Rotation rotation9 = rotation8;
                        Double doubleValue = d9;
                        rotation2 = rotation9;
                        double d10;
                        if (previousRotation == null) {
                           d10 = 0.0;
                        } else {
                           Rotation rotation10 = previousRotation;
                           Rotation rotation11 = rotation2;
                           Rotation rotation12 = rotation10;
                           float yaw3 = rotation11.yaw;
                           float pitch3 = rotation12.getPitch();
                           float f8 = yaw3;
                           d10 = Math.hypot((double)(((f8 - pitch3) % 360.0F + 540.0F) % 360.0F - 180.0F), (double)(rotation11.pitch - rotation12.getYaw()));
                        }

                        Double doubleValue2 = d10;
                        if (!(doubleValue < doubleValue2)) {
                           continue;
                        }
                     }

                     aimPoint = aimPoint2;
                  }
               }
            }
         }

         return aimPoint;
      }
   }

   public static Rotation getRotationToFace(BlockPos blockPos, Direction direction) {
      double d = (double)blockPos.getX() + 0.5 + (double)direction.getOffsetX() * 0.5;
      double d2 = (double)blockPos.getY() + 0.5 + (double)direction.getOffsetY() * 0.5;
      double d3 = (double)blockPos.getZ() + 0.5 + (double)direction.getOffsetZ() * 0.5;
      double x = client.player.getX();
      double d4 = client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose());
      double z = client.player.getZ();
      double d5 = d - x;
      double d6 = d2 - d4;
      double d7 = d3 - z;
      double d8 = Math.sqrt(d5 * d5 + d7 * d7);
      float f = (float)(Math.toDegrees(Math.atan2(d7, d5)) - 90.0);
      float f2 = (float)(-Math.toDegrees(Math.atan2(d6, d8)));
      return new Rotation(f, f2);
   }

   public static boolean hasPriority(int n, Pair pair) {
      boolean flag;
      if ((Integer)pair.getSecond() == n) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Rotation getRotationToEntity(Entity entity) {
      if (entity != null && client.player != null) {
         double x = entity.getX() - client.player.getX();
         double z = entity.getZ() - client.player.getZ();
         double d = (double)entity.getEyeHeight(entity.getPose());
         double d2 = (double)client.player.getEyeHeight(client.player.getPose());
         double d3 = entity.getY() + d * 0.9 - (client.player.getY() + d2);
         double d4 = Math.sqrt(x * x + z * z);
         float f = (float)Math.toDegrees(Math.atan2(z, x)) - 90.0F;
         float f2 = (float)(-Math.toDegrees(Math.atan2(d3, d4)));
         return new Rotation(
            client.player.getYaw() + MathHelper.wrapDegrees(f - client.player.getYaw()),
            client.player.getPitch() + MathHelper.wrapDegrees(f2 - client.player.getPitch())
         );
      } else {
         return null;
      }
   }

   public static Rotation getRotationToEntityPredictive(Entity entity) {
      double d = (double)client.player.distanceTo(entity);
      double d2 = entity.getX() + (entity.getX() - entity.lastRenderX) * d * 0.8;
      double d3 = entity.getZ() + (entity.getZ() - entity.lastRenderZ) * d * 0.8;
      double x = d2 - client.player.getX();
      double z = d3 - client.player.getZ();
      double d4 = entity.getY() + 1.0 - (client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose()));
      double d5 = Math.sqrt(x * x + z * z);
      float f = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)d5;
      float f3 = (float)d4;
      float f4 = 1.0F;
      float f5 = f3;
      float f6 = f2;
      float f7 = 0.006F;
      float f8 = f4 * f4 * f4 * f4 - f7 * (f7 * f6 * f6 + 2.0F * f5 * f4 * f4);
      float f9 = -((float)Math.toDegrees(Math.atan(((double)(f4 * f4) - Math.sqrt((double)f8)) / (double)(f7 * f6))));
      return new Rotation(f, f9);
   }

   public static double getDistanceToNearestPoint(Box box) {
      Vec3d eyePos = client.player.getEyePos();
      Vec3d vec3d = null;

      for (double d = 0.0; d <= 1.0; d += 0.05) {
         for (double d2 = 0.0; d2 < 1.0; d2 += 0.05) {
            for (double d3 = 0.0; d3 <= 1.0; d3 += 0.05) {
               Vec3d vec3d2 = new Vec3d(
                  box.minX + (box.maxX - box.minX) * d, box.minY + (box.maxY - box.minY) * d2, box.minZ + (box.maxZ - box.minZ) * d3
               );
               double d4 = eyePos.squaredDistanceTo(vec3d2);
               if (vec3d == null || eyePos.squaredDistanceTo(vec3d) > d4) {
                  vec3d = vec3d2;
               }
            }
         }
      }

      return vec3d.distanceTo(eyePos);
   }

   @Generated
   public static void setMoveFixMode(MoveFixMode moveFixMode) {
      ddr$3 = moveFixMode;
   }

   public static Rotation getRotationToBlockFace(Vec3 vec3, Direction direction) {
      Vec3 vec32 = new Vec3(
         vec3.getX() + 0.5 + (double)direction.getOffsetX() * 0.5,
         vec3.getY() + 0.5 + (double)direction.getOffsetY() * 0.5,
         vec3.getZ() + 0.5 + (double)direction.getOffsetZ() * 0.5
      );
      long l = 27123606087088L;
      Vec3 vec33 = vec32;
      Vec3 vec34 = vec33;
      Vec3d pos = client.player.getPos();
      Double doubleValue = 0.0;
      Vec3d vec3d = pos;
      float f = 1.62F;
      if (client.player.isSleeping()) {
         f = 0.2F;
      }

      if (client.player.isSneaking()) {
         f -= 0.08F;
      }

      Float floatValue = f;
      Vec3d vec3d2 = vec3d.add(doubleValue, (double)floatValue.floatValue(), 0.0);
      Vec3d vec3d3 = vec3d2;
      Vec3 vec35 = vec34;
      Vec3 vec36 = vec35.subtract(new Vec3(vec3d3.x, vec3d3.y, vec3d3.z));
      return new Rotation(
         (float)(MathHelper.atan2(vec36.getZ(), vec36.getX()) * 180.0F / (float)Math.PI) - 90.0F,
         (float)(-(MathHelper.atan2(vec36.getY(), Math.hypot(vec36.getX(), vec36.getZ())) * 180.0F / (float)Math.PI))
      );
   }

   public static double getAngleOffsetRadians(float f, double d, double d2) {
      float f2 = f;
      if (d < 0.0) {
         f2 = f + 180.0F;
      }

      float f3 = 1.0F;
      if (d < 0.0) {
         f3 = -0.5F;
      } else if (d > 0.0) {
         f3 = 0.5F;
      }

      if (d2 > 0.0) {
         f2 -= 90.0F * f3;
      }

      if (d2 < 0.0) {
         f2 += 90.0F * f3;
      }

      return Math.toRadians((double)f2);
   }

   public static float[] getRotationToEntityCenter(Entity entity) {
      double x = client.player.getX();
      double d = client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose());
      double z = client.player.getZ();
      double x2 = entity.getX();
      double d2 = entity.getY() + (double)(entity.getHeight() / 2.0F);
      double z2 = entity.getZ();
      double d3 = x - x2;
      double d4 = d - d2;
      double d5 = z - z2;
      double d6 = Math.sqrt(Math.pow(d3, 2.0) + Math.pow(d5, 2.0));
      double d7 = Math.toDegrees(Math.atan2(d5, d3)) + 90.0;
      double d8 = Math.toDegrees(Math.atan2(d6, d4));
      return new float[]{(float)d7, (float)(90.0 - d8)};
   }

   public static Vec2f getRotationVectorTo(Vec3d vec3d, Vec3d vec3d2) {
      double d = vec3d2.x - vec3d.x;
      double d2 = vec3d2.y - vec3d.y;
      double d3 = vec3d2.z - vec3d.z;
      double d4 = Math.sqrt(d * d + d3 * d3);
      float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
      float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
      return new Vec2f(MathHelper.wrapDegrees(f), MathHelper.wrapDegrees(f2));
   }

   public static void applyPitchToRenderState(PlayerEntityRenderState playerEntityRenderState, float f) {
      if (currentRotation != null && previousRotation != null) {
         playerEntityRenderState.pitch = MathHelper.lerpAngleDegrees(f, previousRotation.pitch, currentRotation.pitch);
      }
   }

   public static Vec3d getRandomPointOnBlockFace(BlockPos blockPos, Direction direction) {
      World world = client.player.getWorld();
      BlockState blockState = world.getBlockState(blockPos);
      ShapeContext shapeContext = ShapeContext.of(client.player);
      VoxelShape outlineShape = blockState.getOutlineShape(world, blockPos, shapeContext);
      if (outlineShape.isEmpty()) {
         outlineShape = blockState.getCollisionShape(world, blockPos, shapeContext);
      }

      if (outlineShape.isEmpty()) {
         outlineShape = VoxelShapes.fullCube();
      }

      ArrayList<Box> boxes = new ArrayList<>(outlineShape.getBoundingBoxes());
      double d = Double.POSITIVE_INFINITY;
      double d2 = Double.NEGATIVE_INFINITY;
      double d3 = Double.POSITIVE_INFINITY;
      double d4 = Double.NEGATIVE_INFINITY;
      double d5 = Double.POSITIVE_INFINITY;
      double d6 = Double.NEGATIVE_INFINITY;

      for (Box boxIterator : boxes) {
         if (boxIterator.minX < d) {
            d = boxIterator.minX;
         }

         if (boxIterator.maxX > d2) {
            d2 = boxIterator.maxX;
         }

         if (boxIterator.minY < d3) {
            d3 = boxIterator.minY;
         }

         if (boxIterator.maxY > d4) {
            d4 = boxIterator.maxY;
         }

         if (boxIterator.minZ < d5) {
            d5 = boxIterator.minZ;
         }

         if (boxIterator.maxZ > d6) {
            d6 = boxIterator.maxZ;
         }
      }

      ArrayList<RotationUtil.WeightedBox> weightedBoxes = new ArrayList<>();

      for (Box box : boxes) {
         switch (direction) {
            case EAST:
               long l = 20697243516595L;
               double maxX = box.maxX;
               boolean flag;
               if (Math.abs(maxX - d2) <= 1.0E-7) {
                  flag = true;
               } else {
                  flag = false;
               }

               if (flag) {
                  double d7 = (box.maxY - box.minY) * (box.maxZ - box.minZ);
                  if (d7 > 0.0) {
                     weightedBoxes.add(new RotationUtil.WeightedBox(box, d7));
                  }
               }
               break;
            case WEST:
               long l2 = 20697243516595L;
               double minX = box.minX;
               boolean flag2;
               if (Math.abs(minX - d) <= 1.0E-7) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               if (flag2) {
                  double d8 = (box.maxY - box.minY) * (box.maxZ - box.minZ);
                  if (d8 > 0.0) {
                     weightedBoxes.add(new RotationUtil.WeightedBox(box, d8));
                  }
               }
               break;
            case UP:
               long l3 = 20697243516595L;
               double maxY = box.maxY;
               boolean flag3;
               if (Math.abs(maxY - d4) <= 1.0E-7) {
                  flag3 = true;
               } else {
                  flag3 = false;
               }

               if (flag3) {
                  double d9 = (box.maxX - box.minX) * (box.maxZ - box.minZ);
                  if (d9 > 0.0) {
                     weightedBoxes.add(new RotationUtil.WeightedBox(box, d9));
                  }
               }
               break;
            case DOWN:
               long l4 = 20697243516595L;
               double minY = box.minY;
               boolean flag4;
               if (Math.abs(minY - d3) <= 1.0E-7) {
                  flag4 = true;
               } else {
                  flag4 = false;
               }

               if (flag4) {
                  double d10 = (box.maxX - box.minX) * (box.maxZ - box.minZ);
                  if (d10 > 0.0) {
                     weightedBoxes.add(new RotationUtil.WeightedBox(box, d10));
                  }
               }
               break;
            case SOUTH:
               long l5 = 20697243516595L;
               double maxZ = box.maxZ;
               boolean flag5;
               if (Math.abs(maxZ - d6) <= 1.0E-7) {
                  flag5 = true;
               } else {
                  flag5 = false;
               }

               if (flag5) {
                  double d11 = (box.maxX - box.minX) * (box.maxY - box.minY);
                  if (d11 > 0.0) {
                     weightedBoxes.add(new RotationUtil.WeightedBox(box, d11));
                  }
               }
               break;
            case NORTH:
               long l6 = 20697243516595L;
               double minZ = box.minZ;
               boolean flag6;
               if (Math.abs(minZ - d5) <= 1.0E-7) {
                  flag6 = true;
               } else {
                  flag6 = false;
               }

               if (flag6) {
                  double weightedBoxIterator2 = (box.maxX - box.minX) * (box.maxY - box.minY);
                  if (weightedBoxIterator2 > 0.0) {
                     weightedBoxes.add(new RotationUtil.WeightedBox(box, weightedBoxIterator2));
                  }
               }
         }
      }

      if (weightedBoxes.isEmpty()) {
         for (Box box2 : boxes) {
            double d12 = switch (direction.getAxis()) {
               case X -> (box2.maxY - box2.minY) * (box2.maxZ - box2.minZ);
               case Y -> (box2.maxX - box2.minX) * (box2.maxZ - box2.minZ);
               default -> (box2.maxX - box2.minX) * (box2.maxY - box2.minY);
            };
            if (d12 > 0.0) {
               weightedBoxes.add(new RotationUtil.WeightedBox(box2, d12));
            }
         }
      }

      double d13 = 0.0;

      for (RotationUtil.WeightedBox weightedBox : weightedBoxes) {
         d13 += weightedBox.weight;
      }

      double d14 = random.nextDouble() * d13;
      Box box3 = null;

      for (RotationUtil.WeightedBox weightedBox2 : weightedBoxes) {
         d14 -= weightedBox2.weight;
         if (d14 <= 0.0) {
            box3 = weightedBox2.box;
            break;
         }
      }

      if (box3 == null) {
         box3 = weightedBoxes.get(weightedBoxes.size() - 1).box;
      }

      double x = (double)blockPos.getX();
      double y = (double)blockPos.getY();
      double z = (double)blockPos.getZ();
      switch (direction) {
         case EAST:
            double d15 = box3.minY + random.nextDouble() * (box3.maxY - box3.minY);
            double d16 = box3.minZ + random.nextDouble() * (box3.maxZ - box3.minZ);
            x += box3.maxX;
            y += d15;
            z += d16;
            break;
         case WEST:
            double d17 = box3.minY + random.nextDouble() * (box3.maxY - box3.minY);
            double d18 = box3.minZ + random.nextDouble() * (box3.maxZ - box3.minZ);
            x += box3.minX;
            y += d17;
            z += d18;
            break;
         case UP:
            double d19 = box3.minX + random.nextDouble() * (box3.maxX - box3.minX);
            double d20 = box3.minZ + random.nextDouble() * (box3.maxZ - box3.minZ);
            x += d19;
            y += box3.maxY;
            z += d20;
            break;
         case DOWN:
            double d21 = box3.minX + random.nextDouble() * (box3.maxX - box3.minX);
            double d22 = box3.minZ + random.nextDouble() * (box3.maxZ - box3.minZ);
            x += d21;
            y += box3.minY;
            z += d22;
            break;
         case SOUTH:
            double d23 = box3.minX + random.nextDouble() * (box3.maxX - box3.minX);
            double d24 = box3.minY + random.nextDouble() * (box3.maxY - box3.minY);
            x += d23;
            y += d24;
            z += box3.maxZ;
            break;
         case NORTH:
            double d25 = box3.minX + random.nextDouble() * (box3.maxX - box3.minX);
            double d26 = box3.minY + random.nextDouble() * (box3.maxY - box3.minY);
            x += d25;
            y += d26;
            z += box3.minZ;
      }

      return new Vec3d(x, y, z);
   }

   @Generated
   public static List<Pair> getRotationList() {
      return rotationCandidates;
   }

   public static float[] getAimRotation(float f, float f2, float f3, float f4) {
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      float f5 = minecraftClient.options.getMouseSensitivity().getValue().floatValue();
      float f6 = f5 * 0.6F + 0.2F;
      float f7 = f6 * f6 * f6 * 1.2F;
      float f8 = f - f3;
      float f9 = f2 - f4;
      f8 -= f8 % f7;
      f9 -= f9 % f7;
      float f10 = f3 + f8;
      float f11 = f4 + f9;
      if (f11 > 90.0F) {
         f11 = 90.0F;
      }

      if (f11 < -90.0F) {
         f11 = -90.0F;
      }

      return new float[]{f10, f11};
   }

   @EventTarget(
      priority = -1145144
   )
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet packet = channelRead0Event.packet;
      if (packet instanceof PlayerMoveC2SPacket playerMoveC2SPacket && playerMoveC2SPacket.changeLook) {
         serverRotation = new Rotation(playerMoveC2SPacket.getYaw(client.player.getYaw()), playerMoveC2SPacket.getPitch(client.player.getPitch()));
      }

      if (packet instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
         serverRotation = new Rotation(playerPositionLookS2CPacket.change().yaw(), playerPositionLookS2CPacket.change().pitch());
      }
   }

   public static double clamp(double d, double d2, double d3) {
      return Math.max(d2, Math.min(d3, d));
   }

   public static void applyBodyYawToRenderState(PlayerEntityRenderState playerEntityRenderState, float f) {
      if (currentRotation != null && previousRotation != null) {
         float f2 = MathHelper.lerpAngleDegrees(f, previousRotation.yaw, currentRotation.yaw);
         long l = 68204297695895L;
         ClientPlayerEntity player = client.player;
         LivingEntity livingEntity = player;
         float f3;
         if (livingEntity.getVehicle() instanceof LivingEntity livingEntity2) {
            float f4 = MathHelper.lerpAngleDegrees(f, livingEntity2.prevBodyYaw, livingEntity2.bodyYaw);
            float f5 = MathHelper.clamp(MathHelper.wrapDegrees(f2 - f4), -85.0F, 85.0F);
            f4 = f2 - f5;
            if (Math.abs(f5) > 50.0F) {
               f4 += f5 * 0.2F;
            }

            f3 = f4;
         } else {
            f3 = MathHelper.lerpAngleDegrees(f, livingEntity.prevBodyYaw, livingEntity.bodyYaw);
         }

         Float floatValue = f3;
         playerEntityRenderState.bodyYaw = floatValue;
         playerEntityRenderState.yawDegrees = MathHelper.wrapDegrees(f2 - playerEntityRenderState.bodyYaw);
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.fdx$0.equals(EventPhase.PRE) && currentRotation != null) {
         Rotation rotation = currentRotation;
         previousRotation = new Rotation(rotation.yaw, rotation.pitch, rotation.vec3d, rotation.vec3d2);
      }
   }

   @EventTarget
   public void onJump(JumpEvent jumpEvent) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<StrafeFix> clazz = StrafeFix.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      boolean flag;
      if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
         flag = false;
      } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Strict) {
         flag = false;
      } else if (getCurrentRotation() != null) {
         flag = true;
      } else {
         flag = false;
      }

      if (!flag) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> clazz3 = StrafeFix.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         boolean flag2;
         if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).isEnabled()) {
            flag2 = false;
         } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Silent) {
            flag2 = false;
         } else if (getCurrentRotation() != null) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         if (!flag2) {
            return;
         }
      }

      jumpEvent.setYaw(currentRotation.getYaw());
   }

   public static Rotation getRotationToPoint(long l, Vec3d vec3d, Vec3d vec3d2, boolean flag) {
      Vec3d vec3d3 = vec3d2.subtract(vec3d);
      float f = MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(vec3d3.z, vec3d3.x)) - 90.0F);
      float f2 = MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(vec3d3.y, Math.sqrt(vec3d3.x * vec3d3.x + vec3d3.z * vec3d3.z)))));
      float f3;
      float f4;
      if (!flag) {
         f4 = 0.0F;
         f3 = f;
      } else {
         f4 = (float)ThreadLocalRandom.current().nextGaussian() * 5.0F;
         f3 = f;
      }

      float f5 = f3 + f4;
      float f6;
      float f7;
      if (!flag) {
         f7 = 0.0F;
         f6 = f2;
      } else {
         f7 = (float)ThreadLocalRandom.current().nextGaussian() * 2.0F;
         f6 = f2;
      }

      float f8 = f6 + f7;
      return new Rotation(f5, f8);
   }

   public static float getMovementYaw() {
      float yaw = client.player.getYaw();
      float forwardSpeed = client.player.forwardSpeed;
      float sidewaysSpeed = client.player.sidewaysSpeed;
      float f = yaw;
      float f2 = f;
      if (forwardSpeed < 0.0F) {
         f2 = f + 180.0F;
      }

      float f3 = 1.0F;
      if (forwardSpeed < 0.0F) {
         f3 = -0.5F;
      } else if (forwardSpeed > 0.0F) {
         f3 = 0.5F;
      }

      if (sidewaysSpeed > 0.0F) {
         f2 -= 90.0F * f3;
      }

      if (sidewaysSpeed < 0.0F) {
         f2 += 90.0F * f3;
      }

      return f2;
   }

   public static Vec3d computeClickPointOnBox(Box box, Direction direction, Vec3d vec3d, float f, double d) {
      double d2;
      if (direction.getAxis() == Axis.X) {
         if (direction == Direction.EAST) {
            d2 = box.maxX;
         } else {
            d2 = box.minX;
         }
      } else {
         d2 = (box.minX + box.maxX) * 0.5;
      }

      double d3;
      if (direction.getAxis() == Axis.Y) {
         if (direction == Direction.UP) {
            d3 = box.maxY;
         } else {
            d3 = box.minY;
         }
      } else {
         d3 = (box.minY + box.maxY) * 0.5;
      }

      double d4;
      if (direction.getAxis() == Axis.Z) {
         if (direction == Direction.SOUTH) {
            d4 = box.maxZ;
         } else {
            d4 = box.minZ;
         }
      } else {
         d4 = (box.minZ + box.maxZ) * 0.5;
      }

      Vec3d vec3d2 = new Vec3d(d2, d3, d4);
      Vec3d vec3d3;
      Vec3d vec3d4;
      switch (direction.getAxis()) {
         case X:
            vec3d3 = new Vec3d(0.0, 1.0, 0.0);
            vec3d4 = new Vec3d(0.0, 0.0, 1.0);
            break;
         case Y:
            vec3d3 = new Vec3d(1.0, 0.0, 0.0);
            vec3d4 = new Vec3d(0.0, 0.0, 1.0);
            break;
         default:
            vec3d3 = new Vec3d(1.0, 0.0, 0.0);
            vec3d4 = new Vec3d(0.0, 1.0, 0.0);
      }

      double d5;
      if (vec3d3.x != 0.0) {
         d5 = box.maxX - box.minX;
      } else if (vec3d3.y != 0.0) {
         d5 = box.maxY - box.minY;
      } else {
         d5 = box.maxZ - box.minZ;
      }

      double d6 = d5 * 0.5;
      double d7;
      if (vec3d4.x != 0.0) {
         d7 = box.maxX - box.minX;
      } else if (vec3d4.y != 0.0) {
         d7 = box.maxY - box.minY;
      } else {
         d7 = box.maxZ - box.minZ;
      }

      double d8 = d7 * 0.5;
      double d9 = Math.toRadians((double)(f + 90.0F));
      Vec3d vec3d5 = new Vec3d(Math.cos(d9), 0.0, Math.sin(d9));
      Vec3d vec3d6 = new Vec3d((double)direction.getOffsetX(), (double)direction.getOffsetY(), (double)direction.getOffsetZ());
      double d10 = vec3d6.dotProduct(vec3d5);
      if (Math.abs(d10) > 1.0E-6) {
         double d11 = vec3d6.dotProduct(vec3d2.subtract(vec3d)) / d10;
         if (d11 > 0.0) {
            Vec3d vec3d7 = vec3d.add(vec3d5.multiply(d11));
            double d12 = vec3d7.subtract(vec3d2).dotProduct(vec3d3);
            double d13 = vec3d7.subtract(vec3d2).dotProduct(vec3d4);
            if (Math.abs(d12) <= d6 && Math.abs(d13) <= d8) {
               Vec3d vec3d8 = vec3d2;
               Vec3d vec3d9 = vec3d3;
               Vec3d vec3d10 = vec3d4;
               double d14 = d12;
               double d15 = d13;
               if (Math.abs(d12) >= d6 - 1.0E-4) {
                  d14 = Math.copySign(d6 - d, d12);
               }

               if (Math.abs(d13) >= d8 - 1.0E-4) {
                  d15 = Math.copySign(d8 - d, d13);
               }

               return vec3d8.add(vec3d9.multiply(d14)).add(vec3d10.multiply(d15));
            }
         }
      }

      Vec3d vec3d11 = vec3d;
      Vec3d vec3d12 = vec3d5;
      Vec3d vec3d13 = vec3d2;
      Vec3d vec3d14 = vec3d3;
      Vec3d vec3d15 = vec3d4;
      Vec3d vec3d16 = vec3d11.add(vec3d12.multiply(100.0));
      double d16 = vec3d16.subtract(vec3d13).dotProduct(vec3d14);
      double d17 = vec3d16.subtract(vec3d13).dotProduct(vec3d15);
      d16 = Math.max(-d6, Math.min(d6, d16));
      d17 = Math.max(-d8, Math.min(d8, d17));
      Vec3d vec3d17 = vec3d13;
      Vec3d vec3d18 = vec3d14;
      Vec3d vec3d19 = vec3d15;
      double d18 = d16;
      double d19 = d17;
      if (Math.abs(d16) >= d6 - 1.0E-4) {
         d18 = Math.copySign(d6 - d, d16);
      }

      if (Math.abs(d17) >= d8 - 1.0E-4) {
         d19 = Math.copySign(d8 - d, d17);
      }

      return vec3d17.add(vec3d18.multiply(d18)).add(vec3d19.multiply(d19));
   }

   public static Rotation pickRotationByPriority(List<Pair> pairs2) {
      int n = pairs2.stream().mapToInt(p -> (Integer) p.getSecond()).max().orElse(-1);
      List<Pair> pairs = rotationCandidates.stream().filter(var1 -> hasPriority(n, var1)).toList();
      if (pairs.size() > 1) {
         Random random = new Random();
         return (Rotation)pairs.get(random.nextInt(pairs.size())).getFirst();
      } else {
         return pairs.size() == 1 ? (Rotation)pairs.getFirst().getFirst() : null;
      }
   }

   public static float clampAngleOffset(float f, float f2) {
      if (Math.abs(f) < f2) {
         return f;
      } else if (f > 0.0F) {
         return f2;
      } else {
         return f < 0.0F ? -f2 : 0.0F;
      }
   }

   public static float getAngleDifferenceToEntity(Entity entity) {
      float f;
      if (Math.abs(getRotationToEntityCenter(entity)[0] - client.player.getYaw()) % 360.0F > 180.0F) {
         f = 360.0F - Math.abs(getRotationToEntityCenter(entity)[0] - client.player.getYaw()) % 360.0F;
      } else {
         f = Math.abs(getRotationToEntityCenter(entity)[0] - client.player.getYaw()) % 360.0F;
      }

      return f;
   }

   public static Rotation findVisibleRotationToEntity(Entity entity, Entity entity2, double d) {
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      if (minecraftClient.world != null && entity != null && entity2 != null) {
         Vec3d eyePos = entity.getEyePos();
         Box boundingBox = entity2.getBoundingBox();
         List<Vec3d> vec3ds = cgo(boundingBox);
         Rotation rotation = null;
         double d2 = Double.MAX_VALUE;

         for (Vec3d vec3d : vec3ds) {
            if (!(eyePos.distanceTo(vec3d) > d)) {
               boolean flag;
               label34: {
                  long l = 52508123767807L;
                  Vec3d vec3d2 = eyePos;
                  Vec3d vec3d3 = vec3d;
                  MinecraftClient minecraftClient2 = MinecraftClient.getInstance();
                  BlockHitResult blockHitResult = minecraftClient2.world.raycast(new RaycastContext(vec3d2, vec3d3, ShapeType.COLLIDER, FluidHandling.NONE, minecraftClient2.player));
                  if (blockHitResult.getType() != Type.MISS) {
                     HitResult hitResult = blockHitResult;
                     Vec3d vec3d4 = vec3d2;
                     Vec3d pos = hitResult.getPos();
                     double x = vec3d4.x - pos.getX();
                     double y = vec3d4.y - pos.getY();
                     double z = vec3d4.z - pos.getZ();
                     if (!(x * x + y * y + z * z >= vec3d2.squaredDistanceTo(vec3d3) - 0.01)) {
                        flag = false;
                        break label34;
                     }
                  }

                  flag = true;
               }

               if (flag) {
                  double d3 = eyePos.distanceTo(vec3d);
                  if (d3 < d2) {
                     d2 = d3;
                     Vec3d vec3d5 = eyePos;
                     Vec3d vec3d6 = vec3d;
                     double d4 = vec3d6.x - vec3d5.x;
                     String marker = Rotation.getMarker();
                     double d5 = vec3d6.y - vec3d5.y;
                     double d6 = vec3d6.z - vec3d5.z;
                     String str = marker;
                     double d7 = Math.sqrt(d4 * d4 + d6 * d6);
                     float f = (float)Math.toDegrees(Math.atan2(d6, d4)) - 90.0F;
                     float f2 = (float)(-Math.toDegrees(Math.atan2(d5, d7)));
                     Rotation rotation2 = new Rotation(f, f2, vec3d6, vec3d5);
                     Rotation rotation3;
                     if (str != null) {
                        rotation3 = rotation2;
                     } else {
                        Configurable.setGlobalFlag(false);
                        rotation3 = rotation2;
                     }

                     rotation = rotation3;
                  }
               }
            }
         }

         return rotation;
      } else {
         return null;
      }
   }

   public static Rotation getRotationToEntityInRange(Entity entity, double d, double d2, float f, float f2) {
      if (client.player == null) {
         return null;
      } else {
         Vec3d eyePos = entity.getEyePos();
         Vec3d eyePos2 = client.player.getEyePos();
         long l = 83660468427462L;
         double d3 = eyePos.x;
         double d4 = client.player.getEyePos().y;
         double d5 = entity.getBoundingBox().minY;
         double d6 = entity.getBoundingBox().maxY;
         double d7 = d5;
         double d8 = d4;
         Double doubleValue = d3;
         Vec3d vec3d = eyePos2;
         RandomUtil.getString();
         double d9;
         if (d8 < d7) {
            d9 = d7;
         } else {
            d9 = Math.min(d8, d6);
         }

         Double doubleValue2 = d9;
         Rotation rotation = getRotationToPoint(83660468427462L, vec3d, new Vec3d(doubleValue, doubleValue2, eyePos.z), false);
         Rotation rotation2 = rotation;
         Entity cameraEntity = RaytraceUtil.client.cameraEntity;
         EntityHitResult entityHitResult;
         if (cameraEntity == null) {
            entityHitResult = null;
         } else {
            Vec3d eyePos3 = cameraEntity.getEyePos();
            float f3 = MathHelper.cos(-rotation2.yaw * (float) (Math.PI / 180.0));
            float f4 = MathHelper.sin(-rotation2.yaw * (float) (Math.PI / 180.0));
            Rotation.getMarker();
            float f5 = MathHelper.cos(rotation2.pitch * (float) (Math.PI / 180.0));
            float f6 = MathHelper.sin(rotation2.pitch * (float) (Math.PI / 180.0));
            Vec3d vec3d2 = new Vec3d((double)(f4 * f5), (double)(-f6), (double)(f3 * f5));
            Vec3d vec3d3 = eyePos3.add(vec3d2.x * d, vec3d2.y * d, vec3d2.z * d);
            Box box = cameraEntity.getBoundingBox().stretch(vec3d2.multiply(d)).expand(1.0, 1.0, 1.0);
            EntityHitResult entityHitResult2 = ProjectileUtil.raycast(cameraEntity, eyePos3, vec3d3, box, RaytraceUtil::isHittable, d * d);
            entityHitResult = entityHitResult2;
         }

         return entityHitResult != null && entityHitResult.getType() == Type.ENTITY ? rotation : getRotationToEntityInterpolated(entity, d, d2, f);
      }
   }

   public static Rotation getRotationBetweenPoints(Vec3d vec3d, Vec3d vec3d2) {
      double d = vec3d2.x - vec3d.x;
      double d2 = vec3d2.y - vec3d.y;
      double d3 = vec3d2.z - vec3d.z;
      double d4 = Math.sqrt(d * d + d3 * d3);
      float f = (float)(Math.toDegrees(Math.atan2(d3, d)) - 90.0);
      float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
      float f3 = f % 360.0F;
      if (f3 >= 180.0F) {
         f3 -= 360.0F;
      }

      if (f3 < -180.0F) {
         f3 += 360.0F;
      }

      f2 = MathHelper.clamp(f2, -90.0F, 90.0F);
      return new Rotation(f3, f2);
   }

   public RotationUtil() {
      Southside.INSTANCE.getEventBus().postArray(124473450299830L, this);
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase().equals(EventPhase.PRE) && currentRotation != null) {
         motionEvent.setYaw(currentRotation.getYaw());
         motionEvent.setPitch(currentRotation.getPitch());
      }
   }

   @Generated
   public static Rotation getCurrentRotation() {
      return currentRotation;
   }

   @EventTarget
   public void onEntityUpdateVelocityInvoke(EntityUpdateVelocityInvokeEvent entityUpdateVelocityInvokeEvent) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<StrafeFix> clazz = StrafeFix.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      boolean flag;
      if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
         flag = false;
      } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Strict) {
         flag = false;
      } else if (getCurrentRotation() != null) {
         flag = true;
      } else {
         flag = false;
      }

      if (!flag) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> clazz3 = StrafeFix.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         boolean flag2;
         if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).isEnabled()) {
            flag2 = false;
         } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Silent) {
            flag2 = false;
         } else if (getCurrentRotation() != null) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         if (!flag2) {
            return;
         }
      }

      entityUpdateVelocityInvokeEvent.setVelocityScale(currentRotation.getYaw());
   }

   public static boolean getRotationList(Vec3d vec3d, HitResult hitResult, Entity entity) {
      if (hitResult.getType() == Type.ENTITY && ((EntityHitResult)hitResult).getEntity() == entity) {
         Vec3d pos = hitResult.getPos();
         Entity entity2 = entity;
         Box boundingBox = entity2.getBoundingBox();
         long l = 103184237868315L;
         Box box = boundingBox;
         Box box2 = box;
         Vec3d vec3d2 = vec3d;
         boolean flag;
         if (vec3d2.x > box2.minX && vec3d2.x < box2.maxX && vec3d2.y > box2.minY && vec3d2.y < box2.maxY && vec3d2.z > box2.minZ && vec3d2.z < box2.maxZ) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag2;
         if (!flag && !(pos.distanceTo(vec3d) <= 3.0)) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         return flag2;
      } else {
         return false;
      }
   }

   public static HitResult getCrosshairHitResult(Vec2f vec2f) {
      double blockInteractionRange = client.player.getBlockInteractionRange();
      float f = 1.0F;
      boolean flag = false;
      Vec2f vec2f2 = vec2f;
      BlockHitResult blockHitResult = null;
      Entity cameraEntity = RaytraceUtil.client.getCameraEntity();
      if (cameraEntity != null && RaytraceUtil.client.world != null) {
         float x = vec2f2.getX();
         long l = 114059930184111L;
         float y = vec2f2.getY();
         float f2 = x;
         Vec3d vec3d = new Vec3d(RaytraceUtil.client.player.getX(), RaytraceUtil.client.player.getEyeY(), RaytraceUtil.client.player.getZ());
         Vec3d rotationVector = RaytraceUtil.getRotationVector(y, f2);
         Vec3d vec3d2 = vec3d.add(rotationVector.x * blockInteractionRange, rotationVector.y * blockInteractionRange, rotationVector.z * blockInteractionRange);
         ClientWorld clientWorld;
         Vec3d vec3d3;
         Vec3d vec3d4;
         ShapeType shapeType;
         FluidHandling fluidHandling;
         if (!flag) {
            ShapeType shapeType2 = ShapeType.OUTLINE;
            ClientWorld world = RaytraceUtil.client.world;
            fluidHandling = FluidHandling.NONE;
            shapeType = shapeType2;
            vec3d4 = vec3d2;
            vec3d3 = vec3d;
            clientWorld = world;
         } else {
            fluidHandling = FluidHandling.ANY;
            shapeType = ShapeType.OUTLINE;
            vec3d4 = vec3d2;
            vec3d3 = vec3d;
            clientWorld = RaytraceUtil.client.world;
         }

         ClientPlayerEntity player = RaytraceUtil.client.player;
         blockHitResult = clientWorld.raycast(new RaycastContext(vec3d3, vec3d4, shapeType, fluidHandling, player));
      }

      Object obj = blockHitResult;
      Vec3d cameraPosVec = client.player.getCameraPosVec(1.0F);
      boolean flag2 = false;
      if (blockInteractionRange > 3.0) {
         flag2 = true;
      }

      double d = blockInteractionRange * blockInteractionRange;
      if (blockHitResult != null) {
         d = blockHitResult.getPos().squaredDistanceTo(cameraPosVec);
      }

      Vec3d lookVector = getLookVector(vec2f.x, vec2f.y);
      Vec3d vec3d5 = cameraPosVec.add(lookVector.x * blockInteractionRange, lookVector.y * blockInteractionRange, lookVector.z * blockInteractionRange);
      Box box = client.player.getBoundingBox().stretch(lookVector.multiply(blockInteractionRange)).expand(1.0);
      EntityHitResult entityHitResult = ProjectileUtil.raycast(client.player, cameraPosVec, vec3d5, box, RotationUtil::isValidEntityTarget, d);
      if (entityHitResult != null) {
         Vec3d pos = entityHitResult.getPos();
         double d2 = cameraPosVec.squaredDistanceTo(pos);
         if (flag2 && d2 > 9.0) {
            obj = BlockHitResult.createMissed(pos, Direction.getFacing(lookVector.x, lookVector.y, lookVector.z), BlockPos.ofFloored(pos));
         } else if (d2 < d || blockHitResult == null) {
            obj = entityHitResult;
         }
      }

      return (HitResult)obj;
   }

   @Generated
   public static MoveFixMode getMoveFixMode() {
      return ddr$3;
   }

   public static Rotation getRotationTowardBlock(BlockPos blockPos, Direction direction, float f, float f2) {
      ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
      if (clientPlayerEntity == null) {
         return new Rotation(f, 80.5F);
      } else {
         Rotation rotation = new Rotation(f, f2);
         Rotation rotation2 = rotation;
         BlockPos blockPos2 = blockPos;
         Direction direction2 = direction;
         boolean flag = true;
         ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
         float yaw = rotation2.yaw;
         float pitch = rotation2.pitch;
         Predicate<BlockState> blockStates6 = BlockRaycastUtil::isReplaceableBlock;
         float f3 = pitch;
         float f4 = yaw;
         ClientPlayerEntity clientPlayerEntity2 = player;
         PlayerEntity playerEntity = clientPlayerEntity2;
         BlockPos blockPos3 = blockPos2;
         Direction direction3 = direction2;
         Predicate<BlockState> blockStates5 = blockStates6;
         BlockRaycastUtil.getAnchorMarker();
         boolean flag2;
         if (playerEntity != null && direction3 != null) {
            BlockHitResult blockStates4 = BlockRaycastUtil.raycast(f4, f3, blockStates5);
            if (blockStates4 != null
               && blockPos3.getX() == blockStates4.getBlockPos().getX()
               && blockPos3.getY() == blockStates4.getBlockPos().getY()
               && blockPos3.getZ() == blockStates4.getBlockPos().getZ()
               && (direction3 == blockStates4.getSide() || !flag)) {
               flag2 = true;
            } else {
               flag2 = false;
            }
         } else {
            flag2 = false;
         }

         if (flag2) {
            return rotation;
         } else {
            BlockState blockState = clientPlayerEntity.getWorld().getBlockState(blockPos);
            VoxelShape voxelShape = blockState.getOutlineShape(clientPlayerEntity.getWorld(), blockPos);
            if (voxelShape.isEmpty()) {
               voxelShape = VoxelShapes.fullCube();
            }

            List<Box> boxes = voxelShape.getBoundingBoxes();
            Rotation rotation3 = null;
            Rotation rotation4 = null;
            double d = Double.MAX_VALUE;
            Vec3d eyePos = BlockRaycastUtil.eyePos;

            for (Box box : boxes) {
               Box box2 = box.offset(blockPos);
               Vec3d vec3d = null;
               ArrayList<Vec3d> vec3ds = new ArrayList<>();
               List<Vec3d> vec3ds2 = getAimPointsOnBox(box2, direction, eyePos, f);
               double d2 = Double.MAX_VALUE;

               for (Vec3d vec3dIterator2 : vec3ds2) {
                  Vec3d vec3d2 = eyePos;
                  Vec3d vec3d3 = vec3dIterator2;
                  Vec3d vec3d4 = vec3d3.subtract(vec3d2);
                  double d3 = MathHelper.hypot(vec3d4.x, vec3d4.z);
                  float f5 = (float)(MathHelper.atan2(vec3d4.z, vec3d4.x) * (180.0 / Math.PI)) - 90.0F;
                  float f6 = (float)(-(MathHelper.atan2(vec3d4.y, d3) * (180.0 / Math.PI)));
                  Rotation rotation5 = new Rotation(f5, f6);
                  if (Math.abs(rotation5.pitch) > 89.9F) {
                     rotation5.yaw = f;
                  }

                  rotation2 = rotation5;
                  blockPos2 = blockPos;
                  direction2 = direction;
                  flag = true;
                  player = BlockRaycastUtil.minecraftClient.player;
                  yaw = rotation2.yaw;
                  pitch = rotation2.pitch;
                  Predicate<BlockState> blockStates = BlockRaycastUtil::isReplaceableBlock;
                  float f7 = pitch;
                  float f8 = yaw;
                  ClientPlayerEntity clientPlayerEntity3 = player;
                  playerEntity = clientPlayerEntity3;
                  blockPos3 = blockPos2;
                  direction3 = direction2;
                  blockStates5 = blockStates;
                  BlockRaycastUtil.getAnchorMarker();
                  boolean flag3;
                  if (playerEntity != null && direction3 != null) {
                     BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f8, f7, blockStates5);
                     if (blockHitResult != null
                        && blockPos3.getX() == blockHitResult.getBlockPos().getX()
                        && blockPos3.getY() == blockHitResult.getBlockPos().getY()
                        && blockPos3.getZ() == blockHitResult.getBlockPos().getZ()
                        && (direction3 == blockHitResult.getSide() || !flag)) {
                        flag3 = true;
                     } else {
                        flag3 = false;
                     }
                  } else {
                     flag3 = false;
                  }

                  if (flag3) {
                     double d4 = (double)(rotation5.yaw - f);
                     double d5 = Math.abs(((d4 + 180.0) % 360.0 + 360.0) % 360.0 - 180.0);
                     if (d5 < d2) {
                        d2 = d5;
                        rotation3 = rotation5;
                        vec3d = vec3dIterator2;
                     }
                  }
               }

               if (vec3d != null) {
                  vec3ds.add(vec3d);
               }

               Vec3d vec3d5 = computeClickPointOnBox(box2, direction, eyePos, f, (double)RandomUtil.randomOffset(0.05F, 0.1F));
               Vec3d vec3d6 = eyePos;
               Vec3d vec3d7 = vec3d5;
               Vec3d vec3d8 = vec3d7.subtract(vec3d6);
               double d6 = MathHelper.hypot(vec3d8.x, vec3d8.z);
               float f9 = (float)(MathHelper.atan2(vec3d8.z, vec3d8.x) * (180.0 / Math.PI)) - 90.0F;
               float f10 = (float)(-(MathHelper.atan2(vec3d8.y, d6) * (180.0 / Math.PI)));
               rotation4 = new Rotation(f9, f10);
               Vec3d vec3d9 = vec3d5;
               BlockPos blockPos4 = blockPos;
               Direction direction4 = direction;
               Vec3d vec3d10 = eyePos;
               Vec3d vec3d11 = vec3d10;
               Vec3d vec3d12 = vec3d9;
               Vec3d vec3d13 = vec3d12.subtract(vec3d11);
               double d7 = MathHelper.hypot(vec3d13.x, vec3d13.z);
               float f11 = (float)(MathHelper.atan2(vec3d13.z, vec3d13.x) * (180.0 / Math.PI)) - 90.0F;
               float f12 = (float)(-(MathHelper.atan2(vec3d13.y, d7) * (180.0 / Math.PI)));
               Rotation rotation6 = new Rotation(f11, f12);
               Rotation rotation7 = rotation6;
               BlockPos blockPos5 = blockPos4;
               Direction direction5 = direction4;
               boolean flag4 = true;
               player = BlockRaycastUtil.minecraftClient.player;
               yaw = rotation7.yaw;
               pitch = rotation7.pitch;
               Predicate<BlockState> blockStates3 = BlockRaycastUtil::isReplaceableBlock;
               float f13 = pitch;
               float f14 = yaw;
               ClientPlayerEntity clientPlayerEntity4 = player;
               PlayerEntity playerEntity2 = clientPlayerEntity4;
               BlockPos blockPos6 = blockPos5;
               Direction direction6 = direction5;
               Predicate<BlockState> blockStates4 = blockStates3;
               boolean flag5;
               if (playerEntity2 != null && direction6 != null) {
                  BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(f14, f13, blockStates4);
                  if (blockHitResult2 != null
                     && blockPos6.getX() == blockHitResult2.getBlockPos().getX()
                     && blockPos6.getY() == blockHitResult2.getBlockPos().getY()
                     && blockPos6.getZ() == blockHitResult2.getBlockPos().getZ()
                     && (direction6 == blockHitResult2.getSide() || !flag4)) {
                     flag5 = true;
                  } else {
                     flag5 = false;
                  }
               } else {
                  flag5 = false;
               }

               if (flag5) {
                  vec3ds.add(vec3d5);
               }

               if (!vec3ds.isEmpty()) {
                  for (Vec3d vec3d14 : vec3ds) {
                     Vec3d vec3d15 = eyePos;
                     Vec3d vec3d16 = vec3d14;
                     Vec3d vec3d17 = vec3d16.subtract(vec3d15);
                     d6 = MathHelper.hypot(vec3d17.x, vec3d17.z);
                     float f15 = (float)(MathHelper.atan2(vec3d17.z, vec3d17.x) * (180.0 / Math.PI)) - 90.0F;
                     f10 = (float)(-(MathHelper.atan2(vec3d17.y, d6) * (180.0 / Math.PI)));
                     Rotation rotation8 = new Rotation(f15, f10);
                     if (Math.abs(rotation8.pitch) > 89.9F) {
                        rotation8.yaw = f;
                     }

                     double d8 = (double)(rotation8.yaw - f);
                     double d9 = Math.abs(((d8 + 180.0) % 360.0 + 360.0) % 360.0 - 180.0);
                     if (d9 < d) {
                        d = d9;
                        rotation3 = rotation8;
                     }
                  }
               }
            }

            return rotation3 != null ? rotation3 : rotation4;
         }
      }
   }

   public static void setRotation(Rotation rotation, MoveFixMode moveFixMode) {
      currentRotation = rotation;
      ddr$3 = moveFixMode;
   }

   public static void applyPitchToBlendArgs(Args args) {
      if (currentRotation != null && previousRotation != null) {
         args.set(1, previousRotation.pitch);
         args.set(2, currentRotation.pitch);
      }
   }

   @Generated
   public static Rotation getServerRotation() {
      return serverRotation;
   }

   static {
      String[] strs = new String[5];
   }

   public static Rotation getRotationToPointLeading(Vec3d vec3d, float f) {
      Vec3d vec3d2 = new Vec3d(client.player.getX(), client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose()), client.player.getZ())
         .add(client.player.getVelocity().multiply((double)f));
      Vec3d vec3d3 = vec3d.subtract(vec3d2);
      double d = vec3d3.x;
      double d2 = vec3d3.z;
      double d3 = Math.sqrt(d * d + d2 * d2);
      float f2 = (float)Math.toDegrees(Math.atan2(d2, d)) - 90.0F;
      float f3 = (float)(-Math.toDegrees(Math.atan2(vec3d3.y, d3)));
      return new Rotation(f2, f3);
   }

   public static Rotation getRotationToFaceCenter(Vec3d vec3d, Direction direction) {
      double d = vec3d.x + 0.5;
      double d2 = vec3d.y + 0.5;
      double d3 = vec3d.z + 0.5;
      Vec3i vector = direction.getVector();
      d += (double)vector.getX() * 0.5;
      d2 += (double)vector.getY() * 0.5;
      d3 += (double)vector.getZ() * 0.5;
      Vec3d vec3d2 = new Vec3d(d, d2, d3);
      Vec3d vec3d3 = vec3d2;
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      ClientPlayerEntity player = minecraftClient.player;
      Rotation rotation;
      if (player == null) {
         rotation = new Rotation(0.0F, 0.0F);
      } else {
         Vec3d vec3d4 = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
         Vec3d vec3d5 = vec3d4;
         Vec3d vec3d6 = vec3d3;
         Vec3d vec3d7 = vec3d6.subtract(vec3d5);
         double d4 = MathHelper.hypot(vec3d7.x, vec3d7.z);
         float f = (float)(MathHelper.atan2(vec3d7.z, vec3d7.x) * (180.0 / Math.PI)) - 90.0F;
         float f2 = (float)(-(MathHelper.atan2(vec3d7.y, d4) * (180.0 / Math.PI)));
         rotation = new Rotation(f, f2);
      }

      return rotation;
   }

   public static double getDistanceToEntity(Entity entity) {
      Box boundingBox = entity.getBoundingBox();
      if (entity instanceof EndCrystalEntity) {
         Vec3d pos = entity.getPos();
         boundingBox = new Box(pos.x - 1.0, pos.y, pos.z - 1.0, pos.x + 1.0, pos.y + 2.0, pos.z + 1.0);
      }

      boundingBox = boundingBox.expand(0.03);
      double d = 3.0;
      double d2 = d + 3.0;
      double d3 = Double.MAX_VALUE;
      Vec3d pos2 = entity.getPos();
      Vec3d vec3d = pos2;
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      ClientPlayerEntity player = minecraftClient.player;
      Rotation rotation;
      if (player == null) {
         rotation = new Rotation(0.0F, 0.0F);
      } else {
         Vec3d vec3d2 = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
         Vec3d vec3d3 = vec3d2;
         Vec3d vec3d4 = vec3d;
         Vec3d vec3d5 = vec3d4.subtract(vec3d3);
         double d4 = MathHelper.hypot(vec3d5.x, vec3d5.z);
         float f = (float)(MathHelper.atan2(vec3d5.z, vec3d5.x) * (180.0 / Math.PI)) - 90.0F;
         float f2 = (float)(-(MathHelper.atan2(vec3d5.y, d4) * (180.0 / Math.PI)));
         rotation = new Rotation(f, f2);
      }

      float yaw = rotation.yaw;
      Vec3d pos3 = entity.getPos();
      Float floatValue = yaw;
      vec3d = pos3;
      minecraftClient = MinecraftClient.getInstance();
      player = minecraftClient.player;
      Rotation rotation2;
      if (player == null) {
         rotation2 = new Rotation(0.0F, 0.0F);
      } else {
         Vec3d vec3d6 = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
         Vec3d vec3d7 = vec3d6;
         Vec3d vec3d8 = vec3d;
         Vec3d vec3d9 = vec3d8.subtract(vec3d7);
         double d5 = MathHelper.hypot(vec3d9.x, vec3d9.z);
         float f3 = (float)(MathHelper.atan2(vec3d9.z, vec3d9.x) * (180.0 / Math.PI)) - 90.0F;
         float f4 = (float)(-(MathHelper.atan2(vec3d9.y, d5) * (180.0 / Math.PI)));
         rotation2 = new Rotation(f3, f4);
      }

      yaw = floatValue;
      float pitch = rotation2.pitch;
      float f5 = yaw;
      double d6 = Math.toRadians((double)(-f5));
      double d7 = Math.toRadians((double)(-pitch));
      double d8 = Math.cos(d7) * Math.sin(d6);
      double d9 = Math.sin(d7);
      double d10 = Math.cos(d7) * Math.cos(d6);

      for (Vec3d vec3d10 : List.of(new Vec3d(d8, d9, d10))) {
         Iterator<Float> floatIterator = List.of(client.player.getEyeHeight(client.player.getPose())).iterator();

         while (floatIterator.hasNext()) {
            double d11 = (double)floatIterator.next().floatValue();
            Vec3d vec3d11 = new Vec3d(client.player.getX(), client.player.getY() + d11, client.player.getZ());
            Vec3d vec3d12 = vec3d11.add(vec3d10.multiply(d2));
            if (boundingBox.contains(vec3d11)) {
               return 0.0;
            }

            Optional optional = boundingBox.raycast(vec3d11, vec3d12);
            if (optional.isPresent()) {
               double d12 = vec3d11.distanceTo((Vec3d)optional.get());
               if (d12 < d3) {
                  d3 = d12;
               }
            }
         }
      }

      return d3;
   }

   public static Rotation getRotationToEntityInterpolated(Entity entity, double d, double d2, float f) {
      Box boundingBox = entity.getBoundingBox();
      if (f != 0.0F) {
         boundingBox = boundingBox.offset(
            (entity.getX() - entity.lastRenderX) * (double)f, (entity.getY() - entity.lastRenderY) * (double)f, (entity.getZ() - entity.lastRenderZ) * (double)f
         );
      }

      Vec3d vec3d = null;
      if (client.player != null) {
         vec3d = client.player.getEyePos();
      }

      Vec3d vec3d2 = null;
      if (vec3d != null) {
         double maxX = boundingBox.maxX;
         double minX = boundingBox.minX;
         double d3 = vec3d.x;
         RandomUtil.getString();
         double d4;
         if (d3 < minX) {
            d4 = minX;
         } else {
            d4 = Math.min(d3, maxX);
         }

         Double doubleValue = d4;
         double d5 = doubleValue;
         double maxY = boundingBox.maxY;
         double minY = boundingBox.minY;
         double d6 = vec3d.y;
         Double doubleValue2 = d5;
         RandomUtil.getString();
         double d7;
         if (d6 < minY) {
            d7 = minY;
         } else {
            d7 = Math.min(d6, maxY);
         }

         Double doubleValue3 = d7;
         d5 = doubleValue2;
         double d8 = doubleValue3;
         double maxZ = boundingBox.maxZ;
         double minZ = boundingBox.minZ;
         double d9 = vec3d.z;
         Double doubleValue4 = d8;
         Double doubleValue5 = d5;
         RandomUtil.getString();
         double d10;
         if (d9 < minZ) {
            d10 = minZ;
         } else {
            d10 = Math.min(d9, maxZ);
         }

         Double doubleValue6 = d10;
         vec3d2 = new Vec3d(doubleValue5, doubleValue4, doubleValue6);
      }

      Rotation rotation = null;
      if (vec3d2 != null) {
         Vec3d eyePos = client.player.getEyePos();
         rotation = getRotationToPoint(83660468427462L, eyePos, vec3d2, false);
      }

      if (vec3d2 != null && vec3d2.subtract(vec3d).lengthSquared() <= d2 * d2) {
         return rotation;
      } else {
         Rotation rotation2 = rotation;
         Entity cameraEntity = RaytraceUtil.client.cameraEntity;
         EntityHitResult entityHitResult;
         if (cameraEntity == null) {
            entityHitResult = null;
         } else {
            Vec3d eyePos2 = cameraEntity.getEyePos();
            float f2 = MathHelper.cos(-rotation2.yaw * (float) (Math.PI / 180.0));
            float f3 = MathHelper.sin(-rotation2.yaw * (float) (Math.PI / 180.0));
            Rotation.getMarker();
            float f4 = MathHelper.cos(rotation2.pitch * (float) (Math.PI / 180.0));
            float f5 = MathHelper.sin(rotation2.pitch * (float) (Math.PI / 180.0));
            Vec3d vec3d3 = new Vec3d((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
            Vec3d vec3d4 = eyePos2.add(vec3d3.x * d, vec3d3.y * d, vec3d3.z * d);
            Box box = cameraEntity.getBoundingBox().stretch(vec3d3.multiply(d)).expand(1.0, 1.0, 1.0);
            EntityHitResult entityHitResult2 = ProjectileUtil.raycast(cameraEntity, eyePos2, vec3d4, box, RaytraceUtil::isHittable, d * d);
            entityHitResult = entityHitResult2;
         }

         double d11 = Math.max(d2, d);
         return entityHitResult != null && entityHitResult.getEntity() == entity && entityHitResult.getPos().subtract(vec3d).lengthSquared() <= d11 * d11 ? rotation : null;
      }
   }

   public static float[] getRotationList(double d, double d2, double d3) {
      double x = d - client.player.getX();
      double d4 = d2 - client.player.getY() - (double)client.player.getEyeHeight(client.player.getPose());
      double z = d3 - client.player.getZ();
      double d5 = Math.sqrt(x * x + z * z);
      float f = (float)Math.toDegrees(-Math.atan2(x, z));
      float f2 = (float)Math.toDegrees(-Math.atan2(d4, d5));
      return new float[]{f, f2};
   }

   public static void applyYawToBlendArgs2(Args args) {
      if (currentRotation != null && previousRotation != null) {
         args.set(1, previousRotation.yaw);
         args.set(2, currentRotation.yaw);
      }
   }

   public static List<Vec3d> getAimPointsOnBox(Box box, Direction direction, Vec3d vec3d, float f) {
      ArrayList<Vec3d> vec3ds = new ArrayList<>();
      double d = (double)RandomUtil.randomOffset(0.1F, 0.15F);
      if (direction.getAxis() == Axis.Y) {
         double d2;
         if (direction == Direction.UP) {
            d2 = box.maxY;
         } else {
            d2 = box.minY;
         }

         double d3 = MathHelper.clamp(vec3d.x, box.minX + d, box.maxX - d);
         double d4 = MathHelper.clamp(vec3d.z, box.minZ + d, box.maxZ - d);
         vec3ds.add(new Vec3d(d3, d2, d4));
         double d5 = (box.minX + box.maxX) * 0.5;
         double d6 = (box.minZ + box.maxZ) * 0.5;
         vec3ds.add(new Vec3d(d5, d2, d6));
      } else {
         double d7;
         if (direction.getAxis() == Axis.X) {
            if (direction == Direction.EAST) {
               d7 = box.maxX;
            } else {
               d7 = box.minX;
            }
         } else {
            d7 = (box.minX + box.maxX) * 0.5;
         }

         double d8 = (box.minY + box.maxY) * 0.5;
         double d9;
         if (direction.getAxis() == Axis.Z) {
            if (direction == Direction.SOUTH) {
               d9 = box.maxZ;
            } else {
               d9 = box.minZ;
            }
         } else {
            d9 = (box.minZ + box.maxZ) * 0.5;
         }

         vec3ds.add(new Vec3d(d7, d8, d9));
         double d10 = Math.toRadians((double)f);
         double d11 = -Math.sin(d10);
         double d12 = Math.cos(d10);
         double d13 = d7;
         double d14 = d9;
         if (direction.getAxis() == Axis.Z) {
            double d15;
            if (direction == Direction.SOUTH) {
               d15 = box.maxZ;
            } else {
               d15 = box.minZ;
            }

            if (Math.abs(d12) > 1.0E-4) {
               double d16 = (d15 - vec3d.z) / d12;
               if (d16 > 0.0) {
                  double d17 = vec3d.x + d16 * d11;
                  d13 = MathHelper.clamp(d17, box.minX + d, box.maxX - d);
                  d14 = d15;
               }
            }
         } else if (direction.getAxis() == Axis.X) {
            double d18;
            if (direction == Direction.EAST) {
               d18 = box.maxX;
            } else {
               d18 = box.minX;
            }

            if (Math.abs(d11) > 1.0E-4) {
               double d19 = (d18 - vec3d.x) / d11;
               if (d19 > 0.0) {
                  double d20 = vec3d.z + d19 * d12;
                  d14 = MathHelper.clamp(d20, box.minZ + d, box.maxZ - d);
                  d13 = d18;
               }
            }
         }

         for (double d21 = box.minY + 0.1; d21 < box.maxY; d21 += 0.4) {
            vec3ds.add(new Vec3d(d13, d21, d14));
         }

         vec3ds.add(new Vec3d(d13, box.maxY - 0.1, d14));
         vec3ds.add(new Vec3d(d13, box.minY + 0.1, d14));
      }

      return vec3ds;
   }

   @Generated
   public static Rotation getPreviousRotation() {
      return previousRotation;
   }

   public static Vec3d getLookVector(float f, float f2) {
      float f3 = MathHelper.cos(-f * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f4 = MathHelper.sin(-f * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = -MathHelper.cos(-f2 * (float) (Math.PI / 180.0));
      float f6 = MathHelper.sin(-f2 * (float) (Math.PI / 180.0));
      return new Vec3d((double)(f4 * f5), (double)f6, (double)(f3 * f5));
   }

   public static Vec3d getBoxFaceCenter(Box box, Direction direction) {
      double d = (box.minX + box.maxX) * 0.5;
      double d2 = (box.minY + box.maxY) * 0.5;
      double d3 = (box.minZ + box.maxZ) * 0.5;
      switch (direction) {
         case EAST:
            d = box.maxX;
            break;
         case WEST:
            d = box.minX;
            break;
         case UP:
            d2 = box.maxY;
            break;
         case DOWN:
            d2 = box.minY;
            break;
         case SOUTH:
            d3 = box.maxZ;
            break;
         case NORTH:
            d3 = box.minZ;
      }

      return new Vec3d(d, d2, d3);
   }

   public static record WeightedBox(Box box, double weight) {
   }
}
