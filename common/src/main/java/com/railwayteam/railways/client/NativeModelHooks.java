package com.railwayteam.railways.client;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class NativeModelHooks {
    private static final Map<Block, List<Supplier<UnaryOperator<BlockStateModel>>>> BLOCKS = new ConcurrentHashMap<>();
    private static final Map<Item, List<Supplier<UnaryOperator<ItemModel>>>> ITEMS = new ConcurrentHashMap<>();
    private NativeModelHooks() {}
    public static void registerBlock(Block block, Supplier<UnaryOperator<BlockStateModel>> factory) {
        BLOCKS.computeIfAbsent(block, ignored -> new CopyOnWriteArrayList<>()).add(factory);
    }
    public static void registerItem(Item item, Supplier<UnaryOperator<ItemModel>> factory) {
        ITEMS.computeIfAbsent(item, ignored -> new CopyOnWriteArrayList<>()).add(factory);
    }
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void modifyModels(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().blockStateModels().replaceAll((state, original) -> {
            var factories = BLOCKS.get(state.getBlock());
            BlockStateModel model = original;
            if (factories != null) for (var factory : factories) model = java.util.Objects.requireNonNull(factory.get().apply(model));
            return model;
        });
        var models = event.getBakingResult().itemStackModels();
        ITEMS.forEach((item, factories) -> {
            var id = BuiltInRegistries.ITEM.getKey(item);
            ItemModel model = models.get(id);
            if (model == null) {
                org.slf4j.LoggerFactory.getLogger("railways").warn("Missing item model for custom Railways model: {}", id);
                return;
            }
            for (var factory : factories) model = java.util.Objects.requireNonNull(factory.get().apply(model));
            models.put(id, model);
        });
    }
}
