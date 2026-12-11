package com.railwayteam.railways.mixin;

import com.railwayteam.railways.util.RecipeIdentity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeMap.class)
public class MixinRecipeMapIdentity {
    @Inject(method = "create", at = @At("HEAD"))
    private static void railways$recordIds(Iterable<RecipeHolder<?>> recipes, CallbackInfoReturnable<RecipeMap> ci) {
        for (var holder : recipes) RecipeIdentity.register(holder.value(), holder.id().identifier());
    }
}
