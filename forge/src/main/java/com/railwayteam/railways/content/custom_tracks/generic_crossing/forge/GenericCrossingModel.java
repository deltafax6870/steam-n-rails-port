/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.railwayteam.railways.content.custom_tracks.generic_crossing.forge;

import com.railwayteam.railways.mixin_interfaces.IGenericCrossingTrackBE;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackShape;
import java.util.ArrayList;
import java.util.List;
import net.createmod.catnip.api.data.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Render both track materials through native block model parts. */
public final class GenericCrossingModel implements BlockStateModel {
    private final BlockStateModel wrapped;
    public GenericCrossingModel(BlockStateModel wrapped) { this.wrapped = wrapped; }
    private static BlockState state(Pair<TrackMaterial, TrackShape> piece) {
        return piece.getFirst().getBlock().defaultBlockState().setValue(TrackBlock.SHAPE, piece.getSecond());
    }
    private static BlockStateModel model(BlockState state) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
    }
    private static void addPiece(BlockAndTintGetter level, BlockPos pos, @Nullable Pair<TrackMaterial, TrackShape> piece,
            RandomSource random, List<BlockStateModelPart> output) {
        if (piece == null) return;
        BlockState state = state(piece);
        var parts = new ArrayList<BlockStateModelPart>();
        model(state).collectParts(level, pos, state, random, parts);
        for (var part : parts) output.add(new BlockStateModelPart() {
            @Override public List<BakedQuad> getQuads(@Nullable Direction side) { return part.getQuads(side); }
            @Override public boolean useAmbientOcclusion() { return false; }
            @Override public TriState ambientOcclusion() { return TriState.FALSE; }
            @Override public Material.Baked particleMaterial() { return part.particleMaterial(); }
            @Override public int materialFlags() { return part.materialFlags(); }
        });
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) {}
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
            RandomSource random, List<BlockStateModelPart> output) {
        if (level.getBlockEntity(pos) instanceof IGenericCrossingTrackBE crossing) {
            addPiece(level, pos, crossing.railways$getFirstCrossingPiece(), random, output);
            addPiece(level, pos, crossing.railways$getSecondCrossingPiece(), random, output);
        }
    }
    @Override public Material.Baked particleMaterial() { return wrapped.particleMaterial(); }
    @Override public int materialFlags() { return wrapped.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return wrapped.particleMaterial(level, pos, state);
    }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        int flags = 0;
        if (level.getBlockEntity(pos) instanceof IGenericCrossingTrackBE crossing) {
            var first = crossing.railways$getFirstCrossingPiece();
            var second = crossing.railways$getSecondCrossingPiece();
            if (first != null) { BlockState trackState = state(first); flags |= model(trackState).materialFlags(level, pos, trackState); }
            if (second != null) { BlockState trackState = state(second); flags |= model(trackState).materialFlags(level, pos, trackState); }
        }
        return flags;
    }
}
