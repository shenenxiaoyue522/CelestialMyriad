package com.xiaoyue.celestial_myriad.content.item;

import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarCoreBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarStructure;
import com.xiaoyue.celestial_myriad.content.block.leyline.LeylineAltarBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.leyline.LeylineStructure;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonAltarBlock;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonStructure;
import com.xiaoyue.celestial_myriad.content.block.warp.WarpAltarBlock;
import com.xiaoyue.celestial_myriad.content.block.warp.WarpStructure;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AltarWand extends Item {

    public AltarWand(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        var player = ctx.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        var level = ctx.getLevel();
        var pos = ctx.getClickedPos();
        var be = level.getBlockEntity(pos);
        if (be instanceof ByakuyaAltarCoreBlockEntity core) {
            if (level instanceof ServerLevel server) {
                if (core.isCrafting()) player.displayClientMessage(CMTooltips.altarBusyTooltip.get(), true);
                else ByakuyaAltarStructure.build(server, pos, player);
            }
        } else if (be instanceof LeylineAltarBlockEntity) {
            if (level instanceof ServerLevel server) LeylineStructure.build(server, pos, player);
        } else if (level.getBlockState(pos).getBlock() instanceof WarpAltarBlock) {
            if (level instanceof ServerLevel server) WarpStructure.build(server, pos, player);
        } else if (level.getBlockState(pos).getBlock() instanceof MoonAltarBlock) {
            if (level instanceof ServerLevel server) MoonStructure.build(server, pos, player);
        } else return InteractionResult.PASS;
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(CMTooltips.altarBuildTooltip.withGray());
    }
}
