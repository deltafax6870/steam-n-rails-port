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

package com.railwayteam.railways.content.smokestack.particles.chimneypush;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.railwayteam.railways.content.smokestack.particles.CustomAnimatedTextureSheetParticle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ChimneyPushParticle extends CustomAnimatedTextureSheetParticle {
    protected final boolean leadOnly;
    protected final RandomSource random;
    protected final boolean small;
    protected ChimneyPushParticle(ClientLevel level, double x, double y, double z, RandomSource random, boolean leadOnly, boolean small, SpriteSet sprites) {
        super(level, x, y, z, 0.0, 0, 0.0, sprites.first());
        this.small = small;
        this.xd = 0;
        this.yd = 0;
        this.zd = 0;
        this.quadSize = 1.0f;
        this.friction = 0.99f;
        this.random = random;
        this.leadOnly = leadOnly;
        setLifetime((int) (random.nextIntBetweenInclusive(15, 25) * Math.min(getAnimationFactor()*3, 1.0)));
    }

    protected double getAnimationFactor() {
        return leadOnly ? (small ? 3/9. : 3/13.) : 1;
    }

    @Override
    protected int frameHeightFactor() {
        return small ? 2 : 1;
    }

    @Override
    protected double getAnimationProgress() {
        int age = Math.min(this.age, this.lifetime - 1);
        double lifeFactor = age / (double) this.lifetime;
        return Mth.clamp(lifeFactor, 0, 1) * getAnimationFactor();
    }

    @Override
    public void extract(net.minecraft.client.renderer.state.level.QuadParticleRenderState output, Camera camera, float partialTick) {
        var position = camera.position();
        float size = getQuadSize(partialTick);
        float x = (float) (Mth.lerp(partialTick, xo, this.x) - position.x());
        float y = (float) (Mth.lerp(partialTick, yo, this.y) - position.y()) + size / 2;
        float z = (float) (Mth.lerp(partialTick, zo, this.z) - position.z());
        var rotation = Axis.YP.rotationDegrees(-camera.yRot()).rotateZ(Mth.lerp(partialTick, oRoll, roll));
        int color = net.minecraft.util.ARGB.colorFromFloat(alpha, rCol, gCol, bCol);
        if (small) {
            float middle = (getV0() + getV1()) / 2;
            output.add(getLayer(), x, y + size, z, rotation.x, rotation.y, rotation.z, rotation.w,
                    size, getU0(), getU1(), getV0(), middle, color, getLightCoords(partialTick));
            output.add(getLayer(), x, y - size, z, rotation.x, rotation.y, rotation.z, rotation.w,
                    size, getU0(), getU1(), middle, getV1(), color, getLightCoords(partialTick));
        } else {
            output.add(getLayer(), x, y, z, rotation.x, rotation.y, rotation.z, rotation.w,
                    size, getU0(), getU1(), getV0(), getV1(), color, getLightCoords(partialTick));
        }
    }

    public void setOldPos() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
    }

    @Override
    public void tick() {
        setOldPos();
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public @NotNull net.minecraft.client.particle.SingleQuadParticle.Layer getLayer() {
        return net.minecraft.client.particle.SingleQuadParticle.Layer.OPAQUE;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory<T extends ChimneyPushParticleData<T>> implements ParticleProvider<T> {
        private final SpriteSet spriteSet;
        public Factory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Nullable
        @Override
        public Particle createParticle(@NotNull T type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, net.minecraft.util.RandomSource random) {
            ChimneyPushParticle particle = new ChimneyPushParticle(level, x, y, z, level.getRandom(), type.leadOnly, type instanceof ChimneyPushParticleData.Small, spriteSet);
            int textureCount = 2 + 16;
            int idx = 0;
            if (Mth.equal(type.red, -1) && Mth.equal(type.green, -1) && Mth.equal(type.blue, -1)) {
                idx = 1;
            } else if (Mth.equal(type.red, type.green) && Mth.equal(type.green, type.blue) && type.red < -1 && type.red >= -17) {
                idx = ((int) Math.abs(type.red));
            }
            particle.setSprite(spriteSet.get(idx, textureCount - 1));
            particle.age = level.getRandom().nextInt(5);
            if (idx == 0) {
                particle.rCol = type.red;
                particle.gCol = type.green;
                particle.bCol = type.blue;
            }
            particle.quadSize = type.getQuadSize();
            return particle;
        }
    }
}
