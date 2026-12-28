package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class MomentumExtension extends SpellExtension {

    @ConfigHolderEntry(category = "extensions")
    public static IntConfigEntry force = IntConfigEntry.define("Force Percent", 35, 0, 200,
            "Extra projectile and movement speed with Momentum in percent");

    public MomentumExtension() {
        super("momentum", CMItems.FORCE_SEAL, Items.COPPER_INGOT, 0xF4A169, CMTooltips.forceTooltip);
    }

    @Override
    public boolean canApply(CMSpell spell) {
        return spell.baseStats().speed() > 0;
    }

    @Override
    public SpellStats apply(CMSpell spell, SpellStats stats) {
        return stats.withSpeed(stats.speed() * (1 + force.get() / 100.0));
    }

    @Override
    public Component description() {
        return tooltip.get(force.get() + "%");
    }
}
