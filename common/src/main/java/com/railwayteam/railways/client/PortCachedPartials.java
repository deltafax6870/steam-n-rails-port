package com.railwayteam.railways.client;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.api.client.render.SuperBufferFactory;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.createmod.catnip.api.client.render.SuperByteBufferCache;
import net.minecraft.world.level.block.state.BlockState;

/** Cache partial models through the current Catnip model-buffer factory. */
public final class PortCachedPartials {
    private record Key(PartialModel model, BlockState state) {}
    private static final SuperByteBufferCache.Compartment<Key> CACHE = new SuperByteBufferCache.Compartment<>();
    static { SuperByteBufferCache.getInstance().registerCompartment(CACHE); }
    private PortCachedPartials() {}
    public static PortSuperBuffer partial(PartialModel model, BlockState state) {
        return PortSuperBuffer.wrap(SuperByteBufferCache.getInstance().get(CACHE, new Key(model, state),
                () -> SuperBufferFactory.getInstance().createForBlock(model.get(), state)));
    }
}
