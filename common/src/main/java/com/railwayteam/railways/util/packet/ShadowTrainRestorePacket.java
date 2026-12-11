/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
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

package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.mixin.AccessorTrainRelocator;
import com.railwayteam.railways.multiloader.S2CPacket;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;

public record ShadowTrainRestorePacket(Train train) implements S2CPacket {
    public ShadowTrainRestorePacket(FriendlyByteBuf buf) {
        this(Train.STREAM_CODEC.decode((net.minecraft.network.RegistryFriendlyByteBuf) buf));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        Train.STREAM_CODEC.encode((net.minecraft.network.RegistryFriendlyByteBuf) buffer, train);
    }

    @Override
    public void handle(Minecraft mc) {
        new ClientHandler().handle(mc);
    }

    private final class ClientHandler {
        void handle(Minecraft mc) {
            mc.execute(() -> {
                if (mc.player == null) return;

                AccessorTrainRelocator.railways$setRelocatingTrain(ShadowRealm.MARKER);
                AccessorTrainRelocator.railways$setRelocatingOrigin(mc.player.blockPosition());
                AccessorTrainRelocator.railways$setRelocatingEntityId(-1);
                ShadowRealm.clientShadowRestoringTrain = train;
            });

        }
    }
}
