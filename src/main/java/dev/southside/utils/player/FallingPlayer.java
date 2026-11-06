package dev.southside.utils.player;

import dev.southside.utils.raytrace.RayCastUtils;
import dev.southside.utils.rotation.RotationUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class FallingPlayer {

    private double x;
    private double y;
    private double z;
    private Vec3d motion;
    private Vec3d eyePos;
    private float yaw;
    private float strafe;
    private float forward;
    private float jumpMovementFactor;
    private float movementSpeed;
    private boolean onGround;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public FallingPlayer(PlayerEntity player) {
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
        this.motion = player.getVelocity();
        this.yaw = RotationUtils.getRotationSafely().yaw;
        this.strafe = mc.player.input.movementSideways;
        this.forward = mc.player.input.movementForward;
        this.movementSpeed = player.getMovementSpeed();
        this.onGround = player.isOnGround();
        this.jumpMovementFactor = player.isSprinting() ? 0.026f : 0.02f;
        this.eyePos = mc.player.getEyePos();
    }
    private void calculateForTick() { //只有空中模拟
//        float blockFriction = 0.6f;
        float dragX = 0.91f;
        float dragZ = dragX;
        float dragY = 0.98f;
        float acceleration;
//        if (this.onGround) {
//            float frictionCubed = blockFriction * blockFriction * blockFriction;
//            acceleration = this.movementSpeed * (0.21600002f / frictionCubed);
//        } else {
            acceleration = this.jumpMovementFactor;
//        }
        updateVelocity(acceleration, new Vec3d(this.strafe, 0, this.forward));
        this.x += motion.x;
        this.y += motion.y;
        this.z += motion.z;
        updateGroundState();
        double gravity = 0.08D;
//        if (!this.onGround || this.motion.y > 0) {
            this.motion = this.motion.add(0, -gravity, 0);
//        }
//        else {
//            this.motion = new Vec3d(this.motion.x, 0, this.motion.z);
//        }
        this.eyePos = new Vec3d(this.x, this.y + mc.player.dimensions.eyeHeight(), this.z);
        this.motion = new Vec3d(
                this.motion.x * dragX,
                this.motion.y * dragY,
                this.motion.z * dragZ
        );
    }
    private void updateGroundState() {
        Vec3d center = new Vec3d(x, y, z);
        Vec3d down = center.add(0, -0.2, 0);

        BlockHitResult result = rayTraceHit(center, down);
        if (result != null && result.getType() == HitResult.Type.BLOCK && result.getSide() == Direction.UP) {
            this.onGround = true;
        } else {
            this.onGround = false;
        }
    }

    private void updateVelocity(float speed, Vec3d input) {
        double lengthSquared = input.lengthSquared();
        if (lengthSquared < 1.0E-7D) {
            return;
        }

        Vec3d normalizedInput = (lengthSquared > 1.0D ? input.normalize() : input).multiply(speed);

        float f = MathHelper.sin(this.yaw * ((float)Math.PI / 180F));
        float g = MathHelper.cos(this.yaw * ((float)Math.PI / 180F));
        double inputX = normalizedInput.x * (double)g - normalizedInput.z * (double)f;
        double inputZ = normalizedInput.z * (double)g + normalizedInput.x * (double)f;

        this.motion = this.motion.add(inputX, 0, inputZ);
    }
    public void calculate(int ticks) {
        for (int i = 0; i < ticks; i++) {
            calculateForTick();
        }
    }

    public BlockPos findCollision(int ticks) {
        float w = mc.player != null ? mc.player.getWidth() / 2f : 0.3f;
        for (int i = 0; i < ticks; i++) {
            Vec3d start = new Vec3d(x, y, z);
            calculateForTick();
            Vec3d end = new Vec3d(x, y, z);

            BlockPos raytracedBlock;
            if ((raytracedBlock = rayTrace(start, end)) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(w, 0, w), end.add(w, 0, w))) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(-w, 0, w), end.add(-w, 0, w))) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(w, 0, -w), end.add(w, 0, -w))) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(-w, 0, -w), end.add(-w, 0, -w))) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(w, 0, 0), end.add(w, 0, 0))) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(-w, 0, 0), end.add(-w, 0, 0))) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(0, 0, w), end.add(0, 0, w))) != null) return raytracedBlock;
            if ((raytracedBlock = rayTrace(start.add(0, 0, -w), end.add(0, 0, -w))) != null) return raytracedBlock;
        }
        return null;
    }

    private BlockHitResult rayTraceHit(Vec3d start, Vec3d end) {
        double distance = start.distanceTo(end);
        if (distance < 1.0E-7D) return null;
        return RayCastUtils.raycast(
                distance,
                RotationUtils.getRotationByVector(start, end, false),
                false,
                1
        );
    }
    private BlockPos rayTrace(Vec3d start, Vec3d end) {
        BlockHitResult result = rayTraceHit(start, end);
        if (result != null && result.getType() == HitResult.Type.BLOCK && result.getSide() == Direction.UP) {
            return result.getBlockPos();
        }
        return null;
    }
    public Vec3d getEyePos() {
        return eyePos.add(0); //.add(0)是新建一个对象返回
    }
    public Vec3d getPos() {
        return new Vec3d(x, y, z);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public Vec3d getMotion() {
        return motion;
    }
}
