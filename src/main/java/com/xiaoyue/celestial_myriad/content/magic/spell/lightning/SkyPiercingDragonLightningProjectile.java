package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.projectile.SpellProjectile;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class SkyPiercingDragonLightningProjectile extends SpellProjectile {

    public SkyPiercingDragonLightningProjectile(EntityType<? extends SkyPiercingDragonLightningProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96 * 96;
    }

    @Override
    protected boolean canDamage(LivingEntity target) {
        return getOwner() instanceof Player player && target instanceof Mob mob && SpellEffects.canTarget(player, mob);
    }

    @Override
    protected void trail(Level level) {
        var delta = getDeltaMovement();
        level.addParticle(CMObjects.SKYBREAKER_PARTICLE.get(), getX(), getY(), getZ(), delta.x, delta.y, delta.z);
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0.05, 0);
    }

    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        if (!(getOwner() instanceof Player player)) return;
        var pos = position().subtract(getDeltaMovement().normalize().scale(0.05));
        Mob direct = null;
        if (hit instanceof EntityHitResult target && target.getEntity() instanceof Mob mob) {
            direct = mob;
            pos = mob.position().add(0, 0.05, 0);
            mob.hurt(magicDamage(), damage);
        }
        LightningStrikeSpell.strike(level, player, pos, damage / 2, direct);
    }
}
