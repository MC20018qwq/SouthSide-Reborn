package dev.southside.module.impl.player;

import dev.southside.event.events.ItemUseEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class GhostHand extends Module {
   private static final double SEARCH_RANGE = 4.5;
   private static final double SAMPLE_STEP = 0.1;

   public GhostHand() {
      super(Category.Player, "GhostHand");
   }

   public boolean isInsideBlockBox(BlockPos position, Vec3d point) {
      return position != null && point != null
         && point.x >= position.getX() + 0.1 && point.x <= position.getX() + 0.9
         && point.y >= position.getY() + 0.1 && point.y <= position.getY() + 0.9
         && point.z >= position.getZ() + 0.1 && point.z <= position.getZ() + 0.9;
   }

   public BlockHitResult findContainerHit() {
      if (mc.player == null || mc.world == null) {
         return null;
      }
      float tickDelta = mc.getRenderTickCounter().getTickDelta(false);
      Vec3d point = mc.player.getCameraPosVec(tickDelta);
      Vec3d step = mc.player.getRotationVec(tickDelta).multiply(SAMPLE_STEP);
      int samples = (int)(SEARCH_RANGE / SAMPLE_STEP);
      for (int index = 0; index <= samples; index++) {
         BlockPos position = new BlockPos((int)Math.floor(point.x), (int)Math.floor(point.y), (int)Math.floor(point.z));
         if (this.isContainer(mc.world.getBlockState(position)) && this.isInsideBlockBox(position, point)) {
            return ClientRayTraceUtil.getFacedContainerBlock(mc.player.getYaw(), mc.player.getPitch());
         }
         point = point.add(step);
      }
      return null;
   }

   @EventHandler
   public void onItemUse(ItemUseEvent event) {
      if (mc.player == null || mc.world == null) {
         return;
      }
      if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
         && this.isContainer(mc.world.getBlockState(hit.getBlockPos()))) {
         return;
      }
      BlockHitResult hit = this.findContainerHit();
      if (hit != null) {
         PacketUtils.sendSequencedPacket(sequence -> createInteractPacket(hit, sequence));
         event.setCancelled(true);
      }
   }

   public static PlayerInteractBlockC2SPacket createInteractPacket(BlockHitResult hit, int sequence) {
      return new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, sequence);
   }

   public boolean isContainer(BlockState state) {
      return state.getBlock() instanceof ChestBlock || state.getBlock() instanceof EnderChestBlock || state.getBlock() instanceof ShulkerBoxBlock;
   }
}
