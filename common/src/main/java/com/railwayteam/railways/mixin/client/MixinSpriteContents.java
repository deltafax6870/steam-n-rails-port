/*
 * Steam 'n' Rails
 * Copyright (c) 2024 The Railways Team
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

import com.railwayteam.railways.content.custom_tracks.phantom.PhantomSpriteManager;
import com.railwayteam.railways.mixin_interfaces.IPotentiallyInvisibleSpriteContents;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public abstract class MixinSpriteContents implements IPotentiallyInvisibleSpriteContents {
    @Unique private boolean railways$visible = true;
    @Unique private boolean railways$shouldDoInvisibility;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void railways$onInit(CallbackInfo ci) {
        railways$shouldDoInvisibility = PhantomSpriteManager.register((SpriteContents) (Object) this);
    }

    @Inject(method = "createAnimationState", at = @At("RETURN"))
    private void railways$attachAnimation(CallbackInfoReturnable<SpriteContents.AnimationState> cir) {
        if (cir.getReturnValue() != null) {
            ((IPotentiallyInvisibleSpriteContents.Animation) cir.getReturnValue()).railways$setContents(this);
        }
    }

    @Override
    public void railways$uploadFrame(boolean visible) {
        railways$visible = visible;
        railways$shouldDoInvisibility = true;
    }

    public boolean railways$shouldDoInvisibility() { return railways$shouldDoInvisibility; }
    public boolean railways$isVisible() { return railways$visible || !railways$shouldDoInvisibility; }

    @Mixin(SpriteContents.AnimationState.class)
    public abstract static class MixinAnimatedTexture implements IPotentiallyInvisibleSpriteContents.Animation {
        @Unique private IPotentiallyInvisibleSpriteContents railways$contents;

        @Override public void railways$setContents(IPotentiallyInvisibleSpriteContents contents) {
            railways$contents = contents;
        }
        @Shadow private boolean isDirty;
        @Unique private boolean railways$lastVisible = true;

        @Inject(method = "needsToDraw", at = @At("HEAD"))
        private void railways$visibilityChanged(CallbackInfoReturnable<Boolean> cir) {
            var sprite = railways$contents;
            if (sprite != null && sprite.railways$shouldDoInvisibility() && railways$lastVisible != sprite.railways$isVisible()) {
                isDirty = true;
                railways$lastVisible = sprite.railways$isVisible();
            }
        }

        @ModifyArg(method = "drawToAtlas", at = @At(value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;get(I)Ljava/lang/Object;"), index = 0)
        private int railways$visibilityFrame(int original) {
            var sprite = railways$contents;
            return sprite != null && sprite.railways$shouldDoInvisibility() ? (sprite.railways$isVisible() ? 0 : 1) : original;
        }
    }
}
