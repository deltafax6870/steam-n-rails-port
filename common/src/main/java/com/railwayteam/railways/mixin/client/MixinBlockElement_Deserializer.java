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

package com.railwayteam.railways.mixin.client;

import com.google.gson.JsonObject;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep large upstream models while retaining the native vector shape/type validation. */
@Mixin(CuboidModelElement.Deserializer.class)
public abstract class MixinBlockElement_Deserializer {
    @Invoker("getVector3f") public static Vector3f railways$vector(JsonObject object, String key) { throw new AssertionError(); }
    @Inject(method = "getPosition", at = @At("HEAD"), cancellable = true)
    private static void railways$unboundedPosition(JsonObject object, String key, CallbackInfoReturnable<Vector3f> ci) {
        ci.setReturnValue(railways$vector(object, key));
    }
}
