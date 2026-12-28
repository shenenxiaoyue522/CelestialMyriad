package com.xiaoyue.celestial_myriad.content.magic.spell.tide;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class WaterClone extends TamableAnimal implements RangedAttackMob {

    @ConfigHolderEntry(category = "water_clone")
    public static IntConfigEntry duration = IntConfigEntry.define("Duration", 30, 1, 600, "Water clone lifetime in seconds");

    @ConfigHolderEntry(category = "water_clone")
    public static IntConfigEntry maxDistance = IntConfigEntry.define("Max Distance", 32, 1, 256, "Maximum distance from the caster in blocks");

    @SubscribeTooltip(id = "water_clone_limit")
    public static TooltipEntry limitTooltip = TooltipEntry.define("Only one water clone at a time. It vanishes beyond %s blocks.");

    @SubscribeTooltip(id = "water_clone")
    public static TooltipEntry tooltip = TooltipEntry.define("Bonus clone damage [%s]");

    private static final Map<UUID, WaterClone> ACTIVE = new HashMap<>();

    private Player caster;
    private SpellStats stats;
    private LivingEntity enemy;
    private long expires;
    private int nextAttack;

    public WaterClone(EntityType<? extends WaterClone> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Player.createAttributes().add(Attributes.FOLLOW_RANGE);
    }

    static boolean summon(ServerLevel level, Player player, SpellStats stats) {
        var clone = CMObjects.WATER_CLONE.get().create(level);
        if (clone == null) return false;
        clone.caster = player;
        clone.setOwnerUUID(player.getUUID());
        clone.setTame(true);
        clone.stats = stats;
        clone.expires = level.getGameTime() + duration.get() * 20L;
        for (var attr : ForgeRegistries.ATTRIBUTES) {
            if (!player.getAttributes().hasAttribute(attr)) continue;
            var instance = clone.getAttribute(attr);
            if (instance != null) instance.setBaseValue(player.getAttributeValue(attr));
        }
        clone.setHealth(clone.getMaxHealth());
        clone.setupGoals();
        if (!clone.placeNear(player) || !level.addFreshEntity(clone)) return false;

        var old = ACTIVE.put(player.getUUID(), clone);
        if (old != null) old.discard();
        clone.splash();
        int attack = player.getLastHurtMobTimestamp();
        int hurt = player.getLastHurtByMobTimestamp();
        if (attack >= hurt && player.tickCount - attack < 100) clone.engage(player.getLastHurtMob());
        if (clone.enemy == null && player.tickCount - hurt < 100) clone.engage(player.getLastHurtByMob());
        return true;
    }

    private boolean placeNear(Player player) {
        double radius = 1.2 + getBbWidth() / 2;
        for (int dy : new int[]{0, 1, -1}) {
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(player.getYRot() + i * 45);
                moveTo(player.getX() + Math.cos(angle) * radius, player.getY() + dy,
                        player.getZ() + Math.sin(angle) * radius, player.getYRot(), 0);
                if (level().hasChunkAt(blockPosition()) && level().getWorldBorder().isWithinBounds(getBoundingBox())
                        && !level().isOutsideBuildHeight(blockPosition()) && !level().getFluidState(blockPosition()).is(FluidTags.LAVA)
                        && level().noCollision(this) && level().isUnobstructed(this)) return true;
            }
        }
        return false;
    }

    private void setupGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RangedAttackGoal(this, 2.5, 20, stats.range()));
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 2.5, 5, 2, false));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
    }

    public static void assist(DamageSource source, LivingEntity victim) {
        if (victim.level().isClientSide() || !(source.getEntity() instanceof LivingEntity attacker)) return;
        if (attacker instanceof Player player && !(source.getDirectEntity() instanceof WaterClone)) {
            var clone = ACTIVE.get(player.getUUID());
            if (clone != null) clone.engage(victim);
        }
        if (victim instanceof Player player) {
            var clone = ACTIVE.get(player.getUUID());
            if (clone != null) clone.engage(attacker);
        }
    }

    private boolean validTarget(LivingEntity target) {
        if (target == null || target == this || target == caster || target.level() != level()
                || target.distanceToSqr(caster) > stats.range() * stats.range()) return false;
        if (target instanceof Player other) {
            return other.isAlive() && !other.isSpectator() && !other.isCreative() && !other.isInvulnerable()
                    && !caster.isAlliedTo(other) && caster.canHarmPlayer(other);
        }
        return target instanceof Mob mob && SpellEffects.canTarget(caster, mob);
    }

    private void engage(@Nullable LivingEntity target) {
        if (!validTarget(target)) return;
        enemy = target;
        setTarget(target);
    }

    @Override
    public void tick() {
        if (!level().isClientSide()) {
            int limit = maxDistance.get();
            if (caster == null || !caster.isAlive() || caster.level() != level() || caster.isSpectator()
                    || distanceToSqr(caster) > limit * limit || level().getGameTime() >= expires) {
                splash();
                discard();
                return;
            }
            if (enemy != null && !validTarget(enemy)) {
                enemy = null;
                navigation.stop();
            }
            if (getTarget() != enemy) setTarget(enemy);
        } else if (tickCount % 3 == 0) {
            level().addParticle(ParticleTypes.FALLING_WATER, getRandomX(0.5), getRandomY(), getRandomZ(0.5), 0, 0, 0);
        }
        super.tick();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (enemy != null && distanceToSqr(enemy) <= 6.25 && tickCount >= nextAttack && hasLineOfSight(enemy)) {
            doHurtTarget(enemy);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target != enemy || !validTarget(enemy) || !hasLineOfSight(enemy) || tickCount < nextAttack) return false;
        double speed = getAttributeValue(Attributes.ATTACK_SPEED);
        if (speed <= 0) return false;
        if (!swinging) swing(InteractionHand.MAIN_HAND);
        nextAttack = tickCount + Math.max(10, (int) Math.ceil(20 / speed));
        return strike();
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        if (target != enemy || !validTarget(target) || tickCount < nextAttack || !hasLineOfSight(target)
                || distanceToSqr(target) > stats.range() * stats.range() || distanceToSqr(target) <= 6.25) return;
        swing(InteractionHand.MAIN_HAND);
        nextAttack = tickCount + 20;
        var look = getLookAngle();
        var from = getEyePosition().add(look.scale(0.5)).add(look.cross(getUpVector(1)).scale(0.3)).add(0, -0.25, 0);
        var to = target.getBoundingBox().getCenter();
        int count = (int) Math.ceil(from.distanceTo(to) * 3);
        List<Vec3> points = new ArrayList<>();
        for (int i = 0; i < count; i++) points.add(from.lerp(to, (double) i / count));
        SpellEffects.sendPoints((ServerLevel) level(), ParticleTypes.SPLASH, from, points);
        playSound(SoundEvents.PLAYER_SPLASH, 0.45F, 1.6F);
        strike();
    }

    private boolean strike() {
        var source = new DamageSource(CCDamageTypes.magic(caster).typeHolder(), this, caster);
        return enemy.hurt(source, (float) getAttributeValue(Attributes.ATTACK_DAMAGE) + stats.damage());
    }

    private void splash() {
        ((ServerLevel) level()).sendParticles(ParticleTypes.SPLASH, getX(), getY(0.5), getZ(),
                28, getBbWidth() * 0.4, getBbHeight() * 0.35, getBbWidth() * 0.4, 0.08);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (caster != null) ACTIVE.remove(caster.getUUID(), this);
    }

    @Override
    public LivingEntity getOwner() {
        return caster == null ? super.getOwner() : caster;
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean canTakeItem(ItemStack stack) {
        return false;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mate) {
        return null;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected void dropAllDeathLoot(DamageSource source) {
    }
}
