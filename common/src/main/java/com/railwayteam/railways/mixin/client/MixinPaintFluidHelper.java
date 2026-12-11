package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.client.NativePaintFluidModels;
import net.createmod.catnip.impl.neoforge.service.NeoForgeClientFluidHelper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.TypedInstance;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NeoForgeClientFluidHelper.class)
public class MixinPaintFluidHelper {
    @Inject(method = "getStillTexture", at = @At("HEAD"), cancellable = true, remap = false)
    private void railways$paintSprite(TypedInstance<Fluid> fluid, CallbackInfoReturnable<TextureAtlasSprite> ci) {
        if (NativePaintFluidModels.isPaint(fluid)) ci.setReturnValue(NativePaintFluidModels.stillSprite(fluid));
    }
}
