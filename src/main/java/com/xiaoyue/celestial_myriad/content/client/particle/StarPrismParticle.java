package com.xiaoyue.celestial_myriad.content.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xiaoyue.celestial_myriad.content.magic.spell.astral.StarPrismSpell;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class StarPrismParticle extends TextureSheetParticle {

    private static final int[] COLORS = {0xFF5984, 0xFFAF54, 0xFFED71, 0x5DFFBC, 0x52CFFF, 0xC583FF};
    private final Player player;
    private final int range;

    public StarPrismParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                             double id, double range, double dz) {
        super(level, x, y, z);
        player = level.getEntity((int) id) instanceof Player p ? p : null;
        this.range = (int) range;
        setBoundingBox(getBoundingBox().inflate(range));
        lifetime = 0;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partial) {
        if (player == null || !player.isUsingItem() || player.isRemoved()) return;
        var eye = player.getEyePosition(partial);
        float time = player.getTicksUsingItem() + partial;
        var ends = StarPrismSpell.rays(player, eye, range, time, partial);
        var look = player.getViewVector(partial);
        var up = player.getUpVector(partial);
        var arm = player.getUsedItemHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int sign = arm == HumanoidArm.RIGHT ? 1 : -1;
        var from = eye.subtract(camera.getPosition()).add(look.scale(0.75));
        var right = look.cross(up).scale(sign);
        if (camera.getEntity() == player && !camera.isDetached()) {
            // 第一人称物品使用固定视场角，抵消世界视场角对杖尖位置的影响。
            double offset = 0.514 / RenderSystem.getProjectionMatrix().m11();
            from = from.add(right.scale(offset)).subtract(up.scale(offset * 0.5));
        } else {
            from = from.add(right.scale(0.28)).add(up.scale(0.46));
        }
        boolean focused = ends.length == 1;
        int tint = Mth.hsvToRgb(time * 0.025F % 1, 0.65F, 1);
        for (int i = 0; i < ends.length; i++) {
            var to = ends[i].subtract(camera.getPosition());
            var side = from.cross(to).normalize();
            int color = focused ? tint : COLORS[i];
            double width = focused ? 0.34 + 0.02 * Math.sin(time * 0.8) : 0.085;
            beam(buffer, from, to, side, width, color);
            beam(buffer, from.scale(0.99), to.scale(0.99), side, width * 0.38, 0xFFFFFF);
            var spark = from.lerp(to, (time * 0.07 + i / 6.0) % 1);
            star(buffer, camera, spark, width, color);
            star(buffer, camera, to.scale(0.995), Math.max(0.19, width * 1.5), color);
        }
        star(buffer, camera, from, 0.055, tint);
    }

    private void beam(VertexConsumer buffer, Vec3 from, Vec3 to, Vec3 side, double width, int color) {
        var start = side.scale(Math.min(width, from.length() * width * 0.19));
        var end = side.scale(Math.min(width, to.length() * 0.045));
        float mid = (getV0() + getV1()) / 2;
        vertex(buffer, from.subtract(start), getU0(), mid, color);
        vertex(buffer, from.add(start), getU0(), getV0(), color);
        vertex(buffer, to.add(end), getU1(), getV0(), color);
        vertex(buffer, to.subtract(end), getU1(), mid, color);
    }

    private void star(VertexConsumer buffer, Camera camera, Vec3 pos, double size, int color) {
        size = Math.min(size, pos.length() * 0.055);
        var left = new Vec3(camera.getLeftVector()).scale(size);
        var up = new Vec3(camera.getUpVector()).scale(size);
        float u = (getU0() + getU1()) / 2;
        float v = (getV0() + getV1()) / 2;
        vertex(buffer, pos.subtract(left).subtract(up), getU0(), getV1(), color);
        vertex(buffer, pos.subtract(left).add(up), getU0(), v, color);
        vertex(buffer, pos.add(left).add(up), u, v, color);
        vertex(buffer, pos.add(left).subtract(up), u, getV1(), color);
    }

    private void vertex(VertexConsumer buffer, Vec3 pos, float u, float v, int color) {
        buffer.vertex(pos.x, pos.y, pos.z).uv(u, v).color(color >> 16 & 255, color >> 8 & 255, color & 255, 255)
                .uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
