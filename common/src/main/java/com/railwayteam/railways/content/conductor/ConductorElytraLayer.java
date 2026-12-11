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

package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.createmod.catnip.api.client.render.CachedBuffers;
import com.railwayteam.railways.registry.CRBlockPartials;
import net.minecraft.world.level.block.Blocks;

public final class ConductorElytraLayer extends net.minecraft.client.renderer.entity.layers.WingsLayer<ConductorRenderState, ConductorEntityModel> {
    public ConductorElytraLayer(RenderLayerParent<ConductorRenderState, ConductorEntityModel> renderer,
            net.minecraft.client.model.geom.EntityModelSet models,
            net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer equipment) {
        super(renderer, models, equipment);
    }
    @Override public void submit(PoseStack pose, SubmitNodeCollector output, int light, ConductorRenderState state, float yaw, float pitch) {
        pose.pushPose();
        pose.scale(0.7F, 0.7F, 0.7F);
        pose.translate(0, 1, 0);
        super.submit(pose, output, light, state, yaw, pitch);
        pose.popPose();
    }
}
