package com.xiaoyue.celestial_myriad.content.magic.extension;

import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.common.ToolAction;

import java.util.function.Supplier;

public class ToolActionExtension extends SpellExtension {

    public final ToolAction action;
    private final SoundEvent sound;

    public ToolActionExtension(String id, Supplier<? extends Item> seal, Item material, int color, TooltipEntry tooltip,
                                 ToolAction action, SoundEvent sound) {
        super(id, seal, material, color, tooltip);
        this.action = action;
        this.sound = sound;
    }

    public boolean useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        var pos = ctx.getClickedPos();
        var result = level.getBlockState(pos).getToolModifiedState(ctx, action, level.isClientSide());
        if (result == null) return false;
        level.playSound(ctx.getPlayer(), pos, sound, SoundSource.BLOCKS, 1, 1);
        if (!level.isClientSide()) HoeItem.changeIntoState(result).accept(ctx);
        return true;
    }
}
