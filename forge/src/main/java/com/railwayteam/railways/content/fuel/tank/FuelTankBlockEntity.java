/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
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

package com.railwayteam.railways.content.fuel.tank;

import com.railwayteam.railways.content.fuel.LiquidFuelTrainHandler;
import com.railwayteam.railways.registry.forge.CRBlockEntitiesImpl;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** Fuel filtering on Create's current multiblock, persistence and transactional backend. */
public class FuelTankBlockEntity extends com.simibubi.create.content.fluids.tank.FluidTankBlockEntity {
    public FuelTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }
    @Override protected FuelFluidHandler createInventory() {
        return new FuelFluidHandler(getCapacityMultiplier(), this::onFluidStackChanged);
    }
    @Override public FuelTankBlockEntity getControllerBE() {
        var controller = super.getControllerBE();
        return controller instanceof FuelTankBlockEntity fuelTank ? fuelTank : null;
    }
    public boolean hasWindow() { return window; }
    public int getLuminosity() { return luminosity; }
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, CRBlockEntitiesImpl.FUEL_TANK.get(),
                (tank, side) -> tank.getFluidResourceCapability());
    }
    public static final class FuelFluidHandler extends SmartFluidTank {
        public FuelFluidHandler(int capacity, Consumer<FluidStack> callback) { super(capacity, callback); }
        @Override public boolean isFluidValid(FluidStack stack) {
            return LiquidFuelTrainHandler.isFuelForTanks(stack.getFluid());
        }
        @Override public int fill(FluidStack resource, FluidAction action) {
            return isFluidValid(resource) ? super.fill(resource, action) : 0;
        }
    }
}
