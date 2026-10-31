package dev.southside.util.world;

import dev.southside.util.math.Rotation;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class BlockRaycastUtil {
   public static final double DOUBLE_VALUE = 1.0E-7;
   public static Vec3d eyePos = null;
   public static MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static String anchorMarker = "jjCjtb";

   public static String getAnchorMarker() {
      return anchorMarker;
   }

   public static boolean isLookingAtBlock(Rotation rotation, BlockPos blockPos, Direction direction, boolean flag, Predicate predicate) {
      float pitch = rotation.pitch;
      float yaw = rotation.yaw;
      ClientPlayerEntity player = minecraftClient.player;
      PlayerEntity playerEntity = player;
      BlockPos blockPos2 = blockPos;
      Direction direction2 = direction;
      Predicate predicate2 = predicate;
      boolean flag2;
      if (playerEntity != null && direction2 != null) {
         BlockHitResult blockHitResult = raycast(yaw, pitch, predicate2);
         if (blockHitResult != null
            && blockPos2.getX() == blockHitResult.getBlockPos().getX()
            && blockPos2.getY() == blockHitResult.getBlockPos().getY()
            && blockPos2.getZ() == blockHitResult.getBlockPos().getZ()
            && (direction2 == blockHitResult.getSide() || !flag)) {
            flag2 = true;
         } else {
            flag2 = false;
         }
      } else {
         flag2 = false;
      }

      return flag2;
   }

   public static double rayIntersectsBox(Vec3d vec3d, Vec3d vec3d2, Box box) {
      double d = 0.0;
      double d2 = Double.POSITIVE_INFINITY;
      long l = 126697435028328L;
      double[] slabResult = BlockRaycastUtil.RayBoxScratch.slabResult;
      double maxX = box.maxX;
      double minX = box.minX;
      double d3 = vec3d2.x;
      double d4 = vec3d.x;
      double[] ds = slabResult;
      boolean flag;
      if (Math.abs(d3) < 1.0E-12) {
         if (!(d4 < minX) && !(d4 > maxX)) {
            ds[0] = Double.NEGATIVE_INFINITY;
            ds[1] = Double.POSITIVE_INFINITY;
            flag = true;
         } else {
            flag = false;
         }
      } else {
         double d5 = 1.0 / d3;
         double d6 = (minX - d4) * d5;
         double d7 = (maxX - d4) * d5;
         if (d6 > d7) {
            double d8 = d6;
            d6 = d7;
            d7 = d8;
         }

         ds[0] = d6;
         ds[1] = d7;
         flag = true;
      }

      if (!flag) {
         return Double.POSITIVE_INFINITY;
      } else {
         d = Math.max(d, BlockRaycastUtil.RayBoxScratch.slabResult[0]);
         d2 = Math.min(d2, BlockRaycastUtil.RayBoxScratch.slabResult[1]);
         if (d2 < d) {
            return Double.POSITIVE_INFINITY;
         } else {
            l = 126697435028328L;
            double[] slabResult2 = BlockRaycastUtil.RayBoxScratch.slabResult;
            double maxY = box.maxY;
            double minY = box.minY;
            double d9 = vec3d2.y;
            double d10 = vec3d.y;
            ds = slabResult2;
            boolean flag2;
            if (Math.abs(d9) < 1.0E-12) {
               if (!(d10 < minY) && !(d10 > maxY)) {
                  ds[0] = Double.NEGATIVE_INFINITY;
                  ds[1] = Double.POSITIVE_INFINITY;
                  flag2 = true;
               } else {
                  flag2 = false;
               }
            } else {
               double d11 = 1.0 / d9;
               double d12 = (minY - d10) * d11;
               double d13 = (maxY - d10) * d11;
               if (d12 > d13) {
                  double d14 = d12;
                  d12 = d13;
                  d13 = d14;
               }

               ds[0] = d12;
               ds[1] = d13;
               flag2 = true;
            }

            if (!flag2) {
               return Double.POSITIVE_INFINITY;
            } else {
               d = Math.max(d, BlockRaycastUtil.RayBoxScratch.slabResult[0]);
               d2 = Math.min(d2, BlockRaycastUtil.RayBoxScratch.slabResult[1]);
               if (d2 < d) {
                  return Double.POSITIVE_INFINITY;
               } else {
                  l = 126697435028328L;
                  double[] slabResult3 = BlockRaycastUtil.RayBoxScratch.slabResult;
                  double maxZ = box.maxZ;
                  double minZ = box.minZ;
                  double d15 = vec3d2.z;
                  double d16 = vec3d.z;
                  ds = slabResult3;
                  boolean flag3;
                  if (Math.abs(d15) < 1.0E-12) {
                     if (!(d16 < minZ) && !(d16 > maxZ)) {
                        ds[0] = Double.NEGATIVE_INFINITY;
                        ds[1] = Double.POSITIVE_INFINITY;
                        flag3 = true;
                     } else {
                        flag3 = false;
                     }
                  } else {
                     double d17 = 1.0 / d15;
                     double d18 = (minZ - d16) * d17;
                     double d19 = (maxZ - d16) * d17;
                     if (d18 > d19) {
                        double d20 = d18;
                        d18 = d19;
                        d19 = d20;
                     }

                     ds[0] = d18;
                     ds[1] = d19;
                     flag3 = true;
                  }

                  if (!flag3) {
                     return Double.POSITIVE_INFINITY;
                  } else {
                     d = Math.max(d, BlockRaycastUtil.RayBoxScratch.slabResult[0]);
                     d2 = Math.min(d2, BlockRaycastUtil.RayBoxScratch.slabResult[1]);
                     return d2 < d ? Double.POSITIVE_INFINITY : d;
                  }
               }
            }
         }
      }
   }

   public static BlockHitResult raycast(float f, float f2, Predicate<BlockState> predicate) {
      MinecraftClient minecraftClient2 = MinecraftClient.getInstance();
      getAnchorMarker();
      double blockInteractionRange = minecraftClient2.player.getBlockInteractionRange();
      if (f == 0.0F && f2 == 0.0F) {
         return null;
      } else {
         Vec3d vec3d = eyePos;
         Vec3d vec3d2 = Vec3d.fromPolar(f2, f);
         Vec3d vec3d3 = vec3d.add(vec3d2.multiply(blockInteractionRange));
         if (vec3d2.x == 0.0) {
            vec3d2 = new Vec3d(1.0E-7, vec3d2.y, vec3d2.z);
         }

         if (vec3d2.y == 0.0) {
            vec3d2 = new Vec3d(vec3d2.x, 1.0E-7, vec3d2.z);
         }

         if (vec3d2.z == 0.0) {
            vec3d2 = new Vec3d(vec3d2.x, vec3d2.y, 1.0E-7);
         }

         BlockPos blockPos = BlockPos.ofFloored(vec3d);
         int n = (int)Math.signum(vec3d2.x);
         int n2 = (int)Math.signum(vec3d2.y);
         int n3 = (int)Math.signum(vec3d2.z);
         double d;
         if (n > 0) {
            d = (double)(blockPos.getX() + 1);
         } else {
            d = (double)blockPos.getX();
         }

         double d2;
         if (n2 > 0) {
            d2 = (double)(blockPos.getY() + 1);
         } else {
            d2 = (double)blockPos.getY();
         }

         double d3;
         if (n3 > 0) {
            d3 = (double)(blockPos.getZ() + 1);
         } else {
            d3 = (double)blockPos.getZ();
         }

         double d4 = (d - vec3d.x) / vec3d2.x;
         double d5 = (d2 - vec3d.y) / vec3d2.y;
         double d6 = (d3 - vec3d.z) / vec3d2.z;
         double d7 = (double)n / vec3d2.x;
         double d8 = (double)n2 / vec3d2.y;
         double d9 = (double)n3 / vec3d2.z;
         World world = minecraftClient.player.getWorld();

         while (vec3d.distanceTo(blockPos.toCenterPos()) <= blockInteractionRange) {
            if (!world.isAir(blockPos)) {
               BlockState blockState = world.getBlockState(blockPos);
               if (!predicate.test(blockState)) {
                  FluidState fluidState = world.getFluidState(blockPos);
                  VoxelShape voxelShape;
                  if (fluidState != null && fluidState.isStill() && fluidState.getFluid() == Fluids.WATER) {
                     voxelShape = VoxelShapes.fullCube();
                  } else {
                     voxelShape = blockState.getCollisionShape(world, blockPos, ShapeContext.of(minecraftClient2.player));
                  }

                  if (!voxelShape.isEmpty()) {
                     for (Box box : voxelShape.getBoundingBoxes()) {
                        Box box2 = box.offset(blockPos);
                        Optional optional = box2.raycast(vec3d, vec3d3);
                        if (optional.isPresent()) {
                           Vec3d vec3d4 = (Vec3d)optional.get();
                           Vec3d vec3d5 = vec3d4;
                           Box box3 = box2;
                           getAnchorMarker();
                           double d10 = 1.0E-7;
                           Direction direction;
                           if (Math.abs(vec3d5.x - box3.minX) <= 1.0E-7) {
                              direction = Direction.WEST;
                           } else if (Math.abs(vec3d5.x - box3.maxX) <= 1.0E-7) {
                              direction = Direction.EAST;
                           } else if (Math.abs(vec3d5.y - box3.minY) <= 1.0E-7) {
                              direction = Direction.DOWN;
                           } else if (Math.abs(vec3d5.y - box3.maxY) <= 1.0E-7) {
                              direction = Direction.UP;
                           } else if (Math.abs(vec3d5.z - box3.minZ) <= 1.0E-7) {
                              direction = Direction.NORTH;
                           } else if (Math.abs(vec3d5.z - box3.maxZ) <= 1.0E-7) {
                              direction = Direction.SOUTH;
                           } else {
                              double d11 = Math.abs(vec3d5.x - box3.minX);
                              double d12 = Math.abs(vec3d5.x - box3.maxX);
                              double d13 = Math.abs(vec3d5.y - box3.minY);
                              double d14 = Math.abs(vec3d5.y - box3.maxY);
                              double d15 = Math.abs(vec3d5.z - box3.minZ);
                              double d16 = Math.abs(vec3d5.z - box3.maxZ);
                              double d17 = d11;
                              Direction direction2 = Direction.WEST;
                              if (d12 < d11) {
                                 d17 = d12;
                                 direction2 = Direction.EAST;
                              }

                              if (d13 < d17) {
                                 d17 = d13;
                                 direction2 = Direction.DOWN;
                              }

                              if (d14 < d17) {
                                 d17 = d14;
                                 direction2 = Direction.UP;
                              }

                              if (d15 < d17) {
                                 d17 = d15;
                                 direction2 = Direction.NORTH;
                              }

                              if (d16 < d17) {
                                 direction2 = Direction.SOUTH;
                              }

                              direction = direction2;
                           }

                           boolean flag = box2.contains(vec3d);
                           return new BlockHitResult(vec3d4, direction, blockPos, flag);
                        }
                     }
                  }
               }
            }

            if (d4 < d5) {
               if (d4 < d6) {
                  blockPos = blockPos.add(n, 0, 0);
                  d4 += d7;
               } else {
                  blockPos = blockPos.add(0, 0, n3);
                  d6 += d9;
               }
            } else if (d5 < d6) {
               blockPos = blockPos.add(0, n2, 0);
               d5 += d8;
            } else {
               blockPos = blockPos.add(0, 0, n3);
               d6 += d9;
            }
         }

         return null;
      }
   }

   public static void setAnchorMarker(String str) {
      anchorMarker = str;
   }

   public static boolean isReplaceableBlock(BlockState blockState) {
      Block block = blockState.getBlock();
      boolean flag;
      if (!(block instanceof PlantBlock)
         && !(block instanceof SnowBlock)
         && !(block instanceof AirBlock)
         && !(block instanceof ShortPlantBlock)
         && !(block instanceof FluidBlock)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static double getBoxHitDistance(float f, float f2, Entity entity) {
      Vec3d vec3d = Vec3d.fromPolar(f2, f).normalize();
      Box boundingBox = entity.getBoundingBox();
      return rayIntersectsBox(eyePos, vec3d, boundingBox);
   }

   public static boolean canSeeBlock(World world, Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos, double d, Entity entity) {
      BlockState blockState = world.getBlockState(blockPos);
      if (blockState.isAir()) {
         return false;
      } else {
         BlockState blockState2;
         World world2;
         BlockPos blockPos2;
         ShapeContext shapeContext;
         if (entity == null) {
            shapeContext = ShapeContext.absent();
            blockPos2 = blockPos;
            world2 = world;
            blockState2 = blockState;
         } else {
            shapeContext = ShapeContext.of(entity);
            blockPos2 = blockPos;
            world2 = world;
            blockState2 = blockState;
         }

         VoxelShape outlineShape = blockState2.getOutlineShape(world2, blockPos2, shapeContext);
         if (outlineShape.isEmpty()) {
            return false;
         } else {
            for (Box box : outlineShape.getBoundingBoxes()) {
               Box box2 = box.offset(blockPos);
               double d2 = rayIntersectsBox(vec3d, vec3d2, box2);
               if (Double.isFinite(d2) && d2 >= 0.0 && d2 < d) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   @Nullable
   public static Direction getHitFace(Vec3d vec3d, Box box) {
      if (Math.abs(vec3d.x - box.minX) < 1.0E-7) {
         return Direction.WEST;
      } else if (Math.abs(vec3d.x - box.maxX) < 1.0E-7) {
         return Direction.EAST;
      } else if (Math.abs(vec3d.y - box.minY) < 1.0E-7) {
         return Direction.DOWN;
      } else if (Math.abs(vec3d.y - box.maxY) < 1.0E-7) {
         return Direction.UP;
      } else if (Math.abs(vec3d.z - box.minZ) < 1.0E-7) {
         return Direction.NORTH;
      } else {
         return Math.abs(vec3d.z - box.maxZ) < 1.0E-7 ? Direction.SOUTH : null;
      }
   }

   public static final class RayBoxScratch {
      public static final double[] slabResult = new double[2];

      private RayBoxScratch() {
      }
   }
}
