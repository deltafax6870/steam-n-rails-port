package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.client.DisguisedAvatarState;
import com.railwayteam.railways.content.conductor.ConductorRenderState;
import com.railwayteam.railways.content.conductor.ConductorRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.jetbrains.annotations.Nullable;

@Mixin(AvatarRenderState.class)
public class MixinAvatarRenderState implements DisguisedAvatarState {
    @Unique private @Nullable ConductorRenderState railways$state;
    @Unique private @Nullable ConductorRenderer railways$renderer;
    @Override public @Nullable ConductorRenderState railways$conductorState() { return railways$state; }
    @Override public @Nullable ConductorRenderer railways$conductorRenderer() { return railways$renderer; }
    @Override public void railways$setConductor(@Nullable ConductorRenderer renderer, @Nullable ConductorRenderState state) {
        railways$renderer = renderer; railways$state = state;
    }
}
