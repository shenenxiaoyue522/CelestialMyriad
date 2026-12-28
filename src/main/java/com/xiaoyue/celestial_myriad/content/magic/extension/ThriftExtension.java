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

public class ThriftExtension extends SpellExtension {

    @ConfigHolderEntry(category = "extensions")
    public static IntConfigEntry thrift = IntConfigEntry.define("Thrift Percent", 25, 0, 99,
            "Mana discount in percent, final cost rounded up");

    public ThriftExtension() {
        super("thrift", CMItems.THRIFT_SEAL, Items.RABBIT_FOOT, 0xB4E287, CMTooltips.thriftTooltip);
    }

    @Override
    public SpellStats apply(CMSpell spell, SpellStats stats) {
        return stats.scaleMana(100 - thrift.get());
    }

    @Override
    public Component description() {
        return tooltip.get(thrift.get() + "%");
    }
}
