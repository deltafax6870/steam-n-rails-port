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

package com.railwayteam.railways.content.conductor.vent.forge;

import com.railwayteam.railways.content.conductor.vent.CopycatVentModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;

public final class CopycatVentModelImpl extends CopycatVentModel {
    public CopycatVentModelImpl(BlockStateModel original) { super(original); }
    public static CopycatVentModel create(BlockStateModel original) { return new CopycatVentModelImpl(original); }
}
