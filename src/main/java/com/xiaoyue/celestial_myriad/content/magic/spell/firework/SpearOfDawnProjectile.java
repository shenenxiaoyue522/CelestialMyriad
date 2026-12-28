package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.projectile.SpellProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SpearOfDawnProjectile extends SpellProjectile {

    private static final EntityDataAccessor<Integer> TARGET = SynchedEntityData.defineId(SpearOfDawnProjectile.class, EntityDataSerializers.INT);
    private int age, hits;

    public SpearOfDawnProjectile(EntityType<? extends SpearOfDawnProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(TARGET, -1);
    }

    @Override
    public boolean isEmbedded() {
        return entityData.get(TARGET) != -1;
    }

    @Override
    protected boolean canDamage(LivingEntity target) {
        return getOwner() instanceof Player player && player.isAlive() && player.level() == level()
                && target instanceof Mob mob && SpellEffects.canTarget(player, mob);
    }

    @Override
    protected void trail(Level level) {
        var motion = getDeltaMovement();
        level.addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
        for (int i = 0; i < 5; i++) {
            var pos = position().subtract(motion.scale(i / 5.0));
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.x, pos.y, pos.z, 0, 0.02, 0);
        }
    }

    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        if (hit instanceof EntityHitResult result && result.getEntity() instanceof Mob mob) {
            setDeltaMovement(Vec3.ZERO);
            entityData.set(TARGET, mob.getId());
            setPos(mob.getBoundingBox().getCenter());
            strike(level, mob);
        } else {
            new SimpleParticleHelper(level).particle(ParticleTypes.FLAME)
                    .position(position()).count(8).spread(0, 0.12).speed(0.08).spawn();
        }
    }

    @Override
    public void tick() {
        if (!isEmbedded()) {
            super.tick();
            return;
        }
        baseTick();
        var target = level().getEntity(entityData.get(TARGET));
        if (target instanceof Mob mob) setPos(mob.getBoundingBox().getCenter());
        if (!(level() instanceof ServerLevel level)) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0.045, 0);
            return;
        }
        if (!(target instanceof Mob mob) || !canDamage(mob) || ++age > 60) {
            discard();
            return;
        }
        if (age % 12 == 0) strike(level, mob);
    }

    private void strike(ServerLevel level, Mob target) {
        if (!(getOwner() instanceof Player player)) return;
        var source = magicDamage();
        if (!target.hurt(source, damage)) return;
        level.playSound(null, blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1, 0.9F + hits * 0.25F);
        new SimpleParticleHelper(level).particle(ParticleTypes.FLAME)
                .position(position()).count(12).spread(0.12, 0.2).speed(0.08).spawn();
        if (++hits < 3) return;

        double radius = SpearOfDawnSpell.blastRadius.get();
        for (var mob : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(radius), this::canDamage)) {
            if (mob == target || position().distanceToSqr(mob.getBoundingBox().getCenter()) > radius * radius
                    || !SpellEffects.visible(level, player, position(), mob)) continue;
            mob.hurt(source, damage);
        }
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 1.15F);
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        new SimpleParticleHelper(level).particle(ParticleTypes.FLAME)
                .position(position()).count(42).spread(0.25, 0.35).speed(0.24).spawn();
        discard();
    }
}
