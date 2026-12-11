package com.railwayteam.railways.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

/** The animated bogey preview is rendered in its own depth-isolated UI target. */
@EventBusSubscriber(modid = "railways", value = Dist.CLIENT)
public final class BogeyPreview {
    private BogeyPreview() {}
    public record State(BogeyStyle style, BogeySizes.BogeySize size, BlockState blockState,
            float partialTick, float wheelAngle, float scale, float defaultScale,
            int x0, int y0, int x1, int y1) implements PictureInPictureRenderState {
        @Override public ScreenRectangle scissorArea() { return null; }
        @Override public ScreenRectangle bounds() { return PictureInPictureRenderState.getBounds(x0, y0, x1, y1, null); }
    }
    @SubscribeEvent public static void register(RegisterPictureInPictureRenderersEvent event) {
        event.register(State.class, PreviewRenderer::new);
    }
    private static final class PreviewRenderer extends PictureInPictureRenderer<State> {
        PreviewRenderer(MultiBufferSource.BufferSource buffers) { super(buffers); }
        @Override public Class<State> getRenderStateClass() { return State.class; }
        @Override protected String getTextureLabel() { return "railways bogey preview"; }
        @Override protected float getTranslateY(int height, int guiScale) { return height / 2F; }
        @Override protected void renderToTexture(State state, PoseStack pose) {
            Minecraft.getInstance().gameRenderer.getLighting().setupFor(com.mojang.blaze3d.platform.Lighting.Entry.ENTITY_IN_UI);
            pose.translate(18F / state.defaultScale(), 6F / state.defaultScale(), 0);
            pose.mulPose(Axis.ZP.rotationDegrees(180));
            pose.mulPose(Axis.XP.rotationDegrees(-20));
            pose.mulPose(Axis.YP.rotationDegrees(45));
            CachedBuffers.block(state.blockState()).light(15728880)
                    .renderInto(pose, bufferSource.getBuffer(RenderTypes.cutoutMovingBlock()));
            pose.translate(0, 0, 1);
            state.style().render(state.size(), state.partialTick(), pose, bufferSource::getBuffer,
                    15728880, OverlayTexture.NO_OVERLAY, state.wheelAngle(), new CompoundTag(), false);
        }
    }
}
