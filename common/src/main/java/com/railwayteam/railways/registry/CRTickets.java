package com.railwayteam.railways.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.TicketType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Camera tickets expire shortly after the viewer stops refreshing them. */
public final class CRTickets {
    public static final DeferredRegister<TicketType> REGISTRY = DeferredRegister.create(Registries.TICKET_TYPE, "railways");
    public static final DeferredHolder<TicketType, TicketType> CONDUCTOR_VIEW = REGISTRY.register("conductor_view",
            () -> new TicketType(40L, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION));
    private CRTickets() {}
}
