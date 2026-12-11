package com.railwayteam.railways.client;

import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class PortQuadTransforms {
    private PortQuadTransforms() {}
    public static BakedQuad resprite(BakedQuad quad, TextureAtlasSprite sprite) {
        return resprite(quad, sprite, quad.materialInfo().shade());
    }
    public static BakedQuad resprite(BakedQuad quad, TextureAtlasSprite sprite, boolean shade) {
        var old = quad.materialInfo();
        var material = BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false), sprite.transparency(),
                old.tintIndex(), shade, old.lightEmission(), old.ambientOcclusion());
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                uv(quad.packedUV0(), old.sprite(), sprite), uv(quad.packedUV1(), old.sprite(), sprite),
                uv(quad.packedUV2(), old.sprite(), sprite), uv(quad.packedUV3(), old.sprite(), sprite),
                quad.direction(), material, quad.bakedNormals(), quad.bakedColors());
    }
    private static long uv(long packed, TextureAtlasSprite from, TextureAtlasSprite to) {
        float u = (UVPair.unpackU(packed) - from.getU0()) / (from.getU1() - from.getU0());
        float v = (UVPair.unpackV(packed) - from.getV0()) / (from.getV1() - from.getV0());
        return UVPair.pack(to.getU(u), to.getV(v));
    }
    public static BakedQuad cropAndMove(BakedQuad quad, net.minecraft.world.phys.AABB bounds, net.minecraft.world.phys.Vec3 offset) {
        var geometry = new QuadCropGeometry(quad.position0(), quad.position1(), quad.position3(), quad.packedUV0(), quad.packedUV1(), quad.packedUV3());
        var a = geometry.crop(quad.position0(), quad.packedUV0(), bounds, offset);
        var b = geometry.crop(quad.position1(), quad.packedUV1(), bounds, offset);
        var c = geometry.crop(quad.position2(), quad.packedUV2(), bounds, offset);
        var d = geometry.crop(quad.position3(), quad.packedUV3(), bounds, offset);
        return new BakedQuad(a.position(), b.position(), c.position(), d.position(), a.uv(), b.uv(), c.uv(), d.uv(),
                quad.direction(), quad.materialInfo(), quad.bakedNormals(), quad.bakedColors());
    }
    public static BakedQuad diagonal(BakedQuad quad) {
        return new BakedQuad(diagonal(quad.position0()), diagonal(quad.position1()), diagonal(quad.position2()), diagonal(quad.position3()),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(), quad.materialInfo(), quad.bakedNormals(), quad.bakedColors());
    }
    private static Vector3fc diagonal(Vector3fc position) {
        return new Vector3f(position).sub(0.5F, 0.5F, 0.5F).rotateY(-(float) Math.PI / 4).add(0.5F, 0.5F, 0.5F);
    }
}
