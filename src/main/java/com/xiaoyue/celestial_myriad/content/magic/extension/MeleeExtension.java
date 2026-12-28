package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public class MeleeExtension extends SpellExtension {

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry edgeDamage = DoubleConfigEntry.define("Honed Edge Damage", 6, 1, 1000,
            "Total melee damage with Honed Edge");

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry edgeSpeed = DoubleConfigEntry.define("Honed Edge Speed", 1.6, 0.1, 20,
            "Attacks per second with Honed Edge");

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry greaterEdgeDamage = DoubleConfigEntry.define("Warbreaker Damage", 8, 1, 1000,
            "Total melee damage with Warbreaker");

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry greaterEdgeSpeed = DoubleConfigEntry.define("Warbreaker Speed", 1.8, 0.1, 20,
            "Attacks per second with Warbreaker");

    @ConfigHolderEntry(category = "extensions")
    public static DoubleConfigEntry spellRatio = DoubleConfigEntry.define("Spell Damage Ratio", 0.5, 0, 10,
            "Fraction of bonus melee damage added to spells");

    public final DoubleConfigEntry damage;
    public final DoubleConfigEntry speed;

    public MeleeExtension(String id, Supplier<? extends Item> seal, Item material, int color, TooltipEntry tooltip, DoubleConfigEntry damage, DoubleConfigEntry speed) {
        super(id, seal, material, color, tooltip);
        this.damage = damage;
        this.speed = speed;
    }

    public double attackDamageBonus() {
        return damage.get() - 1;
    }

    public float spellDamageBonus() {
        return (float) (attackDamageBonus() * spellRatio.get());
    }

    @Override
    public Component description() {
        var format = ItemStack.ATTRIBUTE_MODIFIER_FORMAT;
        return tooltip.get(format.format(damage.get()), format.format(speed.get()), format.format(spellDamageBonus()));
    }
}
