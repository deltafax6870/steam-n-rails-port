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

import com.mojang.authlib.GameProfile;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.util.DevCapeUtils;
import com.railwayteam.railways.util.Utils;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public class MixinPlayerInfo {
    @Shadow @Final private GameProfile profile;
    @Unique private static final ClientAsset.ResourceTexture DEV_CAPE =
        new ClientAsset.ResourceTexture(Railways.asResource("misc/dev_cape"));
    @Unique private static final ClientAsset.ResourceTexture DEV_SKIN =
        new ClientAsset.ResourceTexture(Railways.asResource("misc/devenv_skin"));

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void railways$customSkin(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin skin = cir.getReturnValue();
        boolean dev = Utils.isDevEnv();
        boolean cape = DevCapeUtils.INSTANCE.useDevCape(profile.id());
        if (dev || cape) {
            cir.setReturnValue(new PlayerSkin(dev ? DEV_SKIN : skin.body(),
                cape ? DEV_CAPE : skin.cape(), skin.elytra(),
                dev ? PlayerModelType.WIDE : skin.model(), skin.secure()));
        }
    }
}
