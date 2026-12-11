/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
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

package com.railwayteam.railways.forge.events;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolbox;
import com.railwayteam.railways.content.fuel.LiquidFuelManager;
import com.railwayteam.railways.events.CommonEvents;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber
public class CommonEventsForge {
    @SubscribeEvent
    public static void onWorldTick(LevelTickEvent.Pre event) {
        CommonEvents.onWorldTickStart(event.getLevel());
    }

	@SubscribeEvent
	public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player)
			CommonEvents.onPlayerJoin(player);
	}

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.railwayteam.railways.content.palettes.painting.forge.PaintPitcherCapability.register(event);
        com.railwayteam.railways.content.fuel.tank.FuelTankBlockEntity.registerCapabilities(event);
        com.railwayteam.railways.content.fuel.psi.PortableFuelInterfaceBlockEntity.registerCapabilities(event);
        event.registerEntity(Capabilities.Item.ENTITY, com.railwayteam.railways.registry.CREntities.CONDUCTOR.get(),
                (conductor, context) -> toolboxCapability(conductor, null));
        event.registerEntity(Capabilities.Item.ENTITY_AUTOMATION, com.railwayteam.railways.registry.CREntities.CONDUCTOR.get(),
                CommonEventsForge::toolboxCapability);
    }

    private static net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.item.ItemResource>
            toolboxCapability(ConductorEntity conductor, net.minecraft.core.Direction side) {
        MountedToolbox toolbox = conductor.getToolbox();
        if (toolbox == null) return null;
        return conductor.level().getCapability(Capabilities.Item.BLOCK, conductor.blockPosition(),
                toolbox.getBlockState(), toolbox, side);
    }

	@SubscribeEvent
	public static void onTagsUpdated(TagsUpdatedEvent event) {
		if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)
			CommonEvents.onTagsUpdated();
	}

	@SubscribeEvent
	public static void addReloadListeners(AddServerReloadListenersEvent event) {
		event.addListener(Railways.asResource("liquid_fuels"), LiquidFuelManager.ReloadListener.INSTANCE);
	}
}
