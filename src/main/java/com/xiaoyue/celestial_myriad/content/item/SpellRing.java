package com.xiaoyue.celestial_myriad.content.item;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpellRing extends CrystalCurio {

    @ConfigHolderEntry(category = "curios")
    public static DoubleConfigEntry damageRatio = DoubleConfigEntry.define("Spell Ring Damage Ratio", 0.3, 0, 10,
            "Extra spell damage for the matching series");

    @SubscribeTooltip(id = "spell_ring")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Increases tide spell damage by %s."),
            TooltipEntry.define("Increases astral spell damage by %s."),
            TooltipEntry.define("Increases firework spell damage by %s."),
            TooltipEntry.define("Increases lightning spell damage by %s."),
            TooltipEntry.define("Increases nature spell damage by %s."));

    private final TagKey<Item> seals;
    private final int index;

    public SpellRing(Properties props, String series, int index) {
        super(props);
        seals = ItemTags.create(CelestialMyriad.loc("seal/" + series));
        this.index = index;
    }

    public boolean matches(Item seal) {
        return seal.builtInRegistryHolder().is(seals);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(tooltips.get(index).withGray(TooltipEntry.per(damageRatio.get())));
    }
}
