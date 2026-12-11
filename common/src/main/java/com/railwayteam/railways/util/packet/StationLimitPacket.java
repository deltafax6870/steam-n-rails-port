package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.mixin_interfaces.ILimited;
import com.railwayteam.railways.multiloader.C2SPacket;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/** Station checkbox update, independent of Create's private packet construction and codec. */
public record StationLimitPacket(BlockPos pos, boolean enabled) implements C2SPacket {
    public StationLimitPacket { pos = pos.immutable(); }
    public StationLimitPacket(FriendlyByteBuf buffer) { this(buffer.readBlockPos(), buffer.readBoolean()); }
    @Override public void write(FriendlyByteBuf buffer) { buffer.writeBlockPos(pos); buffer.writeBoolean(enabled); }
    @Override public void handle(ServerPlayer player) {
        if (player.isSpectator() || !player.getAbilities().mayBuild || player.blockPosition().distSqr(pos) > 64
                || !player.level().isLoaded(pos)) return;
        if (!(player.level().getBlockEntity(pos) instanceof StationBlockEntity stationEntity)) return;
        var station = stationEntity.getStation();
        var location = stationEntity.edgePoint.determineGraphLocation();
        if (station == null || location == null) return;
        ((ILimited) station).setLimitEnabled(enabled);
        Create.RAILWAYS.sync.pointAdded(location.graph, station);
        Create.RAILWAYS.markTracksDirty();
        stationEntity.sendData();
    }
}
