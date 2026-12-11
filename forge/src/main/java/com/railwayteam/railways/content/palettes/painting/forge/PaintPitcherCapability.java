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

package com.railwayteam.railways.content.palettes.painting.forge;

import com.railwayteam.railways.content.palettes.painting.*;
import com.railwayteam.railways.registry.CRFluids;
import com.railwayteam.railways.registry.CRItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/** Transactional pitcher exchange: fluid transfers operate on whole paint levels. */
public final class PaintPitcherCapability implements ResourceHandler<FluidResource> {
    private final ItemAccess access;
    private PaintPitcherCapability(ItemAccess access) { this.access = access; }
    public static void register(RegisterCapabilitiesEvent event) {
        var items = new java.util.ArrayList<net.minecraft.world.level.ItemLike>();
        items.add(CRItems.EMPTY_PAINT_PITCHER.get());
        for (var item : CRItems.FILLED_PITCHERS) items.add(item.get());
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new PaintPitcherCapability(access),
                items.toArray(net.minecraft.world.level.ItemLike[]::new));
    }
    private ItemStack container() { return access.getResource().toStack(); }
    private int levels() {
        ItemStack stack = container();
        return stack.getItem() instanceof PaintPitcherItem pitcher ? pitcher.getLevels(stack) : 0;
    }
    private @Nullable PitcherColor color() {
        return container().getItem() instanceof PaintPitcherItem pitcher ? new PitcherColor(pitcher.getColor()) : null;
    }
    private static @Nullable PitcherColor color(FluidResource resource) {
        if (resource.getFluid() == Fluids.WATER) return PitcherColor.SANDY_WATER;
        if (!CRFluids.PAINT.get().isSame(resource.getFluid())) return null;
        var data = resource.get(DataComponents.CUSTOM_DATA);
        var color = PaintFluid.getColor(data == null ? null : data.copyTag()).orElse(null);
        return color == null ? null : new PitcherColor(color);
    }
    @Override public int size() { return 1; }
    private static void checkIndex(int index) { if (index != 0) throw new IndexOutOfBoundsException(index); }
    @Override public FluidResource getResource(int index) {
        checkIndex(index);
        PitcherColor color = color();
        if (color == null || levels() == 0 || access.getAmount() == 0) return FluidResource.EMPTY;
        if (color.isSandyWater()) return FluidResource.of(Fluids.WATER);
        var tag = PaintFluid.setColor(new CompoundTag(), color.color());
        return FluidResource.of(CRFluids.PAINT.get().getSource()).with(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    @Override public long getAmountAsLong(int index) { checkIndex(index); return access.getAmount() == 0 ? 0 : levels() * PaintPitcherItem.FLUID_PER_LEVEL; }
    @Override public long getCapacityAsLong(int index, FluidResource resource) { checkIndex(index); return PaintPitcherItem.MAX_LEVELS * PaintPitcherItem.FLUID_PER_LEVEL; }
    @Override public boolean isValid(int index, FluidResource resource) {
        checkIndex(index);
        PitcherColor requested = color(resource), current = color();
        return requested != null && (current == null || current.equals(requested));
    }
    @Override public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        checkIndex(index); TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!isValid(index, resource) || access.getAmount() == 0) return 0;
        int current = levels();
        int added = (int) Math.min(amount / PaintPitcherItem.FLUID_PER_LEVEL, PaintPitcherItem.MAX_LEVELS - current);
        if (added <= 0) return 0;
        ItemStack result = color(resource).getItemEntry().get().copyAsFilledStack(container(), current + added);
        return access.exchange(ItemResource.of(result), 1, transaction) == 1 ? (int) (added * PaintPitcherItem.FLUID_PER_LEVEL) : 0;
    }
    @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        checkIndex(index); TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!resource.equals(getResource(index))) return 0;
        int current = levels();
        int removed = (int) Math.min(amount / PaintPitcherItem.FLUID_PER_LEVEL, current);
        if (removed <= 0) return 0;
        ItemStack result = color().getItemEntry().get().copyAsFilledStack(container(), current - removed);
        return access.exchange(ItemResource.of(result), 1, transaction) == 1 ? (int) (removed * PaintPitcherItem.FLUID_PER_LEVEL) : 0;
    }
}
