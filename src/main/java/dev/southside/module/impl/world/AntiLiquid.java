package dev.southside.module.impl.world;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.player.AutoBucket;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ContainerSlotMapper;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AntiLiquid extends Module {
   public final NumberSetting range = new NumberSetting("Range", 4.0, 3.0, 20288, 6821, 10986, 5.0, 0.5);
   public final BooleanSetting water = new BooleanSetting("Water", true);
   public final BooleanSetting lavaSetting = new BooleanSetting("Lava", true);
   public static final int INT_VALUE = 15;
   public final Map<BlockPos, Integer> cooldowns = new HashMap<>();
   public static final Direction[] DIRECTION_ARRAY = new Direction[]{
      Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP
   };
   public AntiLiquid.AntiLiquidState state = AntiLiquid.AntiLiquidState.SCAN;
   public BlockPos blockPos;
   public BlockPos blockPos2;
   public Direction direction;
   public int delayTicks;
   public int previousSlot = -1;
   public boolean placePending;

   public int findPlaceableHotbarSlot() {
      if (Module.minecraftClient.player == null) {
         return -1;
      } else {
         for (int i = 0; i <= 8; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem && ContainerSlotMapper.isFullCubeBlockItem(stack.getItem())) {
               return i;
            }
         }

         return -1;
      }
   }

   public boolean findAdjacentSupport(BlockPos blockPos) {
      for (Direction direction : DIRECTION_ARRAY) {
         BlockPos blockPos2 = blockPos.offset(direction);
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos2);
         if (!blockState.isAir() && !blockState.isLiquid() && !blockState.isReplaceable()) {
            this.blockPos2 = blockPos2;
            this.direction = direction.getOpposite();
            return true;
         }
      }

      return false;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.cooldowns.clear();
      this.saveSingleConfig();
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.interactionManager != null) {
         switch (this.state) {
            case SCAN:
               this.scanForLiquidSources();
               break;
            case DELAY:
               if (--this.delayTicks <= 0) {
                  this.state = AntiLiquid.AntiLiquidState.ROTATE;
               }
               break;
            case ROTATE:
               this.preparePlacementRotation();
            case PLACE:
            default:
               break;
            case RESTORE:
               if (this.previousSlot != -1) {
                  Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
                  this.previousSlot = -1;
               }

               this.state = AntiLiquid.AntiLiquidState.SCAN;
         }
      }
   }

   public static boolean decrementOrExpire(Entry entry) {
      boolean flag;
      if ((Integer)entry.setValue((Integer)entry.getValue() - 1) <= 0) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void preparePlacementRotation() {
      if (this.blockPos != null && this.blockPos2 != null) {
         int placeableHotbarSlot = this.findPlaceableHotbarSlot();
         if (placeableHotbarSlot == -1) {
            this.state = AntiLiquid.AntiLiquidState.SCAN;
         } else {
            Rotation rotationToFace = RotationUtil.getRotationToFace(this.blockPos2, this.direction);
            if (rotationToFace == null) {
               this.cooldowns.put(this.blockPos, 15);
               this.state = AntiLiquid.AntiLiquidState.SCAN;
            } else {
               this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
               Module.minecraftClient.player.getInventory().selectedSlot = placeableHotbarSlot;
               int keyIndex = this.getKeyIndex();
               Rotation rotation = rotationToFace;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation, keyIndex));
               this.placePending = true;
               this.state = AntiLiquid.AntiLiquidState.PLACE;
            }
         }
      } else {
         this.state = AntiLiquid.AntiLiquidState.SCAN;
      }
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.interactionManager != null) {
         if (this.state == AntiLiquid.AntiLiquidState.PLACE && this.placePending) {
            this.placePending = false;
            BlockRaycastUtil.getAnchorMarker();
            if (BlockRaycastUtil.minecraftClient.player != null) {
               BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
            }

            Rotation currentRotation = RotationUtil.getCurrentRotation();
            if (currentRotation == null) {
               this.state = AntiLiquid.AntiLiquidState.RESTORE;
            } else {
               long l = 94890901455098L;
               Direction direction = this.direction;
               BlockPos blockPos2 = this.blockPos2;
               Rotation rotation = currentRotation;
               BlockPos blockPos = blockPos2;
               Direction direction2 = direction;
               boolean flag = false;
               ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
               float yaw = rotation.yaw;
               float pitch = rotation.pitch;
               Predicate<BlockState> blockStates = BlockRaycastUtil::isReplaceableBlock;
               float f = pitch;
               float f2 = yaw;
               ClientPlayerEntity clientPlayerEntity = player;
               PlayerEntity playerEntity = clientPlayerEntity;
               BlockPos blockPos3 = blockPos;
               Direction direction3 = direction2;
               Predicate<BlockState> blockStates2 = blockStates;
               boolean flag2;
               if (playerEntity != null && direction3 != null) {
                  BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f2, f, blockStates2);
                  if (blockHitResult != null
                     && blockPos3.getX() == blockHitResult.getBlockPos().getX()
                     && blockPos3.getY() == blockHitResult.getBlockPos().getY()
                     && blockPos3.getZ() == blockHitResult.getBlockPos().getZ()
                     && (direction3 == blockHitResult.getSide() || !flag)) {
                     flag2 = true;
                  } else {
                     flag2 = false;
                  }
               } else {
                  flag2 = false;
               }

               if (!flag2) {
                  this.cooldowns.put(this.blockPos, 15);
                  this.state = AntiLiquid.AntiLiquidState.RESTORE;
               } else {
                  l = 73405108277363L;
                  float pitch2 = currentRotation.pitch;
                  float yaw2 = currentRotation.yaw;
                  BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(yaw2, pitch2, BlockRaycastUtil::isReplaceableBlock);
                  if (blockHitResult2 == null) {
                     this.cooldowns.put(this.blockPos, 15);
                     this.state = AntiLiquid.AntiLiquidState.RESTORE;
                  } else {
                     ActionResult actionResult = Module.minecraftClient.interactionManager.interactBlock(Module.minecraftClient.player, Hand.MAIN_HAND, blockHitResult2);
                     if (actionResult.isAccepted()) {
                        Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                     }

                     this.cooldowns.put(this.blockPos, 15);
                     this.state = AntiLiquid.AntiLiquidState.RESTORE;
                  }
               }
            }
         }
      }
   }

   @Override
   public int getKeyIndex() {
      return 2;
   }

   @Override
   public void onEnable$k() {
      this.cooldowns.clear();
      this.saveSingleConfig();
   }

   public void scanForLiquidSources() {
      this.cooldowns.entrySet().removeIf(AntiLiquid::decrementOrExpire);
      if (BlockRaycastUtil.minecraftClient.player != null) {
         BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
      }

      BlockPos blockPos = Module.minecraftClient.player.getBlockPos();
      int n = (int)Math.ceil((double)this.range.getValue().floatValue());
      Vec3d eyePos = Module.minecraftClient.player.getEyePos();

      for (int i = -n; i <= n; i++) {
         for (int j = -n; j <= n; j++) {
            for (int k = -n; k <= n; k++) {
               BlockPos blockPos2 = blockPos.add(i, j, k);
               if (!this.cooldowns.containsKey(blockPos2)) {
                  double d = eyePos.distanceTo(Vec3d.ofCenter(blockPos2));
                  if (!(d > (double)this.range.getValue().floatValue())) {
                     FluidState fluidState = Module.minecraftClient.world.getFluidState(blockPos2);
                     if (fluidState.isStill()) {
                        boolean flag;
                        if (Module.minecraftClient.world.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
                           flag = true;
                        } else {
                           flag = false;
                        }

                        boolean flag2;
                        if (Module.minecraftClient.world.getBlockState(blockPos2).getBlock() == Blocks.LAVA) {
                           flag2 = true;
                        } else {
                           flag2 = false;
                        }

                        if ((!flag || this.water.getValue())
                           && (!flag2 || this.lavaSetting.getValue())
                           && (flag || flag2)
                           && (!flag || !this.isAutoBucketHandlingWater())
                           && !this.isBesideOtherLiquid(blockPos2)
                           && this.isBlockVisibleAlongRay(blockPos2, eyePos)
                           && this.findAdjacentSupport(blockPos2)) {
                           this.blockPos = blockPos2;
                           this.delayTicks = 1;
                           this.state = AntiLiquid.AntiLiquidState.DELAY;
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public AntiLiquid() {
      super(Category.World, "AntiLiquid", "Automatically places blocks on liquid sources in view.");
   }

   public boolean isBesideOtherLiquid(BlockPos blockPos) {
      for (Direction direction : Direction.values()) {
         if (direction != Direction.UP && direction != Direction.DOWN) {
            BlockPos blockPos2 = blockPos.offset(direction);
            FluidState fluidState = Module.minecraftClient.world.getFluidState(blockPos2);
            if (fluidState.isStill()) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean isAutoBucketHandlingWater() {
      Scaffold.getDecodeScratchArray();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<AutoBucket> clazz = AutoBucket.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      AutoBucket autoBucket = (AutoBucket)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      return !autoBucket.isEnabled() ? false : autoBucket.bucketThrown || autoBucket.mlgRotationPending;
   }

   public boolean isBlockVisibleAlongRay(BlockPos blockPos, Vec3d vec3d) {
      Vec3d vec3d2 = Vec3d.ofCenter(blockPos);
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
         double d = MathHelper.hypot(vec3d7.x, vec3d7.z);
         float f = (float)(MathHelper.atan2(vec3d7.z, vec3d7.x) * (180.0 / Math.PI)) - 90.0F;
         float f2 = (float)(-(MathHelper.atan2(vec3d7.y, d) * (180.0 / Math.PI)));
         rotation = new Rotation(f, f2);
      }

      double d2 = vec3d.squaredDistanceTo(vec3d2);
      long l = 73405108277363L;
      float pitch = rotation.pitch;
      float yaw = rotation.yaw;
      BlockHitResult blockHitResult = BlockRaycastUtil.raycast(yaw, pitch, BlockRaycastUtil::isReplaceableBlock);
      if (blockHitResult == null) {
         return true;
      } else {
         boolean flag;
         if (vec3d.squaredDistanceTo(blockHitResult.getPos()) >= d2) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   @Override
   public void onDisable() {
      if (this.previousSlot != -1 && Module.minecraftClient.player != null) {
         Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
      }

      this.saveSingleConfig();
   }

   @Override
   public void saveSingleConfig() {
      this.state = AntiLiquid.AntiLiquidState.SCAN;
      this.blockPos = null;
      this.blockPos2 = null;
      this.direction = null;
      this.delayTicks = 0;
      this.previousSlot = -1;
      this.placePending = false;
   }

   public static enum AntiLiquidState {
      SCAN,
      DELAY,
      ROTATE,
      PLACE,
      RESTORE;

      static {
         values();
      }
   }
}
