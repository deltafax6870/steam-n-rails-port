package com.railwayteam.railways.client;

import com.railwayteam.railways.content.conductor.ConductorRenderState;
import com.railwayteam.railways.content.conductor.ConductorRenderer;
import org.jetbrains.annotations.Nullable;

/** Captured disguise geometry travels with the specific avatar frame. */
public interface DisguisedAvatarState {
    @Nullable ConductorRenderState railways$conductorState();
    @Nullable ConductorRenderer railways$conductorRenderer();
    void railways$setConductor(@Nullable ConductorRenderer renderer, @Nullable ConductorRenderState state);
}
