package com.xiaoyue.celestial_myriad.content.magic.spell.tide;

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

import java.util.ArrayList;

public class WhirlpoolSpell extends CMSpell {

    @ConfigHolderEntry(category = "vortex")
    public static IntConfigEntry vortexSlow = IntConfigEntry.define("Slow Seconds", 3, 1, 120,
            "Slowness duration in seconds");

    @SubscribeTooltip(id = "whirlpool")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Pull mobs together and inflict %s."),
            TooltipEntry.define("No mobs to pull within %s blocks."));

    public WhirlpoolSpell() {
        super("whirlpool", CMItems.VORTEX_SEAL, new SpellStats(18, 7, 0, 1), 24, 10, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.eff(MobEffects.MOVEMENT_SLOWDOWN));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var mobs = SpellEffects.nearbyMobs(level, player, stats.range(), 0.35);
        if (mobs.isEmpty()) return false;

        var look = player.getLookAngle();
        var center = player.position().add(new Vec3(look.x, 0, look.z).normalize().scale(1.8));
        for (var mob : mobs) {
            var delta = center.subtract(mob.position());
            double speed = Math.min(1.45, delta.length() * 0.26) * stats.speed();
            SpellEffects.move(mob, delta.normalize().scale(speed).add(0, 0.12, 0));
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, vortexSlow.get() * 20, 1), player);
            level.sendParticles(ParticleTypes.SPLASH, mob.getX(), mob.getY(0.5), mob.getZ(), 10, 0.3, 0.4, 0.3, 0.1);
        }
        var points = new ArrayList<Vec3>(24);
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.PI / 6;
            double radius = 1.5 - i * 0.05;
            points.add(center.add(Math.cos(angle) * radius, 0.2 + i * 0.04, Math.sin(angle) * radius));
        }
        SpellEffects.sendPoints(level, ParticleTypes.FALLING_WATER, center, points);
        return true;
    }
}
