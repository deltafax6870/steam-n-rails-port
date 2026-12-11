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

package com.railwayteam.railways.content.buffer;

import com.railwayteam.railways.Railways;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.api.client.render.StitchedSprite;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.function.UnaryOperator;

@Environment(EnvType.CLIENT)
public class BufferModelUtils {
    public static final StitchedSprite SPRUCE_PLANKS_TEMPLATE = new StitchedSprite(Identifier.parse("block/spruce_planks"));
    public static final StitchedSprite BIG_BUFFER_TEMPLATE = new StitchedSprite(Railways.asResource("block/buffer/big_buffer"));
    public static final StitchedSprite SMALL_BUFFER_TEMPLATE = new StitchedSprite(Railways.asResource("block/buffer/small_buffer"));
    public static final StitchedSprite SMALL_BUFFER_MONORAIL_TEMPLATE = new StitchedSprite(Railways.asResource("block/buffer/small_buffer_monorail"));
    public static final EnumMap<DyeColor, StitchedSprite> BIG_BUFFER_COLORS = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, StitchedSprite> SMALL_BUFFER_COLORS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            BIG_BUFFER_COLORS.put(color, new StitchedSprite(Railways.asResource("block/buffer/big_buffer/big_buffer_" + color.getName())));
            SMALL_BUFFER_COLORS.put(color, new StitchedSprite(Railways.asResource("block/buffer/small_buffer/small_buffer_" + color.getName())));
        }
    }

    public static UnaryOperator<TextureAtlasSprite> getSwapper(@Nullable BlockState planksState) {
        if (planksState == null) return sprite -> null;
        Block planksBlock = planksState.getBlock();
        Identifier id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(planksBlock);
        String path = id.getPath();

        if (path.endsWith("_planks")) {
            return sprite -> {
                if (sprite.contents().name().equals(SPRUCE_PLANKS_TEMPLATE.getId())) {
                    return getSpriteOnSide(planksState, Direction.UP);
                }
                return null;
            };
        } else {
            return sprite -> null;
        }
    }

    @SafeVarargs
    public static UnaryOperator<TextureAtlasSprite> combineSwappers(@Nullable UnaryOperator<TextureAtlasSprite>... swappers) {
        return sprite -> {
            for (UnaryOperator<TextureAtlasSprite> swapper : swappers) {
                if (swapper == null) continue;
                TextureAtlasSprite newSprite = swapper.apply(sprite);
                if (newSprite != null) {
                    return newSprite;
                }
            }
            return null;
        };
    }

    public static UnaryOperator<TextureAtlasSprite> getSwapper(@Nullable DyeColor color) {
        if (color == null) return sprite -> null;
        return sprite -> {
            if (sprite.contents().name().equals(SMALL_BUFFER_TEMPLATE.getId()) || sprite.contents().name().equals(SMALL_BUFFER_MONORAIL_TEMPLATE.getId())) {
                return SMALL_BUFFER_COLORS.get(color).get();
            }
            if (sprite.contents().name().equals(BIG_BUFFER_TEMPLATE.getId())) {
                return BIG_BUFFER_COLORS.get(color).get();
            }
            return null;
        };
    }

    private static TextureAtlasSprite getSpriteOnSide(BlockState state, Direction side) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        RandomSource random = RandomSource.create(42L);
        var parts = new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
        model.collectParts(random, parts);
        for (var part : parts) {
            var quads = part.getQuads(side);
            if (!quads.isEmpty()) return quads.getFirst().materialInfo().sprite();
        }
        for (var part : parts) for (var quad : part.getQuads(null))
            if (quad.direction() == side) return quad.materialInfo().sprite();
        return model.particleMaterial().sprite();
    }

    // ensure that sprites get loaded
    public static void register() {}
}
