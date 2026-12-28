package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class SpearOfDawnSpell extends CMSpell {

    @ConfigHolderEntry(category = "dawn_spear")
    public static DoubleConfigEntry blastRadius = DoubleConfigEntry.define("Blast Radius", 3, 0.5, 12,
            "Radius of the final explosion in blocks");

    @SubscribeTooltip(id = "spear_of_dawn")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Hurl a flaming spear that lodges in a target."),
            TooltipEntry.define("The spear could not launch."),
            TooltipEntry.define("The third hit triggers a blast that damages nearby mobs."),
            TooltipEntry.define("Magic damage per hit and blast [%s]"),
            TooltipEntry.define("Blast radius [%s] blocks"));

    public SpearOfDawnSpell() {
        super("spear_of_dawn", CMItems.DAWN_SPEAR_SEAL, new SpellStats(36, 24, 6, 1.5), 70, 32, tooltips);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(tooltips.get(2).withGray());
        appendProjectileStats(lines, stats, tooltips.get(3));
        lines.add(stat(tooltips.get(4), blastRadius.get(), 0xF1DB9F));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var spear = CMObjects.DAWN_SPEAR.get().create(level);
        if (spear == null || !spear.launch(level, player, stats)) return false;
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1, 0.85F);
        return true;
    }
}
