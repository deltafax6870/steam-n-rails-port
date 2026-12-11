package com.railwayteam.railways.mixin.client;

import com.simibubi.create.content.trains.track.TrackBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.simibubi.create.content.trains.track.TrackRenderer$TrackRenderState")
public interface TrackRenderStateAccessor {
    @Accessor("blockEntity") TrackBlockEntity railways$blockEntity();
}
