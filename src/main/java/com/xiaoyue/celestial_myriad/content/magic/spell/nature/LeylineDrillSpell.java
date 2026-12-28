package com.xiaoyue.celestial_myriad.content.magic.spell.nature;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class LeylineDrillSpell extends CMSpell {

    @ConfigHolderEntry(category = "leyline_drill")
    public static IntConfigEntry radius = IntConfigEntry.define("Mining Radius", 1, 1, 3, "Mining radius around the hit block");

    @ConfigHolderEntry(category = "leyline_drill")
    public static IntConfigEntry radiusBonus = IntConfigEntry.define("Radius Bonus", 1, 0, 2, "Extra mining radius with Reach");

    @SubscribeTooltip(id = "leyline_drill")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Fire a bolt that excavates a cube around the block it hits."),
            TooltipEntry.define("The drill bolt could not launch."),
            TooltipEntry.define("Mining area %s"),
            TooltipEntry.define("Iron tier. Rockbreaker removes the mining tier limit."),
            TooltipEntry.define("Ignores mining tier requirements."),
            TooltipEntry.define("Reach expands the mining area to %s."));

    public LeylineDrillSpell() {
        super("leyline_drill", CMItems.LEYLINE_DRILL_SEAL, new SpellStats(30, 20, 0, 1.25), 40, 30, tooltips);
    }

    static int miningRadius(boolean extended) {
        return radius.get() + (extended ? radiusBonus.get() : 0);
    }

    private static Component area(boolean extended) {
        int size = miningRadius(extended) * 2 + 1;
        return Component.literal(size + "×" + size + "×" + size).withStyle(ChatFormatting.GREEN);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var projectile = CMObjects.LEYLINE_DRILL.get().create(level);
        return projectile != null && projectile.launch(level, player, stats);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.speedTooltip, stats.speed() * 20, 0xF1DB9F));
        lines.add(tooltips.get(2).withGray(area(stats.extended())));
        if (!stats.extended() && radiusBonus.get() > 0) lines.add(tooltips.get(5).withGray(area(true)));
        lines.add(tooltips.get(stats.ignoreTier() ? 4 : 3).withGray());
    }
}
