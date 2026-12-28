package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class OverchargeExtension extends SpellExtension {

    @ConfigHolderEntry(category = "extensions")
    public static IntConfigEntry mana = IntConfigEntry.define("Overcharge Mana Percent", 50, 0, 1000,
            "Extra mana cost in percent");

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry damage = DoubleConfigEntry.define("Overcharge Damage Ratio", 0.5, 0, 10,
            "Extra spell damage");

    public OverchargeExtension() {
        super("overcharge", CMItems.OVERCHARGE_SEAL, Items.LAPIS_LAZULI, 0xCA91FF, CMTooltips.overchargeTooltip);
    }

    @Override
    public boolean canApply(CMSpell spell) {
        return spell.baseStats().damage() > 0;
    }

    @Override
    public SpellStats apply(CMSpell spell, SpellStats stats) {
        return stats.scaleMana(100 + mana.get()).withDamage((float) (stats.damage() * (1 + damage.get())));
    }

    @Override
    public Component description() {
        return tooltip.get(TooltipEntry.per(mana.get() / 100.0), TooltipEntry.per(damage.get()));
    }
}
