package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class StarlightParticle extends TextureSheetParticle {

    public StarlightParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                             double dx, double dy, double dz) {
        super(level, x - dx, y - dy, z - dz);
        // 每刻只插值当前一段弹道，下一刻由弹体重新生成。
        setPos(x, y, z);
        quadSize = type == CMObjects.METEOR_PARTICLE.get() ? 0.78F : 0.32F;
        lifetime = 0;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float pTick) {
        if (camera.getPosition().distanceToSqr(Mth.lerp(pTick, xo, x), Mth.lerp(pTick, yo, y), Mth.lerp(pTick, zo, z)) < 0.36) return;
        super.render(buffer, camera, pTick);
    }

    @Override
    protected int getLightColor(float pTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
