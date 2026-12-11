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

package com.railwayteam.railways.compat.tracks;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/** Resolve optional items lazily; missing mods never turn the ingredient into air. */
public final class SoftIngredient implements ICustomIngredient {
    public static final MapCodec<SoftIngredient> CODEC = Identifier.CODEC.fieldOf("item").xmap(SoftIngredient::new, value -> value.item);
    public final Identifier item;
    public SoftIngredient(Identifier item) { this.item = item; }
    public static Ingredient of(Identifier item) { return new SoftIngredient(item).toVanilla(); }
    @Override public boolean test(ItemStack stack) { return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(item); }
    @Override public Stream<Holder<Item>> items() {
        return BuiltInRegistries.ITEM.getOptional(item).stream().map(Item::builtInRegistryHolder).map(value -> (Holder<Item>) value);
    }
    @Override public boolean isSimple() { return false; }
    @Override public IngredientType<?> getType() { return TrackIngredientTypes.SOFT_ITEM.get(); }
}
