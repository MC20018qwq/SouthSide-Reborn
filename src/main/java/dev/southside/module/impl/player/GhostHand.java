package dev.southside.module.impl.player;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ItemUseEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class GhostHand extends Module {
   public static final double DOUBLE_VALUE = 4.5;

   public GhostHand() {
      super(Category.Player, "GhostHand");
   }

   public boolean isInsideBlockBox(BlockPos blockPos, Vec3d vec3d) {
      try {
         double d = (double)blockPos.getX() + 0.1;
         double d2 = (double)blockPos.getY() + 0.1;
         double d3 = (double)blockPos.getZ() + 0.1;
         double d4 = (double)blockPos.getX() + 0.9;
         double d5 = (double)blockPos.getY() + 0.9;
         double d6 = (double)blockPos.getZ() + 0.9;
         if (vec3d.x >= d) {
            double d7;
            int n = (d7 = vec3d.x - d4) == 0.0 ? 0 : (d7 < 0.0 ? -1 : 1);
            if (n <= 0) {
               double d8;
               int n2 = (d8 = vec3d.y - d2) == 0.0 ? 0 : (d8 < 0.0 ? -1 : 1);
               if (n2 >= 0) {
                  double d9;
                  int n3 = (d9 = vec3d.y - d5) == 0.0 ? 0 : (d9 < 0.0 ? -1 : 1);
                  if (n3 <= 0) {
                     double d10;
                     int n4 = (d10 = vec3d.z - d3) == 0.0 ? 0 : (d10 < 0.0 ? -1 : 1);
                     if (n4 >= 0) {
                        double d11;
                        int n5 = (d11 = vec3d.z - d6) == 0.0 ? 0 : (d11 < 0.0 ? -1 : 1);
                        if (n5 <= 0) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      } catch (Exception exception) {
         return false;
      }
   }

   public BlockHitResult findContainerHit() {
      float tickDelta = Module.minecraftClient.getRenderTickCounter().getTickDelta(false);
      Vec3d cameraPosVec = Module.minecraftClient.player.getCameraPosVec(tickDelta);
      Vec3d rotationVec = Module.minecraftClient.player.getRotationVec(tickDelta);
      cameraPosVec.add(rotationVec.multiply(4.5));
      double d = 0.1;
      int n = (int)(4.5 / d);
      Vec3d vec3d = rotationVec.multiply(d);
      Vec3d vec3d2 = cameraPosVec;

      for (int i = 0; i <= n; i++) {
         BlockPos blockPos = new BlockPos((int)Math.floor(vec3d2.x), (int)Math.floor(vec3d2.y), (int)Math.floor(vec3d2.z));
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         if (this.isContainer(blockState) && this.isInsideBlockBox(blockPos, vec3d2)) {
            float yaw = Module.minecraftClient.player.getYaw();
            float pitch = Module.minecraftClient.player.getPitch();
            long l = 25899646664168L;
            float f = pitch;
            float f2 = yaw;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            double blockInteractionRange = minecraftClient.player.getBlockInteractionRange();
            Vec3d eyePos = BlockRaycastUtil.eyePos;
            Vec3d vec3d3 = Vec3d.fromPolar(f, f2);
            Vec3d vec3d4 = eyePos.add(vec3d3.multiply(blockInteractionRange));
            if (vec3d3.x == 0.0) {
               vec3d3 = new Vec3d(1.0E-7, vec3d3.y, vec3d3.z);
            }

            if (vec3d3.y == 0.0) {
               vec3d3 = new Vec3d(vec3d3.x, 1.0E-7, vec3d3.z);
            }

            if (vec3d3.z == 0.0) {
               vec3d3 = new Vec3d(vec3d3.x, vec3d3.y, 1.0E-7);
            }

            BlockPos blockPos2 = BlockPos.ofFloored(eyePos);
            int n2 = (int)Math.signum(vec3d3.x);
            int n3 = (int)Math.signum(vec3d3.y);
            int n4 = (int)Math.signum(vec3d3.z);
            double d2;
            if (n2 > 0) {
               d2 = (double)(blockPos2.getX() + 1);
            } else {
               d2 = (double)blockPos2.getX();
            }

            double d3;
            if (n3 > 0) {
               d3 = (double)(blockPos2.getY() + 1);
            } else {
               d3 = (double)blockPos2.getY();
            }

            double d4;
            if (n4 > 0) {
               d4 = (double)(blockPos2.getZ() + 1);
            } else {
               d4 = (double)blockPos2.getZ();
            }

            double d5 = (d2 - eyePos.x) / vec3d3.x;
            double d6 = (d3 - eyePos.y) / vec3d3.y;
            double d7 = (d4 - eyePos.z) / vec3d3.z;
            double d8 = (double)n2 / vec3d3.x;
            double d9 = (double)n3 / vec3d3.y;
            double d10 = (double)n4 / vec3d3.z;
            BlockHitResult blockHitResult = null;

            while (true) {
               if (!(eyePos.distanceTo(blockPos2.toCenterPos()) <= blockInteractionRange)) {
                  blockHitResult = null;
                  break;
               }

               if (!BlockRaycastUtil.minecraftClient.player.getWorld().isAir(blockPos2)) {
                  BlockState blockState2 = BlockRaycastUtil.minecraftClient.player.getWorld().getBlockState(blockPos2);
                  BlockState blockState3 = blockState2;
                  boolean flag;
                  if (!(blockState3.getBlock() instanceof ChestBlock)
                     && !(blockState3.getBlock() instanceof EnderChestBlock)
                     && !(blockState3.getBlock() instanceof ShulkerBoxBlock)) {
                     flag = false;
                  } else {
                     flag = true;
                  }

                  if (flag) {
                     Box box = new Box(blockPos2);
                     Optional optional = box.raycast(eyePos, vec3d4);
                     if (optional.isPresent()) {
                        Vec3d vec3d5 = (Vec3d)optional.get();
                        Direction hitFace = BlockRaycastUtil.getHitFace(vec3d5, box);
                        boolean flag2 = box.contains(eyePos);
                        blockHitResult = new BlockHitResult(vec3d5, hitFace, blockPos2, flag2);
                        break;
                     }
                  }
               }

               if (d5 < d6) {
                  if (d5 < d7) {
                     blockPos2 = blockPos2.add(n2, 0, 0);
                     d5 += d8;
                  } else {
                     blockPos2 = blockPos2.add(0, 0, n4);
                     d7 += d10;
                  }
               } else if (d6 < d7) {
                  blockPos2 = blockPos2.add(0, n3, 0);
                  d6 += d9;
               } else {
                  blockPos2 = blockPos2.add(0, 0, n4);
                  d7 += d10;
               }
            }

            return blockHitResult;
         }

         vec3d2 = vec3d2.add(vec3d);
      }

      return null;
   }

   @EventTarget
   public void onItemUse(ItemUseEvent itemUseEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (Module.minecraftClient.crosshairTarget != null && Module.minecraftClient.crosshairTarget.getType() == Type.BLOCK) {
            BlockHitResult crosshairTarget = (BlockHitResult)Module.minecraftClient.crosshairTarget;
            if (this.isContainer(Module.minecraftClient.world.getBlockState(crosshairTarget.getBlockPos()))) {
               return;
            }
         }

         BlockHitResult containerHit = this.findContainerHit();
         if (containerHit != null) {
            PacketDispatcher.sendSequencedPacket(var1x -> createInteractPacket(containerHit, var1x));
            itemUseEvent.setCancelled(true);
         }
      }
   }

   public static Packet createInteractPacket(BlockHitResult blockHitResult, int n) {
      return new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, blockHitResult, n);
   }

   public boolean isContainer(BlockState blockState) {
      boolean flag;
      if (!(blockState.getBlock() instanceof ChestBlock) && !(blockState.getBlock() instanceof EnderChestBlock) && !(blockState.getBlock() instanceof ShulkerBoxBlock)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }
}
