package com.railwayteam.railways.client;

import com.railwayteam.railways.content.conductor.ConductorCapModel;
import com.railwayteam.railways.registry.CRItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class NativeCapEquipment {
    private NativeCapEquipment() {}
    @SubscribeEvent public static void register(RegisterClientExtensionsEvent event) {
        var extension = new IClientItemExtensions() {
            @Override public Model getGenericArmorModel(ItemStack stack, EquipmentClientInfo.LayerType type, Model original) {
                return original instanceof HumanoidModel<?> humanoid ? ConductorCapModel.of(stack, humanoid) : original;
            }
        };
        for (var cap : CRItems.ITEM_CONDUCTOR_CAP.values()) event.registerItem(extension, cap.get());
        for (var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK)
            if (block instanceof com.railwayteam.railways.content.palettes.boiler.BoilerBlock)
                event.registerBlock(new com.simibubi.create.foundation.block.render.ReducedDestroyEffects(), block);
    }
}
