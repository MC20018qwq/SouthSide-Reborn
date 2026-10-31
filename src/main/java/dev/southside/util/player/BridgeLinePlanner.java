package dev.southside.util.player;

import dev.southside.data.Line;
import dev.southside.util.ItemUseUtil;
import dev.southside.util.MinecraftInstance;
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

   public void planOrCheckLine(BlockPos blockPos) {
      this.recentPositions.add(blockPos);

      while (this.recentPositions.size() > 4) {
         this.recentPositions.pollFirst();
      }
   }

   public Line lastSegmentLine() {
      ArrayList arrayList = new ArrayList<>(this.recentPositions);
      int n = arrayList.size();
      if (n < 2) {
         return null;
      } else {
         BlockPos blockPos = (BlockPos)arrayList.get(n - 2);
         BlockPos blockPos2 = (BlockPos)arrayList.get(n - 1);
         Vec3d vec3d = new Vec3d((double)(blockPos.getX() + blockPos2.getX()) / 2.0, (double)(blockPos.getY() + blockPos2.getY()) / 2.0, (double)(blockPos.getZ() + blockPos2.getZ()) / 2.0);
         Vec3d vec3d2 = new Vec3d((double)(blockPos2.getX() - blockPos.getX()), (double)(blockPos2.getY() - blockPos.getY()), (double)(blockPos2.getZ() - blockPos.getZ())).normalize();
         return new Line(vec3d, vec3d2);
      }
   }

   public Line planOrCheckLine(PlayerInputState playerInputState) {
      Vec3d vec3d = this.findGroundPos(ItemUseUtil.applyMovementYaw(MinecraftInstance.client.player.getYaw(), playerInputState));
      BlockPos groundPos = this.findGroundPos();
      if (groundPos == null) {
         return null;
      } else {
         Line line = this.lastSegmentLine();
         Vec3d vec3d2;
         if (line != null && !this.planOrCheckLine(line, vec3d)) {
            vec3d2 = line.vec3d;
         } else {
            vec3d2 = Vec3d.ofBottomCenter(groundPos);
         }

         return new Line(new Vec3d(vec3d2.x + 0.5, MinecraftInstance.client.player.getY(), vec3d2.z + 0.5), vec3d);
      }
   }

   public void reset() {
      this.lastTargetPos = null;
      this.recentPositions.clear();
   }

   public BlockPos findGroundPos() {
      double[] ds = new double[]{0.301, 0.0, -0.301};
      ArrayList arrayList = new ArrayList();

      for (double d : ds) {
         for (double d2 : ds) {
            BlockPos blockPos = new BlockPos(
               (int)Math.floor(MinecraftInstance.client.player.getX() + d),
               (int)Math.floor(MinecraftInstance.client.player.getY() - 1.0),
               (int)Math.floor(MinecraftInstance.client.player.getZ() + d2)
            );
            if (!MinecraftInstance.client.world.getBlockState(blockPos).getCollisionShape(MinecraftInstance.client.world, blockPos).isEmpty()) {
               arrayList.add(blockPos);
            }
         }
      }

      BlockPos blockPos2 = this.recentPositions.peekLast();
      if (blockPos2 != null && arrayList.contains(blockPos2)) {
         return blockPos2;
      } else if (this.lastTargetPos != null && arrayList.contains(this.lastTargetPos)) {
         return this.lastTargetPos;
      } else if (!arrayList.isEmpty()) {
         this.lastTargetPos = (BlockPos)arrayList.get(0);
         return this.lastTargetPos;
      } else {
         return null;
      }
   }

   public Vec3d findGroundPos(float f) {
      double d = (double)f / 180.0 * 4.0 + 4.0;
      double d2 = (double)Math.round(d);
      double d3 = Math.toRadians(MathHelper.wrapDegrees((d2 - 4.0) / 4.0 * 180.0 + 90.0));
      return new Vec3d(Math.cos(d3), 0.0, Math.sin(d3));
   }

   public boolean planOrCheckLine(Line line, Vec3d vec3d) {
      double d = line.vec3d2.dotProduct(vec3d);
      double d2 = Math.acos(MathHelper.clamp(d, -1.0, 1.0));
      double d3 = Math.toDegrees(d2);
      boolean flag;
      if (Math.abs(d3) > 50.0) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
