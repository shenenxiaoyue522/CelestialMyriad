package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TidalSurgeParticle extends TextureSheetParticle {

    private final double range;
    private final Vec3[] dirs;
    private final double[] limits;

    public TidalSurgeParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                              double range, double duration, double dz) {
        super(level, x, y, z);
        this.range = range;
        lifetime = (int) duration;
        var origin = new Vec3(x, y, z);
        setBoundingBox(new AABB(origin, origin).inflate(range, 2.5, range));
        int count = Mth.clamp((int) range * 2, 8, 32) * 4;
        dirs = new Vec3[count];
        limits = new double[count];
        // 同一条射线上的浪面和飞沫一起停在墙前。
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI * 2 / count;
            dirs[i] = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            var end = origin.add(dirs[i].scale(range)).add(0, 0.6, 0);
            var hit = level.clip(new ClipContext(origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            limits[i] = hit.getLocation().subtract(origin).horizontalDistance() + 0.01;
        }
    }

    private double crest(int i, double progress) {
        double angle = i * Math.PI * 2 / dirs.length;
        double rise = Math.min(1, progress * 2.1);
        double fall = Math.min(1, (1 - progress) * 4);
        return 0.25 + rise * fall * (1.55 + 0.34 * Math.sin(5 * angle + progress * 7)
                + 0.16 * Math.cos(11 * angle - progress * 5));
    }

    @Override
    public void tick() {
        if (++age >= lifetime) {
            remove();
            return;
        }
        double progress = (double) age / lifetime;
        double radius = range * progress;
        for (int i = age % 2; i < dirs.length; i += 2) {
            if (radius > limits[i] || random.nextDouble() > progress + 0.25) continue;
            var dir = dirs[i];
            double px = x + dir.x * radius;
            double pz = z + dir.z * radius;
            double top = y - 0.25 + crest(i, progress);
            double drift = 0.12 + random.nextDouble() * 0.14;
            level.addParticle(ParticleTypes.SPLASH, px, top, pz, dir.x * drift, 0, dir.z * drift);
            if (random.nextBoolean()) {
                level.addParticle(ParticleTypes.BUBBLE_POP, px, top + 0.08, pz, dir.x * 0.12, 0.08, dir.z * 0.12);
            } else {
                level.addParticle(ParticleTypes.FALLING_WATER, px, top + random.nextDouble() * 0.3, pz, 0, 0, 0);
            }
            if (progress > 0.72) {
                level.addParticle(ParticleTypes.FISHING, px, y - 0.18, pz, dir.x * 0.08, 0, dir.z * 0.08);
            }
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float pTick) {
        double progress = (age + pTick) / lifetime;
        double radius = range * progress;
        double inner = Math.max(radius * 0.58, radius - 1.25);
        var center = new Vec3(x, y - 0.23, z).subtract(camera.getPosition());
        int light = getLightColor(pTick);
        float fade = (float) Math.min(1, Math.min(progress * 5, (1 - progress) * 6));
        var foot = center.add(dirs[0].scale(inner));
        var front = center.add(dirs[0].scale(radius));
        var top = front.add(0, crest(0, progress), 0);
        for (int i = 0; i < dirs.length; i++) {
            int next = (i + 1) % dirs.length;
            var nextFoot = center.add(dirs[next].scale(inner));
            var nextFront = center.add(dirs[next].scale(radius));
            var nextTop = nextFront.add(0, crest(next, progress), 0);
            if (radius <= limits[i] && radius <= limits[next]) {
                int slice = (i + age / 3) % 4;
                float u = Mth.lerp(slice / 4F, getU0(), getU1());
                float uNext = Mth.lerp((slice + 1) / 4F, getU0(), getU1());
                vertex(buffer, foot, u, getV1(), fade * 0.42F, light);
                vertex(buffer, nextFoot, uNext, getV1(), fade * 0.42F, light);
                vertex(buffer, nextTop, uNext, getV0(), fade, light);
                vertex(buffer, top, u, getV0(), fade, light);
                // 从圈外看到的是迎面拍下的浪头。
                vertex(buffer, front, u, getV1(), fade * 0.65F, light);
                vertex(buffer, top, u, getV0(), fade, light);
                vertex(buffer, nextTop, uNext, getV0(), fade, light);
                vertex(buffer, nextFront, uNext, getV1(), fade * 0.65F, light);
            }
            foot = nextFoot;
            front = nextFront;
            top = nextTop;
        }
    }

    private void vertex(VertexConsumer buffer, Vec3 pos, float u, float v, float alpha, int light) {
        buffer.vertex(pos.x, pos.y, pos.z).uv(u, v).color(1F, 1F, 1F, alpha).uv2(light).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
