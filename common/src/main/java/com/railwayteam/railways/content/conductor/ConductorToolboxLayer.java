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

public final class ConductorToolboxLayer extends RenderLayer<ConductorRenderState, ConductorEntityModel> {
    public ConductorToolboxLayer(RenderLayerParent<ConductorRenderState, ConductorEntityModel> renderer) { super(renderer); }
    @Override public void submit(PoseStack pose, SubmitNodeCollector output, int light, ConductorRenderState state, float yaw, float pitch) {
        if (!state.carryingToolbox || !(state.toolboxStack.getItem() instanceof net.minecraft.world.item.BlockItem item)) return;
        var blockState = item.getBlock().defaultBlockState();
        pose.pushPose();
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(180));
        pose.translate(-0.5, -1.2, -0.94);
        output.submitCustomGeometry(pose, RenderTypes.cutoutMovingBlock(), (savedPose, vertices) -> {
            PoseStack draw = new PoseStack();
            draw.last().set(savedPose);
            com.railwayteam.railways.client.PortCachedPartials.partial(CRBlockPartials.TOOLBOX_BODIES.get(state.toolboxColor), blockState)
                    .light(light).renderInto(draw, vertices);
            com.railwayteam.railways.client.PortCachedPartials.partial(com.simibubi.create.AllPartialModels.TOOLBOX_LIDS.get(state.toolboxColor), blockState)
                    .translate(0, 6 / 16F, 12 / 16F).rotateXDegrees(60 * state.toolboxLid)
                    .translate(0, -6 / 16F, -12 / 16F).light(light).renderInto(draw, vertices);
            for (int offset = 0; offset < 2; offset++) {
                com.railwayteam.railways.client.PortCachedPartials.partial(com.simibubi.create.AllPartialModels.TOOLBOX_DRAWER, blockState)
                        .translate(0, offset / 8F, -state.toolboxDrawers * .175F * (2 - offset))
                        .light(light).renderInto(draw, vertices);
            }
        });
        pose.popPose();
    }
}
