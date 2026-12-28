package com.xiaoyue.celestial_myriad.content.item;

import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMSpellExtensions;
import com.xiaoyue.celestial_myriad.register.CMSpells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpellSeal extends Item {

    public SpellSeal(Properties props) {
        super(props);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.is(CMItems.BLANK_SEAL.get())) {
            tooltip.add(CMTooltips.blankPressTooltip.withColor(ChatFormatting.AQUA));
            return;
        }
        var spell = CMSpells.fromSeal(stack);
        if (spell != null) {
            spell.appendTooltip(tooltip, spell.baseStats());
            return;
        }
        var extension = CMSpellExtensions.fromSeal(stack);
        if (extension != null) {
            extension.appendTooltip(tooltip);
        }
    }
}
