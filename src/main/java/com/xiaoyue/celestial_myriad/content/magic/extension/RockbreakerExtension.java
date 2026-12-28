package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.TierSortingRegistry;

public class RockbreakerExtension extends SpellExtension {

    public RockbreakerExtension() {
        super("rockbreaker", CMItems.HARVEST_SEAL, Items.DIAMOND, 0x56E4D9, CMTooltips.harvestTooltip);
    }

    @Override
    public SpellStats apply(CMSpell spell, SpellStats stats) {
        return stats.withHarvest();
    }

    public boolean canHarvest(BlockState state) {
        return TierSortingRegistry.isCorrectTierForDrops(Tiers.DIAMOND, state);
    }
}
