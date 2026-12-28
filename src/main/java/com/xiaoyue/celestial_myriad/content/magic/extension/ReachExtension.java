package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.world.item.Items;

public class ReachExtension extends SpellExtension {

    public ReachExtension() {
        super("reach", CMItems.REACH_SEAL, Items.AMETHYST_SHARD, 0x9CDAF2, CMTooltips.reachTooltip);
    }

    @Override
    public boolean canApply(CMSpell spell) {
        return spell.baseStats().range() > 0;
    }

    @Override
    public SpellStats apply(CMSpell spell, SpellStats stats) {
        return stats.withReach(spell.rangeBonus());
    }
}
