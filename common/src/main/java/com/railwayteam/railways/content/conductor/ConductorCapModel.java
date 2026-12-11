/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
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
import com.mojang.math.Axis;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.CRBlockPartials;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** Native equipment cap model; custom named caps use their native HEAD item models. */
public final class ConductorCapModel extends Model<HumanoidRenderState> implements HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Railways.asResource("conductor_cap"), "main");
    private static final Map<HumanoidModel<?>, Map<String, ConductorCapModel>> CACHE = new IdentityHashMap<>();
    private final ModelPart cap;
    private final HumanoidModel<?> base;
    private final @Nullable PartialModel override;
    private final boolean doNotTilt;
    private ConductorCapModel(HumanoidModel<?> base, String name, @Nullable PartialModel override) {
        super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER_LOCATION), RenderTypes::armorCutoutNoCull);
        this.cap = root.getChild("cap"); this.base = base; this.override = override;
        this.doNotTilt = CRBlockPartials.shouldPreventTiltingCap(name);
    }
    public static void clearModelCache() { CACHE.clear(); }
    public static ConductorCapModel of(ItemStack stack, HumanoidModel<?> base) {
        String name = stack.getHoverName().getString();
        if (name.startsWith("[sus]")) name = name.substring(5);
        PartialModel partial = CRBlockPartials.CUSTOM_CONDUCTOR_CAPS.get(name);
        if (base instanceof ConductorEntityModel && CRBlockPartials.CUSTOM_CONDUCTOR_ONLY_CAPS.containsKey(name))
            partial = CRBlockPartials.CUSTOM_CONDUCTOR_ONLY_CAPS.get(name);
        final PartialModel selected = partial; final String selectedName = name;
        String key = partial == null ? "" : name;
        return CACHE.computeIfAbsent(base, ignored -> new HashMap<>()).computeIfAbsent(key,
                ignored -> new ConductorCapModel(base, selectedName, selected));
    }
    @Override @SuppressWarnings({"rawtypes", "unchecked"}) public void setupAnim(HumanoidRenderState state) {
        ((HumanoidModel) base).setupAnim(state);
        cap.loadPose((doNotTilt ? base.head : base.hat).storePose());
        cap.visible = true; cap.skipDraw = false;
        if (base instanceof PlayerModel && override == null) {
            cap.offsetScale(new Vector3f(1 / 16F));
            cap.offsetPos(new Vector3f(0, 0, -10 / 16F));
        }
    }
    public boolean hasCustomModel() { return override != null; }
    public void submitCustom(ItemStack stack, HumanoidRenderState state, PoseStack pose, SubmitNodeCollector output, int light, int outline) {
        if (override == null) throw new IllegalStateException("No custom cap model");
        setupAnim(state);
        ItemStack visual = stack.copy();
        visual.set(DataComponents.ITEM_MODEL, override.modelId().withPath(path -> path.startsWith("item/") ? path.substring(5) : path));
        var renderState = new ItemStackRenderState();
        var mc = Minecraft.getInstance();
        mc.getItemModelResolver().updateForTopItem(renderState, visual, ItemDisplayContext.HEAD, mc.level, null, 0);
        pose.pushPose(); cap.translateAndRotate(pose);
        pose.translate(0, -0.25, 0); pose.mulPose(Axis.YP.rotationDegrees(180)); pose.scale(0.625F, -0.625F, -0.625F);
        renderState.submit(pose, output, light, OverlayTexture.NO_OVERLAY, outline);
        pose.popPose();
    }
    @Override public ModelPart getHead() { return cap; }
	public static LayerDefinition createBodyLayer () {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition hat = partdefinition.addOrReplaceChild("cap",
			CubeListBuilder.create().texOffs(0, 0)
				.addBox(-4.5F, -9.0F, -4.0F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
			PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition brim = hat.addOrReplaceChild("brim",
			CubeListBuilder.create().texOffs(6, 12)
				.addBox(-4.5F, 3.8F, -3.0F, 9.0F, 0.02F, 3.0F, new CubeDeformation(0.0F)),
			PartPose.offsetAndRotation(0.0F, -10.0F, -4.0F, 0.2618F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

}
