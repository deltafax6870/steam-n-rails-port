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

package com.railwayteam.railways.content.fuel.psi;

import com.railwayteam.railways.mixin.AccessorPortableFluidInterfaceBlockEntity;
import com.railwayteam.railways.mixin_interfaces.IContraptionFuel;
import com.railwayteam.railways.registry.forge.CRBlockEntitiesImpl;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Native portable-fluid transfers directed exclusively to the contraption's fuel tanks. */
public class PortableFuelInterfaceBlockEntity extends com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity {
    public PortableFuelInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }
    @Override public void startTransferringTo(Contraption contraption, float distance) {
        super.startTransferringTo(contraption, distance);
        var fuels = ((IContraptionFuel) contraption).railways$getFluidFuels();
        capability = new InterfaceFluidHandler(fuels == null ? new FluidTank(0) : fuels);
    }
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, CRBlockEntitiesImpl.PORTABLE_FUEL_INTERFACE.get(),
                (blockEntity, side) -> ((AccessorPortableFluidInterfaceBlockEntity) blockEntity).railways$getFluidResourceCapability());
    }
}
