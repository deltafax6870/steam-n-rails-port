package com.railwayteam.railways.mixin.client;

import com.simibubi.create.content.trains.bogey.AbstractBogeyBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.simibubi.create.content.trains.bogey.BogeyBlockEntityRenderer$BogeyRenderState")
public interface BogeyRenderStateAccessor {
    @Accessor("blockEntity") AbstractBogeyBlockEntity railways$blockEntity();
    @Accessor("partialTicks") float railways$partialTicks();
}
