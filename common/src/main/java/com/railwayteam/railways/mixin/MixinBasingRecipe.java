/*
 * Steam 'n' Rails
 * Copyright (c) 2025 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.Railways;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BasinRecipe.class)
public class MixinBasingRecipe {
    @WrapOperation(
        method = "apply(Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;Lnet/minecraft/world/item/crafting/Recipe;Z)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/Ingredient;test(Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private static boolean fixDyeWastingRecipe(Ingredient instance, ItemStack stack, Operation<Boolean> original, BasinBlockEntity basin, Recipe<?> recipe, boolean test) {
        Level level = basin.getLevel();
        var id = com.railwayteam.railways.util.RecipeIdentity.id(recipe);
        if (id != null && Railways.MOD_ID.equals(id.getNamespace()) && level != null) {
            ItemStack output = recipe instanceof com.simibubi.create.content.processing.recipe.ProcessingRecipe<?, ?> processing
                    ? processing.getResultItem(level.registryAccess())
                    : recipe.display().stream().map(display -> display.result().resolveForFirstStack(
                            net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level))).findFirst().orElse(ItemStack.EMPTY);
            if (!output.isEmpty() && ItemStack.isSameItem(stack, output)) return false;
        }

        return original.call(instance, stack);
    }
    @org.spongepowered.asm.mixin.injection.Inject(method = "convertShapeless", at = @At("RETURN"))
    private static void railways$convertedId(net.minecraft.world.item.crafting.RecipeHolder<?> source, Level level,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.item.crafting.RecipeHolder<BasinRecipe>> ci) {
        var converted = ci.getReturnValue();
        if (converted != null) com.railwayteam.railways.util.RecipeIdentity.register(converted.value(), converted.id().identifier());
    }
}
