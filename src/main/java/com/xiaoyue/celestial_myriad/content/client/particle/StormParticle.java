package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;

public class StormParticle extends TextureSheetParticle {

    private final SimpleParticleType type;
    protected final Vec3 delta;

    public StormParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                         double dx, double dy, double dz) {
        super(level, x, y, z);
        this.type = type;
        delta = new Vec3(dx, dy, dz);
        hasPhysics = false;
        if (type == CMObjects.DRAGON_SPEAR_PARTICLE.get()) {
            lifetime = 0;
            setBoundingBox(getBoundingBox().inflate(1.5).expandTowards(0, 7 - dy, 0));
        } else if (type == CMObjects.SKYBREAKER_PARTICLE.get()) {
            lifetime = 0;
            setBoundingBox(getBoundingBox().expandTowards(delta.normalize().scale(-5).subtract(delta)).inflate(1));
        } else if (type == CMObjects.RED_ARC_PARTICLE.get()) {
            lifetime = 6;
            setBoundingBox(getBoundingBox().expandTowards(delta).inflate(1));
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partial) {
        var pos = new Vec3(x, y, z).subtract(camera.getPosition());
        if (type == CMObjects.DRAGON_SPEAR_PARTICLE.get()) {
            spear(buffer, pos.subtract(delta.scale(1 - partial)), camera);
        } else if (type == CMObjects.SKYBREAKER_PARTICLE.get()) {
            var tip = pos.subtract(delta.scale(1 - partial));
            var back = delta.normalize();
            if (tip.lengthSqr() > 25) {
                arc(buffer, tip.subtract(back.scale(0.9)), tip.subtract(back.scale(3.8)), 0.028, 0xFF1939, x + y + z);
            }
        } else {
            double progress = Math.min(1, (age + partial + 0.5) / 2);
            arc(buffer, pos, pos.add(delta.scale(progress)), 0.09 * (1 - age / 7.0), 0xFF263C, x + delta.z + age / 2);
        }
    }

    private void spear(VertexConsumer buffer, Vec3 tip, Camera camera) {
        var side = new Vec3(camera.getLeftVector());
        var neck = tip.add(0, 1.8, 0);
        var tail = tip.add(0, 6, 0);
        line(buffer, tip, neck, 0.025, 0.34, 0xFF182E, 255);
        line(buffer, neck, tail, 0.19, 0.04, 0xFF273C, 255);
        line(buffer, tip, tail, 0.065, 0.025, 0xFFF7C6, 255);
        for (int sign = -1; sign <= 1; sign += 2) {
            var barb = neck.add(side.scale(sign * 0.85)).add(0, 0.45, 0);
            line(buffer, tip.add(0, 0.48, 0), barb, 0.15, 0.015, 0xFF4834, 255);
            line(buffer, barb, neck.add(0, -0.4, 0), 0.02, 0.11, 0xFF9937, 255);
            var fork = neck.add(side.scale(sign * 0.43)).add(0, 1.25, 0);
            arc(buffer, tip, fork, 0.095, 0xFF1B38, y * sign);
            arc(buffer, fork, tail.add(side.scale(sign * 1.2)), 0.075, 0xEF1937, y + sign);
        }
    }

    protected void arc(VertexConsumer buffer, Vec3 from, Vec3 to, double width, int color, double seed) {
        var last = from;
        for (int i = 1; i <= 9; i++) {
            double t = i / 9.0;
            double offset = Math.sin(t * Math.PI) * 0.32;
            var next = from.lerp(to, t).add(Math.sin(seed + i * 11) * offset,
                    Math.abs(Math.cos(i * 7 + seed)) * offset, Math.cos(i * 17 - seed) * offset);
            line(buffer, last, next, width, width, color, 245);
            line(buffer, last.scale(0.999), next.scale(0.999), width * 0.32, width * 0.32, 0xFFFBED, 255);
            last = next;
        }
    }

    private void line(VertexConsumer buffer, Vec3 from, Vec3 to, double start, double end, int color, int alpha) {
        var side = from.cross(to).normalize();
        var a = side.scale(start);
        var b = side.scale(end);
        vertex(buffer, from.subtract(a), getU0(), getV1(), color, alpha);
        vertex(buffer, from.add(a), getU0(), getV0(), color, alpha);
        vertex(buffer, to.add(b), getU1(), getV0(), color, alpha);
        vertex(buffer, to.subtract(b), getU1(), getV1(), color, alpha);
    }

    protected void vertex(VertexConsumer buffer, Vec3 pos, float u, float v, int color, int alpha) {
        buffer.vertex(pos.x, pos.y, pos.z).uv(u, v).color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha)
                .uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
