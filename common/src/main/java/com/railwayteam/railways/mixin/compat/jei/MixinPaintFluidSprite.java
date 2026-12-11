package com.railwayteam.railways.mixin.compat.jei;

import com.railwayteam.railways.annotation.mixin.ConditionalMixin;
import com.railwayteam.railways.client.NativePaintFluidModels;
import com.railwayteam.railways.compat.Mods;
import java.util.Optional;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@ConditionalMixin(mods = Mods.JEI)
@Mixin(value = mezz.jei.neoforge.platform.FluidHelper.class, remap = false)
public class MixinPaintFluidSprite {
    @Inject(method = "getStillFluidSprite(Lnet/neoforged/neoforge/fluids/FluidStack;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private void railways$paintSprite(FluidStack fluid, CallbackInfoReturnable<Optional<TextureAtlasSprite>> ci) {
        if (NativePaintFluidModels.isPaint(fluid)) ci.setReturnValue(Optional.of(NativePaintFluidModels.stillSprite(fluid)));
    }
}
