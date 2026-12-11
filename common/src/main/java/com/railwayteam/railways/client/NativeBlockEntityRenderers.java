package com.railwayteam.railways.client;

import com.railwayteam.railways.content.conductor.ConductorRenderer;
import com.railwayteam.railways.content.conductor.whistle.ConductorWhistleFlagRenderer;
import com.railwayteam.railways.content.coupling.coupler.TrackCouplerRenderer;
import com.railwayteam.railways.content.fuel.tank.FuelTankRenderer;
import com.railwayteam.railways.content.semaphore.SemaphoreRenderer;
import com.railwayteam.railways.content.smokestack.block.diesel.DieselSmokeStackRenderer;
import com.railwayteam.railways.content.switches.TrackSwitchRenderer;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CREntities;
import com.railwayteam.railways.registry.forge.CRBlockEntitiesImpl;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceRenderer;
import com.simibubi.create.content.trains.bogey.BogeyBlockEntityRenderer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only registration keeps renderer factories out of common registry initialization. */
@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class NativeBlockEntityRenderers {
    private NativeBlockEntityRenderers() {}
    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CRBlockEntities.SEMAPHORE.get(), SemaphoreRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.TRACK_COUPLER.get(), TrackCouplerRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.ANDESITE_SWITCH.get(), TrackSwitchRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.BRASS_SWITCH.get(), TrackSwitchRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.MONO_BOGEY.get(), BogeyBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.INVISIBLE_BOGEY.get(), BogeyBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.INVISIBLE_MONO_BOGEY.get(), BogeyBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.BOGEY.get(), BogeyBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.CONDUCTOR_WHISTLE_FLAG.get(), ConductorWhistleFlagRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntities.DIESEL_SMOKE_STACK.get(), DieselSmokeStackRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntitiesImpl.FUEL_TANK.get(), FuelTankRenderer::new);
        event.registerBlockEntityRenderer(CRBlockEntitiesImpl.PORTABLE_FUEL_INTERFACE.get(), PortableStorageInterfaceRenderer::new);
        event.registerEntityRenderer(CREntities.CART_BLOCK.get(), NativeBlockEntityRenderers::cartRenderer);
        event.registerEntityRenderer(CREntities.CART_JUKEBOX.get(), NativeBlockEntityRenderers::cartRenderer);
        event.registerEntityRenderer(CREntities.CONDUCTOR.get(), ConductorRenderer::new);
    }

    private static <T extends AbstractMinecart> EntityRenderer<T, net.minecraft.client.renderer.entity.state.MinecartRenderState> cartRenderer(Context ctx) {
        return new net.minecraft.client.renderer.entity.AbstractMinecartRenderer<T, net.minecraft.client.renderer.entity.state.MinecartRenderState>(ctx, ModelLayers.MINECART) {
            @Override public net.minecraft.client.renderer.entity.state.MinecartRenderState createRenderState() {
                return new net.minecraft.client.renderer.entity.state.MinecartRenderState();
            }
        };
    }
}
