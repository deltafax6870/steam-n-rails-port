package com.railwayteam.railways.client;

import com.railwayteam.railways.mixin_interfaces.IHasCustomOutline;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/** Native event path for existing IHasCustomOutline geometry and rotations. */
@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class NativeCustomOutlineHooks {
    private NativeCustomOutlineHooks() {}
    @SubscribeEvent public static void extract(ExtractBlockOutlineRenderStateEvent event) {
        var state = event.getBlockState();
        if (!(state.getBlock() instanceof IHasCustomOutline outline)) return;
        var pos = event.getBlockPos().immutable();
        event.addCustomRenderer((captured, buffers, pose, translucentPass, levelState) -> {
            if (captured.isTranslucent() != translucentPass) return true;
            var camera = levelState.cameraRenderState.pos;
            var offset = Vec3.atLowerCornerOf(pos).subtract(camera);
            var vertices = buffers.getBuffer(RenderTypes.lines());
            pose.pushPose(); pose.translate(offset.x, offset.y, offset.z);
            pose.translate(0.5, 0.5, 0.5); outline.matrixRotation(pose, state); pose.translate(-0.5, -0.5, -0.5);
            outline.customOutline(pose, vertices, state);
            pose.popPose(); buffers.endLastBatch();
            return true;
        });
    }
}
