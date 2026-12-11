package com.railwayteam.railways.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ParticleStatus;

/** Native particle creation with vanilla distance and detail limits, retaining the created instance. */
public final class TrackedParticles {
    private TrackedParticles() {}
    public static Particle create(ParticleOptions options, boolean force, double x, double y, double z,
                                 double xd, double yd, double zd) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        if (!force) {
            if (mc.gameRenderer.getMainCamera().position().distanceToSqr(x, y, z) > 1024) return null;
            var detail = mc.options.particles().get();
            var random = mc.level.getRandom();
            if (detail == ParticleStatus.MINIMAL && random.nextInt(10) == 0) detail = ParticleStatus.DECREASED;
            if (detail == ParticleStatus.DECREASED && random.nextInt(3) == 0) detail = ParticleStatus.MINIMAL;
            if (detail == ParticleStatus.MINIMAL) return null;
        }
        return mc.particleEngine.createParticle(options, x, y, z, xd, yd, zd);
    }
}
