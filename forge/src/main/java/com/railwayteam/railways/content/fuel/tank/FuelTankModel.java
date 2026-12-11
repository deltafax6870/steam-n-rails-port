/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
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

package com.railwayteam.railways.content.fuel.tank;

import com.railwayteam.railways.registry.CRSpriteShifts;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.fluids.tank.FluidTankCTBehaviour;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** Native connected tank textures and internal-face culling. */
public final class FuelTankModel implements BlockStateModel {
    private final BlockStateModel wrapped;
    private final FluidTankCTBehaviour behaviour;
    public static FuelTankModel standard(BlockStateModel original) { return new FuelTankModel(original); }
    private FuelTankModel(BlockStateModel original) {
        wrapped = original;
        behaviour = new FluidTankCTBehaviour(CRSpriteShifts.FUEL_TANK, CRSpriteShifts.FUEL_TANK_TOP, CRSpriteShifts.FUEL_TANK_INNER);
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) { wrapped.collectParts(random, output); }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
            RandomSource random, List<BlockStateModelPart> output) {
        var parts = new ArrayList<BlockStateModelPart>();
        wrapped.collectParts(level, pos, state, random, parts);
        for (var part : parts) {
            var quads = new ArrayList<BakedQuad>();
            for (Direction side : Direction.values()) {
                if (side.getAxis().isHorizontal() && ConnectivityHandler.isConnected(level, pos, pos.relative(side))) continue;
                for (var quad : part.getQuads(side)) quads.add(connected(quad, level, pos, state));
            }
            for (var quad : part.getQuads(null)) quads.add(connected(quad, level, pos, state));
            var frozen = List.copyOf(quads);
            output.add(new BlockStateModelPart() {
                @Override public List<BakedQuad> getQuads(@Nullable Direction side) { return side == null ? frozen : List.of(); }
                @Override public boolean useAmbientOcclusion() { return part.useAmbientOcclusion(); }
                @Override public net.minecraft.util.TriState ambientOcclusion() { return part.ambientOcclusion(); }
                @Override public Material.Baked particleMaterial() { return part.particleMaterial(); }
                @Override public int materialFlags() { return part.materialFlags(); }
            });
        }
    }
    private BakedQuad connected(BakedQuad quad, BlockAndTintGetter level, BlockPos pos, BlockState state) {
        var old = quad.materialInfo();
        CTSpriteShiftEntry shift = behaviour.getShift(state, quad.direction(), old.sprite());
        if (shift == null || shift.getOriginal() != old.sprite()) return quad;
        var type = shift.getType();
        int index = type.getTextureIndex(behaviour.buildContext(level, pos, state, quad.direction(), type.getContextRequirement()));
        var sprite = shift.getTarget();
        var material = BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false), sprite.transparency(),
                old.tintIndex(), old.shade(), old.lightEmission(), old.ambientOcclusion());
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                uv(quad.packedUV0(), shift, index), uv(quad.packedUV1(), shift, index),
                uv(quad.packedUV2(), shift, index), uv(quad.packedUV3(), shift, index),
                quad.direction(), material, quad.bakedNormals(), quad.bakedColors());
    }
    private static long uv(long packed, CTSpriteShiftEntry shift, int index) {
        return UVPair.pack(shift.getTargetU(UVPair.unpackU(packed), index), shift.getTargetV(UVPair.unpackV(packed), index));
    }
    @Override public Material.Baked particleMaterial() { return wrapped.particleMaterial(); }
    @Override public int materialFlags() { return wrapped.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) { return wrapped.particleMaterial(level, pos, state); }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) { return wrapped.materialFlags(level, pos, state); }
}
