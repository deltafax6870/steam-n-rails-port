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

package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.station.StationRenderer;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackShape;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StationRenderer.class)
public class MixinStationRenderer {
    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target =
        "Lcom/simibubi/create/content/trains/station/StationRenderer;renderAssemblyMarker(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModelPart;II)V"))
    private void railways$shiftAssemblyMarker(PoseStack pose, SubmitNodeCollector output,
            BlockStateModelPart part, int color, int light, Operation<Void> original,
            @Local(name = "be") StationBlockEntity station,
            @Local(name = "targetPosition") BlockPos target,
            @Local(name = "direction") Direction direction,
            @Local(index = 17) int markerOffset) {
        BlockPos pos = target.relative(direction, markerOffset + 1);
        var state = station.getLevel().getBlockState(pos);
        pose.pushPose();
        try {
            if (state.getBlock() instanceof TrackBlock track
                && station.getLevel().getBlockEntity(pos) instanceof IHasTrackCasing casing
                && casing.railways$getTrackCasing() != null) {
                var spec = CRBlockPartials.TRACK_CASINGS.get(state.getValue(TrackBlock.SHAPE));
                if (spec != null) {
                    var type = track.getMaterial().trackType;
                    pose.translate(spec.getXShift(type),
                        (spec.getTopSurfacePixelHeight(type, casing.railways$isAlternate()) - 2) / 16f,
                        spec.getZShift(type));
                }
            }
            original.call(pose, output, part, color, light);
        } finally {
            pose.popPose();
        }
    }
}
