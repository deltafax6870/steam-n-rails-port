package com.railwayteam.railways.client;

import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Native counterpart of the dependency's legacy track-tilt model wrapper. */
public final class NativeTrackModel implements BlockStateModel {
    private final BlockStateModel wrapped;
    public NativeTrackModel(BlockStateModel wrapped) { this.wrapped = wrapped; }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) { wrapped.collectParts(random, output); }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
            RandomSource random, List<BlockStateModelPart> output) {
        if (!(level.getBlockEntity(pos) instanceof TrackBlockEntity track) || track.tilt.smoothingAngle.isEmpty()) {
            wrapped.collectParts(level, pos, state, random, output);
            return;
        }
        var transform = TrackSlopeTransform.create(state.getValue(TrackBlock.SHAPE), track.tilt.smoothingAngle.get());
        var parts = new ArrayList<BlockStateModelPart>();
        wrapped.collectParts(level, pos, state, random, parts);
        for (var part : parts) output.add(new BlockStateModelPart() {
            @Override public List<BakedQuad> getQuads(@Nullable Direction side) { return part.getQuads(side).stream().map(quad -> map(quad, transform)).toList(); }
            @Override public boolean useAmbientOcclusion() { return part.useAmbientOcclusion(); }
            @Override public net.minecraft.util.TriState ambientOcclusion() { return part.ambientOcclusion(); }
            @Override public Material.Baked particleMaterial() { return part.particleMaterial(); }
            @Override public int materialFlags() { return part.materialFlags(); }
        });
    }
    private static Vector3fc map(Vector3fc position, UnaryOperator<Vec3> transform) {
        Vec3 value = transform.apply(new Vec3(position.x(), position.y(), position.z()));
        return new Vector3f((float) value.x, (float) value.y, (float) value.z);
    }
    private static BakedQuad map(BakedQuad quad, UnaryOperator<Vec3> transform) {
        return new BakedQuad(map(quad.position0(), transform), map(quad.position1(), transform), map(quad.position2(), transform), map(quad.position3(), transform),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(), quad.materialInfo(), quad.bakedNormals(), quad.bakedColors());
    }
    @Override public Material.Baked particleMaterial() { return wrapped.particleMaterial(); }
    @Override public int materialFlags() { return wrapped.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) { return wrapped.particleMaterial(level, pos, state); }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) { return wrapped.materialFlags(level, pos, state); }
}
