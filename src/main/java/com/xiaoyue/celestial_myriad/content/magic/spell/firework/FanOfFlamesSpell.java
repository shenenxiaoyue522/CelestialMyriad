package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.content.network.SpawnParticlePayload;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FanOfFlamesSpell extends CMSpell {

    @ConfigHolderEntry(category = "flare")
    public static IntConfigEntry fireTime = IntConfigEntry.define("Burn Seconds", 3, 1, 120,
            "Time targets stay on fire in seconds");

    @SubscribeTooltip(id = "fan_of_flames")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Knock back and ignite mobs in a fan."),
            TooltipEntry.define("No mobs in the arc within %s blocks."));

    public FanOfFlamesSpell() {
        super("fan_of_flames", CMItems.FLARE_SEAL, new SpellStats(20, 5, 5, 1), 22, 7, tooltips);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var mobs = SpellEffects.nearbyMobs(level, player, stats.range(), 0.6);
        if (mobs.isEmpty()) return false;

        var source = CCDamageTypes.magic(player);
        for (var mob : mobs) {
            if (!mob.hurt(source, stats.damage())) continue;
            mob.setSecondsOnFire(fireTime.get());
            var away = mob.position().subtract(player.position()).normalize();
            SpellEffects.move(mob, away.scale(0.65 * stats.speed()).add(0, 0.24, 0));
            level.sendParticles(ParticleTypes.FIREWORK, mob.getX(), mob.getY(0.5), mob.getZ(), 12, 0.18, 0.25, 0.18, 0.12);
        }
        var from = player.getEyePosition().add(0, -0.2, 0);
        var look = player.getLookAngle();
        var velocities = new ArrayList<Vec3>(9);
        for (int i = -4; i <= 4; i++) {
            velocities.add(look.yRot(i * 0.21F).scale(0.4));
        }
        new SpawnParticlePayload(ParticleTypes.FLAME, Collections.nCopies(velocities.size(), from), velocities).toNear(level, from);
        return true;
    }
}
