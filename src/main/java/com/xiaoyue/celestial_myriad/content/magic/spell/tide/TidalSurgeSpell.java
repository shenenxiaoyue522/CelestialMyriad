package com.xiaoyue.celestial_myriad.content.magic.spell.tide;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TidalSurgeSpell extends CMSpell {

    @ConfigHolderEntry(category = "tidal_surge")
    public static IntConfigEntry surgeSlow = IntConfigEntry.define("Slow Seconds", 2, 1, 120,
            "Slowness duration in seconds");

    @SubscribeTooltip(id = "tidal_surge")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Knock mobs back and inflict %s."),
            TooltipEntry.define("Wait for your wave to subside."),
            TooltipEntry.define("The wave extinguishes you and your allies."));

    private static final int DURATION = 14;

    public TidalSurgeSpell() {
        super("tidal_surge", CMItems.TIDAL_SURGE_SEAL, new SpellStats(30, 6, 6, 1), 48, 9, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.eff(MobEffects.MOVEMENT_SLOWDOWN));
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
        lines.add(tooltips.get(2).withGray());
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var tasks = SpellTaskManager.get(level);
        if (tasks.has(this, player)) return false;
        var origin = player.position().add(0, 0.25, 0);
        var wave = new Wave(origin, stats, level.getGameTime(), new HashSet<>());
        tasks.add(this, player, () -> tickWave(level, player, wave));
        player.clearFire();
        new SimpleParticleHelper(level).particle(CMObjects.TIDAL_SURGE_PARTICLE.get())
                .position(origin).count(1).spread(0, 0).velocity(new Vec3(stats.range(), DURATION, 0)).spawn();
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 1, 0.8F);
        return true;
    }

    private static boolean tickWave(ServerLevel level, Player player, Wave wave) {
        if (!player.isAlive() || player.isRemoved() || player.level() != level) return false;
        long age = level.getGameTime() - wave.start;
        double radius = wave.stats.range() * Math.min(1, age / (double) DURATION);
        double inner = Math.max(0, radius - 1.25 - wave.stats.range() / (double) DURATION);
        var pos = wave.origin;
        if (age == DURATION - 3) {
            level.playSound(null, BlockPos.containing(pos), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.2F, 0.7F);
        }
        var source = CCDamageTypes.magic(player);
        for (var target : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(radius, 1.75, radius))) {
            if (target == player || !target.isAlive() || target.isSpectator() || wave.hit.contains(target.getId())) continue;
            var off = target.position().subtract(pos);
            double dist = off.horizontalDistanceSqr();
            if (dist < inner * inner || dist > radius * radius || !SpellEffects.visible(level, player, pos, target)) continue;
            if (target instanceof Mob mob && SpellEffects.canTarget(player, mob)) {
                wave.hit.add(target.getId());
                if (!mob.hurt(source, wave.stats.damage())) continue;
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, surgeSlow.get() * 20), player);
                SpellEffects.move(mob, new Vec3(off.x, 0, off.z).normalize().scale(1.1 * wave.stats.speed()).add(0, 0.36, 0));
                new SimpleParticleHelper(level).particle(ParticleTypes.SPLASH)
                        .position(mob.getBoundingBox().getCenter()).count(12).spread(0.1, 0.45).speed(0.2).spawn();
            } else if (target.isAlliedTo(player) || player.isAlliedTo(target)
                    || target instanceof TamableAnimal pet && player.getUUID().equals(pet.getOwnerUUID())) {
                target.clearFire();
                wave.hit.add(target.getId());
            }
        }
        return age < DURATION;
    }

    private record Wave(Vec3 origin, SpellStats stats, long start, Set<Integer> hit) {
    }
}
