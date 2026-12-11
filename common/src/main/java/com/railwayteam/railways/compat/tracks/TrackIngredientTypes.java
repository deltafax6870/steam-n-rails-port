package com.railwayteam.railways.compat.tracks;

import com.railwayteam.railways.Railways;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class TrackIngredientTypes {
    public static final DeferredRegister<IngredientType<?>> REGISTRY = DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, Railways.MOD_ID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<IngredientType<?>, IngredientType<SoftIngredient>> SOFT_ITEM =
            REGISTRY.register("soft_track_item", () -> new IngredientType<>(SoftIngredient.CODEC));
    public static final net.neoforged.neoforge.registries.DeferredHolder<IngredientType<?>, IngredientType<LazyTrackTagIngredient>> TAG_UNION =
            REGISTRY.register("track_tag_union", () -> new IngredientType<>(LazyTrackTagIngredient.CODEC));
    private TrackIngredientTypes() {}
}
