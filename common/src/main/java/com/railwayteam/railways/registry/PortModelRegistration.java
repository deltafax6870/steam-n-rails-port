package com.railwayteam.railways.registry;

import com.tterrag.registrate.util.nullness.NonNullConsumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Model registration for native APIs; the dependency's legacy hooks are no-ops. */
public final class PortModelRegistration {
    private PortModelRegistration() {}
    public static <B extends Block> NonNullConsumer<B> blockModel(Supplier<UnaryOperator<BlockStateModel>> factory) {
        return block -> CatnipServices.PLATFORM.executeOnClientOnly(() ->
                () -> com.railwayteam.railways.client.NativeModelHooks.registerBlock(block, factory));
    }
    public static <I extends Item> NonNullConsumer<I> itemModel(Supplier<UnaryOperator<ItemModel>> factory) {
        return item -> CatnipServices.PLATFORM.executeOnClientOnly(() ->
                () -> com.railwayteam.railways.client.NativeModelHooks.registerItem(item, factory));
    }
}
