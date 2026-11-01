package dev.southside.player;

import dev.southside.data.PlacementTarget;
import dev.southside.util.MinecraftInstance;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class PlacementHelper implements MinecraftInstance {
   public boolean isInvalidSupportPosition(Vec3d position, BlockPos playerPos, BlockPos candidate) {
      return this.distanceTo(position, candidate) > client.player.getBlockInteractionRange() || candidate.getY() >= playerPos.getY();
   }

   public boolean isPlaceable(BlockPos pos) {
      Block block = client.world.getBlockState(pos).getBlock();
      return !Arrays.asList(
         Blocks.ANVIL,
         Blocks.AIR,
         Blocks.WATER,
         Blocks.FIRE,
         Blocks.LAVA,
         Blocks.SKELETON_SKULL,
         Blocks.OAK_SIGN,
         Blocks.TRAPPED_CHEST,
         Blocks.CHEST,
         Blocks.ENCHANTING_TABLE,
         Blocks.ENDER_CHEST,
         Blocks.CRAFTING_TABLE,
         Blocks.COBWEB
      ).contains(block);
   }

   public PlacementTarget findPlacementTarget(BlockPos targetPos, Vec3d position) {
      PlacementTarget target = this.findAdjacentPlacement(targetPos);
      if (target == null) {
         BlockPos supportPos = this.findPlacementPos(position);
         if (supportPos == null) {
            return null;
         }

         Direction face = this.getPlaceSide(supportPos, position);
         if (face == null) {
            return null;
         }

         target = new PlacementTarget(supportPos, face);
      }

      return this.isReplaceable(target.getPos().offset(target.getFace())) ? target : null;
   }

   public static double squaredDistance(BlockPos origin, BlockPos pos) {
      return pos.getSquaredDistance(origin);
   }

   public PlacementTarget findPlacementTarget(Vec3d position, float targetY) {
      BlockPos currentPos = BlockPos.ofFloored(position);
      if (!this.isReplaceable(currentPos)) {
         return null;
      }
      BlockPos targetPos = new BlockPos(currentPos.getX(), (int)targetY, currentPos.getZ());
      return this.findPlacementTarget(targetPos, position);
   }

   public static boolean isTargetOccupied(PlacementTarget target) {
      return !client.world.getBlockState(target.getPos().offset(target.getFace())).isAir();
   }

   public float distanceTo(Vec3d position, BlockPos pos) {
      float x = (float)(position.getX() - pos.getX());
      float y = (float)(position.getY() - pos.getY());
      float z = (float)(position.getZ() - pos.getZ());
      return MathHelper.sqrt(x * x + y * y + z * z);
   }

   public Map<BlockPos, Block> searchBlocks(Vec3d position) {
      Map<BlockPos, Block> blocks = new HashMap<>();
      if (position == null) {
         return blocks;
      }
      for (int x = 5; x >= -4; x--) {
         for (int y = 5; y >= -4; y--) {
            for (int z = 5; z >= -4; z--) {
               BlockPos pos = new BlockPos((int)position.getX() + x, (int)position.getY() + y, (int)position.getZ() + z);
               Block block = this.getBlock(pos);
               if (block != null) {
                  blocks.put(pos, block);
               }
            }
         }
      }
      return blocks;
   }

   public static double squaredDistance(BlockPos origin, PlacementTarget target) {
      return target.getPos().getSquaredDistance(origin);
   }

   public PlacementTarget findAdjacentPlacement(BlockPos pos) {
      if (this.isPlaceable(pos.add(-1, 0, 0))) {
         return new PlacementTarget(pos.add(-1, 0, 0), Direction.EAST);
      } else if (this.isPlaceable(pos.add(1, 0, 0))) {
         return new PlacementTarget(pos.add(1, 0, 0), Direction.WEST);
      } else if (this.isPlaceable(pos.add(0, 0, 1))) {
         return new PlacementTarget(pos.add(0, 0, 1), Direction.NORTH);
      } else if (this.isPlaceable(pos.add(0, 0, -1))) {
         return new PlacementTarget(pos.add(0, 0, -1), Direction.SOUTH);
      } else {
         return this.isPlaceable(pos.add(0, -1, 0)) ? new PlacementTarget(pos.add(0, -1, 0), Direction.UP) : null;
      }
   }

   public BlockPos findPlacementPos(Vec3d position) {
      BlockPos playerPos = BlockPos.ofFloored(position);
      ArrayList<BlockPos> candidates = new ArrayList<>();
      for (BlockPos pos : this.searchBlocks(position).keySet()) {
         if (this.isPlaceable(pos)) {
            candidates.add(pos);
         }
      }
      candidates.removeIf(pos -> this.isInvalidSupportPosition(position, playerPos, pos));
      candidates.sort(Comparator.comparingDouble(pos -> squaredDistance(playerPos, pos)));
      return candidates.isEmpty() ? null : candidates.getFirst();
   }

   public boolean isReplaceable(BlockPos blockPos) {
      return client.world != null && client.world.getBlockState(blockPos).isAir();
   }

   public Block getBlock(BlockPos blockPos) {
      return client.world.getBlockState(blockPos).getBlock();
   }

   public Direction getPlaceSide(BlockPos blockPos, Vec3d vec3d) {
      ArrayList<PlacementTarget> placementTargets = new ArrayList<>();
      BlockPos blockPos2 = new BlockPos((int)Math.floor(vec3d.getX()), (int)Math.floor(vec3d.getY()), (int)Math.floor(vec3d.getZ()));
      if (this.isReplaceable(blockPos.east()) && !blockPos.east().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.east(), Direction.EAST));
      }

      if (this.isReplaceable(blockPos.north()) && !blockPos.north().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.north(), Direction.NORTH));
      }

      if (this.isReplaceable(blockPos.south()) && !blockPos.south().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.south(), Direction.SOUTH));
      }

      if (this.isReplaceable(blockPos.west()) && !blockPos.west().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.west(), Direction.WEST));
      }

      placementTargets.sort(Comparator.comparingDouble(target -> squaredDistance(blockPos2, target)));
      placementTargets.removeIf(PlacementHelper::isTargetOccupied);
      return placementTargets.isEmpty() ? null : placementTargets.getFirst().getFace();
   }
}
