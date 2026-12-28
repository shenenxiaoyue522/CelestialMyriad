package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xiaoyue.celestial_myriad.content.magic.spell.lightning.TempestSpell;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TempestParticle extends StormParticle {

    private final int start;

    public TempestParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                           double dx, double ticks, double dz) {
        super(type, level, x, y, z, dx, 0, dz);
        start = (int) ticks;
        lifetime = TempestSpell.PARTICLE_INTERVAL - 1;
        setBoundingBox(new AABB(x - 4.5, y - 1, z - 4.5, x + 4.5, y + 8, z + 4.5)
                .expandTowards(delta.scale(TempestSpell.PARTICLE_INTERVAL)));
    }

    @Override
    public void tick() {
        if (age++ >= lifetime) {
            remove();
            return;
        }
        var center = new Vec3(x, y - 0.8, z).add(delta.scale(age));
        for (int i = 0; i < 4; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double c = Math.cos(angle), s = Math.sin(angle);
            double r = TempestSpell.RADIUS * (0.65 + random.nextDouble() * 0.35);
            var pos = center.add(c * r, 0, s * r);
            var block = BlockPos.containing(pos.add(0, -0.3, 0));
            var ground = level.getBlockState(block);
            if (i < 2 && !ground.getCollisionShape(level, block).isEmpty()) {
                level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), pos.x, pos.y, pos.z,
                        -s * 0.3 - c * 0.15, 0.26, c * 0.3 - s * 0.15);
            } else {
                level.addParticle(i == 3 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CLOUD, pos.x, pos.y, pos.z,
                        -s * 0.2 - c * 0.12, 0.09, c * 0.2 - s * 0.12);
            }
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partial) {
        double time = start + age + partial;
        var base = new Vec3(x, y - 0.86, z).add(delta.scale(age + partial)).subtract(camera.getPosition());
        double scale = Math.min(1, 0.32 + time * 0.085);
        double pulse = Math.max(0, 1 - time % 20 / 5);
        double turn = time * 0.18;

        for (int i = 0; i < 3; i++) {
            double angle = turn * 1.6 + i * Math.PI * 2 / 3;
            band(buffer, base, angle, TempestSpell.RADIUS, -1.05, 0.12, 0.9, 0.44, 0xB2DEF4, 185);
        }

        float glow = (float) pulse * 0.15F;
        for (int i = 0; i < 12; i++) {
            float t = i / 11F;
            double angle = turn - i * 1.03 + 0.32 * Math.sin(i * 1.7 + turn * 0.5);
            double h = (0.08 + 5.0 * t) * scale;
            double r = (0.65 + t * 0.74 + t * t * 1.12) * scale;
            double width = (1.1 + 1.1 * t) * scale;
            int shade = Mth.color(0.12F + t * 0.12F + glow, 0.16F + t * 0.16F + glow, 0.29F + t * 0.22F + glow);
            double flare = (0.55 + t * 0.8) * scale;
            band(buffer, base, angle, r, flare, h, 2.25 * scale, width, shade, 218);
            band(buffer, base, angle + 0.35, r + 0.16, flare, h, 2.1 * scale, width * 0.24,
                    i % 2 == 0 ? 0x7D99D8 : 0xACDCFF, 165 + (int) (pulse * 80));
        }

        for (int i = 0; i < 3; i++) {
            double angle = turn * 0.5 + i * Math.PI * 2 / 3;
            band(buffer, base, angle, 3.18 * scale, 0.74 * scale, 5.98 * scale, 0.97, 1.65 * scale, 0x283859, 235);
            band(buffer, base, angle, 3.38 * scale, 0.7 * scale, 5.85 * scale, 0.98, 0.17, 0xA9E7FF, 210);
        }
        lightning(buffer, base, time, scale, pulse);
    }

    private void band(VertexConsumer buffer, Vec3 base, double angle, double radius, double flare,
                      double height, double rise, double width, int color, int alpha) {
        alpha = (int) (alpha * Mth.clamp((base.horizontalDistance() - 1.5) / 2, 0.3, 1));
        Vec3 bottom = null, top = null;
        float u = getU0();
        for (int i = 0; i <= 16; i++) {
            double t = i / 16.0;
            double a = angle + t * 5.4;
            double c = Math.cos(a), s = Math.sin(a);
            double r = radius + flare * t + 0.07 * Math.cos(a * 3);
            double h = height + rise * t + 0.09 * Math.sin(a * 2);
            double w = width * Math.sin(t * Math.PI);
            var low = base.add(c * (r - w * 0.16), h - w * 0.5, s * (r - w * 0.16));
            var high = base.add(c * (r + w * 0.16), h + w * 0.5, s * (r + w * 0.16));
            float next = Mth.lerp((float) t, getU0(), getU1());
            if (i > 0) {
                vertex(buffer, bottom, u, getV1(), color, alpha);
                vertex(buffer, top, u, getV0(), color, alpha);
                vertex(buffer, high, next, getV0(), color, alpha);
                vertex(buffer, low, next, getV1(), color, alpha);
            }
            u = next;
            bottom = low;
            top = high;
        }
    }

    private void lightning(VertexConsumer buffer, Vec3 base, double time, double scale, double pulse) {
        int flash = (int) time / 5;
        double angle = flash * 2.4;
        for (int i = 0; i < 3; i++) {
            double a = angle + i * Math.PI * 2 / 3;
            var cloud = base.add(Math.cos(a) * 3.8 * scale, 6.65 * scale, Math.sin(a) * 3.8 * scale);
            var fork = base.add(Math.cos(a + 0.75) * 2.45 * scale, 3.35 * scale, Math.sin(a + 0.75) * 2.45 * scale);
            var foot = base.add(Math.cos(a + 1.3) * 1.35, 0.14, Math.sin(a + 1.3) * 1.35);
            double width = (i == 0 ? 0.15 : 0.095) + pulse * 0.12;
            var crest = base.add(Math.cos(a - 1.2) * 3.63 * scale, 6.2 * scale, Math.sin(a - 1.2) * 3.63 * scale);
            arc(buffer, cloud, crest, width * 0.65, 0x9184FF, flash + i);
            arc(buffer, cloud, fork, width, 0x477CFF, flash + i);
            arc(buffer, fork, foot, width, 0x65C7FF, flash - i);
            if (pulse > 0) {
                var edge = base.add(Math.cos(a) * TempestSpell.RADIUS, 0.1, Math.sin(a) * TempestSpell.RADIUS);
                arc(buffer, fork, edge, 0.12 * pulse, 0x9B89FF, flash * 3 + i);
                arc(buffer, edge, foot, 0.08 * pulse, 0xA4F5FF, flash + i);
            }
        }
    }
}
