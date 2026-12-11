package com.railwayteam.railways.compat;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintFluid;
import com.railwayteam.railways.registry.CRFluids;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** Shared runtime recipe-viewer ingredient, independent of asset-generation tooling. */
public final class RuntimePaintIngredients {
    private RuntimePaintIngredients() {}
    public static SizedFluidIngredient palettesPaint(PalettesColor color, long amount) {
        var components = DataComponentExactPredicate.builder().expect(DataComponents.CUSTOM_DATA,
                CustomData.of(PaintFluid.setColor(new CompoundTag(), color))).build();
        return new SizedFluidIngredient(new DataComponentFluidIngredient(
                HolderSet.direct(BuiltInRegistries.FLUID.wrapAsHolder(CRFluids.PAINT.get())), components, false), Math.toIntExact(amount));
    }
}
