package dev.southside.module.impl.world;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.module.impl.player.Blink;
import dev.southside.module.impl.player.Stealer2;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.InventoryUtil;
import dev.southside.util.Pair;
import dev.southside.util.TimerUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import dev.southside.world.ChestTracker;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ChestAura extends Module {
   public final NumberSetting range = new NumberSetting("Range", 4.0, 1.0, 20288, 6821, 10986, 8.0, 0.1);
   public final NumberSetting minDelay = new NumberSetting("Min Delay", 50, 0, 1000, 10);
   public final NumberSetting maxDelay = new NumberSetting("Max Delay", 150, 0, 1000, 10);
   public final BooleanSetting openStolenChest = new BooleanSetting("OpenStolenChest", false);
   public final BooleanSetting rayCast = new BooleanSetting("RayCast", true);
   public final BooleanSetting enderChest = new BooleanSetting("Ender Chest", false);
   public final BooleanSetting noMove = new BooleanSetting("NoMove", false);
   public final TimerUtil delayTimer = new TimerUtil();
   public final Random random = new Random();
   public long nextDelay = 0L;
   public BlockPos blockPos;
   public int openDelayTicks = 0;
   public boolean playerMoving = false;
   public Rotation lastAimRotation = null;

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      this.openDelayTicks = 10;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.playerMoving = false;
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (this.openDelayTicks > 0) {
            this.openDelayTicks--;
         } else if (this.delayTimer.hasPassed(this.nextDelay)) {
            if (KillAura.entity != null) {
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<KillAura> clazz = KillAura.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               if (((KillAura)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
                  return;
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
                     if (!(Module.minecraftClient.player.fallDistance > 3.0F) && !NoSlowTest.holding) {
                        if (Module.minecraftClient.currentScreen == null && !InventoryUtil.isInventoryFull(Module.minecraftClient.player.getInventory())) {
                           if (this.noMove.getValue() && this.playerMoving) {
                              return;
                           }

                           ChestAura chestAura = this;
                           BlockPos blockPos;
                           if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
                              BlockPos blockPos2 = Module.minecraftClient.player.getBlockPos();
                              Vec3d pos = Module.minecraftClient.player.getPos();
                              int n = (int)Math.ceil((double)this.range.getValue().floatValue());
                              BlockPos blockPos3 = null;
                              double d = Double.MAX_VALUE;

                              for (int i = -n; i <= n; i++) {
                                 for (int j = -n; j <= n; j++) {
                                    for (int k = -n; k <= n; k++) {
                                       BlockPos blockPos4 = blockPos2.add(i, j, k);
                                       double d2 = pos.distanceTo(Vec3d.ofCenter(blockPos4));
                                       ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();
                                       BlockPos blockPos5 = blockPos4;
                                       if (!chestTracker.chestPositions.contains(blockPos5) && chestAura.isTargetContainer(blockPos4) && !chestAura.ne(blockPos4) && d2 < d) {
                                          blockPos3 = blockPos4;
                                          d = d2;
                                       }
                                    }
                                 }
                              }

                              blockPos = blockPos3;
                           } else {
                              blockPos = null;
                           }

                           if (blockPos != null) {
                              moduleManager3 = Southside.INSTANCE.getModuleManager();
                              Class<Stealer2> clazz7 = Stealer2.class;
                              moduleManager4 = moduleManager3;
                              Class clazz8 = clazz7;
                              if (!((Stealer2)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz8, var1x)).findFirst().orElseThrow())
                                 .isEnabled()) {
                                 return;
                              }

                              moduleManager3 = Southside.INSTANCE.getModuleManager();
                              Class<Scaffold> clazz9 = Scaffold.class;
                              moduleManager4 = moduleManager3;
                              Class clazz10 = clazz9;
                              if (((Scaffold)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz10, var1x)).findFirst().orElseThrow())
                                 .isEnabled()) {
                                 return;
                              }

                              this.aimAtChest(blockPos);
                              this.blockPos = blockPos;
                           }

                           return;
                        }

                        return;
                     }

                     return;
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (!this.noMove.getValue()) {
         this.playerMoving = false;
      } else {
         boolean flag;
         if (!keyboardInputTickEvent.isForward() && !keyboardInputTickEvent.isBackward() && !keyboardInputTickEvent.isLeft() && !keyboardInputTickEvent.isRight() && !keyboardInputTickEvent.isJump() && !keyboardInputTickEvent.isSneak()) {
            flag = false;
         } else {
            flag = true;
         }

         this.playerMoving = flag;
      }
   }

   public static Packet createInteractPacket(BlockHitResult blockHitResult, int n) {
      return new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, blockHitResult, n);
   }

   public boolean isTargetContainer(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         boolean flag;
         if (!(blockState.getBlock() instanceof ChestBlock)
            && (!(blockState.getBlock() instanceof EnderChestBlock) || !this.enderChest.getValue())
            && !(blockState.getBlock() instanceof ShulkerBoxBlock)) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   public boolean isNonContainerBlockState(BlockState blockState) {
      boolean flag;
      if (!this.nd$p(blockState)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean ne(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos.up());
         return blockState.getBlock() instanceof LeavesBlock ? false : ChestWreck.hasSolidBlockAbove(blockPos);
      }
   }

   @Override
   public void onEnable$k() {
      this.delayTimer.reset();
      int n = this.minDelay.getValue().intValue();
      int n2 = this.maxDelay.getValue().intValue();
      if (n > n2) {
         this.nextDelay = (long)n;
      } else {
         this.nextDelay = (long)(n + this.random.nextInt(n2 - n + 1));
      }

      this.playerMoving = false;
   }

   public Direction nc(Vec3d vec3d, Vec3d vec3d2) {
      Vec3d vec3d3 = vec3d.subtract(vec3d2);
      double d = Math.abs(vec3d3.x);
      double d2 = Math.abs(vec3d3.y);
      Scaffold.getDecodeScratchArray();
      double d3 = Math.abs(vec3d3.z);
      if (d > d2 && d > d3) {
         Direction direction;
         if (vec3d3.x > 0.0) {
            direction = Direction.EAST;
         } else {
            direction = Direction.WEST;
         }

         return direction;
      } else if (d2 > d3) {
         Direction direction2;
         if (vec3d3.y > 0.0) {
            direction2 = Direction.UP;
         } else {
            direction2 = Direction.DOWN;
         }

         return direction2;
      } else {
         Direction direction3;
         if (vec3d3.z > 0.0) {
            direction3 = Direction.SOUTH;
         } else {
            direction3 = Direction.NORTH;
         }

         return direction3;
      }
   }

   public ChestAura() {
      super(Category.World, "ChestAura");
   }

   public boolean isNonContainerState(BlockState blockState) {
      boolean flag;
      if (!this.nd$p(blockState)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (this.blockPos != null) {
         long l = 69020917533147L;
         BlockPos blockPos = this.blockPos;
         BlockPos blockPos2 = blockPos;
         if (Module.minecraftClient.player != null && Module.minecraftClient.getNetworkHandler() != null) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Stealer2> clazz = Stealer2.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            if (((Stealer2)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
               moduleManager = Southside.INSTANCE.getModuleManager();
               Class<Scaffold> clazz3 = Scaffold.class;
               moduleManager2 = moduleManager;
               Class clazz4 = clazz3;
               if (!((Scaffold)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).isEnabled()) {
                  BlockHitResult blockHitResult = BlockRaycastUtil.raycast(
                     RotationUtil.getCurrentRotation().yaw, RotationUtil.getCurrentRotation().pitch, this::isNonContainerBlockState
                  );
                  boolean flag;
                  if (blockHitResult != null
                     && blockHitResult.getBlockPos().getX() == blockPos2.getX()
                     && blockHitResult.getBlockPos().getY() == blockPos2.getY()
                     && blockHitResult.getBlockPos().getZ() == blockPos2.getZ()) {
                     flag = true;
                  } else {
                     flag = false;
                  }

                  if (flag || !this.rayCast.getValue()) {
                     PacketDispatcher.sendSequencedPacket(var1x -> createInteractPacket(blockHitResult, var1x));
                     ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();
                     BlockPos blockPos3 = blockPos2;
                     chestTracker.openedChests.offer(blockPos3);
                  }
               }
            }
         }

         this.playerMoving = false;
         this.delayTimer.reset();
         int n = this.minDelay.getValue().intValue();
         Scaffold.getDecodeScratchArray();
         int n2 = this.maxDelay.getValue().intValue();
         if (n > n2) {
            this.nextDelay = (long)n;
         } else {
            this.nextDelay = (long)(n + this.random.nextInt(n2 - n + 1));
         }

         this.blockPos = null;
      }
   }

   public void aimAtChest(BlockPos blockPos) {
      if (Module.minecraftClient.player != null) {
         Direction direction = Direction.UP;
         BlockPos blockPos2 = blockPos;
         Direction blockStates2 = direction;
         ClientPlayerEntity player = RotationUtil.client.player;
         Rotation rotation;
         if (blockPos2 != null && blockStates2 != null && player != null) {
            Vec3d eyePos = player.getEyePos();
            Vec3d randomPointOnBlockFace = RotationUtil.getRandomPointOnBlockFace(blockPos2, blockStates2);
            Vec3d vec3d = eyePos;
            Vec3d vec3d2 = randomPointOnBlockFace;
            Vec3d vec3d3 = vec3d2.subtract(vec3d);
            double d = vec3d3.x;
            double d2 = vec3d3.y;
            double d3 = vec3d3.z;
            float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
            float f2 = (float)Math.toDegrees(-Math.atan2(d2, Math.sqrt(d * d + d3 * d3)));
            rotation = new Rotation(f, f2);
         } else {
            rotation = new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch());
         }

         ClientPlayerEntity player2 = Module.minecraftClient.player;
         float yaw = rotation.yaw;
         float pitch = rotation.pitch;
         Direction direction2 = Direction.UP;
         Predicate<BlockState> blockStates = this::isNonContainerState;
         Direction direction3 = direction2;
         float f3 = pitch;
         float f4 = yaw;
         ClientPlayerEntity clientPlayerEntity = player2;
         PlayerEntity playerEntity = clientPlayerEntity;
         BlockPos blockPos3 = blockPos;
         Direction direction4 = direction3;
         boolean flag = false;
         Predicate<BlockState> blockStates2x = blockStates;
         boolean flag2;
         if (playerEntity != null && direction4 != null) {
            BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f4, f3, blockStates2x);
            if (blockHitResult != null
               && blockPos3.getX() == blockHitResult.getBlockPos().getX()
               && blockPos3.getY() == blockHitResult.getBlockPos().getY()
               && blockPos3.getZ() == blockHitResult.getBlockPos().getZ()
               && (direction4 == blockHitResult.getSide() || !flag)) {
               flag2 = true;
            } else {
               flag2 = false;
            }
         } else {
            flag2 = false;
         }

         if (flag2) {
            this.lastAimRotation = rotation;
            Rotation lastAimRotation = this.lastAimRotation;
            Rotation rotation2 = lastAimRotation;
            RotationUtil.rotationCandidates.add(new Pair<>(rotation2, 1));
         }
      }
   }

   @Override
   public void onDisable() {
      this.playerMoving = false;
   }

   public boolean nd$p(BlockState blockState) {
      boolean flag;
      if (!(blockState.getBlock() instanceof ChestBlock) && !(blockState.getBlock() instanceof EnderChestBlock) && !(blockState.getBlock() instanceof ShulkerBoxBlock)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }
}
