/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2026 The Railways Team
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

package com.railwayteam.railways.content.custom_tracks.casing;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Retexture casing geometry without relying on the removed packed-vertex model API. */
public final class SpriteCopyingBakedModel implements BlockStateModel {
    private final BlockStateModel baseModel;
    private final BlockStateModel sourceModel;
    private final BlockState sourceState;
    public SpriteCopyingBakedModel(BlockStateModel baseModel, BlockStateModel sourceModel, BlockState sourceState) {
        this.baseModel = baseModel; this.sourceModel = sourceModel; this.sourceState = sourceState;
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        var sources = new ArrayList<BlockStateModelPart>();
        sourceModel.collectParts(random, sources);
        var parts = new ArrayList<BlockStateModelPart>();
        baseModel.collectParts(random, parts);
        wrap(parts, sources, output);
    }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
            RandomSource random, List<BlockStateModelPart> output) {
        var sources = new ArrayList<BlockStateModelPart>();
        sourceModel.collectParts(level, pos, sourceState, random, sources);
        var parts = new ArrayList<BlockStateModelPart>();
        baseModel.collectParts(level, pos, state, random, parts);
        wrap(parts, sources, output);
    }
    private static void wrap(List<BlockStateModelPart> parts, List<BlockStateModelPart> sources, List<BlockStateModelPart> output) {
        for (var part : parts) output.add(new BlockStateModelPart() {
            @Override public List<BakedQuad> getQuads(@Nullable Direction side) {
                TextureAtlasSprite sprite = sourceSprite(sources, side, part.particleMaterial().sprite());
                return part.getQuads(side).stream().map(quad -> resprite(quad, sprite)).toList();
            }
            @Override public boolean useAmbientOcclusion() { return sources.isEmpty() ? part.useAmbientOcclusion() : sources.getFirst().useAmbientOcclusion(); }
            @Override public net.minecraft.util.TriState ambientOcclusion() { return sources.isEmpty() ? part.ambientOcclusion() : sources.getFirst().ambientOcclusion(); }
            @Override public Material.Baked particleMaterial() { return sources.isEmpty() ? part.particleMaterial() : sources.getFirst().particleMaterial(); }
            @Override public int materialFlags() {
                int flags = part.materialFlags();
                for (var source : sources) flags |= source.materialFlags();
                return flags;
            }
        });
    }
    private static TextureAtlasSprite sourceSprite(List<BlockStateModelPart> parts, @Nullable Direction side, TextureAtlasSprite fallback) {
        for (var part : parts) if (!part.getQuads(side).isEmpty()) return part.getQuads(side).getFirst().materialInfo().sprite();
        if (side != null) for (var part : parts) if (!part.getQuads(null).isEmpty()) return part.getQuads(null).getFirst().materialInfo().sprite();
        return parts.isEmpty() ? fallback : parts.getFirst().particleMaterial().sprite();
    }
    private static BakedQuad resprite(BakedQuad quad, TextureAtlasSprite sprite) {
        return com.railwayteam.railways.client.PortQuadTransforms.resprite(quad, sprite, true);
    }
    @Override public Material.Baked particleMaterial() { return sourceModel.particleMaterial(); }
    @Override public int materialFlags() { return baseModel.materialFlags() | sourceModel.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return sourceModel.particleMaterial(level, pos, sourceState);
    }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return baseModel.materialFlags(level, pos, state) | sourceModel.materialFlags(level, pos, sourceState);
    }
}
