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

package com.railwayteam.railways.mixin.conductor_possession;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Uses the native tracking-view diff for camera chunk delivery and block updates. */
@Mixin(value = ChunkMap.class, priority = 1200)
public abstract class ChunkMapMixin {
    @Redirect(method = "updateChunkTracking", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos railways$cameraTrackingCenter(ServerPlayer player) {
        var camera = player.getCamera();
        if (camera instanceof ConductorEntity
            || camera.getClass().getName().equals("net.geforcemods.securitycraft.entity.camera.SecurityCamera")) {
            return camera.chunkPosition();
        }
        return player.chunkPosition();
    }
}
