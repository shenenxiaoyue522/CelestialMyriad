package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class StarChainParticle extends TextureSheetParticle {

    private final Vec3 start;
    private final Vec3 end;

    public StarChainParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                             double dx, double dy, double dz) {
        super(level, x, y, z);
        var delta = new Vec3(dx, dy, dz);
        start = new Vec3(x, y, z).subtract(delta.scale(0.5));
        end = start.add(delta);
        setBoundingBox(new AABB(start, end).inflate(0.3));
        lifetime = 12;
    }

    @Override
    public void tick() {
        if (++age >= lifetime) remove();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float pTick) {
        if (start.distanceToSqr(end) < 1.0E-8) return;
        var from = start.subtract(camera.getPosition());
        var to = end.subtract(camera.getPosition());
        float time = age + pTick;
        float fade = Mth.clamp((lifetime - time) / 6, 0, 1);
        // 贴图上5行是光束，下方11×11的星芒始终朝向镜头。
        float split = Mth.lerp(5F / 16, getV0(), getV1());
        var side = from.cross(to).normalize();
        if (side.lengthSqr() > 0) {
            // 限制近处的宽度，避免第一人称下杖尖的光束挡住视野。
            var startWidth = side.scale(Math.min(0.075, from.length() * 0.023) * fade);
            var endWidth = side.scale(Math.min(0.075, to.length() * 0.023) * fade);
            vertex(buffer, from.subtract(startWidth), getU0(), split, fade);
            vertex(buffer, from.add(startWidth), getU0(), getV0(), fade);
            vertex(buffer, to.add(endWidth), getU1(), getV0(), fade);
            vertex(buffer, to.subtract(endWidth), getU1(), split, fade);
        }
        var pos = from.lerp(to, Math.min(1, time / 6));
        double flash = Math.max(0, 1 - Math.abs(time - 6) / 2);
        double size = Math.min(0.15 + 0.14 * flash, pos.length() * 0.055) * fade;
        var left = new Vec3(camera.getLeftVector()).scale(size);
        var up = new Vec3(camera.getUpVector()).scale(size);
        float u = Mth.lerp(11F / 16, getU0(), getU1());
        vertex(buffer, pos.subtract(left).subtract(up), getU0(), getV1(), fade);
        vertex(buffer, pos.subtract(left).add(up), getU0(), split, fade);
        vertex(buffer, pos.add(left).add(up), u, split, fade);
        vertex(buffer, pos.add(left).subtract(up), u, getV1(), fade);
    }

    private void vertex(VertexConsumer buffer, Vec3 pos, float u, float v, float alpha) {
        buffer.vertex(pos.x, pos.y, pos.z).uv(u, v).color(1F, 1F, 1F, alpha).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
