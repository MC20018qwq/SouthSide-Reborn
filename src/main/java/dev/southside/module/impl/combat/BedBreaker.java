package dev.southside.module.impl.combat;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.BlockBreakingUtil;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.world.BlockRaycastUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.DyeColor;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

public class BedBreaker extends Module {
   public final List<Block> breakableBeds;
   public static final double DOUBLE_VALUE = 4.0;
   public static final double DOUBLE_VALUE2 = 4.0;
   public final NumberSetting delay;
   public final ModeSetting mode;
   public final ModeSetting heypixelPath;
   public final BooleanSetting prioritizeOverKillAura;
   public BooleanSetting autoTool;
   public BooleanSetting checkTeamsBed;
   public static final Map<Block, DyeColor> bedColorMap = new BedBreaker.BedColorMap();
   public BedBreaker.BlockBreakCandidate currentTarget;
   public BedBreaker.BlockBreakCandidate previousTarget;
   public int breakDelayTicks;
   public int previousSlot;
   public static final long[] LONG_VALUE_ARRAY = new long[]{
      -5105854851432880851L,
      4962492555224295981L,
      7297981543643174565L,
      -8990000644534773387L,
      -4262779846730277384L,
      -8829832822528071306L,
      -7866878007122140672L,
      7267006563283523791L,
      -24996924042326353L,
      9212923568710359197L,
      6187891106959158080L,
      1110445303522009011L,
      378394237731209010L,
      -1989397257718321995L,
      -8304957553949623571L
   };
   public static final Integer[] INTEGER_ARRAY = new Integer[15];
   public static final Map<Object, Object[]> cipherCache = new HashMap<>(13);

   public Boolean submitCandidate(BedBreaker.BlockBreakCandidate blockBreakCandidate, double d, boolean flag, boolean flag2) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockBreakCandidate.blockPos);
         if (!blockState.isAir() && !(blockState.getHardness(Module.minecraftClient.world, blockBreakCandidate.blockPos) < 0.0F)) {
            float f = 0.0F;
            BlockPos blockPos = blockBreakCandidate.blockPos;
            BlockPos blockPos2 = blockPos;
            Rotation rotation = RotationUtil.getRotationToPoint(
               83660468427462L,
               RotationUtil.client.player.getEyePos(),
               new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5),
               false
            );
            BlockRaycastUtil.getAnchorMarker();
            if (BlockRaycastUtil.minecraftClient.player != null) {
               BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
            }

            boolean flag3;
            label82: {
               long l = 73405108277363L;
               float pitch = rotation.pitch;
               float yaw = rotation.yaw;
               BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
               if (blockHitResult != null && blockHitResult.getType() == Type.BLOCK && blockHitResult.getBlockPos().equals(blockBreakCandidate.blockPos)) {
                  ClientPlayerEntity player = Module.minecraftClient.player;
                  f = rotation.yaw;
                  float pitch2 = rotation.pitch;
                  BlockPos blockPos3 = blockBreakCandidate.blockPos;
                  Direction side = blockHitResult.getSide();
                  long l2 = 48227507606373L;
                  Direction direction = side;
                  BlockPos blockPos4 = blockPos3;
                  float f2 = pitch2;
                  float f3 = f;
                  ClientPlayerEntity clientPlayerEntity = player;
                  PlayerEntity playerEntity = clientPlayerEntity;
                  BlockPos blockPos5 = blockPos4;
                  Direction direction2 = direction;
                  boolean flag4 = false;
                  Predicate<BlockState> blockStates2 = BlockRaycastUtil::isReplaceableBlock;
                  PlayerEntity playerEntity2 = playerEntity;
                  BlockPos blockPos6 = blockPos5;
                  Direction direction3 = direction2;
                  Predicate<BlockState> blockStates = blockStates2;
                  boolean flag5;
                  if (playerEntity2 != null && direction3 != null) {
                     BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(f3, f2, blockStates);
                     if (blockHitResult2 != null
                        && blockPos6.getX() == blockHitResult2.getBlockPos().getX()
                        && blockPos6.getY() == blockHitResult2.getBlockPos().getY()
                        && blockPos6.getZ() == blockHitResult2.getBlockPos().getZ()
                        && (direction3 == blockHitResult2.getSide() || !flag4)) {
                        flag5 = true;
                     } else {
                        flag5 = false;
                     }
                  } else {
                     flag5 = false;
                  }

                  if (flag5) {
                     flag3 = true;
                     break label82;
                  }
               }

               flag3 = false;
            }

            if (flag2 && !flag3) {
               return false;
            } else {
               double d2 = Module.minecraftClient.player.getEyePos().distanceTo(Vec3d.ofCenter(blockBreakCandidate.blockPos));
               if (!flag3 && d2 > d) {
                  return false;
               } else {
                  if (!flag && this.currentTarget != null) {
                     BedBreaker.BlockBreakCandidate currentTarget = this.currentTarget;
                     if (blockBreakCandidate.compareTo(currentTarget) >= 0) {
                        return null;
                     }
                  }

                  Rotation rotation2;
                  byte b;
                  if (!this.prioritizeOverKillAura.getValue()) {
                     b = 1;
                     rotation2 = rotation;
                  } else {
                     b = 2;
                     rotation2 = rotation;
                  }

                  Rotation rotation3 = rotation2;
                  RotationUtil.rotationCandidates.add(new Pair<>(rotation3, Integer.valueOf(b)));
                  this.currentTarget = blockBreakCandidate;
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      BlockBreakingUtil.abortBreak();
      this.restoreSelectedSlot();
      super.onDisable();
   }

   public void cancelBreaking() {
      BlockBreakingUtil.abortBreak();
      this.restoreSelectedSlot();
      this.currentTarget = null;
   }

   public int findBestToolSlot(BlockState blockState) {
      if (Module.minecraftClient.player == null) {
         return -1;
      } else {
         int n = -1;
         float f = 1.0F;

         for (int i = 0; i < 9; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
               float miningSpeedMultiplier = stack.getMiningSpeedMultiplier(blockState);
               if (miningSpeedMultiplier > f) {
                  f = miningSpeedMultiplier;
                  n = i;
               }
            }
         }

         return n;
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
         BlockRaycastUtil.getAnchorMarker();
         if (BlockRaycastUtil.minecraftClient.player != null) {
            BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
         }

         long l = 73405108277363L;
         float pitch = rotation.pitch;
         float yaw = rotation.yaw;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
         if (blockHitResult != null && blockHitResult.getType() == Type.BLOCK && blockHitResult.getBlockPos().equals(blockPos)) {
            ClientPlayerEntity player = Module.minecraftClient.player;
            f = rotation.yaw;
            float pitch2 = rotation.pitch;
            Direction side = blockHitResult.getSide();
            long l2 = 48227507606373L;
            Direction direction = side;
            float f2 = pitch2;
            float f3 = f;
            ClientPlayerEntity clientPlayerEntity = player;
            PlayerEntity playerEntity = clientPlayerEntity;
            BlockPos blockPos3 = blockPos;
            Direction direction2 = direction;
            boolean flag = false;
            Predicate<BlockState> blockStates = BlockRaycastUtil::isReplaceableBlock;
            PlayerEntity playerEntity2 = playerEntity;
            BlockPos blockPos4 = blockPos3;
            Direction direction3 = direction2;
            Predicate<BlockState> blockStates2 = blockStates;
            boolean flag2;
            if (playerEntity2 != null && direction3 != null) {
               BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(f3, f2, blockStates2);
               if (blockHitResult2 != null
                  && blockPos4.getX() == blockHitResult2.getBlockPos().getX()
                  && blockPos4.getY() == blockHitResult2.getBlockPos().getY()
                  && blockPos4.getZ() == blockHitResult2.getBlockPos().getZ()
                  && (direction3 == blockHitResult2.getSide() || !flag)) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }
            } else {
               flag2 = false;
            }

            if (flag2) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public double getBreakTime(BlockPos blockPos) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         if (blockState.isAir()) {
            return Double.MAX_VALUE;
         } else {
            float hardness = blockState.getHardness(Module.minecraftClient.world, blockPos);
            if (hardness < 0.0F) {
               return Double.MAX_VALUE;
            } else {
               float f = 1.0F;

               for (int i = 0; i < 9; i++) {
                  ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
                  if (!stack.isEmpty()) {
                     float miningSpeedMultiplier = stack.getMiningSpeedMultiplier(blockState);
                     if (miningSpeedMultiplier > f) {
                        f = miningSpeedMultiplier;
                     }
                  }
               }

               return (double)(hardness / f);
            }
         }
      } else {
         return Double.MAX_VALUE;
      }
   }

   public boolean isTeammateBed(Block block) {
      if (!this.breakableBeds.contains(block)) {
         return true;
      } else {
         DyeColor dyeColor = this.getDyeColor(Module.minecraftClient.player.getInventory().getArmorStack(0));
         if (dyeColor == null) {
            return false;
         } else {
            DyeColor dyeColor2 = bedColorMap.get(block);
            if (dyeColor2 == null) {
               return false;
            } else {
               return !this.checkTeamsBed.getValue() ? false : dyeColor2.equals(dyeColor);
            }
         }
      }
   }

   public boolean isPathToBed(List<BlockPos> blockPoses, BlockPos blockPos) {
      if (blockPos == null) {
         return false;
      } else {
         for (BlockPos blockPos2 : blockPoses) {
            BlockPos digThroughPos = this.getDigThroughPos(blockPos2);
            if (digThroughPos != null && digThroughPos.equals(blockPos)) {
               return true;
            }
         }

         return false;
      }
   }

   public List<BlockPos> findPathBlocks(BlockPos blockPos, BlockPos blockPos2) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
         ArrayList<BlockPos> blockPoses2 = new ArrayList<>();
         ArrayList<BlockPos> blockPoses = new ArrayList<>();
         blockPoses.add(blockPos2);

         while (!blockPoses.isEmpty()) {
            BlockPos blockPos3 = blockPoses.removeFirst();
            if (!blockPos3.equals(blockPos) && !blockPoses2.contains(blockPos3)) {
               BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos3);
               if (!blockState.isAir() && !this.breakableBeds.contains(blockState.getBlock())) {
                  blockPoses2.add(blockPos3.toImmutable());
               }

               for (Direction direction : Direction.values()) {
                  BlockPos blockPos4 = blockPos3.offset(direction);
                  if (!blockPos4.equals(blockPos) && !blockPoses2.contains(blockPos4) && !blockPoses.contains(blockPos4) && this.blocksLineOfSight(blockPos4, eyePos, vec3d)) {
                     blockPoses.add(blockPos4);
                  }
               }
            }
         }

         return blockPoses2;
      } else {
         return Collections.emptyList();
      }
   }

   public static int decryptInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 14008;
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
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/MK", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public void switchToBestTool(BlockPos blockPos) {
      if (this.autoTool.getValue()) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
            BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
            if (!blockState.isAir()) {
               int n = this.findBestToolSlot(blockState);
               if (n != -1 && n != Module.minecraftClient.player.getInventory().selectedSlot) {
                  this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                  Module.minecraftClient.player.getInventory().selectedSlot = n;
               }
            }
         }
      }
   }

   public BlockPos getBedHead(BlockPos blockPos, BlockState blockState) {
      if (!(blockState.getBlock() instanceof BedBlock)) {
         return null;
      } else {
         Direction direction = blockState.get(BedBlock.FACING);
         BedPart bedPart = blockState.get(BedBlock.PART);
         BlockPos blockPos2;
         if (bedPart == BedPart.HEAD) {
            blockPos2 = blockPos.toImmutable();
         } else {
            blockPos2 = blockPos.offset(direction).toImmutable();
         }

         return blockPos2;
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() != EventPhase.POST) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.interactionManager != null) {
            BlockRaycastUtil.getAnchorMarker();
            if (BlockRaycastUtil.minecraftClient.player != null) {
               BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
            }

            this.previousTarget = this.currentTarget;
            this.updateTarget();
            if (this.previousTarget != null && this.currentTarget == null) {
               BlockBreakingUtil.abortBreak();
               this.restoreSelectedSlot();
            } else {
               if (this.previousTarget != this.currentTarget && this.delay.getValue().intValue() > 0) {
                  BlockBreakingUtil.abortBreak();
                  this.breakDelayTicks = this.delay.getValue().intValue();
               }

               if (this.breakDelayTicks > 0) {
                  this.breakDelayTicks--;
               } else if (this.currentTarget == null) {
                  BlockBreakingUtil.abortBreak();
                  this.restoreSelectedSlot();
               } else {
                  BlockState blockState = Module.minecraftClient.world.getBlockState(this.currentTarget.blockPos);
                  if (!blockState.isAir()) {
                     float f = 0.0F;
                     BlockPos blockPos = this.currentTarget.blockPos;
                     BlockPos blockPos2 = blockPos;
                     Rotation rotation = RotationUtil.getRotationToPoint(
                        83660468427462L,
                        RotationUtil.client.player.getEyePos(),
                        new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5),
                        false
                     );
                     Rotation rotation2;
                     byte b;
                     if (!this.prioritizeOverKillAura.getValue()) {
                        b = 1;
                        rotation2 = rotation;
                     } else {
                        b = 2;
                        rotation2 = rotation;
                     }

                     Rotation rotation3 = rotation2;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation3, Integer.valueOf(b)));
                     long l = 73405108277363L;
                     float pitch = rotation.pitch;
                     float yaw = rotation.yaw;
                     BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
                     if (blockHitResult != null && blockHitResult.getType() == Type.BLOCK) {
                        if (blockHitResult.getBlockPos().equals(this.currentTarget.blockPos)) {
                           ClientPlayerEntity player = Module.minecraftClient.player;
                           f = rotation.yaw;
                           float pitch2 = rotation.pitch;
                           BlockPos blockPos3 = this.currentTarget.blockPos;
                           Direction side = blockHitResult.getSide();
                           long l2 = 48227507606373L;
                           Direction direction = side;
                           BlockPos blockPos4 = blockPos3;
                           float f2 = pitch2;
                           float f3 = f;
                           ClientPlayerEntity clientPlayerEntity = player;
                           PlayerEntity playerEntity = clientPlayerEntity;
                           BlockPos blockPos5 = blockPos4;
                           Direction direction2 = direction;
                           boolean flag = false;
                           Predicate<BlockState> blockStates2 = BlockRaycastUtil::isReplaceableBlock;
                           PlayerEntity playerEntity2 = playerEntity;
                           BlockPos blockPos6 = blockPos5;
                           Direction direction3 = direction2;
                           Predicate<BlockState> blockStates = blockStates2;
                           boolean flag2;
                           if (playerEntity2 != null && direction3 != null) {
                              BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(f3, f2, blockStates);
                              if (blockHitResult2 != null
                                 && blockPos6.getX() == blockHitResult2.getBlockPos().getX()
                                 && blockPos6.getY() == blockHitResult2.getBlockPos().getY()
                                 && blockPos6.getZ() == blockHitResult2.getBlockPos().getZ()
                                 && (direction3 == blockHitResult2.getSide() || !flag)) {
                                 flag2 = true;
                              } else {
                                 flag2 = false;
                              }
                           } else {
                              flag2 = false;
                           }

                           if (flag2) {
                              this.switchToBestTool(this.currentTarget.blockPos);
                              BlockBreakingUtil.breakBlock2(blockHitResult, false);
                              return;
                           }
                        }

                        if (this.isInstantMode() || this.isHeypixelMode()) {
                           BlockHitResult blockHitResult3 = this.createHitResult(this.currentTarget.blockPos);
                           if (blockHitResult3 != null) {
                              this.switchToBestTool(this.currentTarget.blockPos);
                              BlockBreakingUtil.breakBlock2(blockHitResult3, false);
                           }
                        }
                     } else {
                        if (this.isInstantMode() || this.isHeypixelMode()) {
                           BlockHitResult blockHitResult4 = this.createHitResult(this.currentTarget.blockPos);
                           if (blockHitResult4 != null) {
                              this.switchToBestTool(this.currentTarget.blockPos);
                              BlockBreakingUtil.breakBlock2(blockHitResult4, false);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public BlockHitResult createHitResult(BlockPos blockPos) {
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

   public static double distanceToBlockCenter(Vec3d vec3d, BlockPos blockPos) {
      return vec3d.distanceTo(Vec3d.ofCenter(blockPos));
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.currentTarget != null && Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         Box box = new Box(this.currentTarget.blockPos);
         Color color = new Color(0, 255, 0, 255);
         Box box2 = box;
         double maxZ = box2.maxZ;
         double maxY = box2.maxY;
         double maxX = box2.maxX;
         double minZ = box2.minZ;
         double minY = box2.minY;
         double minX = box2.minX;
         int n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color).vertex();
         int n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color).vertex();
         int n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color).vertex();
         int n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
         int n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color).vertex();
         int n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
         int n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
         int n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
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
   }

   public void restoreSelectedSlot() {
      if (this.previousSlot != -1 && Module.minecraftClient.player != null) {
         Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
         this.previousSlot = -1;
      }
   }

   public BlockPos getDigThroughPos(BlockPos blockPos) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         BedBreaker.BedInfo bedInfo = this.getBedInfo(blockPos, blockState);
         if (bedInfo == null) {
            return null;
         } else {
            BlockPos blockPos2;
            if (this.heypixelPath.getValue() == 1) {
               blockPos2 = bedInfo.blockPos.offset(bedInfo.direction);
            } else {
               blockPos2 = bedInfo.blockPos.up();
            }

            BlockPos blockPos3;
            if (this.isBreakable(blockPos2)) {
               blockPos3 = blockPos2.toImmutable();
            } else {
               blockPos3 = null;
            }

            return blockPos3;
         }
      } else {
         return null;
      }
   }

   public boolean isHeypixelMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Heypixel";
      ModeSetting modeSetting = mode;
      String str = "Heypixel";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public void updateTarget() {
      List<BlockPos> blockPoses = this.findNearbyBeds();
      this.validateCurrentTarget(blockPoses);
      if (!blockPoses.isEmpty()) {
         double d = 4.0;
         double d2 = Math.min(d, 4.0);
         boolean flag = false;
         if (this.isInstantMode()) {
            for (BlockPos blockPosIterator : blockPoses) {
               if (Boolean.TRUE.equals(this.submitCandidate(new BedBreaker.BlockBreakCandidate(blockPosIterator, true), d2, false, false))) {
                  flag = true;
                  break;
               }
            }
         } else {
            for (BlockPos blockPos : blockPoses) {
               if (this.canSeeBlock(blockPos) && Boolean.TRUE.equals(this.submitCandidate(new BedBreaker.BlockBreakCandidate(blockPos, true), d2, false, true))) {
                  flag = true;
                  break;
               }
            }
         }

         if (!flag && this.currentTarget == null) {
            if (this.isInstantMode()) {
               if (!blockPoses.isEmpty()) {
                  this.submitCandidate(new BedBreaker.BlockBreakCandidate(blockPoses.getFirst(), true), d, false, false);
               }
            } else if (this.isHeypixelMode()) {
               boolean flag2 = false;

               for (BlockPos blockPos2 : blockPoses) {
                  BlockPos digThroughPos = this.getDigThroughPos(blockPos2);
                  if (digThroughPos != null) {
                     flag2 = true;
                     this.submitCandidate(new BedBreaker.BlockBreakCandidate(digThroughPos, false), d, false, false);
                     if (this.currentTarget != null) {
                        return;
                     }
                  }
               }

               if (!flag2) {
                  this.submitCandidate(new BedBreaker.BlockBreakCandidate(blockPoses.getFirst(), true), d, false, false);
               }
            } else {
               if (this.isLegitMode()) {
                  for (BlockPos blockPos3 : blockPoses) {
                     this.submitPathCandidate(blockPos3, d, d2);
                  }
               }
            }
         }
      }
   }

   public boolean isInstantMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Instant";
      ModeSetting modeSetting = mode;
      String str = "Instant";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public List<BlockPos> findNearbyBeds() {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         double d = 4.0;
         int n = (int)Math.ceil(d);
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         ArrayList<BlockPos> blockPoses = new ArrayList<>();
         HashSet hashSet = new HashSet();

         for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
               for (int k = -n; k <= n; k++) {
                  BlockPos blockPos = BlockPos.ofFloored(
                     Module.minecraftClient.player.getX() + (double)i,
                     Module.minecraftClient.player.getY() + (double)j,
                     Module.minecraftClient.player.getZ() + (double)k
                  );
                  BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
                  if (blockState.getBlock() instanceof BedBlock && !this.isTeammateBed(blockState.getBlock())) {
                     BlockPos bedHead = this.getBedHead(blockPos, blockState);
                     if (bedHead != null && hashSet.add(bedHead.asLong())) {
                        double d2 = eyePos.distanceTo(Vec3d.ofCenter(bedHead));
                        if (!(d2 > d)) {
                           blockPoses.add(bedHead.toImmutable());
                        }
                     }
                  }
               }
            }
         }

         blockPoses.sort(Comparator.comparingDouble(var1 -> distanceToBlockCenter(eyePos, var1)));
         return blockPoses;
      } else {
         return Collections.emptyList();
      }
   }

   public BedBreaker(long l) {
      super(Category.Combat, "BedBreaker", "Breaks beds");
      l = 60396036852150L ^ l;
      Block[] blocks = new Block[decryptInt(24349, 7804761084580904343L ^ l)];
      blocks[0] = Blocks.WHITE_BED;
      blocks[1] = Blocks.ORANGE_BED;
      blocks[2] = Blocks.MAGENTA_BED;
      blocks[3] = Blocks.LIGHT_BLUE_BED;
      blocks[4] = Blocks.YELLOW_BED;
      blocks[5] = Blocks.LIME_BED;
      blocks[decryptInt(2807, 7953567899713497212L ^ l)] = Blocks.PINK_BED;
      blocks[decryptInt(30001, 5098511469951424433L ^ l)] = Blocks.GRAY_BED;
      blocks[decryptInt(3499, 6780323284950183719L ^ l)] = Blocks.LIGHT_GRAY_BED;
      blocks[decryptInt(30555, 1109534127681967573L ^ l)] = Blocks.CYAN_BED;
      blocks[decryptInt(16752, 3560116947075638271L ^ l)] = Blocks.PURPLE_BED;
      blocks[decryptInt(11548, 2990612777461796766L ^ l)] = Blocks.BLUE_BED;
      blocks[decryptInt(5626, 2096059304186967922L ^ l)] = Blocks.BROWN_BED;
      blocks[decryptInt(27174, 5742172485515282597L ^ l)] = Blocks.GREEN_BED;
      blocks[decryptInt(17813, 2955877920642574100L ^ l)] = Blocks.RED_BED;
      blocks[decryptInt(918, 8559095711379939601L ^ l)] = Blocks.BLACK_BED;
      this.breakableBeds = new ArrayList<>(Arrays.asList(blocks));
      this.delay = new NumberSetting("Delay", 0, 0, decryptInt(22993, 7395529070667938647L ^ l), 1);
      this.mode = new ModeSetting("Mode", "Instant", "Instant", "Legit", "Heypixel");
      this.heypixelPath = new ModeSetting("Heypixel Path", "Top", "Top", "Forward");
      this.prioritizeOverKillAura = new BooleanSetting("Prioritize Over KillAura", false);
      this.autoTool = new BooleanSetting("Auto Tool", true);
      this.checkTeamsBed = new BooleanSetting("Check Teams Bed", true);
      this.previousSlot = -1;
   }

   public void submitPathCandidate(BlockPos blockPos, double d, double d2) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
         Rotation rotationToPoint = RotationUtil.getRotationToPoint(83660468427462L, eyePos, vec3d, false);
         if (BlockRaycastUtil.minecraftClient.player != null) {
            BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
         }

         long l = 73405108277363L;
         float pitch = rotationToPoint.pitch;
         float yaw = rotationToPoint.yaw;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
         if (blockHitResult != null && blockHitResult.getType() == Type.BLOCK) {
            BlockPos blockPos2 = blockHitResult.getBlockPos();
            if (!blockPos2.equals(blockPos)) {
               List<BlockPos> blockPoses = this.findPathBlocks(blockPos, blockPos2);
               double d3 = 0.0;

               for (BlockPos blockPos3 : blockPoses) {
                  BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos3);
                  if (!blockState.isAir()) {
                     d3 += this.getBreakTime(blockPos3);
                  }
               }

               this.submitCandidate(new BedBreaker.BlockBreakCandidate(blockPos2, false, d3), d2, false, false);
            }
         }
      }
   }

   public boolean isBreakable(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         boolean flag;
         if (!blockState.isAir() && blockState.getHardness(Module.minecraftClient.world, blockPos) >= 0.0F) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public BedBreaker.BedInfo getBedInfo(BlockPos blockPos, BlockState blockState) {
      if (!(blockState.getBlock() instanceof BedBlock)) {
         return null;
      } else {
         Direction direction = blockState.get(BedBlock.FACING);
         BlockPos bedHead = this.getBedHead(blockPos, blockState);
         return bedHead == null ? null : new BedBreaker.BedInfo(bedHead, direction);
      }
   }

   public boolean blocksLineOfSight(BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
      BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
      if (blockState.isAir()) {
         return false;
      } else {
         VoxelShape collisionShape = blockState.getCollisionShape(Module.minecraftClient.world, blockPos);
         if (collisionShape.isEmpty()) {
            return false;
         } else {
            Box box = collisionShape.getBoundingBox().offset(blockPos);
            return box.raycast(vec3d, vec3d2).isPresent();
         }
      }
   }

   public DyeColor getDyeColor(ItemStack itemStack) {
      if (itemStack.isIn(ItemTags.DYEABLE) && itemStack.getItem() instanceof ArmorItem) {
         int color = DyedColorComponent.getColor(itemStack, 0);

         for (DyeColor dyeColor : DyeColor.values()) {
            if (color == dyeColor.getEntityColor()) {
               return dyeColor;
            }
         }
      }

      return null;
   }

   public void validateCurrentTarget(List list) {
      if (this.currentTarget != null) {
         if (this.currentTarget.isBed && !list.contains(this.currentTarget.blockPos)) {
            this.cancelBreaking();
         } else if (this.isHeypixelMode() && !this.currentTarget.isBed && !this.isPathToBed(list, this.currentTarget.blockPos)) {
            this.cancelBreaking();
         } else {
            BedBreaker.BlockBreakCandidate currentTarget = this.currentTarget;
            double d = 4.0;
            boolean legitMode = this.isLegitMode();
            double d2 = 4.0;
            BedBreaker.BlockBreakCandidate blockBreakCandidate = currentTarget;
            Boolean booleanValue = this.submitCandidate(blockBreakCandidate, d2, true, legitMode);
            if (booleanValue == Boolean.FALSE) {
               this.cancelBreaking();
            }
         }
      }
   }

   public boolean isLegitMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Legit";
      ModeSetting modeSetting = mode;
      String str = "Legit";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public static class BedColorMap extends HashMap<Block, DyeColor> {
      BedColorMap() {
         this.put(Blocks.WHITE_BED, DyeColor.WHITE);
         this.put(Blocks.ORANGE_BED, DyeColor.ORANGE);
         this.put(Blocks.MAGENTA_BED, DyeColor.MAGENTA);
         this.put(Blocks.LIGHT_BLUE_BED, DyeColor.LIGHT_BLUE);
         this.put(Blocks.YELLOW_BED, DyeColor.YELLOW);
         this.put(Blocks.LIME_BED, DyeColor.LIME);
         this.put(Blocks.PINK_BED, DyeColor.PINK);
         this.put(Blocks.GRAY_BED, DyeColor.GRAY);
         this.put(Blocks.LIGHT_GRAY_BED, DyeColor.LIGHT_GRAY);
         this.put(Blocks.CYAN_BED, DyeColor.CYAN);
         this.put(Blocks.PURPLE_BED, DyeColor.PURPLE);
         this.put(Blocks.BLUE_BED, DyeColor.BLUE);
         this.put(Blocks.BROWN_BED, DyeColor.BROWN);
         this.put(Blocks.GREEN_BED, DyeColor.GREEN);
         this.put(Blocks.RED_BED, DyeColor.RED);
         this.put(Blocks.BLACK_BED, DyeColor.BLACK);
      }
   }

   public static class BedInfo {
      public final BlockPos blockPos;
      public final Direction direction;

      BedInfo(BlockPos blockPos, Direction direction) {
         this.blockPos = blockPos;
         this.direction = direction;
      }
   }

   public static class BlockBreakCandidate implements Comparable<BedBreaker.BlockBreakCandidate> {
      public final BlockPos blockPos;
      public final boolean isBed;
      public final double breakTime;

      BlockBreakCandidate(BlockPos blockPos, boolean flag, double d) {
         this.blockPos = blockPos;
         this.isBed = flag;
         this.breakTime = d;
      }

      BlockBreakCandidate(BlockPos blockPos, boolean flag) {
         this(blockPos, flag, 0.0);
      }

      public int compareTo(BedBreaker.BlockBreakCandidate blockBreakCandidate) {
         if (this.isBed && !blockBreakCandidate.isBed) {
            return -1;
         } else {
            return !this.isBed && blockBreakCandidate.isBed ? 1 : Double.compare(this.breakTime, blockBreakCandidate.breakTime);
         }
      }
   }
}
