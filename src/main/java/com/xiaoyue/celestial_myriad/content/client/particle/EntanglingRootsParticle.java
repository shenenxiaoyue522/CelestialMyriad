package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntanglingRootsParticle extends TextureSheetParticle {

    private final Entity target;
    private final float radius, height;

    public EntanglingRootsParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                  double id, double ticks, double dz) {
        super(level, x, y, z);
        target = level.getEntity((int) id);
        lifetime = (int) ticks;
        radius = target == null ? 0.5F : target.getBbWidth() * 0.65F + 0.1F;
        height = target == null ? 1 : Mth.clamp(target.getBbHeight() * 0.65F, 0.45F, 2.5F);
        setBoundingBox(new AABB(x - radius, y, z - radius, x + radius, y + height, z + radius));
    }

    @Override
    public void tick() {
        if (++age >= lifetime || target == null || !target.isAlive() || target.distanceToSqr(x, y, z) > 4) remove();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float pTick) {
        float time = age + pTick;
        float growth = Math.min(1, Math.min(time / 5, (lifetime - time) / 4));
        var center = new Vec3(x, y - 0.03, z).subtract(camera.getPosition());
        int light = getLightColor(pTick);
        for (int i = 0; i < 8; i++) {
            float angle = i * Mth.PI / 4;
            var foot = center.add(radius * Mth.cos(angle), 0, radius * Mth.sin(angle));
            var top = foot.add(0, height * growth, 0);
            float next = angle + Mth.PI / 4;
            var end = center.add(radius * Mth.cos(next), 0, radius * Mth.sin(next));
            float u = i % 2 == 0 ? getU0() : (getU0() + getU1()) / 2;
            float uNext = u + (getU1() - getU0()) / 2;
            vertex(buffer, foot, u, getV1(), light);
            vertex(buffer, top, u, getV0(), light);
            vertex(buffer, end.add(0, height * growth, 0), uNext, getV0(), light);
            vertex(buffer, end, uNext, getV1(), light);
        }
    }

    private void vertex(VertexConsumer buffer, Vec3 pos, float u, float v, int light) {
        buffer.vertex(pos.x, pos.y, pos.z).uv(u, v).color(255, 255, 255, 255).uv2(light).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
