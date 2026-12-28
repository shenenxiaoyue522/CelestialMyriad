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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;

public class HealingRainSpell extends CMSpell {

    @ConfigHolderEntry(category = "rain")
    public static IntConfigEntry healingPercent = IntConfigEntry.define("Healing Percent", 15, 1, 100,
            "Percentage of each target's missing health restored");

    @SubscribeTooltip(id = "healing_rain")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Extinguish yourself and nearby allies and restore %s of each target's missing health."),
            TooltipEntry.define("No one nearby needs healing or extinguishing."));

    public HealingRainSpell() {
        super("healing_rain", CMItems.RAIN_SEAL, new SpellStats(26, 5, 0, 0), 80, 8, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(healingPercent.get() + "%");
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        int range = stats.range();
        boolean healed = restore(level, player);
        for (var ally : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range))) {
            if (ally == player || !ally.isAlive() || ally.isSpectator()) continue;
            boolean pet = ally instanceof TamableAnimal animal && player.getUUID().equals(animal.getOwnerUUID());
            if (!pet && !ally.isAlliedTo(player)) continue;
            if (ally.distanceToSqr(player) > range * range || !SpellEffects.visible(level, player, ally)) continue;
            if (restore(level, ally)) healed = true;
        }
        return healed;
    }

    private boolean restore(ServerLevel level, LivingEntity target) {
        float missing = target.getMaxHealth() - target.getHealth();
        if (!target.isOnFire() && missing <= 0) return false;
        target.clearFire();
        if (missing > 0) target.heal(missing * healingPercent.get() / 100);
        level.sendParticles(ParticleTypes.FALLING_WATER, target.getX(), target.getY(1) + 0.6, target.getZ(),
                22, 0.45, 0.15, 0.45, 0);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY(0.5), target.getZ(),
                7, 0.3, 0.4, 0.3, 0);
        return true;
    }
}
