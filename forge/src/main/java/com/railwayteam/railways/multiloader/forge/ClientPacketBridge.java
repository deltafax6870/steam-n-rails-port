package com.railwayteam.railways.multiloader.forge;

import com.railwayteam.railways.multiloader.PacketSet;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Client references are isolated from common packet registration. */
final class ClientPacketBridge {
    private ClientPacketBridge() {}
    static void send(CustomPacketPayload payload) { ClientPacketDistributor.sendToServer(payload); }
    static RegistryFriendlyByteBuf newBuffer() {
        var connection = java.util.Objects.requireNonNull(Minecraft.getInstance().getConnection(), "Client connection unavailable");
        return new RegistryFriendlyByteBuf(Unpooled.buffer(), connection.registryAccess());
    }
    static void receive(PacketSet set, byte[] bytes) {
        var connection = java.util.Objects.requireNonNull(Minecraft.getInstance().getConnection(), "Client connection unavailable");
        var buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), connection.registryAccess());
        try { set.handleS2CPacket(Minecraft.getInstance(), buffer); }
        finally { buffer.release(); }
    }
}
