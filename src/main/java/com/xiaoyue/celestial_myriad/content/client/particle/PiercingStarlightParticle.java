package com.xiaoyue.celestial_myriad.content.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class PiercingStarlightParticle extends NoRenderParticle {

    private static final DustColorTransitionOptions DUST =
            new DustColorTransitionOptions(new Vector3f(0.61F, 0.86F, 1), new Vector3f(0.52F, 0.37F, 0.8F), 0.68F);
    private final Vec3 axis;
    private final int steps;

    public PiercingStarlightParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                     double dx, double dy, double dz) {
        super(level, x, y, z);
        axis = new Vec3(dx, dy, dz);
        double length = axis.length();
        steps = Math.min(150, Math.max(1, (int) Math.ceil(length * 2.8)));
        lifetime = Math.min(4, Math.max(1, (int) Math.ceil(length / 7)));
    }

    @Override
    public void tick() {
        var origin = new Vec3(x, y, z);
        int start = steps * age / lifetime;
        age++;
        int end = steps * age / lifetime;
        for (int i = start + 1; i <= end; i++) {
            var pos = origin.add(axis.scale((double) i / steps));
            if (i < steps) level.addParticle(DUST, pos.x, pos.y, pos.z, 0, 0, 0);
            if (i == steps || i % 3 == 0) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z,
                        random.nextGaussian() * 0.08, random.nextGaussian() * 0.08, random.nextGaussian() * 0.08);
            }
            if (i % 10 == 0 && i < steps) {
                level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z,
                        random.nextGaussian() * 0.045, 0.025, random.nextGaussian() * 0.045);
            }
        }
        if (age >= lifetime) remove();
    }
}
