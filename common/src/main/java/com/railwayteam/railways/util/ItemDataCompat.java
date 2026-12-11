package com.railwayteam.railways.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

/** Item custom data is copied for reading and explicitly written after mutation. */
public final class ItemDataCompat {
    private ItemDataCompat() {}
    public static @Nullable CompoundTag read(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }
    public static CompoundTag readOrEmpty(ItemStack stack) {
        CompoundTag tag = read(stack);
        return tag == null ? new CompoundTag() : tag;
    }
    public static void write(ItemStack stack, @Nullable CompoundTag tag) {
        if (tag == null || tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    public static boolean hasData(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && !data.isEmpty();
    }
    public static void setBlockEntityData(ItemStack stack, net.minecraft.world.level.block.entity.BlockEntityType<?> type, CompoundTag tag) {
        stack.set(DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.TypedEntityData.of(type, tag));
    }
}
