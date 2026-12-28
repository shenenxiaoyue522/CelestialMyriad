package com.xiaoyue.celestial_myriad.content.client.particle;

import com.xiaoyue.celestial_myriad.content.magic.spell.firework.FlameStormSpell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FlameStormParticle {

    public static void draw(Vec3 start, float pitch, float yaw, double from, double to) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var dir = Vec3.directionFromRotation(pitch, yaw).normalize();
        var up = Vec3.directionFromRotation(pitch - 90, yaw).normalize();
        var side = dir.cross(up).normalize();
        int steps = (int) Math.ceil((to - from) * (4 + FlameStormSpell.radius(to) * 3));
        for (int i = 1; i <= steps; i++) {
            double d = from + (to - from) * i / steps;
            var center = start.add(dir.scale(d));
            double angle = d * 1.15;
            var offset = up.scale(Math.cos(angle)).add(side.scale(Math.sin(angle))).scale(FlameStormSpell.radius(d));
            var end = center.add(offset);
            boolean clear = visible(level, center, end);
            if (clear) flame(level, end);
            var opposite = center.subtract(offset);
            if (visible(level, center, opposite)) flame(level, opposite);
            if (i % 2 == 0) {
                var inner = center.add(offset.scale(0.4));
                if (clear || visible(level, center, inner)) flame(level, inner);
            }
        }
    }

    private static boolean visible(ClientLevel level, Vec3 from, Vec3 to) {
        var ray = new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, Minecraft.getInstance().player);
        return level.clip(ray).getType() == HitResult.Type.MISS;
    }

    private static void flame(ClientLevel level, Vec3 pos) {
        level.addParticle(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 0, 0, 0);
    }
}
