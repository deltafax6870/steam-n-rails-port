package com.railwayteam.railways.util;

import java.util.function.Supplier;
import net.minecraft.world.InteractionResult;

public final class InteractionCompat {
    private InteractionCompat() {}
    public static InteractionResult sidedSuccess(boolean client) {
        return client ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }
    public static InteractionResult useParent(Supplier<InteractionResult> itemUse, Supplier<InteractionResult> emptyUse) {
        InteractionResult result = itemUse.get();
        return result == InteractionResult.TRY_WITH_EMPTY_HAND ? emptyUse.get() : result;
    }
}
