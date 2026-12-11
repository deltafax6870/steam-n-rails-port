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

package com.railwayteam.railways.content.buffer.forge;

import com.railwayteam.railways.client.PortQuadTransforms;
import com.railwayteam.railways.content.buffer.BufferModelUtils;
import com.railwayteam.railways.content.buffer.IDyedBuffer;
import com.railwayteam.railways.content.buffer.IMaterialAdaptingBuffer;
import com.railwayteam.railways.content.buffer.TrackBufferBlock;
import com.railwayteam.railways.mixin.client.AccessorItemStackRenderState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Native block and inventory wrappers for material-adapting, dyed buffers. */
public final class BufferModel implements BlockStateModel, ItemModel {
    private final BlockStateModel blockModel;
    private final ItemModel itemModel;
    public BufferModel(BlockStateModel wrapped) { blockModel = wrapped; itemModel = null; }
    public BufferModel(ItemModel wrapped) { itemModel = wrapped; blockModel = null; }

    private static UnaryOperator<BakedQuad> mapper(@Nullable BlockState material, @Nullable DyeColor color, boolean diagonal) {
        var swapper = BufferModelUtils.combineSwappers(BufferModelUtils.getSwapper(material), BufferModelUtils.getSwapper(color));
        return original -> {
            var quad = diagonal ? PortQuadTransforms.diagonal(original) : original;
            TextureAtlasSprite sprite = swapper.apply(quad.materialInfo().sprite());
            return sprite == null ? quad : PortQuadTransforms.resprite(quad, sprite);
        };
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        blockModel.collectParts(random, output);
    }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
            RandomSource random, List<BlockStateModelPart> output) {
        var entity = level.getBlockEntity(pos);
        BlockState material = entity instanceof IMaterialAdaptingBuffer adapting ? adapting.getMaterial() : null;
        DyeColor color = entity instanceof IDyedBuffer dyed ? dyed.getColor() : null;
        boolean diagonal = state.getBlock() instanceof TrackBufferBlock && state.getValue(TrackBufferBlock.DIAGONAL);
        var transform = mapper(material, color, diagonal);
        var parts = new ArrayList<BlockStateModelPart>();
        blockModel.collectParts(level, pos, state, random, parts);
        for (var part : parts) output.add(new BlockStateModelPart() {
            @Override public List<BakedQuad> getQuads(@Nullable Direction side) {
                return part.getQuads(side).stream().map(transform).toList();
            }
            @Override public boolean useAmbientOcclusion() { return part.useAmbientOcclusion(); }
            @Override public net.minecraft.util.TriState ambientOcclusion() { return part.ambientOcclusion(); }
            @Override public Material.Baked particleMaterial() { return part.particleMaterial(); }
            @Override public int materialFlags() { return part.materialFlags(); }
        });
    }
    @Override public Material.Baked particleMaterial() { return blockModel.particleMaterial(); }
    @Override public int materialFlags() { return blockModel.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return blockModel.particleMaterial(level, pos, state);
    }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return blockModel.materialFlags(level, pos, state);
    }
    @Override public void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver,
            ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        var access = (AccessorItemStackRenderState) output;
        int firstLayer = access.railways$getActiveLayerCount();
        itemModel.update(output, stack, resolver, displayContext, level, owner, seed);
        var data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        var tag = data == null ? new net.minecraft.nbt.CompoundTag() : data.copyTagWithoutId();
        if (data == null) {
            var custom = stack.get(DataComponents.CUSTOM_DATA);
            if (custom != null) tag = custom.copyTag().getCompoundOrEmpty("BlockEntityTag");
        }
        BlockState material = tag.getCompound("Material").map(value -> NbtUtils.readBlockState(BuiltInRegistries.BLOCK, value)).orElse(null);
        DyeColor color = tag.getInt("Color").map(DyeColor::byId).orElse(null);
        var transform = mapper(material, color, false);
        for (int i = firstLayer; i < access.railways$getActiveLayerCount(); i++)
            access.railways$getLayers()[i].prepareQuadList().replaceAll(transform);
    }
}
