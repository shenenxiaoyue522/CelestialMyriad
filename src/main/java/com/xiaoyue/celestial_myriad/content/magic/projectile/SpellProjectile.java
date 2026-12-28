package com.xiaoyue.celestial_myriad.content.magic.projectile;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

public abstract class SpellProjectile extends Projectile {

    private double rangeLeft;
    protected float damage;

    protected SpellProjectile(EntityType<? extends SpellProjectile> type, Level level) {
        super(type, level);
    }

    public boolean launch(ServerLevel level, Player player, SpellStats stats) {
        return launch(level, player, stats, player.getEyePosition().subtract(0, 0.12, 0), player.getLookAngle(), stats.range());
    }

    protected boolean launch(ServerLevel level, Player player, SpellStats stats, Vec3 start, Vec3 dir, double distance) {
        setOwner(player);
        setPos(start);
        shoot(dir.x, dir.y, dir.z, (float) stats.speed(), 0);
        rangeLeft = distance;
        damage = stats.damage();
        return level.addFreshEntity(this);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 from = position();
        Vec3 velocity = getDeltaMovement();
        if (!(level() instanceof ServerLevel level)) {
            setPos(from.add(velocity));
            trail(level());
            return;
        }
        double speed = velocity.length();
        if (speed < 1.0E-5 || tickCount > 200) {
            discard();
            return;
        }
        double step = Math.min(speed, rangeLeft);
        Vec3 delta = velocity.scale(step / speed);
        Vec3 to = from.add(delta);
        BlockPos end = BlockPos.containing(to);
        if (!level.hasChunkAt(end) || !level.getWorldBorder().isWithinBounds(end)) {
            discard();
            return;
        }
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        var target = ProjectileUtil.getEntityHitResult(this, from, hit.getLocation(),
                getBoundingBox().expandTowards(delta).inflate(1), this::canHitEntity, from.distanceToSqr(hit.getLocation()));
        if (target != null) hit = target;
        if (hit.getType() != HitResult.Type.MISS && !ForgeEventFactory.onProjectileImpact(this, hit)) {
            setPos(hit.getLocation());
            onHit(hit);
            impact(level, hit);
            if (!isEmbedded()) discard();
            return;
        }
        setPos(to);
        rangeLeft -= step;
        if (rangeLeft > 1.0E-5) return;
        expire(level);
        discard();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity instanceof LivingEntity living && canDamage(living) && super.canHitEntity(entity);
    }

    protected boolean canDamage(LivingEntity target) {
        Entity owner = getOwner();
        if (target == owner || !target.isAlive() || owner != null && (owner.isAlliedTo(target) || target.isAlliedTo(owner))) return false;
        return !(owner instanceof Player player && target instanceof Player other) || player.canHarmPlayer(other);
    }

    protected DamageSource magicDamage() {
        if (getOwner() instanceof LivingEntity owner) {
            return new DamageSource(CCDamageTypes.magic(owner).typeHolder(), this, owner);
        }
        return new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(CCDamageTypes.MAGIC), this, null);
    }

    protected void hurtNearby(ServerLevel level, DamageSource source, @Nullable Entity direct, double radius) {
        var from = position().subtract(getDeltaMovement().normalize().scale(0.04));
        for (var target : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius), this::canDamage)) {
            if (target == direct) {
                target.hurt(source, damage);
                continue;
            }
            var to = target.getBoundingBox().getCenter();
            double distance = to.distanceTo(from);
            if (distance > radius || level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            target.hurt(source, damage * (float) (1 - 0.5 * distance / radius));
        }
    }

    protected boolean isEmbedded() {
        return false;
    }

    protected abstract void impact(ServerLevel level, HitResult hit);

    protected abstract void trail(Level level);

    protected void expire(ServerLevel level) {
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("RangeLeft", rangeLeft);
        tag.putFloat("SpellDamage", damage);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        rangeLeft = tag.getDouble("RangeLeft");
        damage = tag.getFloat("SpellDamage");
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
