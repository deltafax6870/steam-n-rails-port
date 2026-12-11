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

package com.railwayteam.railways.content.buffer.headstock.forge;

import com.railwayteam.railways.client.PortQuadTransforms;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Native bars geometry, retaining the material's top-face and particle textures. */
public final class CopycatHeadstockBarsModel implements BlockStateModel {
    private final BlockStateModel original;
    public CopycatHeadstockBarsModel(BlockStateModel original) { this.original = original; }
    public List<BlockStateModelPart> materialParts(@Nullable BlockAndTintGetter level, BlockPos pos, BlockState state,
            BlockState material, RandomSource random) {
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(material);
        var template = new ArrayList<BlockStateModelPart>();
        if (level == null) model.collectParts(random, template); else model.collectParts(level, pos, material, random, template);
        TextureAtlasSprite particle = (level == null ? model.particleMaterial() : model.particleMaterial(level, pos, material)).sprite();
        TextureAtlasSprite top = particle;
        outer: for (var part : template) for (var quad : part.getQuads(null)) {
            if (quad.direction() == Direction.UP) { top = quad.materialInfo().sprite(); break outer; }
        }
        final TextureAtlasSprite topSprite = top;
        var pieces = new ArrayList<BlockStateModelPart>();
        if (level == null) original.collectParts(random, pieces); else original.collectParts(level, pos, state, random, pieces);
        var result = new ArrayList<BlockStateModelPart>();
        for (var part : pieces) result.add(new BlockStateModelPart() {
            @Override public List<BakedQuad> getQuads(@Nullable Direction side) {
                TextureAtlasSprite sprite = side != null && side.getAxis() == Direction.Axis.Y ? topSprite : particle;
                return part.getQuads(side).stream().map(quad -> PortQuadTransforms.resprite(quad, sprite)).toList();
            }
            @Override public boolean useAmbientOcclusion() { return false; }
            @Override public TriState ambientOcclusion() { return TriState.FALSE; }
            @Override public Material.Baked particleMaterial() { return new Material.Baked(particle, false); }
            @Override public int materialFlags() { return part.materialFlags(); }
        });
        return result;
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) { original.collectParts(random, output); }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
            RandomSource random, List<BlockStateModelPart> output) {
        if (level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat)
            output.addAll(materialParts(level, pos, state, copycat.getMaterial(), random));
        else original.collectParts(level, pos, state, random, output);
    }
    @Override public Material.Baked particleMaterial() { return original.particleMaterial(); }
    @Override public int materialFlags() { return original.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) { return original.particleMaterial(level, pos, state); }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) { return original.materialFlags(level, pos, state); }
}
