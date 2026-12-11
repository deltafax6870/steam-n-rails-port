/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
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

package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.content.conductor.ConductorCapItem;
import com.railwayteam.railways.registry.CRBlockPartials;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Named cap items use migrated item definitions instead of the removed item model shaper. */
@Mixin(ItemModelResolver.class)
public abstract class MixinItemModelShaper {
    @ModifyVariable(method = "updateForTopItem", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ItemStack railways$namedCap(ItemStack stack) {
        if (!(stack.getItem() instanceof ConductorCapItem)) return stack;
        var assigned = stack.get(DataComponents.ITEM_MODEL);
        if (assigned != null && !assigned.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) return stack;
        String name = stack.getHoverName().getString();
        if (name.startsWith("[sus]")) name = name.substring(5);
        var partial = CRBlockPartials.CUSTOM_CONDUCTOR_CAPS.get(name);
        if (partial == null) return stack;
        var visual = stack.copy();
        visual.set(DataComponents.ITEM_MODEL, partial.modelId().withPath(path -> path.startsWith("item/") ? path.substring(5) : path));
        return visual;
    }
}
