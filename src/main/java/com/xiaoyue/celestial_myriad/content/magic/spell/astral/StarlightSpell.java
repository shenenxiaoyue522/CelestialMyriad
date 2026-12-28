package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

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

public class StarlightSpell extends CMSpell {

    @SubscribeTooltip(id = "starlight")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Fire a magic bolt at a single target."),
            TooltipEntry.define("The starlight bolt could not launch."));

    public StarlightSpell() {
        super("starlight", CMItems.STAR_BOLT_SEAL, new SpellStats(14, 20, 6, 1.35), 14, 30, tooltips);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var projectile = CMObjects.STAR_BOLT.get().create(level);
        return projectile != null && projectile.launch(level, player, stats);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        appendProjectileStats(lines, stats, CMTooltips.damageTooltip);
    }
}
