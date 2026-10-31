package dev.southside.util.path;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;

public class BlockPathFinder {
   public static final int[][] moveOffsets = new int[][]{
      {1, 0, 0},
      {-1, 0, 0},
      {0, 0, 1},
      {0, 0, -1},
      {1, 0, 1},
      {1, 0, -1},
      {-1, 0, 1},
      {-1, 0, -1},
      {0, 1, 0},
      {1, 1, 0},
      {-1, 1, 0},
      {0, 1, 1},
      {0, 1, -1},
      {1, 1, 1},
      {1, 1, -1},
      {-1, 1, 1},
      {-1, 1, -1},
      {0, -1, 0},
      {1, -1, 0},
      {-1, -1, 0},
      {0, -1, 1},
      {0, -1, -1},
      {1, -1, 1},
      {1, -1, -1},
      {-1, -1, 1},
      {-1, -1, -1}
   };
   public static final double diagonalCost = Math.sqrt(2.0);
   public static final double diagonal3dCost = Math.sqrt(3.0);
   public static final long[] LONG_VALUE_ARRAY = new long[]{
      3481594936799281548L,
      -2151381275872020433L,
      -9125334340741458903L,
      -4384565511246207441L,
      -4785259042194522591L,
      166300936792375744L,
      -2706923771285115168L,
      -5604551703534334175L,
      2020746744309659267L,
      -1964190732084211635L,
      4092174539195095832L,
      -3291234816109485588L,
      5278339934296376121L,
      6823190460174124396L,
      8249361242902004973L,
      -8975120318489877121L,
      4622647137563783467L,
      854222077662309939L,
      7992199121665961908L,
      1517294553937838376L,
      520508295178361953L,
      -6914281098437385196L,
      7261353624059897272L
   };
   public static final Integer[] INTEGER_ARRAY = new Integer[23];
   public static final Map<Object, Object[]> map = new HashMap<>(13);

   public static double distance(BlockPos blockPos, BlockPos blockPos2) {
      double d = (double)(blockPos.getX() - blockPos2.getX());
      double d2 = (double)(blockPos.getY() - blockPos2.getY());
      double d3 = (double)(blockPos.getZ() - blockPos2.getZ());
      return Math.sqrt(d * d + d2 * d2 + d3 * d3);
   }

   public static BlockPos findNearbySafePosition(
      World world, BlockPos blockPos, BlockPathFinder.PathfinderSettings pathfinderSettings, BlockPathFinder.ChunkLoadCache chunkLoadCache, int n
   ) {
      if (pathfinderSettings.requireLoadedChunks && !chunkLoadCache.isLoaded(new ChunkPos(blockPos)) && !pathfinderSettings.allowUnloadedChunks
         || !hasClearance(world, blockPos, pathfinderSettings)
         || !isSupported(world, blockPos)
         || pathfinderSettings.avoidHazards && isDangerousBlock(world, blockPos)) {
         int n2 = 1;

         while (n2 <= n) {
            BlockPos blockPos2 = blockPos.up(n2);
            ChunkPos chunkPos = new ChunkPos(blockPos2);
            if (pathfinderSettings.requireLoadedChunks && !chunkLoadCache.isLoaded(chunkPos) && !pathfinderSettings.allowUnloadedChunks
               || !hasClearance(world, blockPos2, pathfinderSettings)
               || !isSupported(world, blockPos2)
               || pathfinderSettings.avoidHazards && isDangerousBlock(world, blockPos2)) {
               BlockPos blockPos3 = blockPos.down(n2);
               ChunkPos chunkPos2 = new ChunkPos(blockPos3);
               if (pathfinderSettings.requireLoadedChunks && !chunkLoadCache.isLoaded(chunkPos2) && !pathfinderSettings.allowUnloadedChunks
                  || !hasClearance(world, blockPos3, pathfinderSettings)
                  || !isSupported(world, blockPos3)
                  || pathfinderSettings.avoidHazards && isDangerousBlock(world, blockPos3)) {
                  n2++;
                  continue;
               }

               return blockPos3;
            }

            return blockPos2;
         }

         return null;
      } else {
         return blockPos;
      }
   }

   public static boolean isDangerousBlock(World world, BlockPos blockPos) {
      BlockState blockState = world.getBlockState(blockPos);
      Fluid fluid = blockState.getFluidState().getFluid();
      if (fluid == Fluids.LAVA) {
         return true;
      } else if (blockState.isOf(Blocks.FIRE) || blockState.isOf(Blocks.SOUL_FIRE)) {
         return true;
      } else if (blockState.isOf(Blocks.CACTUS)) {
         return true;
      } else {
         return blockState.isOf(Blocks.SWEET_BERRY_BUSH) ? true : blockState.isOf(Blocks.MAGMA_BLOCK);
      }
   }

   public static boolean isDiagonalMoveValid(
      World world, BlockPos blockPos, int[] ns, BlockPathFinder.PathfinderSettings pathfinderSettings, BlockPathFinder.ChunkLoadCache chunkLoadCache
   ) {
      int n = ns[0];
      int n2 = ns[1];
      int n3 = ns[2];
      if (Math.abs(n) + Math.abs(n3) >= 2) {
         BlockPos blockPos2 = blockPos.add(n, 0, 0);
         BlockPos blockPos3 = blockPos.add(0, 0, n3);
         ChunkPos chunkPos = new ChunkPos(blockPos2);
         ChunkPos chunkPos2 = new ChunkPos(blockPos3);
         if (!pathfinderSettings.requireLoadedChunks || chunkLoadCache.isLoaded(chunkPos) && chunkLoadCache.isLoaded(chunkPos2)) {
            if (!hasClearance(world, blockPos2, pathfinderSettings) || !hasClearance(world, blockPos3, pathfinderSettings)) {
               return false;
            }

            if (n2 == 0 && !isSupported(world, blockPos2) && !isSupported(world, blockPos3)) {
               return false;
            }
         } else if (!pathfinderSettings.allowUnloadedChunks) {
            return false;
         }
      }

      if (Math.abs(n) + Math.abs(n2) + Math.abs(n3) >= 3) {
         BlockPos blockPos4 = blockPos.add(n, n2, 0);
         BlockPos blockPos5 = blockPos.add(0, n2, n3);
         BlockPos blockPos6 = blockPos.add(n, 0, n3);
         if (pathfinderSettings.requireLoadedChunks
            && (!chunkLoadCache.isLoaded(new ChunkPos(blockPos4)) || !chunkLoadCache.isLoaded(new ChunkPos(blockPos5)) || !chunkLoadCache.isLoaded(new ChunkPos(blockPos6)))
            && !pathfinderSettings.allowUnloadedChunks) {
            return false;
         }

         if (!hasClearance(world, blockPos4, pathfinderSettings) || !hasClearance(world, blockPos5, pathfinderSettings) || !hasClearance(world, blockPos6, pathfinderSettings)) {
            return false;
         }
      }

      return true;
   }

   public static BlockPathFinder.PathMovementType classifyMove(
      World world, BlockPos blockPos, BlockPos blockPos2, BlockPathFinder.PathfinderSettings pathfinderSettings, BlockPathFinder.ChunkLoadCache chunkLoadCache
   ) {
      ChunkPos chunkPos = new ChunkPos(blockPos2);
      if (!chunkLoadCache.isLoaded(chunkPos) && !pathfinderSettings.allowUnloadedChunks) {
         return BlockPathFinder.PathMovementType.INVALID;
      } else {
         boolean flag;
         if (!chunkLoadCache.isLoaded(chunkPos)) {
            flag = true;
         } else {
            flag = false;
         }

         int y = blockPos2.getY() - blockPos.getY();
         if (!flag) {
            if (!hasClearance(world, blockPos2, pathfinderSettings)) {
               return BlockPathFinder.PathMovementType.INVALID;
            }

            if (pathfinderSettings.avoidHazards && isDangerousBlock(world, blockPos2)) {
               return BlockPathFinder.PathMovementType.INVALID;
            }
         }

         BlockState blockState;
         if (flag) {
            blockState = Blocks.AIR.getDefaultState();
         } else {
            blockState = world.getBlockState(blockPos2);
         }

         boolean flag2;
         if (!blockState.getFluidState().isIn(FluidTags.WATER) && !blockState.getFluidState().isStill()) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         boolean flag3;
         if (pathfinderSettings.allowLadder && !flag && isClimbable(world, blockPos2)) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         if (flag2) {
            if (!pathfinderSettings.allowSwim) {
               return BlockPathFinder.PathMovementType.INVALID;
            } else {
               if (!flag) {
                  int waterDepth = getWaterDepth(world, blockPos2, pathfinderSettings.maxSwimDepth + 1);
                  if (waterDepth > pathfinderSettings.maxSwimDepth) {
                     return BlockPathFinder.PathMovementType.INVALID;
                  }
               }

               return BlockPathFinder.PathMovementType.SWIM;
            }
         } else {
            boolean flag4;
            if (flag) {
               flag4 = true;
            } else {
               flag4 = isSupported(world, blockPos2);
            }

            if (!flag4 && !flag3) {
               return BlockPathFinder.PathMovementType.INVALID;
            } else if (y > 0) {
               if (y > pathfinderSettings.maxJumpHeight) {
                  return flag3 ? BlockPathFinder.PathMovementType.LADDER : BlockPathFinder.PathMovementType.INVALID;
               } else {
                  return !flag && !hasClearance(world, blockPos2, pathfinderSettings) ? BlockPathFinder.PathMovementType.INVALID : BlockPathFinder.PathMovementType.JUMP;
               }
            } else if (y < 0) {
               if (Math.abs(y) > pathfinderSettings.maxFallDistance) {
                  return BlockPathFinder.PathMovementType.INVALID;
               } else {
                  return !flag && !hasClearance(world, blockPos2, pathfinderSettings) ? BlockPathFinder.PathMovementType.INVALID : BlockPathFinder.PathMovementType.FALL;
               }
            } else {
               return BlockPathFinder.PathMovementType.WALK;
            }
         }
      }
   }

   public static double chunkDistance(ChunkPos chunkPos, ChunkPos chunkPos2) {
      int n = chunkPos.x - chunkPos2.x;
      int n2 = chunkPos.z - chunkPos2.z;
      return Math.sqrt((double)(n * n + n2 * n2));
   }

   public static BlockPathFinder.PathResult findPathIfLoaded(long l, World world, BlockPos blockPos, BlockPos blockPos2, BlockPathFinder.PathfinderSettings pathfinderSettings) {
      BlockPathFinder.PathfinderSettings pathfinderSettings2 = pathfinderSettings;
      long l2 = 131727397457265L ^ l;
      if (pathfinderSettings == null) {
         pathfinderSettings2 = new BlockPathFinder.PathfinderSettings();
      }

      BlockPathFinder.ChunkLoadCache chunkLoadCache = new BlockPathFinder.ChunkLoadCache(world);
      AtomicBoolean atomicBoolean = new AtomicBoolean(false);
      BlockPathFinder.PathResult pathResult = searchPath(world, blockPos, blockPos2, pathfinderSettings2, chunkLoadCache, atomicBoolean);
      if (!pathResult.reachedTarget) {
         BlockPos blockPos3 = findNearestReachablePosition(
            world, blockPos2, pathfinderSettings2, chunkLoadCache, Math.max(decodeInt(17415, 2683939862732872187L ^ l2), pathfinderSettings2.nearestSearchRadius)
         );
         if (!blockPos3.equals(blockPos2)) {
            BlockPathFinder.PathResult pathResult2 = searchPath(world, blockPos, blockPos3, pathfinderSettings2, chunkLoadCache, atomicBoolean);
            if (!pathResult2.blockPath.isEmpty()) {
               return new BlockPathFinder.PathResult(pathResult2.blockPath, false, pathResult2.endPos, pathResult2.iterations);
            }
         }
      }

      return pathResult;
   }

   public static double getMoveCost(int[] ns) {
      int n = Math.abs(ns[0]) + Math.abs(ns[1]) + Math.abs(ns[2]);
      if (n == 1) {
         return 1.0;
      } else {
         return n == 2 ? diagonalCost : diagonal3dCost;
      }
   }

   public static boolean isSupported(World world, BlockPos blockPos) {
      BlockState blockState = world.getBlockState(blockPos.down());
      boolean flag;
      if (!blockState.isSolidBlock(world, blockPos.down()) && !blockState.getFluidState().isIn(FluidTags.WATER) && !isClimbable(world, blockPos.down())) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static BlockPathFinder.PathResult searchPath(
      World world, BlockPos blockPos, BlockPos blockPos2, BlockPathFinder.PathfinderSettings pathfinderSettings, BlockPathFinder.ChunkLoadCache chunkLoadCache, AtomicBoolean atomicBoolean
   ) {
      PriorityQueue<BlockPathFinder.AStarNode> aStarNodes = new PriorityQueue<>(Comparator.comparingDouble(BlockPathFinder::getTotalCost));
      HashMap<Object, BlockPathFinder.AStarNode> aStarNodeMap = new HashMap<>();
      HashSet hashSet = new HashSet();
      BlockPathFinder.AStarNode aStarNode = new BlockPathFinder.AStarNode(blockPos);
      aStarNode.gCost = 0.0;
      aStarNode.hCost = distance(blockPos, blockPos2);
      aStarNode.fCost = aStarNode.hCost;
      aStarNodes.add(aStarNode);
      aStarNodeMap.put(blockPos, aStarNode);
      BlockPathFinder.AStarNode aStarNode2 = aStarNode;
      double hCost = aStarNode.hCost;
      int n = 0;

      while (!aStarNodes.isEmpty() && n++ < pathfinderSettings.maxSearchIterations) {
         if (atomicBoolean.get()) {
            return new BlockPathFinder.PathResult(reconstructPath(aStarNode2), false, aStarNode2.blockPos, n);
         }

         BlockPathFinder.AStarNode aStarNode3 = aStarNodes.poll();
         if (aStarNode3.hCost < hCost) {
            hCost = aStarNode3.hCost;
            aStarNode2 = aStarNode3;
         }

         if (aStarNode3.blockPos.equals(blockPos2)) {
            return new BlockPathFinder.PathResult(reconstructPath(aStarNode3), true, blockPos2, n);
         }

         hashSet.add(aStarNode3.blockPos);
         ChunkPos chunkPos = new ChunkPos(aStarNode3.blockPos);
         if (!pathfinderSettings.requireLoadedChunks || chunkLoadCache.isLoaded(chunkPos) || pathfinderSettings.allowUnloadedChunks) {
            for (int[] ns : moveOffsets) {
               BlockPos blockPos3 = aStarNode3.blockPos.add(ns[0], ns[1], ns[2]);
               if (!hashSet.contains(blockPos3)) {
                  ChunkPos chunkPos2 = new ChunkPos(blockPos3);
                  if (!pathfinderSettings.requireLoadedChunks || chunkLoadCache.isLoaded(chunkPos2) || pathfinderSettings.allowUnloadedChunks) {
                     BlockPathFinder.PathMovementType pathMovementType = classifyMove(world, aStarNode3.blockPos, blockPos3, pathfinderSettings, chunkLoadCache);
                     if (pathMovementType != BlockPathFinder.PathMovementType.INVALID && isDiagonalMoveValid(world, aStarNode3.blockPos, ns, pathfinderSettings, chunkLoadCache)) {
                        double moveCost = getMoveCost(ns);
                        if (!chunkLoadCache.isLoaded(chunkPos2) && pathfinderSettings.allowUnloadedChunks) {
                           moveCost += pathfinderSettings.unloadedChunkPenalty;
                        }

                        if (pathMovementType == BlockPathFinder.PathMovementType.JUMP) {
                           moveCost *= 1.4;
                        } else if (pathMovementType == BlockPathFinder.PathMovementType.FALL) {
                           moveCost *= 1.2;
                        } else if (pathMovementType == BlockPathFinder.PathMovementType.SWIM) {
                           moveCost *= 1.8;
                        } else if (pathMovementType == BlockPathFinder.PathMovementType.LADDER) {
                           moveCost *= 1.5;
                        }

                        double d = aStarNode3.gCost + moveCost;
                        BlockPathFinder.AStarNode aStarNode4 = aStarNodeMap.get(blockPos3);
                        if (aStarNode4 == null) {
                           aStarNode4 = new BlockPathFinder.AStarNode(blockPos3);
                           aStarNodeMap.put(blockPos3, aStarNode4);
                        }

                        if (!(d >= aStarNode4.gCost)) {
                           aStarNode4.gCost = d;
                           aStarNode4.hCost = distance(blockPos3, blockPos2);
                           aStarNode4.fCost = aStarNode4.gCost + aStarNode4.hCost;
                           aStarNode4.parent = aStarNode3;
                           if (!aStarNodes.contains(aStarNode4)) {
                              aStarNodes.add(aStarNode4);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return new BlockPathFinder.PathResult(reconstructPath(aStarNode2), false, aStarNode2.blockPos, n);
   }

   public static double getTotalCost(BlockPathFinder.AStarNode aStarNode) {
      return aStarNode.fCost;
   }

   public static BlockPos findNearestReachablePosition(
      World world, BlockPos blockPos, BlockPathFinder.PathfinderSettings pathfinderSettings, BlockPathFinder.ChunkLoadCache chunkLoadCache, int n
   ) {
      ArrayDeque<BlockPos> blockPoses = new ArrayDeque<>();
      HashSet hashSet = new HashSet();
      blockPoses.add(blockPos);
      hashSet.add(blockPos);
      int n2 = 0;

      while (!blockPoses.isEmpty() && n2++ < n * n * 20) {
         BlockPos blockPos2 = blockPoses.poll();
         if ((!pathfinderSettings.requireLoadedChunks || chunkLoadCache.isLoaded(new ChunkPos(blockPos2)) || pathfinderSettings.allowUnloadedChunks)
            && hasClearance(world, blockPos2, pathfinderSettings)
            && isSupported(world, blockPos2)
            && (!pathfinderSettings.avoidHazards || !isDangerousBlock(world, blockPos2))) {
            return blockPos2;
         }

         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               for (int k = -1; k <= 1; k++) {
                  if (i != 0 || j != 0 || k != 0) {
                     BlockPos blockPos3 = blockPos2.add(i, j, k);
                     if (hashSet.add(blockPos3)) {
                        blockPoses.add(blockPos3);
                     }
                  }
               }
            }
         }
      }

      return blockPos;
   }

   public static boolean hasClearance(World world, BlockPos blockPos, BlockPathFinder.PathfinderSettings pathfinderSettings) {
      int n = (int)Math.ceil(pathfinderSettings.entityHeight);

      for (int i = 0; i < n; i++) {
         BlockPos blockPos2 = blockPos.up(i);
         BlockState blockState = world.getBlockState(blockPos2);
         if (!blockState.isAir() && !blockState.getFluidState().isStill() && !blockState.getCollisionShape(world, blockPos2).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public static int getWaterDepth(World world, BlockPos blockPos, int n) {
      int n2 = 0;
      BlockPos blockPos2 = blockPos;

      for (int i = 0; i < n; i++) {
         BlockState blockState = world.getBlockState(blockPos2);
         if (!blockState.getFluidState().isIn(FluidTags.WATER) && !blockState.getFluidState().isStill()) {
            break;
         }

         n2++;
         blockPos2 = blockPos2.down();
      }

      return n2;
   }

   public static boolean isClimbable(World world, BlockPos blockPos) {
      BlockState blockState = world.getBlockState(blockPos);
      boolean flag;
      if (!blockState.isOf(Blocks.LADDER) && !blockState.isOf(Blocks.VINE) && !blockState.isOf(Blocks.SCAFFOLDING)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static List reconstructPath(BlockPathFinder.AStarNode aStarNode) {
      BlockPathFinder.AStarNode aStarNode2 = aStarNode;

      ArrayList arrayList;
      for (arrayList = new ArrayList(); aStarNode2 != null; aStarNode2 = aStarNode2.parent) {
         arrayList.add(aStarNode2.blockPos);
      }

      Collections.reverse(arrayList);
      return arrayList;
   }

   public static int decodeInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 26342;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = map.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               map.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/yA", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public static BlockPathFinder.PathResult findPath(World world, BlockPos blockPos, BlockPos blockPos2, BlockPathFinder.PathfinderSettings pathfinderSettings) {
      BlockPathFinder.PathfinderSettings pathfinderSettings2 = pathfinderSettings;
      if (pathfinderSettings == null) {
         pathfinderSettings2 = new BlockPathFinder.PathfinderSettings();
      }

      BlockPathFinder.ChunkLoadCache chunkLoadCache = new BlockPathFinder.ChunkLoadCache(world);
      AtomicBoolean atomicBoolean = new AtomicBoolean(false);
      BlockPathFinder.PathResult pathResult = searchPath(world, blockPos, blockPos2, pathfinderSettings2, chunkLoadCache, atomicBoolean);
      if (pathResult == null) {
         return new BlockPathFinder.PathResult(Collections.emptyList(), false, blockPos, 0);
      } else if (pathResult.reachedTarget && pathResult.endPos.equals(blockPos2)) {
         return pathResult;
      } else {
         BlockPos blockPos3 = findNearestReachablePosition(world, blockPos2, pathfinderSettings2, chunkLoadCache, Math.max(6, pathfinderSettings2.nearestSearchRadius));
         if (blockPos3 != null && !blockPos3.equals(blockPos2)) {
            BlockPathFinder.PathResult pathResult2 = searchPath(world, blockPos, blockPos3, pathfinderSettings2, chunkLoadCache, atomicBoolean);
            if (pathResult2 != null && !pathResult2.blockPath.isEmpty()) {
               return new BlockPathFinder.PathResult(pathResult2.blockPath, false, pathResult2.endPos, pathResult2.iterations);
            }
         }

         return pathResult;
      }
   }

   public static List findPathWithToken(World world, BlockPos blockPos, BlockPos blockPos2, long l, BlockPathFinder.PathfinderSettings pathfinderSettings) {
      long l2 = 131727397457265L ^ l;
      long l3 = l2 ^ 82877323586950L;
      BlockPathFinder.PathResult pathResult = findPathIfLoaded(l3, world, blockPos, blockPos2, pathfinderSettings);
      return pathResult.blockPath;
   }

   public static class AStarNode {
      public BlockPos blockPos;
      public BlockPathFinder.AStarNode parent;
      public double gCost = Double.MAX_VALUE;
      public double hCost;
      public double fCost;

      AStarNode(BlockPos blockPos) {
         this.blockPos = blockPos;
      }
   }

   public static class AsyncPathfinder {
      public final ExecutorService executorService = Executors.newSingleThreadExecutor(BlockPathFinder.AsyncPathfinder::newWorkerThread);
      public Future<?> future;
      public final AtomicBoolean cancelled = new AtomicBoolean(false);
      public BlockPathFinder.PathResult result;

      public void computePath(BlockPathFinder.PathfinderSettings pathfinderSettings, World world, BlockPos blockPos, BlockPos blockPos2, BlockPathFinder.PathCallback pathCallback) {
         try {
            BlockPathFinder.PathfinderSettings pathfinderSettings2;
            if (pathfinderSettings == null) {
               BlockPathFinder.PathfinderSettings pathfinderSettings3 = new BlockPathFinder.PathfinderSettings();
               pathfinderSettings2 = pathfinderSettings3;
            } else {
               pathfinderSettings2 = pathfinderSettings;
            }

            BlockPathFinder.PathfinderSettings pathfinderSettings4 = pathfinderSettings2;
            BlockPathFinder.ChunkLoadCache chunkLoadCache = new BlockPathFinder.ChunkLoadCache(world);
            AtomicBoolean cancelled = this.cancelled;
            BlockPathFinder.PathResult pathResult = BlockPathFinder.searchPath(world, blockPos, blockPos2, pathfinderSettings4, chunkLoadCache, cancelled);
            if (!pathResult.reachedTarget) {
               BlockPos blockPos3 = BlockPathFinder.findNearestReachablePosition(world, blockPos2, pathfinderSettings4, chunkLoadCache, Math.max(6, pathfinderSettings4.nearestSearchRadius));
               if (!blockPos3.equals(blockPos2)) {
                  BlockPathFinder.PathResult pathResult2 = BlockPathFinder.searchPath(world, blockPos, blockPos3, pathfinderSettings4, chunkLoadCache, cancelled);
                  if (!pathResult2.blockPath.isEmpty()) {
                     pathResult = new BlockPathFinder.PathResult(pathResult2.blockPath, false, pathResult2.endPos, pathResult2.iterations);
                  }
               }
            }

            this.result = pathResult;
            if (!this.cancelled.get() && pathCallback != null) {
               pathCallback.onPathComputed2();
            }
         } catch (Exception exception) {
            if (pathCallback != null) {
               pathCallback.onPathComputed();
            }
         }
      }

      public void shutdown() {
         this.executorService.shutdownNow();
      }

      public static Thread newWorkerThread(Runnable runnable) {
         Thread thread = new Thread(runnable, "Pathfinder-Thread");
         thread.setDaemon(true);
         return thread;
      }

      public void cancel() {
         this.cancelled.set(true);
         if (this.future != null) {
            this.future.cancel(true);
         }
      }

      public BlockPathFinder.PathResult getResult() {
         return this.result;
      }

      public void startPathfinding(World world, BlockPos blockPos, BlockPos blockPos2, BlockPathFinder.PathfinderSettings pathfinderSettings, BlockPathFinder.PathCallback pathCallback) {
         this.cancelled.set(false);
         this.future = this.executorService.submit(() -> this.computePath(pathfinderSettings, world, blockPos, blockPos2, pathCallback));
      }

      public boolean isCancelled() {
         return this.cancelled.get();
      }
   }

   public static class ChunkLoadCache {
      public final World world;
      public final Map<ChunkPos, Boolean> loadedChunks = new ConcurrentHashMap<>();

      public boolean isLoaded(ChunkPos chunkPos) {
         return this.loadedChunks.computeIfAbsent(chunkPos, this::computeLoaded);
      }

      public Boolean computeLoaded(ChunkPos chunkPos) {
         Chunk chunk = this.world.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.FULL, false);
         boolean flag;
         if (chunk != null) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      public ChunkLoadCache(World world) {
         this.world = world;
      }
   }

   public interface PathCallback {
      void onPathComputed();

      void onPathComputed2();
   }

   public static enum PathMovementType {
      WALK,
      JUMP,
      FALL,
      SWIM,
      LADDER,
      INVALID;

      public static final BlockPathFinder.PathMovementType[] values = getValues();

      public static BlockPathFinder.PathMovementType valueOfName(String str) {
         return Enum.valueOf(BlockPathFinder.PathMovementType.class, str);
      }

      public static BlockPathFinder.PathMovementType[] getValues() {
         return new BlockPathFinder.PathMovementType[]{WALK, JUMP, FALL, SWIM, LADDER, INVALID};
      }
   }

   public static class PathResult {
      public final List<BlockPos> blockPath;
      public final boolean reachedTarget;
      public final BlockPos endPos;
      public final int iterations;

      public PathResult(List<BlockPos> blockPoses, boolean flag, BlockPos blockPos, int n) {
         this.blockPath = blockPoses;
         this.reachedTarget = flag;
         this.endPos = blockPos;
         this.iterations = n;
      }
   }

   public static class PathfinderSettings {
      public int maxFallDistance = 3;
      public int maxJumpHeight = 1;
      public boolean allowSwim = true;
      public int maxSwimDepth = 3;
      public boolean allowLadder = true;
      public boolean avoidHazards = true;
      public double entityHeight = 1.8;
      public double headClearance = 0.6;
      public int nearestSearchRadius = 8;
      public int maxSearchIterations = 20000;
      public boolean requireLoadedChunks = true;
      public boolean allowUnloadedChunks = true;
      public double unloadedChunkPenalty = 8.0;
      public boolean allowDiagonal = true;
      public boolean allowParkour = false;
      public boolean allowBreakBlocks = false;
   }
}
