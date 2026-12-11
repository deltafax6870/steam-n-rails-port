package com.railwayteam.railways.content.conductor;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** Per-frame data copied before conductor rendering is submitted. */
public final class ConductorRenderState extends HumanoidRenderState {
    public Identifier texture = ConductorRenderer.TEXTURE;
    public DyeColor color = DyeColor.BROWN;
    public DyeColor toolboxColor = DyeColor.BROWN;
    public ItemStack toolboxStack = ItemStack.EMPTY;
    public boolean carryingToolbox;
    public boolean holdingSchedules;
    public ConductorEntity.Job job = ConductorEntity.Job.DEFAULT;
    public float toolboxLid;
    public float toolboxDrawers;
    public LivingEntityRenderState visualBaseState;
    public LivingEntityRenderer<?, ?, ?> visualBaseRenderer;
}
