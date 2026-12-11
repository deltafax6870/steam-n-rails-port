package com.railwayteam.railways.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.FuelValues;
import org.jetbrains.annotations.Nullable;

/** Keep client classes out of common fuel lookup during dedicated-server startup. */
public final class ClientFuelValues {
    private ClientFuelValues() {}
    public static @Nullable FuelValues current() {
        var level = Minecraft.getInstance().level;
        return level == null ? null : level.fuelValues();
    }
}
