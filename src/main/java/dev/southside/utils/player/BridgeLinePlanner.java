package dev.southside.utils.player;

import dev.southside.utils.math.Line;
import dev.southside.utils.ItemUseUtil;
import dev.southside.utils.MinecraftInstance;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class BridgeLinePlanner {
   public static final int maxHistorySize = 4;
   public final Deque<BlockPos> recentPositions = new ArrayDeque<>(4);
   public BlockPos lastTargetPos = null;

   public void recordPosition(BlockPos position) {
      this.recentPositions.add(position);

      while (this.recentPositions.size() > 4) {
         this.recentPositions.pollFirst();
      }
   }

   public Line lastSegmentLine() {
      ArrayList positions = new ArrayList<>(this.recentPositions);
      int count = positions.size();
      if (count < 2) {
         return null;
      } else {
         BlockPos previous = (BlockPos)positions.get(count - 2);
         BlockPos latest = (BlockPos)positions.get(count - 1);
         Vec3d midpoint = new Vec3d((double)(previous.getX() + latest.getX()) / 2.0, (double)(previous.getY() + latest.getY()) / 2.0, (double)(previous.getZ() + latest.getZ()) / 2.0);
         Vec3d direction = new Vec3d((double)(latest.getX() - previous.getX()), (double)(latest.getY() - previous.getY()), (double)(latest.getZ() - previous.getZ())).normalize();
         return new Line(midpoint, direction);
      }
   }

   public Line planLine(PlayerInputState input) {
      Vec3d direction = this.getSnappedDirection(ItemUseUtil.applyMovementYaw(MinecraftInstance.client.player.getYaw(), input));
      BlockPos groundPos = this.findGroundPos();
      if (groundPos == null) {
         return null;
      } else {
         Line previousLine = this.lastSegmentLine();
         Vec3d anchor = previousLine != null && !this.isDirectionChangeAboveThreshold(previousLine, direction) ? previousLine.origin : Vec3d.ofBottomCenter(groundPos);

         return new Line(new Vec3d(anchor.x + 0.5, MinecraftInstance.client.player.getY(), anchor.z + 0.5), direction);
      }
   }

   public void reset() {
      this.lastTargetPos = null;
      this.recentPositions.clear();
   }

   public BlockPos findGroundPos() {
      double[] offsets = new double[]{0.301, 0.0, -0.301};
      ArrayList candidates = new ArrayList();

      for (double offsetX : offsets) {
         for (double offsetZ : offsets) {
            BlockPos candidate = new BlockPos(
               (int)Math.floor(MinecraftInstance.client.player.getX() + offsetX),
               (int)Math.floor(MinecraftInstance.client.player.getY() - 1.0),
               (int)Math.floor(MinecraftInstance.client.player.getZ() + offsetZ)
            );
            if (!MinecraftInstance.client.world.getBlockState(candidate).getCollisionShape(MinecraftInstance.client.world, candidate).isEmpty()) {
               candidates.add(candidate);
            }
         }
      }

      BlockPos lastRecordedPosition = this.recentPositions.peekLast();
      if (lastRecordedPosition != null && candidates.contains(lastRecordedPosition)) {
         return lastRecordedPosition;
      } else if (this.lastTargetPos != null && candidates.contains(this.lastTargetPos)) {
         return this.lastTargetPos;
      } else if (!candidates.isEmpty()) {
         this.lastTargetPos = (BlockPos)candidates.get(0);
         return this.lastTargetPos;
      } else {
         return null;
      }
   }

   public Vec3d getSnappedDirection(float yawDegrees) {
      double sectorCoordinate = (double)yawDegrees / 180.0 * 4.0 + 4.0;
      double roundedSector = (double)Math.round(sectorCoordinate);
      double angleRadians = Math.toRadians(MathHelper.wrapDegrees((roundedSector - 4.0) / 4.0 * 180.0 + 90.0));
      return new Vec3d(Math.cos(angleRadians), 0.0, Math.sin(angleRadians));
   }

   public boolean isDirectionChangeAboveThreshold(Line previousLine, Vec3d direction) {
      double directionDot = previousLine.direction.dotProduct(direction);
      double angleRadians = Math.acos(MathHelper.clamp(directionDot, -1.0, 1.0));
      double angleDegrees = Math.toDegrees(angleRadians);
      return Math.abs(angleDegrees) > 50.0;
   }
}
