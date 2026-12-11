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

package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin.client.AccessorLivingEntityRenderer;
import com.railwayteam.railways.registry.CRBlockPartials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ConductorRenderer extends MobRenderer<ConductorEntity, ConductorRenderState, ConductorEntityModel> {
    public static final Identifier TEXTURE = Railways.asResource("textures/entity/conductor.png");
    public ConductorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ConductorEntityModel(ctx.bakeLayer(ConductorEntityModel.LAYER_LOCATION)), 0.2F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                ArmorModelSet.bake(ModelLayers.ARMOR_STAND_ARMOR, ctx.getModelSet(), ConductorEntityModel::new), ctx.getEquipmentRenderer()));
        this.addLayer(new ConductorSecondaryHeadLayer(this, ctx.getModelSet(), ctx.getPlayerSkinRenderCache()));
        this.addLayer(new ConductorToolboxLayer(this));
        this.addLayer(new ConductorFlagLayer(this));
        this.addLayer(new ConductorRemoteLayer(this));
        this.addLayer(new ConductorElytraLayer(this, ctx.getModelSet(), ctx.getEquipmentRenderer()));
    }
    @Override public ConductorRenderState createRenderState() { return new ConductorRenderState(); }
    private static Identifier ensurePng(Identifier value) {
        return value.getPath().endsWith(".png") ? value : value.withPath(value.getPath() + ".png");
    }
    private static Identifier texture(ConductorEntity entity) {
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        String name = head.getHoverName().getString();
        if (name.startsWith("[sus]")) name = name.substring(5);
        if (!head.isEmpty() && head.getItem() instanceof ConductorCapItem && CRBlockPartials.CUSTOM_CONDUCTOR_SKINS.containsKey(name))
            return ensurePng(CRBlockPartials.CUSTOM_CONDUCTOR_SKINS.get(name));
        if (entity.getCustomName() != null && CRBlockPartials.CUSTOM_CONDUCTOR_SKINS_FOR_NAME.containsKey(entity.getCustomName().getString()))
            return ensurePng(CRBlockPartials.CUSTOM_CONDUCTOR_SKINS_FOR_NAME.get(entity.getCustomName().getString()));
        return TEXTURE;
    }
    @Override public Identifier getTextureLocation(ConductorRenderState state) { return state.texture; }
    @Override @SuppressWarnings({"rawtypes", "unchecked"})
    public void extractRenderState(ConductorEntity entity, ConductorRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, itemModelResolver);
        state.texture = texture(entity);
        state.color = entity.getColor();
        state.holdingSchedules = entity.isHoldingSchedulesClient();
        state.job = entity.getJob();
        state.toolboxStack = entity.getToolboxDisplayStack().copy();
        var toolbox = entity.getToolbox();
        state.carryingToolbox = entity.isCarryingToolbox() && toolbox != null;
        if (state.carryingToolbox) {
            state.toolboxColor = toolbox.getColor();
            state.toolboxLid = toolbox.lid.getValue(partialTick);
            state.toolboxDrawers = toolbox.drawers.getValue(partialTick);
        }
        ItemStack secondary = entity.getSecondaryHeadStack();
        if (secondary.getItem() instanceof net.minecraft.world.item.BlockItem blockItem
                && blockItem.getBlock() instanceof net.minecraft.world.level.block.AbstractSkullBlock skull) {
            state.wornHeadType = skull.getType();
            state.wornHeadProfile = secondary.get(net.minecraft.core.component.DataComponents.PROFILE);
            state.headItem.clear();
        } else {
            state.wornHeadType = null;
            state.wornHeadProfile = null;
            itemModelResolver.updateForLiving(state.headItem, secondary, net.minecraft.world.item.ItemDisplayContext.HEAD, entity);
        }
        state.visualBaseState = null;
        state.visualBaseRenderer = null;
        if (entity.visualBaseEntity != null) {
            EntityRenderer renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity.visualBaseEntity);
            var visual = renderer.createRenderState(entity.visualBaseEntity, partialTick);
            if (renderer instanceof LivingEntityRenderer living && visual instanceof LivingEntityRenderState livingState) {
                state.visualBaseState = livingState;
                state.visualBaseRenderer = living;
                if (livingState instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState humanoid) {
                    state.swimAmount = humanoid.swimAmount;
                    state.isCrouching = humanoid.isCrouching;
                    state.isFallFlying = humanoid.isFallFlying;
                    state.isVisuallySwimming = humanoid.isVisuallySwimming;
                }
            }
        }
    }
    @Override protected void setupRotations(ConductorRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        if (state.visualBaseState != null && state.visualBaseRenderer != null) {
            ((AccessorLivingEntityRenderer) state.visualBaseRenderer).callSetupRotations(state.visualBaseState, poseStack, bodyRot, scale);
        } else super.setupRotations(state, poseStack, bodyRot, scale);
    }
}
