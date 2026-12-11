package com.railwayteam.railways.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.client.DisguisedAvatarState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class MixinDisguisedAvatarSubmission {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void railways$submitConductor(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector output,
            CameraRenderState camera, CallbackInfo ci) {
        if (state instanceof DisguisedAvatarState disguised && disguised.railways$conductorState() != null
                && disguised.railways$conductorRenderer() != null) {
            disguised.railways$conductorRenderer().submit(disguised.railways$conductorState(), pose, output, camera);
            ci.cancel();
        }
    }
}
