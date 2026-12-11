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

package com.railwayteam.railways.multiloader.forge;

import com.railwayteam.railways.multiloader.*;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@EventBusSubscriber(modid = "railways")
public class PacketSetImpl extends PacketSet {
    private static final Map<String, PacketSetImpl> SETS = new LinkedHashMap<>();

    protected PacketSetImpl(String id, int version,
            List<Function<FriendlyByteBuf, S2CPacket>> s2cPackets,
            Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
            List<Function<FriendlyByteBuf, C2SPacket>> c2sPackets,
            Object2IntMap<Class<? extends C2SPacket>> c2sTypes) {
        super(id, version, s2cPackets, s2cTypes, c2sPackets, c2sTypes);
        if (SETS.putIfAbsent(id, this) != null) throw new IllegalStateException("Duplicate packet set: " + id);
    }

    @Override public void registerS2CListener() {}
    @Override public void registerC2SListener() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        for (PacketSetImpl set : SETS.values()) {
            var registrar = event.registrar(Integer.toString(set.version));
            var clientType = new CustomPacketPayload.Type<RawPayload>(set.s2cPacket);
            var serverType = new CustomPacketPayload.Type<RawPayload>(set.c2sPacket);
            registrar.playToClient(clientType, RawPayload.codec(clientType, 1048576),
                    (payload, context) -> ClientPacketBridge.receive(set, payload.data()));
            registrar.playToServer(serverType, RawPayload.codec(serverType, 32767), (payload, context) -> {
                if (!(context.player() instanceof ServerPlayer player)) return;
                var buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(payload.data()), player.registryAccess());
                try { set.handleC2SPacket(player, buffer); }
                finally { buffer.release(); }
            });
        }
    }

    @Override public void send(CustomPacketPayload packet) { ClientPacketBridge.send(packet); }
    @Override public void sendTo(ServerPlayer player, CustomPacketPayload packet) { PacketDistributor.sendToPlayer(player, packet); }
    @Override public void sendTo(PlayerSelection selection, CustomPacketPayload packet) { ((PlayerSelectionImpl) selection).send(packet); }
    @Override protected FriendlyByteBuf newWriteBuffer(boolean client) {
        if (client) return ClientPacketBridge.newBuffer();
        var server = java.util.Objects.requireNonNull(net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(), "Server unavailable for Railways packet");
        return new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
    }
    @Override protected void doSendC2S(FriendlyByteBuf buffer) { ClientPacketBridge.send(RawPayload.copy(c2sPacket, buffer)); }

    public record RawPayload(CustomPacketPayload.Type<RawPayload> type, byte[] data) implements CustomPacketPayload {
        static RawPayload copy(Identifier id, FriendlyByteBuf source) {
            byte[] data = new byte[source.readableBytes()];
            source.getBytes(source.readerIndex(), data);
            return new RawPayload(new CustomPacketPayload.Type<>(id), data);
        }
        static StreamCodec<RegistryFriendlyByteBuf, RawPayload> codec(CustomPacketPayload.Type<RawPayload> type, int limit) {
            return new StreamCodec<>() {
                @Override public RawPayload decode(RegistryFriendlyByteBuf buffer) { return new RawPayload(type, buffer.readByteArray(limit)); }
                @Override public void encode(RegistryFriendlyByteBuf buffer, RawPayload payload) {
                    if (payload.data.length > limit) throw new IllegalArgumentException("Railways payload exceeds size limit");
                    buffer.writeByteArray(payload.data);
                }
            };
        }
    }

    public static PacketSet create(String id, int version,
            List<Function<FriendlyByteBuf, S2CPacket>> s2cPackets,
            Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
            List<Function<FriendlyByteBuf, C2SPacket>> c2sPackets,
            Object2IntMap<Class<? extends C2SPacket>> c2sTypes) {
        return new PacketSetImpl(id, version, s2cPackets, s2cTypes, c2sPackets, c2sTypes);
    }
}
