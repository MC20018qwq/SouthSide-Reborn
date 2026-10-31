package dev.southside.module.impl.world;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.player.Blink;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ContainerSlotMapper;
import dev.southside.util.Pair;
import dev.southside.util.RandomUtil;
import dev.southside.util.TimerUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.player.RaytraceUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.world.ChestTracker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class ChestWreck extends Module {
   public static final List<Block> BLACKLISTED_BLOCKS = Arrays.asList(
      Blocks.ENCHANTING_TABLE,
      Blocks.CHEST,
      Blocks.ENDER_CHEST,
      Blocks.TRAPPED_CHEST,
      Blocks.TORCH,
      Blocks.STONE_PRESSURE_PLATE,
      Blocks.BAMBOO_PRESSURE_PLATE,
      Blocks.TNT,
      Blocks.REDSTONE_TORCH
   );
   public final NumberSetting range = new NumberSetting("Range", 4.0, 1.0, 20288, 6821, 10986, 8.0, 0.1);
   public final NumberSetting minDelay = new NumberSetting("Min Delay", 50, 0, 1000, 10);
   public final NumberSetting maxDelay = new NumberSetting("Max Delay", 150, 0, 1000, 10);
   public final BooleanSetting blockAllOpened = new BooleanSetting("Block All Opened", false);
   public final TimerUtil delayTimer = new TimerUtil();
   public ChestWreck.BlockPlacementSlot placementSlot;
   public boolean previousSneakState;
   public boolean placingPending = false;
   public BlockPos blockPos = null;
   public int previousSlot = -1;
   public long nextDelay = 0L;
   public final List<BlockPos> placedChests = new ArrayList<>();

   public BlockPos findTargetChest() {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         BlockPos blockPos = Module.minecraftClient.player.getBlockPos();
         Vec3d pos = Module.minecraftClient.player.getPos();
         int n = (int)Math.ceil((double)this.range.getValue().floatValue());
         BlockPos blockPos2 = null;
         double d = Double.MAX_VALUE;
         ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();

         for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
               for (int k = -n; k <= n; k++) {
                  BlockPos blockPos3 = blockPos.add(i, j, k);
                  double d2 = pos.distanceTo(Vec3d.ofCenter(blockPos3));
                  if (!(d2 > (double)this.range.getValue().floatValue())) {
                     if (this.blockAllOpened.getValue()) {
                        BlockPos blockPos4 = blockPos3;
                        if (!chestTracker.chestPositions.contains(blockPos4)) {
                           continue;
                        }
                     } else {
                        BlockPos blockPos5 = blockPos3;
                        if (!chestTracker.openedChestHistory.contains(blockPos5)) {
                           continue;
                        }
                     }

                     if (this.placedChests.contains(blockPos3)
                        && this.isContainerBlock(blockPos3)
                        && !hasSolidBlockAbove(blockPos3)
                        && this.isSpaceEmptyAt(blockPos3.up())
                        && d2 < d) {
                        blockPos2 = blockPos3;
                        d = d2;
                     }
                  }
               }
            }
         }

         return blockPos2;
      } else {
         return null;
      }
   }

   public static MinecraftClient getClient() {
      return Module.minecraftClient;
   }

   public ChestWreck() {
      super(Category.World, "ChestWreck", "esu");
   }

   public boolean isSpaceEmptyAt(BlockPos blockPos) {
      return Module.minecraftClient.world == null ? false : Module.minecraftClient.world.isSpaceEmpty(Module.minecraftClient.player, new Box(blockPos));
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.currentScreen != null) {
         this.delayTimer.reset();
      } else if (this.delayTimer.hasPassed(this.nextDelay)) {
         label152: {
            if (KillAura.entity != null) {
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<KillAura> clazz = KillAura.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               if (((KillAura)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
                  break label152;
               }
            }

            if (!Module.minecraftClient.player.isUsingItem()) {
               ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
               Class<Scaffold> clazz3 = Scaffold.class;
               ModuleManager moduleManager4 = moduleManager3;
               Class clazz4 = clazz3;
               if (!((Scaffold)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).isEnabled()) {
                  moduleManager3 = Southside.INSTANCE.getModuleManager();
                  Class<Blink> clazz5 = Blink.class;
                  moduleManager4 = moduleManager3;
                  Class clazz6 = clazz5;
                  if (!((Blink)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow()).isEnabled()
                     && Module.minecraftClient.player.hurtTime == 0) {
                     if (this.placingPending && Module.minecraftClient.player.lastSneaking) {
                        if (!(
                           (double)(this.blockPos.getY() + 1)
                              > Module.minecraftClient.player.getY()
                                 + (double)Module.minecraftClient.player.getEyeHeight(Module.minecraftClient.player.getPose())
                        )) {
                           long l = 68314425524908L;
                           Direction direction = Direction.UP;
                           BlockPos blockPos = this.blockPos;
                           ActionResult actionResult = Module.minecraftClient
                              .interactionManager
                              .interactBlock(
                                 Module.minecraftClient.player,
                                 this.placementSlot.hand,
                                 new BlockHitResult(Scaffold.getHitVec(blockPos, direction), Direction.UP, this.blockPos, false)
                              );
                           if (actionResult == ActionResult.SUCCESS) {
                              Module.minecraftClient.player.swingHand(this.placementSlot.getHand());
                           }

                           if (!this.placementSlot.hand.equals(Hand.OFF_HAND)) {
                              Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
                           }
                        }

                        this.delayTimer.reset();
                        this.updateDelay();
                        Module.minecraftClient.options.sneakKey.setPressed(this.previousSneakState);
                        Module.minecraftClient.player.setSneaking(this.previousSneakState);
                        this.placingPending = false;
                        return;
                     }

                     BlockPos targetChest = this.findTargetChest();
                     if (targetChest != null) {
                        this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                        this.placementSlot = null;
                        ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
                        ItemStack itemStack = offHandStack;
                        TimerSpeed.getMarker();
                        Item item = itemStack.getItem();
                        boolean flag;
                        if (item instanceof BlockItem) {
                           flag = true;
                        } else {
                           flag = false;
                        }

                        if (flag && isPlaceableBlockItem(Module.minecraftClient.player.getOffHandStack().getItem())) {
                           this.placementSlot = new ChestWreck.BlockPlacementSlot(45, Hand.OFF_HAND);
                        }

                        if (this.placementSlot == null) {
                           ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
                           itemStack = mainHandStack;
                           TimerSpeed.getMarker();
                           item = itemStack.getItem();
                           boolean flag2;
                           if (item instanceof BlockItem) {
                              flag2 = true;
                           } else {
                              flag2 = false;
                           }

                           if (flag2 && isPlaceableBlockItem(Module.minecraftClient.player.getMainHandStack().getItem())) {
                              this.placementSlot = new ChestWreck.BlockPlacementSlot(Module.minecraftClient.player.getInventory().selectedSlot, Hand.MAIN_HAND);
                           }
                        }

                        if (this.placementSlot == null) {
                           for (int i = 0; i <= 8; i++) {
                              ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
                              itemStack = stack;
                              TimerSpeed.getMarker();
                              item = itemStack.getItem();
                              boolean flag3;
                              if (item instanceof BlockItem) {
                                 flag3 = true;
                              } else {
                                 flag3 = false;
                              }

                              if (flag3 && isPlaceableBlockItem(stack.getItem())) {
                                 this.placementSlot = new ChestWreck.BlockPlacementSlot(i, Hand.MAIN_HAND);
                              }
                           }
                        }

                        if (this.placementSlot == null || !this.placementSlot.hasBlockItem()) {
                           return;
                        }

                        if ((double)(targetChest.getY() + 1)
                           < Module.minecraftClient.player.getY() + (double)Module.minecraftClient.player.getEyeHeight(Module.minecraftClient.player.getPose())
                           )
                         {
                           Vec3d vec3d = null;
                           double d = Double.MAX_VALUE;

                           for (double d2 = 0.1; d2 <= 0.9; d2 += 0.1) {
                              for (double d3 = 0.1; d3 <= 0.9; d3 += 0.1) {
                                 Vec3d vec3d2 = new Vec3d((double)targetChest.getX() + d2, (double)(targetChest.getY() + 1), (double)targetChest.getZ() + d3);
                                 double d4 = Module.minecraftClient.player.getCameraPosVec(1.0F).squaredDistanceTo(vec3d2);
                                 if (d4 < d) {
                                    vec3d = vec3d2;
                                    d = d4;
                                 }
                              }
                           }

                           if (vec3d != null) {
                              Vec3d vec3d3 = vec3d;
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
                                 double d5 = MathHelper.hypot(vec3d7.x, vec3d7.z);
                                 float f = (float)(MathHelper.atan2(vec3d7.z, vec3d7.x) * (180.0 / Math.PI)) - 90.0F;
                                 float f2 = (float)(-(MathHelper.atan2(vec3d7.y, d5) * (180.0 / Math.PI)));
                                 rotation = new Rotation(f, f2);
                              }

                              float f3 = 1.0F;
                              double d6 = 4.5;
                              Rotation rotation2 = rotation;
                              boolean flag4 = false;
                              Entity cameraEntity = RaytraceUtil.client.cameraEntity;
                              BlockHitResult blockHitResult;
                              if (cameraEntity == null) {
                                 blockHitResult = null;
                              } else {
                                 Vec3d cameraPosVec = RaytraceUtil.client.player.getCameraPosVec(f3);
                                 float f4 = MathHelper.cos(-rotation2.yaw * (float) (Math.PI / 180.0));
                                 float f5 = MathHelper.sin(-rotation2.yaw * (float) (Math.PI / 180.0));
                                 Rotation.getMarker();
                                 float f6 = MathHelper.cos(rotation2.pitch * (float) (Math.PI / 180.0));
                                 float f7 = MathHelper.sin(rotation2.pitch * (float) (Math.PI / 180.0));
                                 Vec3d vec3d8 = new Vec3d((double)(f5 * f6), (double)(-f7), (double)(f4 * f6));
                                 Vec3d vec3d9 = cameraPosVec.add(vec3d8.x * d6, vec3d8.y * d6, vec3d8.z * d6);
                                 ClientWorld clientWorld;
                                 Vec3d vec3d10;
                                 Vec3d vec3d11;
                                 ShapeType shapeType;
                                 FluidHandling fluidHandling;
                                 if (!flag4) {
                                    ShapeType shapeType2 = ShapeType.OUTLINE;
                                    ClientWorld world = RaytraceUtil.client.world;
                                    fluidHandling = FluidHandling.NONE;
                                    shapeType = shapeType2;
                                    vec3d11 = vec3d9;
                                    vec3d10 = cameraPosVec;
                                    clientWorld = world;
                                 } else {
                                    fluidHandling = FluidHandling.ANY;
                                    shapeType = ShapeType.OUTLINE;
                                    vec3d11 = vec3d9;
                                    vec3d10 = cameraPosVec;
                                    clientWorld = RaytraceUtil.client.world;
                                 }

                                 blockHitResult = clientWorld.raycast(new RaycastContext(vec3d10, vec3d11, shapeType, fluidHandling, cameraEntity));
                              }

                              if (blockHitResult != null && blockHitResult.getBlockPos().equals(targetChest)) {
                                 Rotation rotation3 = rotation;
                                 Rotation rotation4 = rotation3;
                                 RotationUtil.rotationCandidates.add(new Pair<>(rotation4, 0));
                                 moduleManager3 = Southside.INSTANCE.getModuleManager();
                                 Class<StrafeFix> clazz7 = StrafeFix.class;
                                 ModuleManager moduleManager5 = moduleManager3;
                                 Class clazz8 = clazz7;
                                 RotationUtil.ddr$3 = ((StrafeFix)moduleManager5.modules
                                       .stream()
                                       .filter(var1x -> ModuleManager.isInstanceOfClass(clazz8, var1x))
                                       .findFirst()
                                       .orElseThrow())
                                    .resolveMoveFixMode();
                                 if (!this.placementSlot.hand.equals(Hand.OFF_HAND)) {
                                    Module.minecraftClient.player.getInventory().selectedSlot = this.placementSlot.inventorySlot;
                                 }

                                 this.blockPos = targetChest;
                                 this.placingPending = true;
                                 this.previousSneakState = Module.minecraftClient.options.sneakKey.isPressed();
                                 Module.minecraftClient.options.sneakKey.setPressed(true);
                                 Module.minecraftClient.player.setSneaking(true);
                              }
                           }
                        }
                     } else {
                        this.delayTimer.reset();
                     }

                     return;
                  }
               }
            }
         }

         this.delayTimer.reset();
      }
   }

   public static boolean hasSolidBlockAbove(BlockPos blockPos) {
      return Module.minecraftClient.world == null ? false : isPlaceableFullCube(Module.minecraftClient.world.getBlockState(blockPos.up()).getBlock());
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.world != null) {
         if (packetEvent.getPacket() instanceof BlockEventS2CPacket blockEventS2CPacket) {
            BlockState blockState = Module.minecraftClient.world.getBlockState(blockEventS2CPacket.getPos());
            if (blockState.getBlock() instanceof ChestBlock && blockEventS2CPacket.getType() == 1 && blockEventS2CPacket.getData() == 1) {
               this.placedChests.add(blockEventS2CPacket.getPos());
            }
         }
      }
   }

   public boolean isContainerBlock(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         boolean flag;
         if (!(blockState.getBlock() instanceof ChestBlock) && !(blockState.getBlock() instanceof EnderChestBlock) && !(blockState.getBlock() instanceof ShulkerBoxBlock)) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   public static boolean isPlaceableFullCube(Block block) {
      boolean flag;
      if (!BLACKLISTED_BLOCKS.contains(block) && ContainerSlotMapper.isFullCubeBlock(block)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void updateDelay() {
      int n = this.minDelay.getValue().intValue();
      int n2 = this.maxDelay.getValue().intValue();
      if (n > n2) {
         this.nextDelay = (long)n;
      } else {
         boolean flag = false;
         int n3 = n2 - n + 1;
         long l = 130430937619444L;
         int n4 = n3;
         Integer integer = n;
         int n5;
         if (n4 - 0 <= 0) {
            n5 = 0;
         } else {
            n5 = 0 + RandomUtil.random.nextInt(1, n4 - 0);
         }

         Integer integer2 = n5;
         this.nextDelay = (long)(integer + integer2);
      }
   }

   public static boolean isPlaceableBlockItem(Item item) {
      boolean flag;
      if (item instanceof BlockItem && !BLACKLISTED_BLOCKS.contains(((BlockItem)item).getBlock()) && ContainerSlotMapper.isFullCubeBlockItem(item)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static MinecraftClient getMinecraft() {
      return Module.minecraftClient;
   }

   @Override
   public void onEnable$k() {
      this.placingPending = false;
      this.previousSneakState = false;
      this.placedChests.clear();
      this.blockPos = null;
      this.previousSlot = -1;
      this.placementSlot = null;
      this.updateDelay();
   }

   public static record BlockPlacementSlot(int inventorySlot, Hand hand) {

      public boolean isSolidBottomFace(Block block) {
         BlockState defaultState = block.getDefaultState();
         VoxelShape outlineShape = defaultState.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
         return Block.isFaceFullSquare(outlineShape, Direction.DOWN);
      }

      public Hand getHand() {
         return this.hand;
      }

      public boolean hasBlockItem() {
         if (this.hand.equals(Hand.OFF_HAND)) {
            ItemStack offHandStack = ChestWreck.getClient().player.getOffHandStack();
            boolean flag;
            if (!offHandStack.isEmpty() && offHandStack.getItem() instanceof BlockItem) {
               flag = true;
            } else {
               flag = false;
            }

            if (flag) {
               return this.isSolidBottomFace(Block.getBlockFromItem(offHandStack.getItem()));
            }
         }

         ItemStack stack = ChestWreck.getMinecraft().player.getInventory().getStack(this.inventorySlot);
         boolean flag2;
         if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         return flag2 ? this.isSolidBottomFace(Block.getBlockFromItem(stack.getItem())) : false;
      }

      public int getSlot() {
         return this.inventorySlot;
      }
   }
}
