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
import com.railwayteam.railways.content.buffer.BufferModelUtils;
import com.railwayteam.railways.content.buffer.IDyedBuffer;
import com.railwayteam.railways.content.buffer.headstock.CopycatHeadstockBlock;
import com.railwayteam.railways.mixin.client.AccessorItemStackRenderState;
import com.railwayteam.railways.registry.CRBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.content.decoration.copycat.CopycatSpecialCases;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.*;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.Nullable;

/** Native block and inventory geometry for the four-piece copycat headstock. */
public final class CopycatHeadstockModel implements BlockStateModel, ItemModel {
    private final BlockStateModel block;
    private final ItemModel item;
    public CopycatHeadstockModel(BlockStateModel wrapped) { block = wrapped; item = null; }
    public CopycatHeadstockModel(ItemModel wrapped) { item = wrapped; block = null; }
    private static BlockStateModel model(BlockState state) { return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state); }
    private static boolean placeholder(BakedQuad quad) { return quad.materialInfo().sprite().contents().name().toString().equals("create:block/copycat_base"); }
    private static BakedQuad dye(BakedQuad quad, @Nullable DyeColor color) {
        var sprite = BufferModelUtils.getSwapper(color).apply(quad.materialInfo().sprite());
        return sprite == null ? quad : PortQuadTransforms.resprite(quad, sprite);
    }
    private static List<BakedQuad> crop(List<BakedQuad> source, BlockState state) {
        Direction facing = state.getValue(CopycatHeadstockBlock.FACING);
        boolean upsideDown = state.getValue(CopycatHeadstockBlock.UPSIDE_DOWN);
        Vec3 normal = facing.getUnitVec3();
        var result = new ArrayList<BakedQuad>();
        for (boolean top : new boolean[]{false, true}) for (boolean front : new boolean[]{false, true}) {
            Vec3 offset = normal.scale(front ? 0 : -13 / 16.0);
            double contract = (front ? 15 : 14) / 16.0;
            AABB bounds = new AABB(0, 0, 0, 1, 1, 1).contract(normal.x * contract, 10 / 16.0, normal.z * contract);
            if (!front) bounds = bounds.move(normal.scale(14 / 16.0));
            if (top) bounds = bounds.move(0, 10 / 16.0, 0); else offset = offset.add(0, 4 / 16.0, 0);
            if (upsideDown) offset = offset.add(0, -4 / 16.0, 0);
            for (var quad : source) {
                Direction direction = quad.direction();
                if (front && direction == facing || !front && direction == facing.getOpposite()
                        || top && direction == Direction.DOWN || !top && direction == Direction.UP) continue;
                result.add(PortQuadTransforms.cropAndMove(quad, bounds, offset));
            }
        }
        return result;
    }
    private static List<BlockStateModelPart> materialParts(@Nullable BlockAndTintGetter level, BlockPos pos,
            BlockState state, BlockState material, RandomSource random) {
        if (CopycatSpecialCases.isBarsMaterial(material)) {
            BlockState bars = CRBlocks.COPYCAT_HEADSTOCK_BARS.getDefaultState()
                    .setValue(CopycatHeadstockBlock.FACING, state.getValue(CopycatHeadstockBlock.FACING))
                    .setValue(CopycatHeadstockBlock.UPSIDE_DOWN, state.getValue(CopycatHeadstockBlock.UPSIDE_DOWN));
            if (model(bars) instanceof CopycatHeadstockBarsModel special) return special.materialParts(level, pos, bars, material, random);
        }
        var parts = new ArrayList<BlockStateModelPart>();
        if (level == null) model(material).collectParts(random, parts);
        else {
            BlockAndTintGetter filtered = state.getBlock() instanceof CopycatBlock copycat
                    ? new com.simibubi.create.content.decoration.copycat.FilteredBlockAndTintGetter(level,
                            target -> copycat.canConnectTexturesToward(level, pos, target, state)) : level;
            model(material).collectParts(filtered, pos, material, random, parts);
        }
        var result = new ArrayList<BlockStateModelPart>();
        for (var part : parts) {
            var faces = new EnumMap<Direction, List<BakedQuad>>(Direction.class);
            var unculled = new ArrayList<>(crop(part.getQuads(null), state));
            for (Direction face : Direction.values()) {
                if (level != null && state.getBlock() instanceof CopycatBlock copycat) {
                    BlockPos neighbour = pos.relative(face);
                    BlockState other = level.getBlockState(neighbour);
                    if (state.supportsExternalFaceHiding() && other.hidesNeighborFace(level, neighbour, state, face.getOpposite())) continue;
                    if (copycat.canFaceBeOccluded(state, face) && !Block.shouldRenderFace(material, other, face)) continue;
                    if (copycat.shouldFaceAlwaysRender(state, face)) { unculled.addAll(crop(part.getQuads(face), state)); continue; }
                }
                faces.put(face, crop(part.getQuads(face), state));
            }
            result.add(new BlockStateModelPart() {
                @Override public List<BakedQuad> getQuads(@Nullable Direction side) { return side == null ? unculled : faces.getOrDefault(side, List.of()); }
                @Override public boolean useAmbientOcclusion() { return part.useAmbientOcclusion(); }
                @Override public net.minecraft.util.TriState ambientOcclusion() { return part.ambientOcclusion(); }
                @Override public Material.Baked particleMaterial() { return part.particleMaterial(); }
                @Override public int materialFlags() { return part.materialFlags(); }
            });
        }
        return result;
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) { block.collectParts(random, output); }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
        var entity = level.getBlockEntity(pos);
        DyeColor color = entity instanceof IDyedBuffer dyed ? dyed.getColor() : null;
        BlockState material = entity instanceof CopycatBlockEntity copycat ? copycat.getMaterial() : AllBlocks.COPYCAT_BASE.getDefaultState();
        var base = new ArrayList<BlockStateModelPart>(); block.collectParts(level, pos, state, random, base);
        for (var part : base) output.add(new BlockStateModelPart() {
            @Override public List<BakedQuad> getQuads(@Nullable Direction side) { return part.getQuads(side).stream().filter(quad -> !placeholder(quad)).map(quad -> dye(quad, color)).toList(); }
            @Override public boolean useAmbientOcclusion() { return part.useAmbientOcclusion(); }
            @Override public net.minecraft.util.TriState ambientOcclusion() { return part.ambientOcclusion(); }
            @Override public Material.Baked particleMaterial() { return part.particleMaterial(); }
            @Override public int materialFlags() { return part.materialFlags(); }
        });
        output.addAll(materialParts(level, pos, state, material, random));
    }
    @Override public Material.Baked particleMaterial() { return block.particleMaterial(); }
    @Override public int materialFlags() { return block.materialFlags(); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) { return block.particleMaterial(level, pos, state); }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        int flags = block.materialFlags(level, pos, state);
        if (level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat) flags |= model(copycat.getMaterial()).materialFlags(level, pos, copycat.getMaterial());
        return flags;
    }
    @Override public void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context,
            @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        var access = (AccessorItemStackRenderState) output; int first = access.railways$getActiveLayerCount();
        item.update(output, stack, resolver, context, level, owner, seed);
        var data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        var tag = data == null ? new net.minecraft.nbt.CompoundTag() : data.copyTagWithoutId();
        if (data == null && stack.get(DataComponents.CUSTOM_DATA) instanceof net.minecraft.world.item.component.CustomData custom)
            tag = custom.copyTag().getCompoundOrEmpty("BlockEntityTag");
        BlockState material = tag.getCompound("Material").map(value -> NbtUtils.readBlockState(BuiltInRegistries.BLOCK, value)).orElse(AllBlocks.COPYCAT_BASE.getDefaultState());
        DyeColor color = tag.getInt("Color").map(DyeColor::byId).orElse(null);
        for (int i = first; i < access.railways$getActiveLayerCount(); i++) {
            var quads = access.railways$getLayers()[i].prepareQuadList();
            quads.removeIf(CopycatHeadstockModel::placeholder); quads.replaceAll(quad -> dye(quad, color));
        }
        if (first < access.railways$getActiveLayerCount() && stack.getItem() instanceof BlockItem blockItem) {
            var quads = access.railways$getLayers()[first].prepareQuadList();
            for (var part : materialParts(null, BlockPos.ZERO, blockItem.getBlock().defaultBlockState(), material, RandomSource.create(seed))) {
                quads.addAll(part.getQuads(null)); for (Direction side : Direction.values()) quads.addAll(part.getQuads(side));
            }
        }
        for (int i = first; i < access.railways$getActiveLayerCount(); i++) {
            var layer = access.railways$getLayers()[i];
            int maxTint = layer.prepareQuadList().stream().mapToInt(quad -> quad.materialInfo().tintIndex()).max().orElse(-1);
            var tints = layer.tintLayers();
            while (tints.size() <= maxTint) tints.add(0xFF000000 | net.minecraft.world.level.GrassColor.get(0.5, 1.0));
            for (int tint = 0; tint <= maxTint; tint++) tints.set(tint, 0xFF000000 | net.minecraft.world.level.GrassColor.get(0.5, 1.0));
        }

    }
}
