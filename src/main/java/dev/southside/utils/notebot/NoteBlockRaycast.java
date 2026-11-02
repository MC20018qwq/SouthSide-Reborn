package dev.southside.utils.notebot;

import dev.southside.utils.types.Rotation;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

// 扫描和交互使用相同的可达性判断，命中点、面和距离均来自原版射线。
public final class NoteBlockRaycast {
    private NoteBlockRaycast() { }

    public static BlockHitResult hit(ClientPlayerEntity player, ClientWorld level, BlockPos pos, Rotation rotation) {
        Vec3d eyes = player.getEyePos();
        Vec3d end = eyes.add(Vec3d.fromPolar(rotation.pitch, rotation.yaw).multiply(player.getBlockInteractionRange()));
        BlockHitResult hit = level.raycast(new RaycastContext(
                eyes, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
        return hit != null && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos) ? hit : null;
    }
}
