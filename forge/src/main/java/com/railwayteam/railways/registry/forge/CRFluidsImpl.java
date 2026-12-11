/*
 * Steam 'n' Rails
 * Copyright (c) 2025 The Railways Team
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

package com.railwayteam.railways.registry.forge;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.annotation.multiloader.ImplClass;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintFluid;
import com.simibubi.create.content.fluids.VirtualFluid;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

@ImplClass
public class CRFluidsImpl {
    private static final CreateRegistrate REGISTRATE = Railways.registrate();

    public static FluidEntry<VirtualFluid> registerPaint() {
        return REGISTRATE.virtualFluid("paint", PaintFluidType::new, VirtualFluid::createSource, VirtualFluid::createFlowing)
            .lang("Paint")
            .register();
    }

    public static void initRendering() {}

    public static Identifier paintStillTexture(@Nullable PalettesColor color) {
        var type = (PaintFluidType) com.railwayteam.railways.registry.CRFluids.PAINT.get().getFluidType();
        return type.stillTexture.withSuffix("/" + (color == null ? PalettesColor.NETHERITE : color).getSerializedName());
    }
    public static Identifier paintFlowingTexture(@Nullable PalettesColor color) {
        var type = (PaintFluidType) com.railwayteam.railways.registry.CRFluids.PAINT.get().getFluidType();
        return type.flowingTexture.withSuffix("/" + (color == null ? PalettesColor.NETHERITE : color).getSerializedName());
    }
    private static class PaintFluidType extends FluidType {
        private final Identifier stillTexture;
        private final Identifier flowingTexture;

        public PaintFluidType(Properties properties, Identifier stillTexture, Identifier flowingTexture) {
            super(properties);
            this.stillTexture = stillTexture;
            this.flowingTexture = flowingTexture;
        }

        @Override
        public String getDescriptionId(FluidStack stack) {
            return PaintFluid.getStackColor(stack)
                .map(PalettesColor::getPaintNameId)
                .orElse("fluid.railways.paint");
        }
    }
}
