/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2026 The Railways Team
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

package com.railwayteam.railways.content.custom_tracks.casing;

import com.railwayteam.railways.mixin.client.AccessorPartialModel;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;

/** Runtime-only partials do not enter Flywheel's persistent model-loading registry. */
public final class RuntimeFakePartialModel {
    private static final AtomicLong NEXT_ID = new AtomicLong();
    private RuntimeFakePartialModel() {}
    public static PartialModel make(Identifier id, BlockStateModel model) {
        Identifier runtimeId = id.withPath("runtime/" + NEXT_ID.getAndIncrement() + "/" + id.getPath());
        PartialModel partial = AccessorPartialModel.railways$newPartial(runtimeId);
        ((AccessorPartialModel) (Object) partial).railways$setBlockStateModel(model);
        return partial;
    }
}
