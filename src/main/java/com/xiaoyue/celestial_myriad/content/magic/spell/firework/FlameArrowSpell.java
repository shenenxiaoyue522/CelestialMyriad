package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class FlameArrowSpell extends CMSpell {

    @SubscribeTooltip(id = "flame_arrow")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Fire a rocket that damages nearby mobs."),
            TooltipEntry.define("The rocket could not launch."));

    public FlameArrowSpell() {
        super("flame_arrow", CMItems.SKY_ROCKET_SEAL, new SpellStats(26, 16, 9, 0.88), 32, 24, tooltips);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var projectile = CMObjects.SKY_ROCKET.get().create(level);
        return projectile != null && projectile.launch(level, player, stats);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        appendProjectileStats(lines, stats, CMTooltips.maxDamageTooltip);
    }
}
