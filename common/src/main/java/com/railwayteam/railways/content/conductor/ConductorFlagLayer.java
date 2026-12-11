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

public final class ConductorFlagLayer extends RenderLayer<ConductorRenderState, ConductorEntityModel> {
    public ConductorFlagLayer(RenderLayerParent<ConductorRenderState, ConductorEntityModel> renderer) { super(renderer); }
    @Override public void submit(PoseStack pose, SubmitNodeCollector output, int light, ConductorRenderState state, float yaw, float pitch) {
        if (!state.holdingSchedules) return;
        output.submitCustomGeometry(pose, RenderTypes.cutoutMovingBlock(), (savedPose, vertices) -> {
            PoseStack draw = new PoseStack();
            draw.last().set(savedPose);
            com.railwayteam.railways.client.PortCachedPartials.partial(CRBlockPartials.CONDUCTOR_WHISTLE_FLAGS.get(state.color), Blocks.AIR.defaultBlockState())
                    .translate(-0.78125, 0.15, -0.688).light(light).renderInto(draw, vertices);
        });
    }
}
