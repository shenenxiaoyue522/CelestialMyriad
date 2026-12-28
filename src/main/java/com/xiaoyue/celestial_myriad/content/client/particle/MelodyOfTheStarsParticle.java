package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xiaoyue.celestial_myriad.content.magic.spell.astral.MelodyOfTheStarsSpell;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MelodyOfTheStarsParticle extends TextureSheetParticle {

    private final Vec3 start, delta, side, up;

    public MelodyOfTheStarsParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                    double dx, double dy, double dz) {
        super(level, x, y, z);
        start = new Vec3(x, y, z);
        delta = new Vec3(dx, dy, dz);
        side = dx * dx + dz * dz < 0.001 ? new Vec3(1, 0, 0) : new Vec3(-dz, 0, dx).normalize();
        up = side.cross(delta).normalize();
        lifetime = MelodyOfTheStarsSpell.FLIGHT;
        setBoundingBox(new AABB(start, start.add(delta)).inflate(2));
    }

    @Override
    public void tick() {
        if (++age >= lifetime) remove();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partial) {
        double width = Math.min(1.6, delta.length() * 0.16);
        for (int i = 8; i >= 0; i--) {
            double t = (age + partial - i * 0.16) / lifetime;
            if (t < 0) continue;
            double angle = t * Math.PI * 2;
            var center = start.add(delta.scale(t));
            var offset = side.scale(Math.sin(angle)).add(up.scale(0.52 * Math.sin(angle * 2))).scale(width);
            quadSize = i == 0 ? 0.33F : (9 - i) * 0.022F;
            alpha = 1 - i * 0.1F;
            for (int sign = -1; sign <= 1; sign += 2) {
                var pos = center.add(offset.scale(sign));
                if (camera.getPosition().distanceToSqr(pos) < 0.36) continue;
                xo = x = pos.x;
                yo = y = pos.y;
                zo = z = pos.z;
                oRoll = roll = (float) angle * sign;
                if (sign > 0) setColor(1, 0.64F, 0.89F);
                else setColor(0.51F, 0.94F, 1);
                super.render(buffer, camera, partial);
            }
        }
    }

    @Override
    protected int getLightColor(float partial) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
