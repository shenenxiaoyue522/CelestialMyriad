package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.projectile.SpellProjectile;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MeteorProjectile extends SpellProjectile {

    public MeteorProjectile(EntityType<? extends MeteorProjectile> type, Level level) {
        super(type, level);
    }

    boolean drop(ServerLevel level, Player player, SpellStats stats, Vec3 target, double height) {
        return launch(level, player, stats, target.add(0, height, 0), new Vec3(0, -1, 0), height);
    }

    @Override
    protected boolean canDamage(LivingEntity target) {
        if (target instanceof TamableAnimal pet && pet.isTame()) return false;
        return super.canDamage(target);
    }

    @Override
    protected void trail(Level level) {
        var motion = getDeltaMovement();
        level.addParticle(CMObjects.METEOR_PARTICLE.get(), getX(), getY(), getZ(), motion.x, motion.y, motion.z);
        for (int i = 0; i < 6; i++) {
            var pos = position().subtract(motion.scale(i / 6.0));
            level.addParticle(i % 3 == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                    pos.x + random.nextGaussian() * 0.16, pos.y, pos.z + random.nextGaussian() * 0.16, 0, 0.08, 0);
        }
    }

    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        burst(level, hit instanceof EntityHitResult target ? target.getEntity() : null);
    }

    @Override
    protected void expire(ServerLevel level) {
        burst(level, null);
    }

    private void burst(ServerLevel level, @Nullable Entity direct) {
        hurtNearby(level, magicDamage(), direct, MeteorSpell.meteorRadius.get());
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.85F);
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.25, getZ(), 1, 0, 0, 0, 0);
        new SimpleParticleHelper(level).particle(ParticleTypes.ELECTRIC_SPARK)
                .position(position().add(0, 0.3, 0)).count(36).spread(0, 0.45).speed(0.32).spawn();
    }
}
