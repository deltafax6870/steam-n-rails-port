/*
 * Steam 'n' Rails
 * Copyright (c) 2024-2025 The Railways Team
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

package com.railwayteam.railways.multiloader.fluid.forge;

import com.mojang.serialization.Codec;
import com.railwayteam.railways.annotation.multiloader.ImplClass;
import com.railwayteam.railways.multiloader.fluid.MultiloaderFluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ImplClass
public class MultiloaderFluidStackImpl extends MultiloaderFluidStack {

    public static Codec<MultiloaderFluidStack> makeCodec() {
        return FluidStack.CODEC.xmap(MultiloaderFluidStackImpl::new, fs -> ((MultiloaderFluidStackImpl) fs).wrapped);
    }

    public static MultiloaderFluidStack makeEmpty() {
        return new MultiloaderFluidStackImpl(FluidStack.EMPTY);
    }

    private final FluidStack wrapped;

    public MultiloaderFluidStackImpl(FluidStack wrapped) {
        this.wrapped = wrapped;
    }

    public MultiloaderFluidStackImpl(Fluid fluid, int amount) {
        this(new FluidStack(fluid, amount));
    }

    public MultiloaderFluidStackImpl(Fluid fluid, int amount, CompoundTag nbt) {
        this(new FluidStack(fluid, amount));
        setTag(nbt);
    }

    public MultiloaderFluidStackImpl(FluidStack stack, int amount) {
        this(stack.copyWithAmount(amount));
    }

    public MultiloaderFluidStackImpl(MultiloaderFluidStack stack, int amount) {
        this(((MultiloaderFluidStackImpl) stack).wrapped, amount);
    }

    @Override
    public MultiloaderFluidStack setAmount(long amount) {
        wrapped.setAmount(Math.toIntExact(amount));
        return this;
    }

    @Override
    public Fluid getFluid() {
        return wrapped.getFluid();
    }

    public final Fluid getRawFluid() {
        return wrapped.getFluid();
    }

    @Override
    public long getAmount() {
        return wrapped.getAmount();
    }

    @Override
    public boolean isEmpty() {
        return wrapped.isEmpty();
    }

    @Override
    public boolean isFluidEqual(MultiloaderFluidStack other) {
        return FluidStack.isSameFluidSameComponents(wrapped, ((MultiloaderFluidStackImpl) other).wrapped);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.merge((CompoundTag) FluidStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), wrapped).getOrThrow());
        return nbt;
    }

    public static MultiloaderFluidStack loadFluidStackFromNBT(CompoundTag tag, HolderLookup.Provider registries) {
        return new MultiloaderFluidStackImpl(FluidStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag).getOrThrow());
    }

    @Override
    public void setTag(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) wrapped.remove(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        else wrapped.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
    }

    @Override
    public @Nullable CompoundTag getTag() {
        var data = wrapped.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    public @Nullable CompoundTag getChildTag(String childName) {
        var tag = getTag();
        return tag == null ? null : tag.getCompound(childName).orElse(null);
    }

    @Override
    public Component getDisplayName() {
        return wrapped.getHoverName();
    }

    public String getTranslationKey() {
        return wrapped.getDescriptionId();
    }

    public static MultiloaderFluidStack readFromPacket(RegistryFriendlyByteBuf buffer) {
        return new MultiloaderFluidStackImpl(FluidStack.OPTIONAL_STREAM_CODEC.decode(buffer));
    }

    @Override
    public RegistryFriendlyByteBuf writeToPacket(RegistryFriendlyByteBuf buffer) {
        FluidStack.OPTIONAL_STREAM_CODEC.encode(buffer, wrapped);
        return buffer;
    }

    @Override
    public MultiloaderFluidStack copy() {
        return new MultiloaderFluidStackImpl(wrapped.copy());
    }

    @Override
    public boolean containsFluid(@NotNull MultiloaderFluidStack other) {
        return isFluidEqual(other) && getAmount() >= other.getAmount();
    }

    @Override
    public boolean isFluidStackIdentical(MultiloaderFluidStack other) {
        return FluidStack.matches(wrapped, ((MultiloaderFluidStackImpl) other).wrapped);
    }

    @Override
    public boolean isFluidEqual(@NotNull ItemStack other) {
        return net.neoforged.neoforge.fluids.FluidUtil.getFluidContained(other)
                .map(stack -> FluidStack.isSameFluidSameComponents(wrapped, stack)).orElse(false);
    }

    @Override
    public boolean isLighterThanAir() {
        return getFluid().getFluidType().isLighterThanAir();
    }

    @Override
    public SizedFluidIngredient asFluidIngredient() {
        return new SizedFluidIngredient(net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient.of(false, getWrapped()), wrapped.getAmount());
    }

    @Override
    public final int hashCode() {
        return FluidStack.hashFluidAndComponents(wrapped);
    }

    /**
     * Default equality comparison for a FluidStack. Same functionality as isFluidEqual().
     *
     * This is included for use in data structures.
     */
    @Override
    public final boolean equals(Object obj) {
        if (!(obj instanceof MultiloaderFluidStack fs))
            return false;

        return isFluidEqual(fs);
    }

    public static MultiloaderFluidStack create(Fluid fluid, long amount, @Nullable CompoundTag nbt) {
        return new MultiloaderFluidStackImpl(fluid, Math.toIntExact(amount), nbt);
    }

    public FluidStack getWrapped() {
        return wrapped;
    }
}
