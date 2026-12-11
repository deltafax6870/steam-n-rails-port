package com.railwayteam.railways.client;

import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Affine UV coordinates survive axis-aligned cropping and translation of planar quads. */
public final class QuadCropGeometry {
    public record Vertex(Vector3fc position, long uv) {}
    private final Vector3f origin, first, second;
    private final double aa, ab, bb, determinant;
    private final float u, v, du1, dv1, du2, dv2;
    public QuadCropGeometry(Vector3fc p0, Vector3fc p1, Vector3fc p3, long uv0, long uv1, long uv3) {
        origin = new Vector3f(p0);
        first = new Vector3f(p1).sub(p0); second = new Vector3f(p3).sub(p0);
        aa = first.dot(first); ab = first.dot(second); bb = second.dot(second);
        determinant = aa * bb - ab * ab;
        u = UVPair.unpackU(uv0); v = UVPair.unpackV(uv0);
        du1 = UVPair.unpackU(uv1) - u; dv1 = UVPair.unpackV(uv1) - v;
        du2 = UVPair.unpackU(uv3) - u; dv2 = UVPair.unpackV(uv3) - v;
    }
    public Vertex crop(Vector3fc position, long originalUv, AABB bounds, Vec3 offset) {
        var clipped = new Vector3f((float) Math.clamp(position.x(), bounds.minX, bounds.maxX),
                (float) Math.clamp(position.y(), bounds.minY, bounds.maxY),
                (float) Math.clamp(position.z(), bounds.minZ, bounds.maxZ));
        long uv = originalUv;
        if (Math.abs(determinant) > 1.0e-12) {
            var relative = new Vector3f(clipped).sub(origin);
            double a = relative.dot(first), b = relative.dot(second);
            double s = (a * bb - b * ab) / determinant, t = (b * aa - a * ab) / determinant;
            uv = UVPair.pack((float) (u + s * du1 + t * du2), (float) (v + s * dv1 + t * dv2));
        }
        clipped.add((float) offset.x, (float) offset.y, (float) offset.z);
        return new Vertex(clipped, uv);
    }
}
