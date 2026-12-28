package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class PowerExtension extends SpellExtension {

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry power = DoubleConfigEntry.define("Power Damage Ratio", 0.25, 0, 10,
            "Extra spell damage");

    public PowerExtension() {
        super("power", CMItems.POWER_SEAL, Items.BLAZE_POWDER, 0xE6757F, CMTooltips.powerTooltip);
    }

    @Override
    public boolean canApply(CMSpell spell) {
        return spell.baseStats().damage() > 0;
    }

    @Override
    public SpellStats apply(CMSpell spell, SpellStats stats) {
        return stats.withDamage((float) (stats.damage() * (1 + power.get())));
    }

    @Override
    public Component description() {
        return tooltip.get(TooltipEntry.per(power.get()));
    }
}
