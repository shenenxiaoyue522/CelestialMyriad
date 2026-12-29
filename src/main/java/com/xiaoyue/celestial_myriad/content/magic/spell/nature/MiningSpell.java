package com.xiaoyue.celestial_myriad.content.magic.spell.nature;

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

public class MiningSpell extends CMSpell {

    @SubscribeTooltip(id = "mining")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Fire a magic bolt that mines only the block it hits."),
            TooltipEntry.define("The mining bolt could not launch."));

    public MiningSpell() {
        super("mining", CMItems.MINING_SEAL, new SpellStats(10, 20, 0, 1.5), 10, 30, tooltips);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var projectile = CMObjects.MINING_BOLT.get().create(level);
        return projectile != null && projectile.launch(level, player, stats);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.speedTooltip, stats.speed() * 20, 0xF1DB9F));
        lines.add(LeylineDrillSpell.tooltips.get(stats.ignoreTier() ? 4 : 3).withGray());
    }
}
