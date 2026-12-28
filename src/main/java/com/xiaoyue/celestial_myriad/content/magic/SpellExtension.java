package com.xiaoyue.celestial_myriad.content.magic;

import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

public abstract class SpellExtension {

    private final String id;
    private final Supplier<? extends Item> seal;
    public final Item material;
    public final int color;
    public TooltipEntry tooltip;

    protected SpellExtension(String id, Supplier<? extends Item> seal, Item material, int color, TooltipEntry tooltip) {
        this.id = id;
        this.seal = seal;
        this.material = material;
        this.color = color;
        this.tooltip = tooltip;
    }

    public final String id() {
        return id;
    }

    public final Item seal() {
        return seal.get();
    }

    public Component description() {
        return tooltip.get();
    }

    public void appendTooltip(List<Component> lines) {
        lines.add(description().copy().withStyle(s -> s.withColor(color)));
        lines.add(CMTooltips.materialTooltip.withGray(material.getDescription().copy().withStyle(ChatFormatting.GOLD)));
    }

    public boolean canApply(CMSpell spell) {
        return true;
    }

    public SpellStats apply(CMSpell spell, SpellStats stats) {
        return stats;
    }
}
