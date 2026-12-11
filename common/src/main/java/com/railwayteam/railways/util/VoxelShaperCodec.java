package com.railwayteam.railways.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumMap;
import net.createmod.catnip.api.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/** Preserve every directional collision shape instead of reconstructing a generic cube. */
public final class VoxelShaperCodec {
    private static final Codec<AABB> BOX = RecordCodecBuilder.create(instance -> instance.group(
            Vec3.CODEC.fieldOf("min").forGetter(box -> new Vec3(box.minX, box.minY, box.minZ)),
            Vec3.CODEC.fieldOf("max").forGetter(box -> new Vec3(box.maxX, box.maxY, box.maxZ))
        ).apply(instance, AABB::new));
    public static final Codec<VoxelShaper> CODEC = Codec.unboundedMap(Direction.CODEC, BOX.listOf()).xmap(map -> {
        var shaper = new VoxelShaper();
        map.forEach((direction, boxes) -> {
            var shape = Shapes.empty();
            for (var box : boxes) shape = Shapes.or(shape, Shapes.create(box));
            shaper.withShape(shape, direction);
        });
        return shaper;
    }, shaper -> {
        var map = new EnumMap<Direction, java.util.List<AABB>>(Direction.class);
        for (Direction direction : Direction.values()) {
            var shape = shaper.get(direction);
            if (shape != null) map.put(direction, shape.toAabbs());
        }
        return map;
    });
    private VoxelShaperCodec() {}
}
