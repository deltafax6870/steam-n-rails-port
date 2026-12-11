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

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.client.DisguisedAvatarState;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.content.conductor.*;
import com.railwayteam.railways.registry.CREntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class MixinPlayerRenderer extends LivingEntityRenderer<AbstractClientPlayer, AvatarRenderState, PlayerModel> {
    @Unique private ConductorEntity railways$visualEntity;
    @Unique private boolean railways$extractingVisual;
    private MixinPlayerRenderer(EntityRendererProvider.Context context, PlayerModel model, float shadow) { super(context, model, shadow); }
    @Unique private boolean railways$disguised(AbstractClientPlayer player) {
        var mc = Minecraft.getInstance();
        return ConductorEntity.isPlayerDisguised(player)
                && !(player.isLocalPlayer() && mc.options.getCameraType().isFirstPerson() && Mods.FIGURA.isLoaded);
    }
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("HEAD"))
    private void railways$prepareDisguise(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        if (railways$extractingVisual) return;
        ((DisguisedAvatarState) state).railways$setConductor(null, null);
        shadowRadius = entity instanceof AbstractClientPlayer player && railways$disguised(player) ? 0.2F : 0.5F;
    }
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void railways$captureDisguise(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        if (railways$extractingVisual || !(entity instanceof AbstractClientPlayer player) || !railways$disguised(player)) return;
        ConductorRenderer renderer = railways$prepareVisual(player);
        if (renderer == null) return;
        railways$extractingVisual = true;
        try { ((DisguisedAvatarState) state).railways$setConductor(renderer, renderer.createRenderState(railways$visualEntity, partialTick)); }
        finally { railways$extractingVisual = false; }
    }
    @Unique private ConductorRenderer railways$prepareVisual(AbstractClientPlayer player) {
        if (railways$visualEntity == null || railways$visualEntity.level() != player.level())
            railways$visualEntity = new ConductorEntity(CREntities.CONDUCTOR.get(), player.level());
        railways$transformVisualConductor(player, railways$visualEntity);
        railways$visualEntity.visualBaseEntity = player;
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(railways$visualEntity);
        return renderer instanceof ConductorRenderer conductor ? conductor : null;
    }
    private static void railways$transformVisualConductor(AbstractClientPlayer player, ConductorEntity conductor) {
        conductor.xo = player.xo;
        conductor.yo = player.yo;
        conductor.zo = player.zo;
        conductor.xOld = player.xOld;
        conductor.yOld = player.yOld;
        conductor.zOld = player.zOld;
        conductor.xRotO = player.xRotO;
        conductor.yRotO = player.yRotO;
        ((AccessorEntity) conductor).setXRot(player.getXRot());
        ((AccessorEntity) conductor).setYRot(player.getYRot());

        conductor.yHeadRot = player.yHeadRot;
        conductor.yBodyRot = player.yBodyRot;
        conductor.yBodyRotO = player.yBodyRotO;
        conductor.yHeadRotO = player.yHeadRotO;
        ((AccessorWalkAnimationState) conductor.walkAnimation).setPosition(player.walkAnimation.position());
        conductor.walkAnimation.setSpeed(player.walkAnimation.speed());
        ((AccessorWalkAnimationState) conductor.walkAnimation).setSpeedOld(((AccessorWalkAnimationState) player.walkAnimation).getSpeedOld());

        conductor.tickCount = player.tickCount;

        conductor.setOnGround(player.onGround());

        conductor.setItemSlot(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD));
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() == Items.ELYTRA) {
            conductor.setItemSlot(EquipmentSlot.CHEST, chest);
        } else {
            conductor.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        }

        conductor.setSharedFlag(7, player.isFallFlying());
    }

    @Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true)
    private void railways$rightHand(PoseStack pose, SubmitNodeCollector output, int light, Identifier skin, boolean sleeve, CallbackInfo ci) {
        if (railways$renderHand(pose, output, light, false)) ci.cancel();
    }
    @Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
    private void railways$leftHand(PoseStack pose, SubmitNodeCollector output, int light, Identifier skin, boolean sleeve, CallbackInfo ci) {
        if (railways$renderHand(pose, output, light, true)) ci.cancel();
    }
    @Unique private boolean railways$renderHand(PoseStack pose, SubmitNodeCollector output, int light, boolean left) {
        var player = Minecraft.getInstance().player;
        if (player == null || !ConductorEntity.isPlayerDisguised(player)) return false;
        var renderer = railways$prepareVisual(player);
        if (renderer == null) return false;
        railways$extractingVisual = true;
        ConductorRenderState state;
        try { state = renderer.createRenderState(railways$visualEntity, 0); }
        finally { railways$extractingVisual = false; }
        state.attackTime = 0; state.isCrouching = false; state.swimAmount = 0;
        state.walkAnimationPos = 0; state.walkAnimationSpeed = 0;
        var model = renderer.getModel(); model.setupAnim(state);
        var arm = left ? model.leftArm : model.rightArm; arm.xRot = 0;
        pose.pushPose(); pose.translate(0, -0.3, 0);
        var vertices = new com.railwayteam.railways.client.VertexRecorder();
        arm.render(pose, vertices, light, OverlayTexture.NO_OVERLAY);
        var frozen = vertices.freeze();
        output.submitCustomGeometry(new PoseStack(), RenderTypes.entitySolid(renderer.getTextureLocation(state)),
                (savedPose, outputVertices) -> frozen.accept(outputVertices));
        pose.popPose(); return true;
    }
}
