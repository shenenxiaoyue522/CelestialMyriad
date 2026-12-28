package com.xiaoyue.celestial_myriad.content.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.FireworkRocketItem;
import org.joml.Vector3f;

public class FireworkBloomParticle extends NoRenderParticle {

    private static final DustParticleOptions MARK_DUST = new DustParticleOptions(new Vector3f(1, 0.69F, 0.22F), 0.72F);
    private final int index;
    private final double area;

    public FireworkBloomParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                 double index, double duration, double area) {
        super(level, x, y, z);
        this.index = Math.floorMod((int) index, 3);
        this.area = area;
        lifetime = (int) duration;
    }

    @Override
    public void tick() {
        if (lifetime == 0) {
            bloom();
            remove();
            return;
        }
        if (age >= lifetime) {
            remove();
            return;
        }
        if (age++ % 6 != 0) return;

        int count = (int) Math.ceil(area * 8);
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI * 2 / count;
            double px = x + Math.cos(angle) * area;
            double pz = z + Math.sin(angle) * area;
            level.addParticle(MARK_DUST, px, y + 0.10, pz, 0, 0, 0);
            if (i % 4 == 0) level.addParticle(ParticleTypes.FIREWORK, px, y + 0.16, pz, 0, 0.045, 0);
        }
    }

    private void bloom() {
        var star = new CompoundTag();
        var shape = switch (index) {
            case 1 -> FireworkRocketItem.Shape.STAR;
            case 2 -> FireworkRocketItem.Shape.BURST;
            default -> FireworkRocketItem.Shape.SMALL_BALL;
        };
        var color = switch (index) {
            case 1 -> DyeColor.LIGHT_BLUE;
            case 2 -> DyeColor.MAGENTA;
            default -> DyeColor.ORANGE;
        };
        var accent = index == 0 ? DyeColor.YELLOW : DyeColor.WHITE;
        shape.save(star);
        star.putIntArray("Colors", new int[]{color.getFireworkColor(), accent.getFireworkColor()});
        star.putIntArray("FadeColors", new int[]{accent.getFireworkColor()});
        star.putBoolean("Flicker", index == 2);
        var stars = new ListTag();
        stars.add(star);
        var fireworks = new CompoundTag();
        fireworks.put("Explosions", stars);
        level.createFireworks(x, y, z, 0, 0, 0, fireworks);
    }
}
