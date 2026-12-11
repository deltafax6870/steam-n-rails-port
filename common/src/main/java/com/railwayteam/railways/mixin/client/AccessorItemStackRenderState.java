package com.railwayteam.railways.mixin.client;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemStackRenderState.class)
public interface AccessorItemStackRenderState {
    @Accessor("activeLayerCount") int railways$getActiveLayerCount();
    @Accessor("layers") ItemStackRenderState.LayerRenderState[] railways$getLayers();
}
