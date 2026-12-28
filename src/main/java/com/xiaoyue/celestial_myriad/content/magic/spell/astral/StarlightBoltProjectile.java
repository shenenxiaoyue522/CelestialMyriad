package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_myriad.content.magic.projectile.SpellProjectile;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class StarlightBoltProjectile extends SpellProjectile {

    public StarlightBoltProjectile(EntityType<? extends StarlightBoltProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        if (hit instanceof EntityHitResult target) {
            target.getEntity().hurt(magicDamage(), damage);
        }
        expire(level);
    }

    @Override
    protected void trail(Level level) {
        var motion = getDeltaMovement();
        level.addParticle(CMObjects.STAR_BOLT_PARTICLE.get(), getX(), getY(), getZ(), motion.x, motion.y, motion.z);
        if (tickCount < 2) return;

        var start = position().subtract(motion);
        int count = (int) Math.ceil(motion.length() / 0.35);
        for (int i = 0; i < count; i++) {
            var pos = start.subtract(motion.scale((double) i / count));
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z,
                    random.nextGaussian() * 0.09, random.nextGaussian() * 0.09, random.nextGaussian() * 0.09);
        }
    }

    @Override
    protected void expire(ServerLevel level) {
        new SimpleParticleHelper(level).particle(ParticleTypes.ELECTRIC_SPARK)
                .position(position()).count(12).spread(0, 0.17).speed(0.13).spawn();
    }
}
