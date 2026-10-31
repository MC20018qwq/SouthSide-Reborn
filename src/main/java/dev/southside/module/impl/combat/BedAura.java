package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.UpdateHeldItemsEvent;
import dev.southside.hud.ProgressBarRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.BlockBreakingUtil;
import dev.southside.util.OwnBedTracker;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.world.BlockRaycastUtil;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

public class BedAura extends Module {
   public final NumberSetting range = new NumberSetting("Range", 4.5, 1.0, 20288, 6821, 10986, 8.0, 0.1);
   public final NumberSetting miningDelay = new NumberSetting("Rate", 0.2, 0.05, 20288, 6821, 10986, 3.0, 0.05);
   public final NumberSetting FOV = new NumberSetting("FOV", 360, 30, 360, 5);
   public final ModeSetting breakMode = new ModeSetting("Break Mode", "BreakNearBlock", "BreakNearBlock", "Full", "OnlyBed");
   public final BooleanSetting autoTool = new BooleanSetting("Auto Tool", true);
   public final BooleanSetting ignoreSelf = new BooleanSetting("Ignore Self", false);
   public final BooleanSetting pauseKillAura = new BooleanSetting("Pause KillAura", true);
   public final BooleanSetting renderBox = new BooleanSetting("Render Box", true);
   public final ColorSetting bedSideColor = new ColorSetting("Bed Side Color", true, new OneColor(80, '\u0000', 255, 80, 60, 35638884458910L));
   public final ColorSetting bedLineColor = new ColorSetting("Bed Line Color", true, new OneColor(80, '\u0000', 255, 80, 170, 35638884458910L));
   public final ColorSetting currentBreakSideColor = new ColorSetting(
      "Current Break Side Color", true, new OneColor(255, '\u0000', 90, 90, 90, 35638884458910L)
   );
   public final ColorSetting currentBreakLineColor = new ColorSetting(
      "Current Break Line Color", true, new OneColor(255, '\u0000', 90, 90, 180, 35638884458910L)
   );
   public final ColorSetting pathSideColor = new ColorSetting("Path Side Color", true, new OneColor(80, '\u0000', 220, 255, 55, 35638884458910L));
   public final ColorSetting pathLineColor = new ColorSetting("Path Line Color", true, new OneColor(80, '\u0000', 220, 255, 160, 35638884458910L));
   public BlockPos[] blockPosArray;
   public BlockPos blockPos;
   public BlockPos blockPos2;
   public float breakProgress;
   public boolean isBreaking;
   public long nextBreakTime;
   public long lastTargetSearchTime;
   public long nextMineTime;
   public int bestToolSlot;
   public int previousToolSlot = -1;
   public ProgressBarRenderer.NotificationHandle progressHandle;
   public boolean toolSwitched;
   public List<BlockPos> path = new ArrayList<>();
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> CIPHER_CACHE;
   public static long LONG_VALUE;

   public void setCurrentBreakTarget(BlockPos blockPos) {
      BlockPos blockPos2;
      if (blockPos != null) {
         blockPos2 = blockPos.toImmutable();
      } else {
         blockPos2 = null;
      }

      this.blockPos2 = blockPos2;
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && blockPos != null) {
         Module.minecraftClient.world.setBlockBreakingInfo(Module.minecraftClient.player.getId(), blockPos, -1);
      }

      ModeSetting breakMode = this.breakMode;
      (new Object[1])[0] = "Full";
      ModeSetting modeSetting = breakMode;
      String str = "Full";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) && !this.path.isEmpty() && this.path.getFirst().equals(blockPos)) {
         this.path.removeFirst();
      }

      this.dismissProgressBar();
      this.resetCurrentBreak();
      breakMode = this.breakMode;
      (new Object[1])[0] = "Full";
      modeSetting = breakMode;
      str = "Full";
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) || this.path.isEmpty()) {
         this.blockPosArray = null;
      }

      this.nextBreakTime = System.currentTimeMillis() + 250L;
   }

   @Override
   public void onDisable() {
      this.resetBreaking();
      this.dismissProgressBar();
      this.resetBreakState();
      this.blockPosArray = null;
      super.onDisable();
   }

   public void drawBlockBox(BlockPos blockPos, BlockState blockState, Color color, Color color2) {
      VoxelShape outlineShape = blockState.getOutlineShape(Module.minecraftClient.world, blockPos);
      Box box = outlineShape.isEmpty() ? new Box(blockPos) : outlineShape.getBoundingBox().offset(blockPos);
      double maxZ = box.maxZ;
      double maxY = box.maxY;
      double maxX = box.maxX;
      double minZ = box.minZ;
      double minY = box.minY;
      double minX = box.minX;
      int n = MeshBuffers.quadBatch.addVertex(minX, minY, minZ).color(color).vertex();
      int n2 = MeshBuffers.quadBatch.addVertex(minX, minY, maxZ).color(color).vertex();
      int n3 = MeshBuffers.quadBatch.addVertex(maxX, minY, minZ).color(color).vertex();
      int n4 = MeshBuffers.quadBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
      int n5 = MeshBuffers.quadBatch.addVertex(minX, maxY, minZ).color(color).vertex();
      int n6 = MeshBuffers.quadBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
      int n7 = MeshBuffers.quadBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
      int n8 = MeshBuffers.quadBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
      MeshBuffers.quadBatch.addQuad(n, n2, n6, n5);
      MeshBuffers.quadBatch.addQuad(n3, n7, n8, n4);
      MeshBuffers.quadBatch.addQuad(n, n5, n7, n3);
      MeshBuffers.quadBatch.addQuad(n2, n4, n8, n6);
      MeshBuffers.quadBatch.addQuad(n, n3, n4, n2);
      MeshBuffers.quadBatch.addQuad(n5, n6, n8, n7);
      maxZ = box.maxZ;
      maxY = box.maxY;
      maxX = box.maxX;
      minZ = box.minZ;
      minY = box.minY;
      minX = box.minX;
      n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color2).vertex();
      n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color2).vertex();
      n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color2).vertex();
      n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color2).vertex();
      n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color2).vertex();
      n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color2).vertex();
      n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color2).vertex();
      n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color2).vertex();
      MeshBuffers.lineBatch.addLine(n, n5);
      MeshBuffers.lineBatch.addLine(n2, n6);
      MeshBuffers.lineBatch.addLine(n3, n7);
      MeshBuffers.lineBatch.addLine(n4, n8);
      MeshBuffers.lineBatch.addLine(n, n2);
      MeshBuffers.lineBatch.addLine(n3, n4);
      MeshBuffers.lineBatch.addLine(n, n3);
      MeshBuffers.lineBatch.addLine(n2, n4);
      MeshBuffers.lineBatch.addLine(n5, n6);
      MeshBuffers.lineBatch.addLine(n7, n8);
      MeshBuffers.lineBatch.addLine(n5, n7);
      MeshBuffers.lineBatch.addLine(n6, n8);
   }

   public BlockPos[] findNearbyBedPair() {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         BlockPos blockPos = Module.minecraftClient.player.getBlockPos();
         int n = (int)Math.ceil(this.range.getValue().doubleValue());
         BlockPos blockPos2;
         if (this.ignoreSelf.getValue()) {
            blockPos2 = OwnBedTracker.instance.getBedPos();
         } else {
            blockPos2 = null;
         }

         BlockPos blockPos3 = blockPos2;
         ArrayList<BlockPos> blockPoses = new ArrayList<>();

         for (int i = n; i >= -n; i--) {
            for (int j = -n; j <= n; j++) {
               for (int k = -n; k <= n; k++) {
                  BlockPos blockPos4 = blockPos.add(j, i, k);
                  if (this.isInRange(blockPos4)) {
                     BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos4);
                     if (blockState.getBlock() instanceof BedBlock
                        && blockState.get(BedBlock.PART) == BedPart.FOOT
                        && (blockPos3 == null || !this.isSameBed(blockPos4, blockPos3, blockState))
                        && (!(this.FOV.getValue().doubleValue() < 360.0) || this.isWithinFov(blockPos4))) {
                        blockPoses.add(blockPos4.toImmutable());
                     }
                  }
               }
            }
         }

         blockPoses.sort(Comparator.comparingDouble(BedAura::getDistanceToBlockCenter));
         if (blockPoses.isEmpty()) {
            return null;
         } else {
            BlockPos first = blockPoses.getFirst();
            BlockPos blockPos5 = this.getBedHeadPos(first, Module.minecraftClient.world.getBlockState(first));
            return blockPos5 == null ? null : new BlockPos[]{first, blockPos5};
         }
      } else {
         return null;
      }
   }

   public BlockPos getBestNeighborBlock() {
      if (this.blockPosArray != null && Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         if (this.isSurroundedBySolid(this.blockPosArray[0]) && this.isSurroundedBySolid(this.blockPosArray[1])) {
            BlockPos blockPos = null;
            double d = Double.MAX_VALUE;
            HashSet hashSet = new HashSet<>(List.of(this.blockPosArray));

            for (BlockPos blockPos2 : this.blockPosArray) {
               if (blockPos2 != null) {
                  for (Direction direction : Direction.values()) {
                     if (direction != Direction.DOWN) {
                        BlockPos blockPos3 = blockPos2.offset(direction);
                        if (!hashSet.contains(blockPos3) && this.isInRange(blockPos3)) {
                           BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos3);
                           if (!blockState.isAir()) {
                              double d2 = Module.minecraftClient.player.getEyePos().distanceTo(Vec3d.ofCenter(blockPos3));
                              if (blockPos3.equals(this.blockPos2)) {
                                 d2--;
                              }

                              if (d2 < d) {
                                 d = d2;
                                 blockPos = blockPos3.toImmutable();
                              }
                           }
                        }
                     }
                  }
               }
            }

            return blockPos;
         } else {
            return this.blockPosArray[0];
         }
      } else {
         return null;
      }
   }

   public Boolean isCurrentBreakLineVisible() {
      boolean flag;
      if (!this.renderBox.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public List<BlockPos> findPathToTarget(BlockPos blockPos) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         float f = 0.0F;
         BlockPos blockPos2 = blockPos;
         Rotation rotation = RotationUtil.getRotationToPoint(
            83660468427462L,
            RotationUtil.client.player.getEyePos(),
            new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5),
            false
         );
         if (BlockRaycastUtil.minecraftClient.player != null) {
            BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
         }

         long l = 73405108277363L;
         float pitch = rotation.pitch;
         float yaw = rotation.yaw;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
         if (blockHitResult != null && !blockHitResult.getBlockPos().equals(blockPos)) {
            BlockPos blockPos3 = blockHitResult.getBlockPos();
            ArrayDeque<BlockPos> blockPoses = new ArrayDeque<>();
            HashMap<Object, BlockPos> blockPosMap = new HashMap<>();
            HashSet hashSet = new HashSet();
            blockPoses.add(blockPos3);
            hashSet.add(blockPos3);
            blockPosMap.put(blockPos3, null);

            while (!blockPoses.isEmpty()) {
               BlockPos blockPos4 = blockPoses.poll();
               if (this.isAdjacent(blockPos4, blockPos)) {
                  ArrayDeque arrayDeque = new ArrayDeque();

                  for (BlockPos blockPos5 = blockPos4; blockPos5 != null; blockPos5 = blockPosMap.get(blockPos5)) {
                     arrayDeque.push(blockPos5.toImmutable());
                  }

                  return new ArrayList<>(arrayDeque);
               }

               for (Direction direction : Direction.values()) {
                  if (direction != Direction.DOWN) {
                     BlockPos blockPos6 = blockPos4.offset(direction);
                     if (hashSet.add(blockPos6) && this.isInRange(blockPos6)) {
                        BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos6);
                        if (!blockState.isAir() && !(blockState.getBlock() instanceof BedBlock)) {
                           blockPosMap.put(blockPos6, blockPos4);
                           blockPoses.add(blockPos6);
                        }
                     }
                  }
               }
            }

            return List.of(blockPos3.toImmutable());
         } else {
            return List.of();
         }
      } else {
         return List.of();
      }
   }

   public Boolean isBedLineVisible() {
      boolean flag;
      if (!this.renderBox.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public BlockPos getBedHeadPos(BlockPos blockPos, BlockState blockState) {
      if (!(blockState.getBlock() instanceof BedBlock)) {
         return null;
      } else {
         Direction direction = blockState.get(BedBlock.FACING);
         BlockPos blockPos2;
         if (blockState.get(BedBlock.PART) == BedPart.HEAD) {
            blockPos2 = blockPos.toImmutable();
         } else {
            blockPos2 = blockPos.offset(direction).toImmutable();
         }

         return blockPos2;
      }
   }

   public boolean isWithinFov(BlockPos blockPos) {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = Vec3d.ofCenter(blockPos);
         Vec3d vec3d2 = vec3d.subtract(eyePos);
         double d = Math.toDegrees(Math.atan2(vec3d2.z, vec3d2.x)) - 90.0;
         double d2 = Math.abs(this.wrapDegrees(d - (double)Module.minecraftClient.player.getYaw()));
         boolean flag;
         if (d2 <= this.FOV.getValue().doubleValue() / 2.0) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public void mineBlock(BlockPos blockPos) {
      if (blockPos == null || Module.minecraftClient.player == null || Module.minecraftClient.world == null) {
         this.resetBreaking();
      } else if (!this.isInRange(blockPos)) {
         this.resetBreaking();
      } else if (!(this.FOV.getValue().doubleValue() < 360.0) || this.isWithinFov(blockPos)) {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         if (blockState.isAir()) {
            this.resetBreaking();
         } else {
            this.blockPos = blockPos;
            this.selectBestTool(blockState);
            long l = System.currentTimeMillis();
            long l2 = (long)(this.miningDelay.getValue().doubleValue() * 1000.0);
            if (!this.isBreaking) {
               if (l < this.nextMineTime) {
                  return;
               }

               BlockHitResult blockHitResult = this.raycastOrFaceHit(blockPos);
               if (blockHitResult == null) {
                  return;
               }

               float f = 0.0F;
               BlockPos blockPos2 = blockPos;
               Rotation rotation = RotationUtil.getRotationToPoint(
                  83660468427462L,
                  RotationUtil.client.player.getEyePos(),
                  new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5),
                  false
               );
               Rotation rotation2 = rotation;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation2, 2));
               this.runWithBestTool(() -> startBreakingBlock(blockHitResult));
               this.isBreaking = true;
               this.breakProgress = 0.0F;
               this.nextMineTime = l + l2;
            }

            float breakProgressPerTick = this.getBreakProgressPerTick(blockState);
            this.breakProgress += breakProgressPerTick;
            this.breakProgress = Math.min(1.0F, this.breakProgress);
            Module.minecraftClient
               .world
               .setBlockBreakingInfo(Module.minecraftClient.player.getId(), blockPos, Math.min(9, Math.max(0, (int)(this.breakProgress * 10.0F) - 1)));
            this.updateProgressBar();
            if (!(this.breakProgress < 1.0F) || Module.minecraftClient.world.getBlockState(blockPos).isAir()) {
               if (l >= this.nextMineTime) {
                  BlockHitResult blockHitResult2 = this.raycastOrFaceHit(blockPos);
                  if (blockHitResult2 != null) {
                     float f2 = 0.0F;
                     BlockPos blockPos3 = blockPos;
                     Rotation rotation3 = RotationUtil.getRotationToPoint(
                        83660468427462L,
                        RotationUtil.client.player.getEyePos(),
                        new Vec3d((double)blockPos3.getX() + 0.5, (double)blockPos3.getY() + 0.5, (double)blockPos3.getZ() + 0.5),
                        false
                     );
                     Rotation rotation4 = rotation3;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation4, 2));
                     this.runWithBestTool(() -> breakInstantly(blockHitResult2));
                     this.nextMineTime = l + l2;
                     this.setCurrentBreakTarget(blockPos);
                  }
               }
            }
         }
      }
   }

   public boolean isSameBed(BlockPos blockPos, BlockPos blockPos2, BlockState blockState) {
      if (blockPos.equals(blockPos2)) {
         return true;
      } else {
         BlockPos blockPos3 = this.getBedHeadPos(blockPos2, Module.minecraftClient.world.getBlockState(blockPos2));
         BlockPos bedHeadPos = this.getBedHeadPos(blockPos, blockState);
         if (blockPos3 != null && bedHeadPos != null) {
            boolean flag;
            if (!blockPos.equals(blockPos3) && !bedHeadPos.equals(blockPos2) && !bedHeadPos.equals(blockPos3)) {
               flag = false;
            } else {
               flag = true;
            }

            return flag;
         } else {
            return false;
         }
      }
   }

   public boolean isSurroundedBySolid(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         for (Direction direction : Direction.values()) {
            BlockPos blockPos2 = blockPos.offset(direction);
            if (Module.minecraftClient.world.getBlockState(blockPos2).isAir()) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.bedSideColor.getName(), this::isBedSideVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.bedLineColor.getName(), this::isBedLineVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.currentBreakSideColor.getName(), this::isCurrentBreakSideVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.currentBreakLineColor.getName(), this::isCurrentBreakLineVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.pathSideColor.getName(), this::isPathSideVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.pathLineColor.getName(), this::isPathLineVisible);
   }

   public Boolean isBedSideVisible() {
      boolean flag;
      if (!this.renderBox.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void resetBreakState() {
      this.previousToolSlot = -1;
      this.toolSwitched = false;
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.renderBox.getValue() && Module.minecraftClient.world != null) {
         if (this.blockPosArray != null) {
            for (BlockPos blockPos : this.blockPosArray) {
               if (blockPos != null) {
                  BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
                  if (blockState.getBlock() instanceof BedBlock) {
                     this.drawBlockBox(blockPos, blockState, this.bedSideColor.getValue().toAwtColor(), this.bedLineColor.getValue().toAwtColor());
                  }
               }
            }
         }

         for (BlockPos blockPos2 : this.path) {
            if (this.blockPos == null || !this.blockPos.equals(blockPos2)) {
               BlockState blockState2 = Module.minecraftClient.world.getBlockState(blockPos2);
               if (!blockState2.isAir()) {
                  this.drawBlockBox(blockPos2, blockState2, this.pathSideColor.getValue().toAwtColor(), this.pathLineColor.getValue().toAwtColor());
               }
            }
         }

         if (this.blockPos != null) {
            BlockState blockState3 = Module.minecraftClient.world.getBlockState(this.blockPos);
            if (!blockState3.isAir()) {
               this.drawBlockBox(this.blockPos, blockState3, this.currentBreakSideColor.getValue().toAwtColor(), this.currentBreakLineColor.getValue().toAwtColor());
            }
         }
      }
   }

   public BlockHitResult createFaceHitResult(BlockPos blockPos) {
      if (Module.minecraftClient.player == null) {
         return null;
      } else {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = Vec3d.ofCenter(blockPos);
         Vec3d vec3d2 = vec3d.subtract(eyePos);
         Direction opposite = Direction.getFacing(vec3d2.x, vec3d2.y, vec3d2.z).getOpposite();
         return new BlockHitResult(vec3d, opposite, blockPos, false);
      }
   }

   public static double getDistanceToBlockCenter(BlockPos blockPos) {
      return Module.minecraftClient.player.getEyePos().distanceTo(Vec3d.ofCenter(blockPos));
   }

   public BedAura() {
      super(Category.Combat, "BedAura", "Breaks enemy beds");
   }

   public Boolean isCurrentBreakSideVisible() {
      boolean flag;
      if (!this.renderBox.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isAdjacent(BlockPos blockPos, BlockPos blockPos2) {
      for (Direction direction : Direction.values()) {
         if (blockPos.offset(direction).equals(blockPos2)) {
            return true;
         }
      }

      return false;
   }

   public Boolean isPathSideVisible() {
      boolean flag;
      if (!this.renderBox.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onEnable$k() {
      this.resetCurrentBreak();
      this.dismissProgressBar();
      this.blockPosArray = null;
      this.lastTargetSearchTime = 0L;
      this.nextMineTime = 0L;
   }

   public BlockHitResult raycastOrFaceHit(BlockPos blockPos) {
      float f = 0.0F;
      BlockPos blockPos2 = blockPos;
      Rotation rotation = RotationUtil.getRotationToPoint(
         83660468427462L,
         RotationUtil.client.player.getEyePos(),
         new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5),
         false
      );
      if (BlockRaycastUtil.minecraftClient.player != null) {
         BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
      }

      long l = 73405108277363L;
      float pitch = rotation.pitch;
      float yaw = rotation.yaw;
      BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
      BlockHitResult blockHitResult2;
      if (blockHitResult != null && blockHitResult.getBlockPos().equals(blockPos)) {
         blockHitResult2 = blockHitResult;
      } else {
         blockHitResult2 = this.createFaceHitResult(blockPos);
      }

      return blockHitResult2;
   }

   @SneakyThrows
   public void runWithBestTool(Runnable runnable) {
      if (Module.minecraftClient.player != null
         && Module.minecraftClient.interactionManager != null
         && this.autoTool.getValue()
         && this.bestToolSlot != Module.minecraftClient.player.getInventory().selectedSlot) {
         int n = Module.minecraftClient.player.getInventory().selectedSlot;
         Module.minecraftClient.player.getInventory().selectedSlot = this.bestToolSlot;
         Module.minecraftClient.interactionManager.syncSelectedSlot();

         try {
            runnable.run();
         } finally {
            Module.minecraftClient.player.getInventory().selectedSlot = n;
            Module.minecraftClient.interactionManager.syncSelectedSlot();
         }
      } else {
         runnable.run();
      }
   }

   static {
      clinit$body();
   }

   public void selectBestTool(BlockState blockState) {
      if (this.autoTool.getValue() && Module.minecraftClient.player != null) {
         int n = -1;
         float f = 1.0F;

         for (int i = 0; i < 9; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
               float miningSpeedMultiplier = stack.getMiningSpeedMultiplier(blockState);
               if (stack.isSuitableFor(blockState)) {
                  miningSpeedMultiplier += 5.0F;
               }

               if (miningSpeedMultiplier > f) {
                  f = miningSpeedMultiplier;
                  n = i;
               }
            }
         }

         if (this.previousToolSlot == -1) {
            this.previousToolSlot = Module.minecraftClient.player.getInventory().selectedSlot;
         }

         if (n != -1) {
            this.bestToolSlot = n;
            boolean flag;
            if (n == this.previousToolSlot) {
               flag = false;
            } else {
               flag = true;
            }

            this.toolSwitched = flag;
         } else {
            this.bestToolSlot = Module.minecraftClient.player.getInventory().selectedSlot;
            this.toolSwitched = false;
         }
      } else {
         int n2;
         if (Module.minecraftClient.player == null) {
            n2 = 0;
         } else {
            n2 = Module.minecraftClient.player.getInventory().selectedSlot;
         }

         this.bestToolSlot = n2;
         this.toolSwitched = false;
      }
   }

   public double wrapDegrees(double d) {
      double d2 = d % 360.0;
      if (d2 >= 180.0) {
         d2 -= 360.0;
      }

      if (d2 < -180.0) {
         d2 += 360.0;
      }

      return d2;
   }

   @EventTarget
   public void onUpdateHeldItems(UpdateHeldItemsEvent updateHeldItemsEvent) {
      if (this.autoTool.getValue() && this.toolSwitched && Module.minecraftClient.player != null) {
         if (updateHeldItemsEvent.getHand() == Hand.MAIN_HAND && this.previousToolSlot != -1) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(this.previousToolSlot);
            if (!stack.isEmpty()) {
               updateHeldItemsEvent.setItemStack(stack);
            }
         }
      }
   }

   public static int decryptInt(int n) {
      int n2 = n ^ 11699 ^ 18295;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{61, -95, 88, 49, -59, 75, -83, -77};
         long l = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = CIPHER_CACHE.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               CIPHER_CACHE.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/MD", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public void dismissProgressBar() {
      if (this.progressHandle != null) {
         this.progressHandle.dismiss();
         this.progressHandle = null;
      }
   }

   public static void breakInstantly(BlockHitResult blockHitResult) {
      BlockBreakingUtil.breakInstantly(blockHitResult);
   }

   public BlockPos getNextTargetPos() {
      if (this.blockPosArray == null || Module.minecraftClient.world == null || Module.minecraftClient.player == null) {
         return null;
      } else if (this.canSeeBlock(this.blockPosArray[0])) {
         this.path.clear();
         return this.blockPosArray[0];
      } else {
         if (this.path.isEmpty()) {
            this.path = this.findPathToTarget(this.blockPosArray[0]);
         }

         while (!this.path.isEmpty() && Module.minecraftClient.world.getBlockState(this.path.getFirst()).isAir()) {
            this.path.removeFirst();
         }

         return this.path.isEmpty() ? this.getBestNeighborBlock() : this.path.getFirst();
      }
   }

   public void resetCurrentBreak() {
      this.breakProgress = 0.0F;
      this.blockPos = null;
      this.isBreaking = false;
      int n;
      if (Module.minecraftClient.player == null) {
         n = 0;
      } else {
         n = Module.minecraftClient.player.getInventory().selectedSlot;
      }

      this.bestToolSlot = n;
      this.toolSwitched = false;
   }

   public float getBreakProgressPerTick(BlockState blockState) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (this.bestToolSlot >= 0 && this.bestToolSlot < decryptInt(27340)) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(this.bestToolSlot);
            if (!stack.isEmpty()) {
               float miningSpeedMultiplier = stack.getMiningSpeedMultiplier(blockState);
               if (miningSpeedMultiplier > 1.0F && stack.isSuitableFor(blockState)) {
                  BlockState blockState2;
                  ClientWorld clientWorld;
                  BlockPos blockPos;
                  if (this.blockPos != null) {
                     ClientWorld world = Module.minecraftClient.world;
                     blockPos = this.blockPos;
                     clientWorld = world;
                     blockState2 = blockState;
                  } else {
                     blockPos = BlockPos.ORIGIN;
                     clientWorld = Module.minecraftClient.world;
                     blockState2 = blockState;
                  }

                  float hardness = blockState2.getHardness(clientWorld, blockPos);
                  if (hardness > 0.0F) {
                     return miningSpeedMultiplier / hardness / 30.0F;
                  }
               }
            }
         }

         BlockState blockState3;
         ClientPlayerEntity clientPlayerEntity;
         ClientWorld clientWorld2;
         BlockPos blockPos2;
         if (this.blockPos != null) {
            ClientWorld world2 = Module.minecraftClient.world;
            ClientPlayerEntity player = Module.minecraftClient.player;
            blockPos2 = this.blockPos;
            clientWorld2 = world2;
            clientPlayerEntity = player;
            blockState3 = blockState;
         } else {
            blockPos2 = BlockPos.ORIGIN;
            clientWorld2 = Module.minecraftClient.world;
            clientPlayerEntity = Module.minecraftClient.player;
            blockState3 = blockState;
         }

         return blockState3.calcBlockBreakingDelta(clientPlayerEntity, clientWorld2, blockPos2);
      } else {
         return 0.0F;
      }
   }

   public boolean isInRange(BlockPos blockPos) {
      boolean flag;
      if (Module.minecraftClient.player != null
         && Module.minecraftClient.player.getEyePos().distanceTo(Vec3d.ofCenter(blockPos)) <= this.range.getValue().doubleValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void startBreakingBlock(BlockHitResult blockHitResult) {
      BlockHitResult blockHitResult2 = blockHitResult;
      if (blockHitResult2 != null
         && BlockBreakingUtil.client.player != null
         && BlockBreakingUtil.client.interactionManager != null
         && BlockBreakingUtil.client.world != null) {
         BlockPos blockPos = blockHitResult2.getBlockPos();
         Direction side = blockHitResult2.getSide();
         BlockState blockState = BlockBreakingUtil.client.world.getBlockState(blockPos);
         if (!blockState.isAir() && !(blockState.getHardness(BlockBreakingUtil.client.world, blockPos) < 0.0F)) {
            if (BlockBreakingUtil.blockPos == null || !BlockBreakingUtil.blockPos.equals(blockPos) || BlockBreakingUtil.direction != side) {
               BlockBreakingUtil.abortBreak();
               BlockBreakingUtil.blockPos = blockPos.toImmutable();
               BlockBreakingUtil.direction = side;
               BlockBreakingUtil.progress = 0.0F;
            }

            if (!BlockBreakingUtil.breaking) {
               BlockBreakingUtil.swingHand(BlockBreakingUtil.client.player);
               BlockBreakingUtil.sendAction(Action.START_DESTROY_BLOCK, BlockBreakingUtil.blockPos, BlockBreakingUtil.direction);
               BlockBreakingUtil.breaking = true;
            }
         }
      }
   }

   public void resetBreaking() {
      if (this.blockPos != null && Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         Module.minecraftClient.world.setBlockBreakingInfo(Module.minecraftClient.player.getId(), this.blockPos, -1);
      }

      BlockBreakingUtil.abortBreak();
      this.dismissProgressBar();
      this.path.clear();
      this.resetCurrentBreak();
   }

   public void updateProgressBar() {
      if (this.isBreaking && !(this.breakProgress <= 0.0F)) {
         ProgressBarRenderer progressBarRenderer = Southside.INSTANCE.getProgressBarRenderer();
         if (progressBarRenderer != null) {
            if (this.progressHandle == null || !this.progressHandle.isActive()) {
               this.progressHandle = progressBarRenderer.createTask(1000, "BedAura");
            }

            this.progressHandle.setProgress((int)(Math.min(1.0F, this.breakProgress) * 1000.0F));
         }
      } else {
         this.dismissProgressBar();
      }
   }

   public boolean canSeeBlock(BlockPos blockPos) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         float f = 0.0F;
         BlockPos blockPos2 = blockPos;
         Rotation rotation = RotationUtil.getRotationToPoint(
            83660468427462L,
            RotationUtil.client.player.getEyePos(),
            new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5),
            false
         );
         if (BlockRaycastUtil.minecraftClient.player != null) {
            BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
         }

         long l = 73405108277363L;
         float pitch = rotation.pitch;
         float yaw = rotation.yaw;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
         boolean flag;
         if (blockHitResult != null && blockHitResult.getBlockPos().equals(blockPos)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return false;
      }
   }

   public Boolean isPathLineVisible() {
      boolean flag;
      if (!this.renderBox.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() != EventPhase.POST) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.interactionManager != null) {
            this.updateProgressBar();
            if (this.pauseKillAura.getValue() && KillAura.entity != null) {
               this.resetBreaking();
            } else if (this.blockPos != null && !this.isInRange(this.blockPos)) {
               this.resetBreaking();
               this.blockPosArray = null;
            } else {
               if (this.blockPosArray == null) {
                  long l = System.currentTimeMillis();
                  if (!this.isBreaking && l - this.lastTargetSearchTime >= (long)(this.miningDelay.getValue().doubleValue() * 1000.0)) {
                     this.lastTargetSearchTime = l;
                     this.blockPosArray = this.findNearbyBedPair();
                     this.path.clear();
                  }

                  if (this.blockPosArray == null) {
                     this.dismissProgressBar();
                     return;
                  }
               } else {
                  BlockState blockState = Module.minecraftClient.world.getBlockState(this.blockPosArray[0]);
                  if (!(blockState.getBlock() instanceof BedBlock)) {
                     this.resetBreaking();
                     this.blockPosArray = null;
                     return;
                  }
               }

               if (!this.isBreaking && System.currentTimeMillis() < this.nextBreakTime) {
                  this.dismissProgressBar();
               } else {
                  String currentValue = this.breakMode.getCurrentValue();

                  BlockPos blockPos = switch (currentValue) {
                     case "OnlyBed" -> this.blockPosArray[0];
                     case "Full" -> this.getNextTargetPos();
                     default -> this.getBestNeighborBlock();
                  };
                  if (blockPos == null) {
                     this.resetBreaking();
                  } else {
                     this.mineBlock(blockPos);
                  }
               }
            }
         }
      }
   }

   @SneakyThrows
   private static void clinit$body() {
      CIPHER_CACHE = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         -971946935488253408L,
         640805644988171525L,
         5904594974148482893L,
         -1480416835755970701L,
         7281470747145982364L,
         -2981644146014684420L,
         -7581837642146785775L,
         -2200901735722128054L,
         -8684676052120689959L,
         1100128684847554124L,
         -5021354556267977736L,
         -3337026797885035748L,
         -2467556461720642982L,
         1394260394871451676L,
         6583403540619923808L,
         -9125492414726534549L,
         -406823640362991030L,
         4427464254014595329L,
         2224920366996771046L
      };
      INTEGER_ARRAY = new Integer[19];
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(112758577520712L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      byte b2 = -1;
      long l = -787834116808575960L;
      byte[] bs3 = instance.doFinal(new byte[]{-11, 17, 13, 11, 125, -80, -12, 40});
      long l2 = ((long)bs3[0] & 255L) << 56
         | ((long)bs3[1] & 255L) << 48
         | ((long)bs3[2] & 255L) << 40
         | ((long)bs3[3] & 255L) << 32
         | ((long)bs3[4] & 255L) << 24
         | ((long)bs3[5] & 255L) << 16
         | ((long)bs3[6] & 255L) << 8
         | (long)bs3[7] & 255L;
      LONG_VALUE = l2;
   }
}
