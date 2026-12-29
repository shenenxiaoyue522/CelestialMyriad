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

public class TorchThrowSpell extends CMSpell {

    @SubscribeTooltip(id = "torch_throw")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Throw a conjured torch that sticks to floors and walls."),
            TooltipEntry.define("The torch could not launch."));

    public TorchThrowSpell() {
        super("torch_throw", CMItems.TORCH_THROW_SEAL, new SpellStats(8, 24, 0, 1.3), 10, 36, tooltips);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var projectile = CMObjects.THROWN_TORCH.get().create(level);
        return projectile != null && projectile.launch(level, player, stats);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.speedTooltip, stats.speed() * 20, 0xF1DB9F));
    }
}
