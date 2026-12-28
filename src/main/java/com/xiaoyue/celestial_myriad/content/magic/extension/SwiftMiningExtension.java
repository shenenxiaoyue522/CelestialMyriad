package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class SwiftMiningExtension extends SpellExtension {

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry haste = DoubleConfigEntry.define("Mining Speed", 8, 1, 100,
            "Mining speed with Swift Mining");

    public SwiftMiningExtension() {
        super("swift_mining", CMItems.HASTE_SEAL, Items.SUGAR, 0xF6D275, CMTooltips.hasteTooltip);
    }

    public float speed() {
        return haste.floatValue();
    }

    @Override
    public Component description() {
        return tooltip.get(TooltipEntry.num(speed()));
    }
}
