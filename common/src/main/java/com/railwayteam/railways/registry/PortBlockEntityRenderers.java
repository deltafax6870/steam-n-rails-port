package com.railwayteam.railways.registry;

import com.tterrag.registrate.util.nullness.NonNullConsumer;
import java.util.function.Supplier;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Register current render-state providers without the legacy Registrate renderer signature. */
public final class PortBlockEntityRenderers {
    private PortBlockEntityRenderers() {}
    public static <T extends BlockEntity, S extends BlockEntityRenderState> NonNullConsumer<BlockEntityType<? extends T>> renderer(
            Supplier<BlockEntityRendererProvider<T, S>> provider) {
        return type -> CatnipServices.PLATFORM.executeOnClientOnly(() ->
                () -> net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(type, provider.get()));
    }
    public static <T extends net.minecraft.world.entity.Entity> NonNullConsumer<net.minecraft.world.entity.EntityType<T>> entityRenderer(
            Supplier<net.minecraft.client.renderer.entity.EntityRendererProvider<T>> provider) {
        return type -> CatnipServices.PLATFORM.executeOnClientOnly(() ->
                () -> net.minecraft.client.renderer.entity.EntityRenderers.register(type, provider.get()));
    }
}
