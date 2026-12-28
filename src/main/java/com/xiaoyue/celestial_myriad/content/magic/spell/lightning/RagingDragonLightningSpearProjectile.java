package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

import com.xiaoyue.celestial_invoker.content.network.SpawnParticlePayload;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;

public class RagingDragonLightningSpearProjectile extends SpellProjectile {

    public RagingDragonLightningSpearProjectile(EntityType<? extends RagingDragonLightningSpearProjectile> type, Level level) {
        super(type, level);
    }

    boolean drop(ServerLevel level, Player player, SpellStats stats, Vec3 target, double height) {
        return launch(level, player, stats, target.add(0, height, 0), new Vec3(0, -1, 0), height);
    }

    @Override
    protected boolean canDamage(LivingEntity target) {
        return getOwner() instanceof Player player && target instanceof Mob mob && SpellEffects.canTarget(player, mob);
    }

    @Override
    protected void trail(Level level) {
        level.addParticle(CMObjects.DRAGON_SPEAR_PARTICLE.get(), getX(), getY(), getZ(), 0, getDeltaMovement().y, 0);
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
        if (!(getOwner() instanceof Player player)) return;
        var pos = position().add(0, 0.08, 0);
        var source = magicDamage();
        int radius = RagingDragonLightningSpearSpell.arcRadius.get();
        var arcs = new ArrayList<Vec3>();
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4 + random.nextDouble() * 0.35;
            var to = pos.add(Math.cos(angle) * radius, 0.15, Math.sin(angle) * radius);
            var hit = level.clip(new ClipContext(pos, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            arcs.add(hit.getLocation().subtract(pos));
        }
        for (var mob : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(radius), this::canDamage)) {
            var delta = mob.getBoundingBox().getCenter().subtract(pos);
            if (mob == direct) {
                mob.hurt(source, damage);
                continue;
            }
            if (delta.lengthSqr() > radius * radius || !SpellEffects.visible(level, player, pos, mob)) continue;
            if (delta.lengthSqr() <= 9) {
                mob.hurt(source, damage);
                SpellEffects.move(mob, delta.normalize().scale(0.55).add(0, 0.3, 0));
            } else {
                mob.hurt(source, damage / 2);
                arcs.add(delta);
            }
        }
        new SpawnParticlePayload(CMObjects.RED_ARC_PARTICLE.get(), Collections.nCopies(arcs.size(), pos), arcs).toNear(level, pos);
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5F, 0.7F);
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
    }
}
