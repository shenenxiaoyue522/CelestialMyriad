package com.xiaoyue.celestial_myriad.content.magic.spell.tide;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class WaterFormSpell extends CMSpell {

    @SubscribeTooltip(id = "water_form")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Summon a copy of yourself for %ss with your current attributes."),
            TooltipEntry.define("There is no room for your water clone."),
            TooltipEntry.define("It swings a wand up close and fires water jets at range."));

    public WaterFormSpell() {
        super("water_form", CMItems.WATER_FORM_SEAL, new SpellStats(35, 16, 4, 0), 300, 24, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(WaterClone.duration.get());
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(tooltips.get(2).withGray());
        lines.add(WaterClone.limitTooltip.withGray(WaterClone.maxDistance.get()));
        lines.add(stat(WaterClone.tooltip, stats.damage(), 0xF29292));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        return WaterClone.summon(level, player, stats);
    }
}
