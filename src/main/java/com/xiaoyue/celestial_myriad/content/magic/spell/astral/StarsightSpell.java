package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;

public class StarsightSpell extends CMSpell {

    @ConfigHolderEntry(category = "star_sight")
    public static IntConfigEntry glow = IntConfigEntry.define("Glow Seconds", 8, 1, 120,
            "Glowing duration in seconds");

    @ConfigHolderEntry(category = "star_sight")
    public static IntConfigEntry sightCount = IntConfigEntry.define("Targets", 12, 1, 64,
            "Maximum targets revealed");

    @SubscribeTooltip(id = "starsight")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Apply %s to nearby mobs to reveal them through walls."),
            TooltipEntry.define("No mobs to reveal within %s blocks."));

    public StarsightSpell() {
        super("starsight", CMItems.STAR_SIGHT_SEAL, new SpellStats(12, 12, 0, 0), 40, 18, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.eff(MobEffects.GLOWING));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        int range = stats.range();
        var mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(range),
                mob -> SpellEffects.canTarget(player, mob) && mob.distanceToSqr(player) <= range * range);
        mobs.sort(Comparator.comparingDouble(player::distanceToSqr));
        int marked = 0;
        for (var mob : mobs) {
            if (!mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, glow.get() * 20, 0, false, false), player)) continue;
            level.sendParticles(ParticleTypes.END_ROD, mob.getX(), mob.getY(1) + 0.2, mob.getZ(), 5, 0.25, 0.12, 0.25, 0.02);
            if (++marked == sightCount.get()) break;
        }
        if (marked == 0) return false;
        level.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getEyeY(), player.getZ(), 24, 0.8, 0.4, 0.8, 0.8);
        return true;
    }
}
