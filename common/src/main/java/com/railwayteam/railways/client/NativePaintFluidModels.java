package com.railwayteam.railways.client;

import com.railwayteam.railways.content.palettes.painting.PaintFluid;
import com.railwayteam.railways.registry.CRFluids;
import com.railwayteam.railways.registry.forge.CRFluidsImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;

@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class NativePaintFluidModels {
    private NativePaintFluidModels() {}
    @SubscribeEvent public static void register(RegisterFluidModelsEvent event) {
        var model = new FluidModel.Unbaked(new Material(CRFluidsImpl.paintStillTexture(null)),
                new Material(CRFluidsImpl.paintFlowingTexture(null)), null,
                (net.neoforged.neoforge.client.fluid.FluidTintSource) null);
        var paint = CRFluids.PAINT.get();
        event.register(model, paint.getSource(), paint.getFlowing());
    }
    public static boolean isPaint(TypedInstance<Fluid> fluid) { return CRFluids.PAINT.get().isSame(fluid.typeHolder().value()); }
    public static TextureAtlasSprite stillSprite(TypedInstance<Fluid> fluid) {
        var color = fluid instanceof DataComponentGetter components ? PaintFluid.getStackColor(components).orElse(null) : null;
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getSprite(CRFluidsImpl.paintStillTexture(color));
    }
}
