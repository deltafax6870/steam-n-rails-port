package com.railwayteam.railways.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.createmod.catnip.api.client.render.SpriteShiftEntry;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Fluent transforms backed by the current buffer's native pose stack. Angles are radians. */
@SuppressWarnings("unchecked")
public final class PortSuperBuffer implements SuperByteBuffer {
    private final SuperByteBuffer buffer;
    public PortSuperBuffer(SuperByteBuffer buffer) { this.buffer = buffer; }
    public static PortSuperBuffer wrap(SuperByteBuffer buffer) { return buffer instanceof PortSuperBuffer port ? port : new PortSuperBuffer(buffer); }
    @Override public PoseStack getTransforms() { return buffer.getTransforms(); }
    @Override public boolean isEmpty() { return buffer.isEmpty(); }
    @Override public void renderInto(PoseStack pose, VertexConsumer vertices) { buffer.renderInto(pose, vertices); }
    @Override public PortSuperBuffer reset() { buffer.reset(); return this; }
    @Override public PortSuperBuffer color(int color) { buffer.color(color); return this; }
    @Override public PortSuperBuffer color(int r, int g, int b, int a) { buffer.color(r, g, b, a); return this; }
    @Override public PortSuperBuffer color(net.createmod.catnip.api.theme.Color color) { buffer.color(color); return this; }
    @Override public PortSuperBuffer disableDiffuse() { buffer.disableDiffuse(); return this; }
    @Override public PortSuperBuffer shiftUV(SpriteShiftEntry shift) { buffer.shiftUV(shift); return this; }
    @Override public PortSuperBuffer shiftUVScrolling(SpriteShiftEntry shift, float u, float v) { buffer.shiftUVScrolling(shift, u, v); return this; }
    @Override public PortSuperBuffer shiftUVtoSheet(SpriteShiftEntry shift, float u, float v, int size) { buffer.shiftUVtoSheet(shift, u, v, size); return this; }
    @Override public PortSuperBuffer overlay(int overlay) { buffer.overlay(overlay); return this; }
    @Override public PortSuperBuffer light(int light) { buffer.light(light); return this; }
    @Override public PortSuperBuffer useLevelLight(BlockAndTintGetter level) { buffer.useLevelLight(level); return this; }
    @Override public PortSuperBuffer useLevelLight(BlockAndTintGetter level, Matrix4f matrix) { buffer.useLevelLight(level, matrix); return this; }
    @Override public void delete() { buffer.delete(); }
    public PortSuperBuffer translate(double x, double y, double z) { getTransforms().translate(x, y, z); return this; }
    public PortSuperBuffer translate(Vec3 offset) { return translate(offset.x, offset.y, offset.z); }
    public PortSuperBuffer translate(net.minecraft.core.Vec3i offset) { return translate(offset.getX(), offset.getY(), offset.getZ()); }
    public PortSuperBuffer scale(double scale) { return scale((float) scale, (float) scale, (float) scale); }
    public PortSuperBuffer scale(float x, float y, float z) { getTransforms().scale(x, y, z); return this; }
    public PortSuperBuffer rotate(float radians, Direction axis) {
        getTransforms().mulPose(new Quaternionf().rotationAxis(radians, axis.getStepX(), axis.getStepY(), axis.getStepZ()));
        return this;
    }
    public PortSuperBuffer rotateCentered(float radians, Direction axis) { return translate(0.5, 0.5, 0.5).rotate(radians, axis).translate(-0.5, -0.5, -0.5); }
    public PortSuperBuffer rotateXDegrees(float degrees) { return rotateX((float) Math.toRadians(degrees)); }
    public PortSuperBuffer rotateYDegrees(float degrees) { return rotateY((float) Math.toRadians(degrees)); }
    public PortSuperBuffer rotateZDegrees(float degrees) { return rotateZ((float) Math.toRadians(degrees)); }
    public PortSuperBuffer rotateX(float radians) { return rotate(radians, Direction.EAST); }
    public PortSuperBuffer rotateY(float radians) { return rotate(radians, Direction.UP); }
    public PortSuperBuffer rotateZ(float radians) { return rotate(radians, Direction.SOUTH); }
    public PortSuperBuffer mulPose(Matrix4f matrix) { getTransforms().last().pose().mul(matrix); return this; }
    public PortSuperBuffer mulNormal(org.joml.Matrix3f matrix) { getTransforms().last().normal().mul(matrix); return this; }
}
