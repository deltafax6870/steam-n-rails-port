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

package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.createmod.catnip.api.client.render.CachedBuffers;
import com.railwayteam.railways.registry.CRBlockPartials;
import net.minecraft.world.level.block.Blocks;

public final class ConductorRemoteLayer extends RenderLayer<ConductorRenderState, ConductorEntityModel> {
    public ConductorRemoteLayer(RenderLayerParent<ConductorRenderState, ConductorEntityModel> renderer) { super(renderer); }
    @Override public void submit(PoseStack pose, SubmitNodeCollector output, int light, ConductorRenderState state, float yaw, float pitch) {
        if (state.job != ConductorEntity.Job.REMOTE_CONTROL && state.job != ConductorEntity.Job.SPY) return;
        pose.pushPose();
        getParentModel().getHead().translateAndRotate(pose);
        output.submitCustomGeometry(pose, RenderTypes.cutoutMovingBlock(), (savedPose, vertices) -> {
            PoseStack draw = new PoseStack();
            draw.last().set(savedPose);
            if (state.job == ConductorEntity.Job.REMOTE_CONTROL) {
                com.railwayteam.railways.client.PortCachedPartials.partial(CRBlockPartials.CONDUCTOR_ANTENNA, Blocks.AIR.defaultBlockState())
                        .rotateXDegrees(180).translate(3 / 16D, 3.5 / 16D, 0).rotateZDegrees(-30)
                        .light(light).renderInto(draw, vertices);
            } else {
                com.railwayteam.railways.client.PortCachedPartials.partial(com.simibubi.create.AllPartialModels.BLAZE_GOGGLES, Blocks.AIR.defaultBlockState())
                        .rotateZDegrees(180).translate(-8 / 16D, 2 / 16D, -8 / 16D)
                        .light(light).renderInto(draw, vertices);
            }
        });
        pose.popPose();
    }
}
