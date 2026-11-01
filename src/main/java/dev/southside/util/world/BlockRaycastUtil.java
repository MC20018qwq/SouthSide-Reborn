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

   public static boolean isLookingAtBlock(Rotation rotation, BlockPos targetPos, Direction targetFace, boolean requireFace, Predicate ignoredStates) {
      float pitch = rotation.pitch;
      float yaw = rotation.yaw;
      ClientPlayerEntity player = minecraftClient.player;
      PlayerEntity viewEntity = player;
      boolean matchesTarget;
      if (viewEntity != null && targetFace != null) {
         BlockHitResult hit = raycast(yaw, pitch, ignoredStates);
         if (hit != null
            && targetPos.getX() == hit.getBlockPos().getX()
            && targetPos.getY() == hit.getBlockPos().getY()
            && targetPos.getZ() == hit.getBlockPos().getZ()
            && (targetFace == hit.getSide() || !requireFace)) {
            matchesTarget = true;
         } else {
            matchesTarget = false;
         }
      } else {
         matchesTarget = false;
      }

      return matchesTarget;
   }

   public static double rayIntersectsBox(Vec3d origin, Vec3d direction, Box bounds) {
      double entryParameter = 0.0;
      double exitParameter = Double.POSITIVE_INFINITY;
      double[] xSlab = BlockRaycastUtil.RayBoxScratch.slabResult;
      double maxX = bounds.maxX;
      double minX = bounds.minX;
      double directionX = direction.x;
      double originX = origin.x;
      double[] workingSlab = xSlab;
      boolean intersectsXSlab;
      if (Math.abs(directionX) < 1.0E-12) {
         if (!(originX < minX) && !(originX > maxX)) {
            workingSlab[0] = Double.NEGATIVE_INFINITY;
            workingSlab[1] = Double.POSITIVE_INFINITY;
            intersectsXSlab = true;
         } else {
            intersectsXSlab = false;
         }
      } else {
         double inverseDirectionX = 1.0 / directionX;
         double nearX = (minX - originX) * inverseDirectionX;
         double farX = (maxX - originX) * inverseDirectionX;
         if (nearX > farX) {
            double swapX = nearX;
            nearX = farX;
            farX = swapX;
         }

         workingSlab[0] = nearX;
         workingSlab[1] = farX;
         intersectsXSlab = true;
      }

      if (!intersectsXSlab) {
         return Double.POSITIVE_INFINITY;
      } else {
         entryParameter = Math.max(entryParameter, BlockRaycastUtil.RayBoxScratch.slabResult[0]);
         exitParameter = Math.min(exitParameter, BlockRaycastUtil.RayBoxScratch.slabResult[1]);
         if (exitParameter < entryParameter) {
            return Double.POSITIVE_INFINITY;
         } else {
            double[] ySlab = BlockRaycastUtil.RayBoxScratch.slabResult;
            double maxY = bounds.maxY;
            double minY = bounds.minY;
            double directionY = direction.y;
            double originY = origin.y;
            workingSlab = ySlab;
            boolean intersectsYSlab;
            if (Math.abs(directionY) < 1.0E-12) {
               if (!(originY < minY) && !(originY > maxY)) {
                  workingSlab[0] = Double.NEGATIVE_INFINITY;
                  workingSlab[1] = Double.POSITIVE_INFINITY;
                  intersectsYSlab = true;
               } else {
                  intersectsYSlab = false;
               }
            } else {
               double inverseDirectionY = 1.0 / directionY;
               double nearY = (minY - originY) * inverseDirectionY;
               double farY = (maxY - originY) * inverseDirectionY;
               if (nearY > farY) {
                  double swapY = nearY;
                  nearY = farY;
                  farY = swapY;
               }

               workingSlab[0] = nearY;
               workingSlab[1] = farY;
               intersectsYSlab = true;
            }

            if (!intersectsYSlab) {
               return Double.POSITIVE_INFINITY;
            } else {
               entryParameter = Math.max(entryParameter, BlockRaycastUtil.RayBoxScratch.slabResult[0]);
               exitParameter = Math.min(exitParameter, BlockRaycastUtil.RayBoxScratch.slabResult[1]);
               if (exitParameter < entryParameter) {
                  return Double.POSITIVE_INFINITY;
               } else {
                  double[] zSlab = BlockRaycastUtil.RayBoxScratch.slabResult;
                  double maxZ = bounds.maxZ;
                  double minZ = bounds.minZ;
                  double directionZ = direction.z;
                  double originZ = origin.z;
                  workingSlab = zSlab;
                  boolean intersectsZSlab;
                  if (Math.abs(directionZ) < 1.0E-12) {
                     if (!(originZ < minZ) && !(originZ > maxZ)) {
                        workingSlab[0] = Double.NEGATIVE_INFINITY;
                        workingSlab[1] = Double.POSITIVE_INFINITY;
                        intersectsZSlab = true;
                     } else {
                        intersectsZSlab = false;
                     }
                  } else {
                     double inverseDirectionZ = 1.0 / directionZ;
                     double nearZ = (minZ - originZ) * inverseDirectionZ;
                     double farZ = (maxZ - originZ) * inverseDirectionZ;
                     if (nearZ > farZ) {
                        double swapZ = nearZ;
                        nearZ = farZ;
                        farZ = swapZ;
                     }

                     workingSlab[0] = nearZ;
                     workingSlab[1] = farZ;
                     intersectsZSlab = true;
                  }

                  if (!intersectsZSlab) {
                     return Double.POSITIVE_INFINITY;
                  } else {
                     entryParameter = Math.max(entryParameter, BlockRaycastUtil.RayBoxScratch.slabResult[0]);
                     exitParameter = Math.min(exitParameter, BlockRaycastUtil.RayBoxScratch.slabResult[1]);
                     return exitParameter < entryParameter ? Double.POSITIVE_INFINITY : entryParameter;
                  }
               }
            }
         }
      }
   }

   public static BlockHitResult raycast(float yaw, float pitch, Predicate<BlockState> ignoredStates) {
      MinecraftClient clientSnapshot = MinecraftClient.getInstance();
      double blockInteractionRange = clientSnapshot.player.getBlockInteractionRange();
      if (yaw == 0.0F && pitch == 0.0F) {
         return null;
      } else {
         Vec3d origin = eyePos;
         Vec3d direction = Vec3d.fromPolar(pitch, yaw);
         Vec3d end = origin.add(direction.multiply(blockInteractionRange));
         if (direction.x == 0.0) {
            direction = new Vec3d(1.0E-7, direction.y, direction.z);
         }

         if (direction.y == 0.0) {
            direction = new Vec3d(direction.x, 1.0E-7, direction.z);
         }

         if (direction.z == 0.0) {
            direction = new Vec3d(direction.x, direction.y, 1.0E-7);
         }

         BlockPos currentPos = BlockPos.ofFloored(origin);
         int stepX = (int)Math.signum(direction.x);
         int stepY = (int)Math.signum(direction.y);
         int stepZ = (int)Math.signum(direction.z);
         double boundaryX = stepX > 0 ? (double)(currentPos.getX() + 1) : (double)currentPos.getX();

         double boundaryY = stepY > 0 ? (double)(currentPos.getY() + 1) : (double)currentPos.getY();

         double boundaryZ = stepZ > 0 ? (double)(currentPos.getZ() + 1) : (double)currentPos.getZ();

         double nextBoundaryDistanceX = (boundaryX - origin.x) / direction.x;
         double nextBoundaryDistanceY = (boundaryY - origin.y) / direction.y;
         double nextBoundaryDistanceZ = (boundaryZ - origin.z) / direction.z;
         double stepDistanceX = (double)stepX / direction.x;
         double stepDistanceY = (double)stepY / direction.y;
         double stepDistanceZ = (double)stepZ / direction.z;
         World world = minecraftClient.player.getWorld();

         while (origin.distanceTo(currentPos.toCenterPos()) <= blockInteractionRange) {
            if (!world.isAir(currentPos)) {
               BlockState blockState = world.getBlockState(currentPos);
               if (!ignoredStates.test(blockState)) {
                  FluidState fluidState = world.getFluidState(currentPos);
                  VoxelShape collisionShape = fluidState != null && fluidState.isStill() && fluidState.getFluid() == Fluids.WATER ? VoxelShapes.fullCube() : blockState.getCollisionShape(world, currentPos, ShapeContext.of(clientSnapshot.player));

                  if (!collisionShape.isEmpty()) {
                     for (Box localBounds : collisionShape.getBoundingBoxes()) {
                        Box worldBounds = localBounds.offset(currentPos);
                        Optional intersection = worldBounds.raycast(origin, end);
                        if (intersection.isPresent()) {
                           Vec3d hitPoint = (Vec3d)intersection.get();
                           Direction face;
                           if (Math.abs(hitPoint.x - worldBounds.minX) <= 1.0E-7) {
                              face = Direction.WEST;
                           } else if (Math.abs(hitPoint.x - worldBounds.maxX) <= 1.0E-7) {
                              face = Direction.EAST;
                           } else if (Math.abs(hitPoint.y - worldBounds.minY) <= 1.0E-7) {
                              face = Direction.DOWN;
                           } else if (Math.abs(hitPoint.y - worldBounds.maxY) <= 1.0E-7) {
                              face = Direction.UP;
                           } else if (Math.abs(hitPoint.z - worldBounds.minZ) <= 1.0E-7) {
                              face = Direction.NORTH;
                           } else if (Math.abs(hitPoint.z - worldBounds.maxZ) <= 1.0E-7) {
                              face = Direction.SOUTH;
                           } else {
                              double westDistance = Math.abs(hitPoint.x - worldBounds.minX);
                              double eastDistance = Math.abs(hitPoint.x - worldBounds.maxX);
                              double downDistance = Math.abs(hitPoint.y - worldBounds.minY);
                              double upDistance = Math.abs(hitPoint.y - worldBounds.maxY);
                              double northDistance = Math.abs(hitPoint.z - worldBounds.minZ);
                              double southDistance = Math.abs(hitPoint.z - worldBounds.maxZ);
                              double closestFaceDistance = westDistance;
                              Direction closestFace = Direction.WEST;
                              if (eastDistance < westDistance) {
                                 closestFaceDistance = eastDistance;
                                 closestFace = Direction.EAST;
                              }

                              if (downDistance < closestFaceDistance) {
                                 closestFaceDistance = downDistance;
                                 closestFace = Direction.DOWN;
                              }

                              if (upDistance < closestFaceDistance) {
                                 closestFaceDistance = upDistance;
                                 closestFace = Direction.UP;
                              }

                              if (northDistance < closestFaceDistance) {
                                 closestFaceDistance = northDistance;
                                 closestFace = Direction.NORTH;
                              }

                              if (southDistance < closestFaceDistance) {
                                 closestFace = Direction.SOUTH;
                              }

                              face = closestFace;
                           }

                           boolean insideBlock = worldBounds.contains(origin);
                           return new BlockHitResult(hitPoint, face, currentPos, insideBlock);
                        }
                     }
                  }
               }
            }

            if (nextBoundaryDistanceX < nextBoundaryDistanceY) {
               if (nextBoundaryDistanceX < nextBoundaryDistanceZ) {
                  currentPos = currentPos.add(stepX, 0, 0);
                  nextBoundaryDistanceX += stepDistanceX;
               } else {
                  currentPos = currentPos.add(0, 0, stepZ);
                  nextBoundaryDistanceZ += stepDistanceZ;
               }
            } else if (nextBoundaryDistanceY < nextBoundaryDistanceZ) {
               currentPos = currentPos.add(0, stepY, 0);
               nextBoundaryDistanceY += stepDistanceY;
            } else {
               currentPos = currentPos.add(0, 0, stepZ);
               nextBoundaryDistanceZ += stepDistanceZ;
            }
         }

         return null;
      }
   }

   public static void setAnchorMarker(String marker) {
      anchorMarker = marker;
   }

   public static boolean isReplaceableBlock(BlockState blockState) {
      Block block = blockState.getBlock();
      return (block instanceof PlantBlock
         || block instanceof SnowBlock
         || block instanceof AirBlock
         || block instanceof ShortPlantBlock
         || block instanceof FluidBlock);
   }

   public static double getBoxHitDistance(float yaw, float pitch, Entity target) {
      Vec3d direction = Vec3d.fromPolar(pitch, yaw).normalize();
      Box bounds = target.getBoundingBox();
      return rayIntersectsBox(eyePos, direction, bounds);
   }

   public static boolean isBlockOutlineBlockingRay(World world, Vec3d origin, Vec3d direction, BlockPos position, double maxParameter, Entity shapeEntity) {
      BlockState blockState = world.getBlockState(position);
      if (blockState.isAir()) {
         return false;
      } else {
         BlockState queryState;
         World queryWorld;
         BlockPos queryPos;
         ShapeContext shapeContext;
         if (shapeEntity == null) {
            shapeContext = ShapeContext.absent();
            queryPos = position;
            queryWorld = world;
            queryState = blockState;
         } else {
            shapeContext = ShapeContext.of(shapeEntity);
            queryPos = position;
            queryWorld = world;
            queryState = blockState;
         }

         VoxelShape outlineShape = queryState.getOutlineShape(queryWorld, queryPos, shapeContext);
         if (outlineShape.isEmpty()) {
            return false;
         } else {
            for (Box localBounds : outlineShape.getBoundingBoxes()) {
               Box worldBounds = localBounds.offset(position);
               double entryParameter = rayIntersectsBox(origin, direction, worldBounds);
               if (Double.isFinite(entryParameter) && entryParameter >= 0.0 && entryParameter < maxParameter) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   @Nullable
   public static Direction getHitFace(Vec3d hitPoint, Box bounds) {
      if (Math.abs(hitPoint.x - bounds.minX) < 1.0E-7) {
         return Direction.WEST;
      } else if (Math.abs(hitPoint.x - bounds.maxX) < 1.0E-7) {
         return Direction.EAST;
      } else if (Math.abs(hitPoint.y - bounds.minY) < 1.0E-7) {
         return Direction.DOWN;
      } else if (Math.abs(hitPoint.y - bounds.maxY) < 1.0E-7) {
         return Direction.UP;
      } else if (Math.abs(hitPoint.z - bounds.minZ) < 1.0E-7) {
         return Direction.NORTH;
      } else {
         return Math.abs(hitPoint.z - bounds.maxZ) < 1.0E-7 ? Direction.SOUTH : null;
      }
   }

   public static final class RayBoxScratch {
      public static final double[] slabResult = new double[2];

      private RayBoxScratch() {
      }
   }
}
