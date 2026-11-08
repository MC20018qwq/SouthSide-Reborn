package dev.southside.utils.notebot;

import dev.southside.utils.types.Rotation;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

// 墙检独立于转头：开启时射线检查整个世界，关闭时只检查目标方块。
public final class NoteBlockRaycast {
    private NoteBlockRaycast() { }

    public static BlockHitResult hit(ClientPlayerEntity player, ClientWorld level, BlockPos pos, Rotation rotation, boolean wallCheck) {
        if (rotation == null) return null;
        Vec3d eyes = player.getEyePos();
        Vec3d end = eyes.add(Vec3d.fromPolar(rotation.pitch, rotation.yaw).multiply(player.getBlockInteractionRange()));
        return trace(player, level, pos, eyes, end, wallCheck);
    }

    /** 获取目标的实际命中点和面，不要求玩家摄像机朝向目标。 */
    public static BlockHitResult target(ClientPlayerEntity player, ClientWorld level, BlockPos pos, boolean wallCheck) {
        Vec3d eyes = player.getEyePos();
        Vec3d end = eyes.add(Vec3d.ofCenter(pos).subtract(eyes).normalize().multiply(player.getBlockInteractionRange()));
        return trace(player, level, pos, eyes, end, wallCheck);
    }

    private static BlockHitResult trace(ClientPlayerEntity player, ClientWorld level, BlockPos pos,
                                        Vec3d eyes, Vec3d end, boolean wallCheck) {
        if (!level.getWorldBorder().contains(pos) || !player.canInteractWithBlockAt(pos, 0.0)) return null;
        BlockHitResult hit;
        if (wallCheck) {
            hit = level.raycast(new RaycastContext(
                    eyes, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
        } else {
            var state = level.getBlockState(pos);
            hit = level.raycastBlock(eyes, end, pos, state.getOutlineShape(level, pos), state);
        }
        return hit != null && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos) ? hit : null;
    }
}
