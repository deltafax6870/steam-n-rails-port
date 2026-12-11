package com.railwayteam.railways.util;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/** Exact unit-vector lookup; diagonal and distant offsets have no direction. */
public final class DirectionCompat {
    private DirectionCompat() {}
    public static @Nullable Direction fromDelta(int x, int y, int z) {
        for (Direction direction : Direction.values())
            if (direction.getStepX() == x && direction.getStepY() == y && direction.getStepZ() == z) return direction;
        return null;
    }
}
