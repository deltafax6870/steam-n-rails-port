package com.railwayteam.railways.client;

import com.railwayteam.railways.registry.CRBlocks;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import java.util.ArrayList;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class NativeCopycatColors {
    private NativeCopycatColors() {}
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void register(RegisterColorHandlersEvent.BlockTintSources event) {
        var colors = event.getBlockColors();
        int count = 1;
        for (var block : BuiltInRegistries.BLOCK) count = Math.max(count, colors.getTintSources(block.defaultBlockState()).size());
        var sources = new ArrayList<BlockTintSource>();
        for (int index = 0; index < count; index++) {
            final int tint = index;
            sources.add(new BlockTintSource() {
                @Override public int color(BlockState state) { return -1; }
                @Override public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                    if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat)) return -1;
                    var material = copycat.getMaterial();
                    return material.getBlock() instanceof CopycatBlock ? -1 : colors.getTintSource(material, tint).colorInWorld(material, level, pos);
                }
                @Override public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                    if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat)) return -1;
                    var material = copycat.getMaterial();
                    return material.getBlock() instanceof CopycatBlock ? -1 : colors.getTintSource(material, tint).colorAsTerrainParticle(material, level, pos);
                }
            });
        }
        event.register(sources, CRBlocks.COPYCAT_HEADSTOCK.get());
    }
}
