package dev.southside.gui.menu;

import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Orthographic GUI ray; its hit fraction is comparable across different model transforms. */
record MenuPointerRay(Vec3d start, Vec3d end) {
    static MenuPointerRay fromScreen(Matrix4f inverse, double x, double y) {
        if (!Float.isFinite((float) x) || !Float.isFinite((float) y) || !inverse.isFinite()) return null;
        // Positive GUI Z is closer to the viewer. Cover the entire miniature scene.
        Vector3f near = inverse.transformPosition(new Vector3f((float) x, (float) y, 4096));
        Vector3f far = inverse.transformPosition(new Vector3f((float) x, (float) y, -4096));
        if (!near.isFinite() || !far.isFinite() || near.equals(far)) return null;
        return new MenuPointerRay(new Vec3d(near.x, near.y, near.z), new Vec3d(far.x, far.y, far.z));
    }

    double fraction(Vec3d point) {
        Vec3d direction = end.subtract(start);
        return point.subtract(start).dotProduct(direction) / direction.lengthSquared();
    }
}
