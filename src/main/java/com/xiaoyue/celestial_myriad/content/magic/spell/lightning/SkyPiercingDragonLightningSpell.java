package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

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
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class SkyPiercingDragonLightningSpell extends CMSpell {

    @ConfigHolderEntry(category = "skybreaker")
    public static IntConfigEntry charge = IntConfigEntry.define("Charge Ticks", 20, 1, 200, "Ticks to fully charge the spear");

    @SubscribeTooltip(id = "sky_piercing_dragon_lightning")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Hold use for %ss, then release to throw a crimson spear."),
            TooltipEntry.define("The lightning spear could not launch."),
            TooltipEntry.define("Lightning strikes nearby mobs for %s damage on impact."));

    public SkyPiercingDragonLightningSpell() {
        super("sky_piercing_dragon_lightning", CMItems.SKYBREAKER_SEAL, new SpellStats(36, 55, 16, 2.5), 50, 64, tooltips);
    }

    @Override
    public int chargeTicks() {
        return charge.get();
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.num(chargeTicks() / 20.0));
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        appendProjectileStats(lines, stats, CMTooltips.damageTooltip);
        lines.add(tooltips.get(2).withGray(TooltipEntry.num(stats.damage() / 2)));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var spear = CMObjects.SKYBREAKER.get().create(level);
        if (spear == null || !spear.launch(level, player, stats)) return false;
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.4F, 0.7F);
        return true;
    }
}
