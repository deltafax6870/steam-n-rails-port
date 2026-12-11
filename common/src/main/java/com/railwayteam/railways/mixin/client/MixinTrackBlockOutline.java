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

package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.custom_tracks.monorail.CustomTrackBlockOutline;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackBlockOutline;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TrackBlockOutline.class, remap = false)
public abstract class MixinTrackBlockOutline {
    @Unique private static final ThreadLocal<TrackMaterial> railways$outlineMaterial = new ThreadLocal<>();

    @ModifyExpressionValue(method = "pickFromTurns", at = @At(value = "INVOKE", target =
        "Lnet/createmod/catnip/api/math/VoxelShaper;get(Lnet/minecraft/core/Direction;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private static VoxelShape pickWithCorrectShape(VoxelShape original, @Local BezierConnection bc) {
        return CustomTrackBlockOutline.convert(original, bc.getMaterial());
    }

    @WrapOperation(method = "submitCurveSelection", at = @At(value = "INVOKE", target =
        "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V"))
    private static void railways$captureOutlineMaterial(SubmitNodeCollector output, PoseStack pose, RenderType type,
            SubmitNodeCollector.CustomGeometryRenderer renderer, Operation<Void> original) {
        var selection = TrackBlockOutline.result;
        var connection = selection == null || selection.blockEntity() == null ? null
            : selection.blockEntity().getConnections().get(selection.loc().curveTarget());
        TrackMaterial material = connection == null ? TrackMaterial.ANDESITE : connection.getMaterial();
        original.call(output, pose, type, (SubmitNodeCollector.CustomGeometryRenderer) (capturedPose, vertices) -> {
            var previous = railways$outlineMaterial.get();
            railways$outlineMaterial.set(material);
            try {
                renderer.render(capturedPose, vertices);
            } finally {
                if (previous == null) railways$outlineMaterial.remove();
                else railways$outlineMaterial.set(previous);
            }
        });
    }

    @ModifyExpressionValue(method = "lambda$submitCurveSelection$0", at = @At(value = "INVOKE", target =
        "Lnet/createmod/catnip/api/math/VoxelShaper;get(Lnet/minecraft/core/Direction;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private static VoxelShape railways$curveShape(VoxelShape original) {
        var material = railways$outlineMaterial.get();
        return material == null ? original : CustomTrackBlockOutline.convert(original, material);
    }
    // Straight track selection uses the block's native shape; custom block outlines use the extraction event.
}
