package com.railwayteam.railways.compat.tracks;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/** A tag union that follows registry tag reloads instead of binding during mod construction. */
public record LazyTrackTagIngredient(List<TagKey<Item>> tags) implements ICustomIngredient {
    public static final MapCodec<LazyTrackTagIngredient> CODEC = TagKey.codec(Registries.ITEM).listOf().fieldOf("tags")
            .xmap(LazyTrackTagIngredient::new, LazyTrackTagIngredient::tags);
    public LazyTrackTagIngredient { tags = List.copyOf(tags); }
    @SafeVarargs public static Ingredient of(TagKey<Item>... tags) { return new LazyTrackTagIngredient(List.of(tags)).toVanilla(); }
    @Override public boolean test(ItemStack stack) { return !stack.isEmpty() && tags.stream().anyMatch(stack::is); }
    @Override public Stream<Holder<Item>> items() {
        return tags.stream().flatMap(tag -> StreamSupport.stream(BuiltInRegistries.ITEM.getTagOrEmpty(tag).spliterator(), false)).distinct();
    }
    @Override public boolean isSimple() { return false; }
    @Override public IngredientType<?> getType() { return TrackIngredientTypes.TAG_UNION.get(); }
}
