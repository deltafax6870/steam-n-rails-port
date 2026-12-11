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

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.coupling.VirtualCouplerRendering;
import com.railwayteam.railways.mixin_interfaces.IStandardBogeyTEVirtualCoupling;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlockEntity;
import com.simibubi.create.content.trains.bogey.BogeyBlockEntityRenderer;
import com.simibubi.create.content.trains.bogey.StandardBogeyBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BogeyBlockEntityRenderer.class, remap = false)
public class MixinBogeyBlockEntityRenderer {
    @Inject(method = "submit", at = @At("RETURN"))
    private void railways$renderVirtualCoupling(
            net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState state, PoseStack ms,
            net.minecraft.client.renderer.SubmitNodeCollector output,
            net.minecraft.client.renderer.state.level.CameraRenderState camera, CallbackInfo ci) {
        if (!(state instanceof BogeyRenderStateAccessor bogeyState)) return;
        var be = bogeyState.railways$blockEntity();
        if (be instanceof StandardBogeyBlockEntity sbte && be instanceof IStandardBogeyTEVirtualCoupling virtualCoupling) {
            double couplingDistance = virtualCoupling.getCouplingDistance();
            if (couplingDistance > 0 && be.hasLevel()) {
                var buffer = new com.railwayteam.railways.client.CapturedRenderBuffers();
                VirtualCouplerRendering.renderCoupler(virtualCoupling.getCouplingDirection(), couplingDistance,
                    virtualCoupling.getFront(), bogeyState.railways$partialTicks(), ms, buffer,
                    state.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, sbte);
                buffer.submit(output);
            }
        }
    }
}
