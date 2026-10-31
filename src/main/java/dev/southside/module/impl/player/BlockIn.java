package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Pair;
import dev.southside.util.TimerUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.MoveFixMode;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import lombok.SneakyThrows;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class BlockIn extends Module {
   public NumberSetting delay = new NumberSetting("Delay", 50.0, 0.0, 20288, 6821, 10986, 500.0, 10.0);
   public BooleanSetting autoCenter = new BooleanSetting("AutoCenter", false);
   public static final double DOUBLE_VALUE = 0.15;
   public static final List<Direction> horizontalDirections = List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
   public static final Direction[] DIRECTION_ARRAY = new Direction[]{Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
   public static final int INT_VALUE = 6;
   public final TimerUtil placeTimer = new TimerUtil();
   public BlockIn.BlockInState state = BlockIn.BlockInState.DONE;
   public BlockPos blockPos;
   public BlockPos blockPos2;
   public Direction direction;
   public final List<BlockPos> columnsToFill = new ArrayList<>();
   public BlockIn.BlockInPlacement placement;
   public int placeAttempts;
   public boolean jumpKeyPressed;
   public boolean jumpKeyHeld;
   public boolean finished;
   public boolean autoCentering;

   public void startJump() {
      if (!this.jumpKeyPressed && Module.minecraftClient.player.isOnGround()) {
         Module.minecraftClient.options.jumpKey.setPressed(true);
         this.jumpKeyPressed = true;
         this.jumpKeyHeld = true;
         this.placeTimer.reset();
      } else {
         if (this.jumpKeyHeld && (!Module.minecraftClient.player.isOnGround() || this.placeTimer.hasPassed(150L))) {
            Module.minecraftClient.options.jumpKey.setPressed(false);
            this.jumpKeyHeld = false;
         }

         if (this.jumpKeyPressed && !Module.minecraftClient.player.isOnGround()) {
            this.setState(BlockIn.BlockInState.PLACE_THIRD);
         }
      }
   }

   public void onPlacementTimeout() {
      BlockPos blockPos;
      if (this.placement != null) {
         blockPos = this.placement.targetPos;
      } else {
         blockPos = null;
      }

      this.placement = null;
      this.placeAttempts = 0;
      this.placeTimer.reset();
      if (this.state == BlockIn.BlockInState.PLACE_COLUMNS && blockPos != null) {
         this.columnsToFill.remove(blockPos);
         if (this.columnsToFill.isEmpty()) {
            BlockIn.BlockInState blockInState;
            if (!this.finished) {
               blockInState = BlockIn.BlockInState.JUMP;
            } else {
               blockInState = BlockIn.BlockInState.DONE;
            }

            this.setState(blockInState);
         }
      } else if (this.state == BlockIn.BlockInState.PLACE_THIRD) {
         this.setState(BlockIn.BlockInState.PLACE_HEAD);
      } else {
         if (this.state == BlockIn.BlockInState.PLACE_HEAD) {
            this.resetState();
         }
      }
   }

   public void setState(BlockIn.BlockInState blockInState) {
      this.placement = null;
      this.placeAttempts = 0;
      this.placeTimer.reset();
      if (blockInState == BlockIn.BlockInState.DONE) {
         this.resetState();
      } else {
         this.state = blockInState;
      }
   }

   public void resetState() {
      this.state = BlockIn.BlockInState.DONE;
      this.placement = null;
      this.placeAttempts = 0;
      this.placeTimer.reset();
      if (this.jumpKeyHeld) {
         Module.minecraftClient.options.jumpKey.setPressed(false);
         this.jumpKeyHeld = false;
      }

      this.setEnabledSilently(false);
   }

   public BlockIn.BlockInPlacement findPlacement(BlockPos blockPos, BlockPos blockPos2, Direction direction) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (!this.isReplaceable(blockPos)) {
            return null;
         } else {
            if (blockPos2 != null && direction != null && this.isSolidSupport(blockPos2)) {
               Rotation rotationToFace = RotationUtil.getRotationToFace(blockPos2, direction);
               if (rotationToFace != null) {
                  return new BlockIn.BlockInPlacement(blockPos, blockPos2, direction, rotationToFace);
               }
            }

            for (Direction direction2 : DIRECTION_ARRAY) {
               BlockPos blockPos3 = blockPos.offset(direction2.getOpposite());
               if (this.isSolidSupport(blockPos3)) {
                  Rotation rotationToFace2 = RotationUtil.getRotationToFace(blockPos3, direction2);
                  if (rotationToFace2 != null) {
                     return new BlockIn.BlockInPlacement(blockPos, blockPos3, direction2, rotationToFace2);
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public void aimAtCenter() {
      if (Module.minecraftClient.player != null) {
         double d = (double)this.blockPos.getX() + 0.5;
         double d2 = (double)this.blockPos.getZ() + 0.5;
         double x = d - Module.minecraftClient.player.getX();
         double z = d2 - Module.minecraftClient.player.getZ();
         double d3 = Math.sqrt(x * x + z * z);
         if (d3 <= 0.15) {
            this.autoCentering = false;
            this.setState(BlockIn.BlockInState.PLACE_COLUMNS);
         } else {
            Vec3d eyePos = Module.minecraftClient.player.getEyePos();
            Vec3d vec3d = new Vec3d(d, eyePos.y, d2);
            Vec3d vec3d2 = eyePos;
            Vec3d vec3d3 = vec3d;
            double d4 = vec3d3.getX() - vec3d2.x;
            double d5 = vec3d3.getY() - vec3d2.y;
            double d6 = vec3d3.getZ() - vec3d2.z;
            double d7 = Math.sqrt(d4 * d4 + d6 * d6);
            float f = (float)(Math.atan2(d6, d4) * 180.0 / Math.PI) - 90.0F;
            float f2 = (float)(-(Math.atan2(d5, d7) * 180.0 / Math.PI));
            Rotation rotation = new Rotation(f, f2);
            if (rotation != null) {
               MoveFixMode moveFixMode = MoveFixMode.Strict;
               Rotation rotation2 = rotation;
               MoveFixMode moveFixMode2 = moveFixMode;
               Rotation rotation3 = rotation2;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
               RotationUtil.ddr$3 = moveFixMode2;
            }
         }
      }
   }

   public void onEnable() {
      StealerB.getObfuscatedState();
      if (Module.minecraftClient.player != null) {
         this.blockPos = Module.minecraftClient.player.getBlockPos();
         this.blockPos2 = this.blockPos.up(2);
         this.columnsToFill.clear();
         this.buildColumnList();
         this.direction = null;
         this.placement = null;
         this.placeAttempts = 0;
         this.jumpKeyPressed = false;
         this.autoCentering = false;
         this.placeTimer.reset();
         boolean flag;
         if (Module.minecraftClient.world != null && !this.isReplaceable(this.blockPos2)) {
            flag = true;
         } else {
            flag = false;
         }

         this.finished = flag;
         if (this.autoCenter.getValue()) {
            this.state = BlockIn.BlockInState.CENTER;
            this.autoCentering = true;
         } else {
            this.state = BlockIn.BlockInState.PLACE_COLUMNS;
         }
      }
   }

   public void buildColumnList() {
      StealerB.getObfuscatedState();
      this.columnsToFill.clear();
      Direction horizontalFacing = Module.minecraftClient.player.getHorizontalFacing();
      this.columnsToFill.add(this.blockPos.offset(horizontalFacing));

      for (Direction direction : horizontalDirections) {
         if (direction != horizontalFacing) {
            this.columnsToFill.add(this.blockPos.offset(direction));
         }
      }

      this.columnsToFill.add(this.blockPos.offset(horizontalFacing).up());

      for (Direction direction2 : horizontalDirections) {
         if (direction2 != horizontalFacing) {
            this.columnsToFill.add(this.blockPos.offset(direction2).up());
         }
      }
   }

   public boolean isSolidSupport(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         if (blockState.isAir()) {
            return false;
         } else {
            Block block = blockState.getBlock();
            boolean flag;
            if (block != Blocks.WATER && block != Blocks.LAVA) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }
      }
   }

   public int findBlockSlot() {
      if (Module.minecraftClient.player == null) {
         return -1;
      } else {
         for (int i = 0; i < 9; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (this.isValidBlockItem(stack)) {
               return i;
            }
         }

         return -1;
      }
   }

   @Override
   public void onEnable$k() {
      super.onEnable$k();
      this.onEnable();
   }

   public void placeThirdColumn() {
      if (this.findBlockSlot() == -1) {
         this.resetState();
      } else if (this.placement != null) {
         long l = 77685064545388L;
         Rotation rotation = this.placement.rotation;
         Rotation rotation2 = rotation;
         Rotation rotation3 = rotation2;
         RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> clazz = StrafeFix.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         RotationUtil.ddr$3 = ((StrafeFix)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow())
            .resolveMoveFixMode();
      } else if (this.placeTimer.hasPassed(this.delay.getValue().longValue())) {
         if (this.direction == null) {
            this.direction = this.findBestDirection();
            if (this.direction == null) {
               this.resetState();
               return;
            }
         }

         BlockPos blockPos = this.blockPos.offset(this.direction).up(2);
         if (!this.isReplaceable(blockPos)) {
            this.setState(BlockIn.BlockInState.PLACE_HEAD);
         } else {
            BlockPos blockPos2 = this.blockPos.offset(this.direction).up(1);
            BlockIn.BlockInPlacement blockInPlacement = this.findPlacement(blockPos, blockPos2, Direction.UP);
            if (blockInPlacement == null) {
               blockInPlacement = this.findPlacement(blockPos, null, null);
            }

            if (blockInPlacement == null) {
               this.setState(BlockIn.BlockInState.PLACE_HEAD);
            } else {
               this.applyPlacement(blockInPlacement);
            }
         }
      }
   }

   public BlockIn() {
      super(Category.Player, "BlockIn");
   }

   @Override
   public void onDisable() {
      StealerB.getObfuscatedState();
      super.onDisable();
      this.state = BlockIn.BlockInState.DONE;
      this.blockPos = null;
      this.blockPos2 = null;
      this.direction = null;
      this.columnsToFill.clear();
      this.placement = null;
      this.placeAttempts = 0;
      this.jumpKeyPressed = false;
      if (this.jumpKeyHeld) {
         Module.minecraftClient.options.jumpKey.setPressed(false);
      }

      this.jumpKeyHeld = false;
      this.finished = false;
      this.autoCentering = false;
      this.placeTimer.reset();
   }

   @EventTarget
   @SneakyThrows
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (this.placement != null) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.interactionManager != null) {
            if (this.findBlockSlot() == -1) {
               this.resetState();
            } else {
               Rotation currentRotation = RotationUtil.getCurrentRotation();
               if (currentRotation != null) {
                  BlockRaycastUtil.getAnchorMarker();
                  if (BlockRaycastUtil.minecraftClient.player != null) {
                     BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
                  }

                  long l = 48227507606373L;
                  Direction direction = this.placement.direction;
                  BlockPos supportPos = this.placement.supportPos;
                  float pitch = currentRotation.pitch;
                  float yaw = currentRotation.yaw;
                  ClientPlayerEntity player = Module.minecraftClient.player;
                  PlayerEntity playerEntity = player;
                  BlockPos blockPos = supportPos;
                  Direction direction2 = direction;
                  boolean flag = true;
                  Predicate<BlockState> blockStates2 = BlockRaycastUtil::isReplaceableBlock;
                  PlayerEntity playerEntity2 = playerEntity;
                  BlockPos blockPos2 = blockPos;
                  Direction direction3 = direction2;
                  Predicate<BlockState> blockStates = blockStates2;
                  boolean flag2;
                  if (playerEntity2 != null && direction3 != null) {
                     BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, blockStates);
                     if (blockHitResult != null
                        && blockPos2.getX() == blockHitResult.getBlockPos().getX()
                        && blockPos2.getY() == blockHitResult.getBlockPos().getY()
                        && blockPos2.getZ() == blockHitResult.getBlockPos().getZ()
                        && (direction3 == blockHitResult.getSide() || !flag)) {
                        flag2 = true;
                     } else {
                        flag2 = false;
                     }
                  } else {
                     flag2 = false;
                  }

                  if (!flag2) {
                     this.placeAttempts++;
                     if (this.placeAttempts >= 6) {
                        this.onPlacementTimeout();
                     }
                  } else {
                     long l2 = 73405108277363L;
                     float pitch2 = currentRotation.pitch;
                     float yaw2 = currentRotation.yaw;
                     BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(yaw2, pitch2, BlockRaycastUtil::isReplaceableBlock);
                     if (blockHitResult2 == null) {
                        this.placeAttempts++;
                        if (this.placeAttempts >= 6) {
                           this.onPlacementTimeout();
                        }
                     } else {
                        int blockSlot = this.findBlockSlot();
                        if (blockSlot == -1) {
                           this.resetState();
                        } else {
                           int n = Module.minecraftClient.player.getInventory().selectedSlot;
                           BlockPos targetPos = this.placement.targetPos;
                           Module.minecraftClient.player.getInventory().selectedSlot = blockSlot;

                           boolean flag3;
                           try {
                              flag3 = Module.minecraftClient
                                 .interactionManager
                                 .interactBlock(Module.minecraftClient.player, Hand.MAIN_HAND, blockHitResult2)
                                 .isAccepted();
                              if (flag3) {
                                 Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                              }
                           } finally {
                              Module.minecraftClient.player.getInventory().selectedSlot = n;
                           }

                           if (flag3) {
                              this.placement = null;
                              this.placeAttempts = 0;
                              this.placeTimer.reset();
                              this.onBlockPlaced(targetPos);
                           } else {
                              this.placeAttempts++;
                              if (this.placeAttempts >= 6) {
                                 this.onPlacementTimeout();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (Module.minecraftClient.player != null && this.state != BlockIn.BlockInState.DONE) {
         if (this.autoCentering) {
            keyboardInputTickEvent.setForward(false);
            keyboardInputTickEvent.setBackward(false);
            keyboardInputTickEvent.setLeft(false);
            keyboardInputTickEvent.setRight(false);
            keyboardInputTickEvent.setJump(false);
            keyboardInputTickEvent.setSneak(false);
            keyboardInputTickEvent.setSprint(false);
            double d = (double)this.blockPos.getX() + 0.5;
            double d2 = (double)this.blockPos.getZ() + 0.5;
            double x = d - Module.minecraftClient.player.getX();
            double z = d2 - Module.minecraftClient.player.getZ();
            double d3 = Math.sqrt(x * x + z * z);
            if (d3 > 0.15) {
               keyboardInputTickEvent.setForward(true);
            }
         }
      }
   }

   public boolean isValidBlockItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else if (itemStack.getItem() instanceof BlockItem blockItem) {
         Block block = blockItem.getBlock();
         return block != Blocks.TNT
            && block != Blocks.SAND
            && block != Blocks.GRAVEL
            && block != Blocks.WATER
            && block != Blocks.LAVA
            && !block.toString().toLowerCase().contains("door")
            && !block.toString().toLowerCase().contains("trapdoor");
      } else {
         return false;
      }
   }

   public boolean hasTwoHighWall(Direction direction) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockPos blockPos = this.blockPos.offset(direction);
         boolean flag;
         if (!Module.minecraftClient.world.getBlockState(blockPos).isAir() && !Module.minecraftClient.world.getBlockState(blockPos.up()).isAir()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public boolean isBlockedSide(Direction direction) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockPos blockPos = this.blockPos.offset(direction);
         boolean flag;
         if (!Module.minecraftClient.world.getBlockState(blockPos).isAir()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public void placeColumn() {
      if (this.findBlockSlot() == -1) {
         this.resetState();
      } else if (this.placement != null) {
         long l = 77685064545388L;
         Rotation rotation = this.placement.rotation;
         Rotation rotation2 = rotation;
         Rotation rotation3 = rotation2;
         RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> clazz = StrafeFix.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         RotationUtil.ddr$3 = ((StrafeFix)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow())
            .resolveMoveFixMode();
      } else if (this.placeTimer.hasPassed(this.delay.getValue().longValue())) {
         while (!this.columnsToFill.isEmpty()) {
            BlockPos blockPos = this.columnsToFill.get(0);
            if (!this.isReplaceable(blockPos)) {
               this.columnsToFill.remove(0);
            } else {
               BlockIn.BlockInPlacement blockInPlacement = this.findPlacement(blockPos, null, null);
               if (blockInPlacement != null) {
                  this.applyPlacement(blockInPlacement);
                  return;
               }

               this.columnsToFill.remove(0);
            }
         }

         BlockIn.BlockInState blockInState;
         if (!this.finished) {
            blockInState = BlockIn.BlockInState.JUMP;
         } else {
            blockInState = BlockIn.BlockInState.DONE;
         }

         this.setState(blockInState);
      }
   }

   public void placeHead() {
      if (this.blockPos2 == null) {
         this.blockPos2 = this.blockPos.up(2);
      }

      if (!this.isReplaceable(this.blockPos2)) {
         this.resetState();
      } else if (Module.minecraftClient.player.isOnGround() && this.jumpKeyPressed) {
         if (this.findBlockSlot() == -1) {
            this.resetState();
         } else if (this.placement != null) {
            long l = 77685064545388L;
            Rotation rotation = this.placement.rotation;
            Rotation rotation2 = rotation;
            Rotation rotation3 = rotation2;
            RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<StrafeFix> clazz = StrafeFix.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            RotationUtil.ddr$3 = ((StrafeFix)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow())
               .resolveMoveFixMode();
         } else if (this.placeTimer.hasPassed(this.delay.getValue().longValue())) {
            if (this.direction == null) {
               this.direction = this.findBestDirection();
               if (this.direction == null) {
                  this.resetState();
                  return;
               }
            }

            BlockPos blockPos = this.blockPos.offset(this.direction).up(2);
            Direction opposite = this.direction.getOpposite();
            BlockIn.BlockInPlacement blockInPlacement = this.findPlacement(this.blockPos2, blockPos, opposite);
            if (blockInPlacement == null) {
               this.resetState();
            } else {
               this.applyPlacement(blockInPlacement);
            }
         }
      }
   }

   public void onBlockPlaced(BlockPos blockPos) {
      if (this.state == BlockIn.BlockInState.PLACE_COLUMNS) {
         this.columnsToFill.remove(blockPos);
         if (this.columnsToFill.isEmpty()) {
            BlockIn.BlockInState blockInState;
            if (!this.finished) {
               blockInState = BlockIn.BlockInState.JUMP;
            } else {
               blockInState = BlockIn.BlockInState.DONE;
            }

            this.setState(blockInState);
         }
      } else if (this.state == BlockIn.BlockInState.PLACE_THIRD) {
         this.setState(BlockIn.BlockInState.PLACE_HEAD);
      } else {
         if (this.state == BlockIn.BlockInState.PLACE_HEAD) {
            this.resetState();
         }
      }
   }

   public boolean isReplaceable(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         boolean flag;
         if (!blockState.isAir() && blockState.getBlock() != Blocks.WATER && blockState.getBlock() != Blocks.LAVA) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (Module.minecraftClient.currentScreen == null) {
            if (this.state != BlockIn.BlockInState.DONE) {
               if (this.blockPos == null) {
                  this.blockPos = Module.minecraftClient.player.getBlockPos();
                  this.blockPos2 = this.blockPos.up(2);
               }

               switch (this.state) {
                  case CENTER:
                     this.aimAtCenter();
                     break;
                  case PLACE_COLUMNS:
                     this.placeColumn();
                     break;
                  case JUMP:
                     this.startJump();
                     break;
                  case PLACE_THIRD:
                     this.placeThirdColumn();
                     break;
                  case PLACE_HEAD:
                     this.placeHead();
                  case DONE:
               }
            }
         }
      }
   }

   public void applyPlacement(BlockIn.BlockInPlacement blockInPlacement) {
      this.placement = blockInPlacement;
      this.placeAttempts = 0;
      long l = 77685064545388L;
      Rotation rotation = blockInPlacement.rotation;
      Rotation rotation2 = rotation;
      Rotation rotation3 = rotation2;
      RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<StrafeFix> clazz = StrafeFix.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      RotationUtil.ddr$3 = ((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
         .resolveMoveFixMode();
   }

   public Direction findBestDirection() {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         Direction horizontalFacing = Module.minecraftClient.player.getHorizontalFacing();
         if (this.hasTwoHighWall(horizontalFacing)) {
            return horizontalFacing;
         } else {
            for (Direction direction : horizontalDirections) {
               if (direction != horizontalFacing && this.hasTwoHighWall(direction)) {
                  return direction;
               }
            }

            if (this.isBlockedSide(horizontalFacing)) {
               return horizontalFacing;
            } else {
               for (Direction direction2 : horizontalDirections) {
                  if (direction2 != horizontalFacing && this.isBlockedSide(direction2)) {
                     return direction2;
                  }
               }

               return horizontalFacing;
            }
         }
      } else {
         return null;
      }
   }

   public static class BlockInPlacement {
      public final BlockPos targetPos;
      public final BlockPos supportPos;
      public final Direction direction;
      public final Rotation rotation;

      private BlockInPlacement(BlockPos blockPos, BlockPos blockPos2, Direction direction, Rotation rotation) {
         this.targetPos = blockPos;
         this.supportPos = blockPos2;
         this.direction = direction;
         this.rotation = rotation;
      }
   }

   public static enum BlockInState {
      CENTER,
      PLACE_COLUMNS,
      JUMP,
      PLACE_THIRD,
      PLACE_HEAD,
      DONE;

      public static BlockIn.BlockInState parseState(String str) {
         return Enum.valueOf(BlockIn.BlockInState.class, str);
      }

      static {
         values();
      }
   }
}
