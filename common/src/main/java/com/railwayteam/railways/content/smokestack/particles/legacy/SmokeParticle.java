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

package com.railwayteam.railways.content.smokestack.particles.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.railwayteam.railways.config.CRConfigs;
import net.createmod.catnip.api.animation.LerpedFloat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SmokeParticle extends SimpleAnimatedParticle {

	public enum SmokeQuality {
		LOW("smoke_16"),
		MEDIUM("smoke_32"),
		HIGH("smoke_64"),
		ULTRA("smoke");
		public final String name;


		SmokeQuality(String name) {
			this.name = name;
		}
	}


	private LerpedFloat ascendScale = LerpedFloat.linear().startWithValue(1.0);
	private double baseYd;
	private final boolean stationarySource;

	protected SmokeParticle(ClientLevel world, SmokeParticleData data, double x, double y, double z, double dx,
							double dy, double dz, SpriteSet sprite) {
		super(world, x, y, z, sprite, world.getRandom().nextFloat() * .5f);
		double scale = 0.1;
		xd = dx*scale;
		yd = dy*scale + (double)(this.random.nextFloat() / 500.0F);;
		baseYd = yd;
		zd = dz*scale;
		this.gravity = 3.0E-6f;
		quadSize = .375f*4;
		setLifetime(data.stationary ? 400 : CRConfigs.client().smokeLifetime.get());
		setPos(x, y, z);
		roll = oRoll = world.getRandom().nextFloat() * Mth.PI;
		//this.setSpriteFromAge(sprite);
		this.setSprite(sprite.get(CRConfigs.client().smokeQuality.get().ordinal(), SmokeQuality.values().length - 1));
		alpha = data.stationary ? 0.25f : 0.1f;
		ascendScale.chase(data.stationary ? 0.3 : 0.1, data.stationary ? 0.001 : 0.03, LerpedFloat.Chaser.EXP);
		rCol = data.red;
		gCol = data.green;
		bCol = data.blue;
		stationarySource = data.stationary;
	}

    @Override public net.minecraft.client.particle.SingleQuadParticle.Layer getLayer() {
        return net.minecraft.client.particle.SingleQuadParticle.Layer.TRANSLUCENT;
    }

	@Override
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		if (this.age++ >= this.lifetime || this.alpha <= 0.0f) {
			this.remove();
			return;
		}
		float diffusionScale = stationarySource ? 800.0f : 500.0f;
		if (this.age > 350) {
			diffusionScale = 5000.0f;
		} else if (this.age > 300) {
			diffusionScale = Mth.lerp((age-300) / 50.0f, stationarySource ? 800.0f : 500.0f, 5000.0f);
		}
		this.xd += (double)(this.random.nextFloat() / diffusionScale * (float)(this.random.nextBoolean() ? 1 : -1));
		this.zd += (double)(this.random.nextFloat() / diffusionScale * (float)(this.random.nextBoolean() ? 1 : -1));
		//this.yd -= (double)this.gravity;
		this.yd = this.baseYd * ascendScale.getValue();
		ascendScale.tickChaser();
		this.move(this.xd, this.yd, this.zd);
		if (this.age >= this.lifetime - 100 && this.alpha > 0.01f) {
			this.alpha -= 0.015f;
		}
	}

    @Override
    public void extract(net.minecraft.client.renderer.state.level.QuadParticleRenderState output, Camera camera, float partialTick) {
        extractSmoke(output, camera, partialTick, 0F, 1F, 1F);
        if (CRConfigs.client().thickerSmoke.get()) {
            extractSmoke(output, camera, partialTick, 0.3F, 0.5F, 0.75F);
            extractSmoke(output, camera, partialTick, -0.3F, 0.5F, 0.75F);
        }
    }

    private void extractSmoke(net.minecraft.client.renderer.state.level.QuadParticleRenderState output,
            Camera camera, float partialTick, float depth, float scale, float opacity) {
        var rotation = new Quaternionf(camera.rotation()).rotateZ(Mth.lerp(partialTick, oRoll, roll));
        var offset = new Vector3f(0, 0, depth * getQuadSize(partialTick)).rotate(rotation);
        var position = camera.position();
        output.add(getLayer(), (float) (Mth.lerp(partialTick, xo, x) - position.x()) + offset.x,
                (float) (Mth.lerp(partialTick, yo, y) - position.y()) + offset.y,
                (float) (Mth.lerp(partialTick, zo, z) - position.z()) + offset.z,
                rotation.x, rotation.y, rotation.z, rotation.w, getQuadSize(partialTick) * scale,
                getU0(), getU1(), getV0(), getV1(),
                net.minecraft.util.ARGB.colorFromFloat(alpha * opacity, rCol, gCol, bCol), getLightCoords(partialTick));
    }

    @Override public int getLightCoords(float partialTick) {
        BlockPos pos = BlockPos.containing(x, y, z);
        return level.isLoaded(pos) ? net.minecraft.client.renderer.LevelRenderer.getLightCoords(level, pos) : 0;
    }

	public static class Factory implements ParticleProvider<SmokeParticleData> {
		private final SpriteSet spriteSet;

		public Factory(SpriteSet animatedSprite) {
			this.spriteSet = animatedSprite;
		}

		public Particle createParticle(SmokeParticleData data, ClientLevel worldIn, double x, double y, double z,
									   double xSpeed, double ySpeed, double zSpeed, net.minecraft.util.RandomSource random) {
			return new SmokeParticle(worldIn, data, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
		}
	}

}
