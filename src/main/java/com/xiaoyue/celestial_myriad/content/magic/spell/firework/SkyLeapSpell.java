package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class SkyLeapSpell extends CMSpell {

    @ConfigHolderEntry(category = "sky_leap")
    public static IntConfigEntry slowFall = IntConfigEntry.define("Slow Fall Seconds", 4, 1, 120,
            "Slow falling duration in seconds");

    @SubscribeTooltip(id = "sky_leap")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Leap into the air, knock mobs back and gain %s."),
            TooltipEntry.define("Stand on the ground with space overhead."));

    public SkyLeapSpell() {
        super("sky_leap", CMItems.SKY_LEAP_SEAL, new SpellStats(22, 3, 0, 1), 50, 5, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.eff(MobEffects.SLOW_FALLING));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        if (!player.onGround() || player.isPassenger() || player.getAbilities().flying) return false;
        if (!level.noCollision(player, player.getBoundingBox().expandTowards(0, 1, 0))) return false;

        for (var mob : SpellEffects.nearbyMobs(level, player, stats.range(), -1)) {
            var away = mob.position().subtract(player.position()).normalize();
            SpellEffects.move(mob, away.scale(0.8 * stats.speed()).add(0, 0.22, 0));
        }
        SpellEffects.move(player, new Vec3(0, 1.05 * stats.speed(), 0));
        player.resetFallDistance();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, slowFall.get() * 20, 0, false, false));
        level.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY(), player.getZ(), 32, 0.35, 0.1, 0.35, 0.22);
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 12, 0.5, 0.05, 0.5, 0.08);
        return true;
    }
}
