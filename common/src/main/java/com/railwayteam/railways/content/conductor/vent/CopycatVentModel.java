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

package com.railwayteam.railways.content.conductor.vent;

import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

/** Full-cube copycat geometry through native model parts, including camera visibility. */
public class CopycatVentModel implements BlockStateModel {
    protected final BlockStateModel originalModel;
    public CopycatVentModel(BlockStateModel originalModel) { this.originalModel = originalModel; }
    public static CopycatVentModel create(BlockStateModel original) { return new CopycatVentModel(original); }
    private BlockState material(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        if (com.railwayteam.railways.content.conductor.ClientHandler.isPlayerMountedOnCamera())
            return state.setValue(VentBlock.CONDUCTOR_VISIBLE, true);
        return level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat ? copycat.getMaterial() : state;
    }
    private BlockStateModel model(BlockState state) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        return model instanceof CopycatVentModel vent ? vent.originalModel : model;
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        originalModel.collectParts(random, output);
    }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
            RandomSource random, List<BlockStateModelPart> output) {
        BlockState material = material(level, pos, state);
        model(material).collectParts(level, pos, material, random, output);
    }
    @Override public Material.Baked particleMaterial() { return originalModel.particleMaterial(); }
    @Override public int materialFlags() { return originalModel.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        BlockState material = material(level, pos, state);
        return model(material).particleMaterial(level, pos, material);
    }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        BlockState material = material(level, pos, state);
        return model(material).materialFlags(level, pos, material);
    }
}
