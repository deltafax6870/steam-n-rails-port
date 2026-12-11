package com.railwayteam.railways.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/** Legacy typed NBT reads with the same empty/default behavior as the old API. */
public final class NbtCompat {
    public static final int ANY_NUMERIC = 99;
    private NbtCompat() {}

    public static boolean contains(CompoundTag compound, String key, int type) {
        Tag value = compound.get(key);
        return value != null && (type == ANY_NUMERIC ? value instanceof NumericTag : value.getId() == type);
    }

    public static ListTag list(CompoundTag compound, String key, int elementType) {
        ListTag list = compound.getListOrEmpty(key);
        for (Tag value : list) if (value.getId() != elementType) return new ListTag();
        return list;
    }
    public static net.minecraft.world.item.ItemStack readStack(net.minecraft.core.HolderLookup.Provider registries, Tag tag) {
        return net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
                .resultOrPartial(error -> org.slf4j.LoggerFactory.getLogger("railways").warn("Unable to read stored item: {}", error))
                .orElse(net.minecraft.world.item.ItemStack.EMPTY);
    }

    public static Tag writeStack(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.world.item.ItemStack stack) {
        return net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), stack).getOrThrow();
    }

    public static CompoundTag writeBlockPos(net.minecraft.core.BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("X", pos.getX()); tag.putInt("Y", pos.getY()); tag.putInt("Z", pos.getZ());
        return tag;
    }

    public static net.minecraft.core.BlockPos readBlockPos(CompoundTag tag) {
        return new net.minecraft.core.BlockPos(tag.getIntOr("X", 0), tag.getIntOr("Y", 0), tag.getIntOr("Z", 0));
    }
    public static java.util.UUID uuid(CompoundTag tag, String key) {
        return tag.read(key, net.minecraft.core.UUIDUtil.CODEC).orElseThrow(() -> new IllegalArgumentException("Missing or invalid UUID field: " + key));
    }
    public static void putUuid(CompoundTag tag, String key, java.util.UUID value) {
        tag.store(key, net.minecraft.core.UUIDUtil.CODEC, value);
    }
    public static boolean hasUuid(CompoundTag tag, String key) {
        return tag.read(key, net.minecraft.core.UUIDUtil.CODEC).isPresent();
    }
}
