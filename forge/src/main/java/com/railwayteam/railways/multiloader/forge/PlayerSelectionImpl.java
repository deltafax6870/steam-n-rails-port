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

package com.railwayteam.railways.multiloader.forge;

import com.railwayteam.railways.forge.mixin.ChunkMapAccessor;
import com.railwayteam.railways.multiloader.PlayerSelection;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class PlayerSelectionImpl extends PlayerSelection {
    private final Consumer<CustomPacketPayload> target;
    private PlayerSelectionImpl(Consumer<CustomPacketPayload> target) { this.target = target; }
    public void send(CustomPacketPayload payload) { target.accept(payload); }
    @Override public void accept(Identifier id, FriendlyByteBuf buffer) { send(PacketSetImpl.RawPayload.copy(id, buffer)); }

    public static PlayerSelection all() { return new PlayerSelectionImpl(PacketDistributor::sendToAllPlayers); }
    public static PlayerSelection allWith(Predicate<ServerPlayer> condition) {
        return new PlayerSelectionImpl(payload -> {
            var server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers())
                if (condition.test(player)) PacketDistributor.sendToPlayer(player, payload);
        });
    }
    public static PlayerSelection of(ServerPlayer player) {
        return new PlayerSelectionImpl(payload -> PacketDistributor.sendToPlayer(player, payload));
    }
    public static PlayerSelection tracking(Entity entity) {
        return new PlayerSelectionImpl(payload -> PacketDistributor.sendToPlayersTrackingEntity(entity, payload));
    }
    public static PlayerSelection trackingWith(Entity entity, Predicate<ServerPlayer> condition) {
        return new PlayerSelectionImpl(payload -> {
            if (!(entity.level() instanceof ServerLevel level)) return;
            var tracked = ((ChunkMapAccessor) level.getChunkSource().chunkMap).getEntityMap().get(entity.getId());
            if (tracked == null) return;
            var packet = new ClientboundCustomPayloadPacket(payload);
            for (var connection : ((ChunkMapAccessor.TrackedEntityAccessor) tracked).getSeenBy())
                if (condition.test(connection.getPlayer())) connection.send(packet);
        });
    }
    public static PlayerSelection tracking(BlockEntity blockEntity) {
        return tracking((ServerLevel) blockEntity.getLevel(), blockEntity.getBlockPos());
    }
    public static PlayerSelection tracking(ServerLevel level, BlockPos pos) {
        return new PlayerSelectionImpl(payload -> PacketDistributor.sendToPlayersTrackingChunk(level,
                new net.minecraft.world.level.ChunkPos(pos.getX() >> 4, pos.getZ() >> 4), payload));
    }
    public static PlayerSelection trackingAndSelf(ServerPlayer player) {
        return new PlayerSelectionImpl(payload -> PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload));
    }
}
