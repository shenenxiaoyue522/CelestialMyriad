package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_myriad.content.magic.projectile.SpellProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class FlameArrowFireworkProjectile extends SpellProjectile implements ItemSupplier {

    @ConfigHolderEntry(category = "sky_rocket")
    public static DoubleConfigEntry rocketRadius = DoubleConfigEntry.define("Blast Radius", 2.75, 0.5, 16,
            "Radius of the firework explosion in blocks");

    private final ItemStack rocket = Items.FIREWORK_ROCKET.getDefaultInstance();

    public FlameArrowFireworkProjectile(EntityType<? extends FlameArrowFireworkProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public ItemStack getItem() {
        return rocket;
    }

    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        burst(level, hit instanceof EntityHitResult target ? target.getEntity() : null);
    }

    @Override
    protected void expire(ServerLevel level) {
        burst(level, null);
    }

    @Override
    protected void trail(Level level) {
        var motion = getDeltaMovement();
        var pos = position().subtract(motion.normalize().scale(0.25));
        level.addParticle(ParticleTypes.FIREWORK, pos.x, pos.y, pos.z,
                random.nextGaussian() * 0.05, -motion.y * 0.5, random.nextGaussian() * 0.05);
    }

    private void burst(ServerLevel level, Entity direct) {
        var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FIREWORKS);
        hurtNearby(level, new DamageSource(type, this, getOwner()), direct, rocketRadius.get());
        level.broadcastEntityEvent(this, EntityEvent.FIREWORKS_EXPLODE);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != EntityEvent.FIREWORKS_EXPLODE) {
            super.handleEntityEvent(id);
            return;
        }
        var star = new CompoundTag();
        FireworkRocketItem.Shape.SMALL_BALL.save(star);
        star.putIntArray("Colors", new int[]{DyeColor.RED.getFireworkColor(), DyeColor.ORANGE.getFireworkColor()});
        star.putIntArray("FadeColors", new int[]{DyeColor.YELLOW.getFireworkColor()});
        var stars = new ListTag();
        stars.add(star);
        var fireworks = new CompoundTag();
        fireworks.put("Explosions", stars);
        var motion = getDeltaMovement();
        level().createFireworks(getX(), getY(), getZ(), motion.x, motion.y, motion.z, fireworks);
    }
}
