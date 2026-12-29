package com.xiaoyue.celestial_myriad.content.magic.spell.nature;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;

public class WeedingSpell extends CMSpell {

    @SubscribeTooltip(id = "weeding")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Clear nearby flowers, grass and ferns without harming crops."),
            TooltipEntry.define("No flowers or grass to clear within %s blocks."));

    public WeedingSpell() {
        super("weeding", CMItems.WEEDING_SEAL, new SpellStats(12, 5, 0, 0), 20, 8, tooltips);
    }

    private static boolean canClear(BlockState state) {
        if (state.is(BlockTags.CROPS) || state.is(BlockTags.SAPLINGS) || state.hasBlockEntity()) return false;
        if (state.getBlock() instanceof DoublePlantBlock && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) return false;
        return state.is(BlockTags.SMALL_FLOWERS) || state.is(BlockTags.TALL_FLOWERS) || state.is(Blocks.PINK_PETALS)
                || state.is(Blocks.SPORE_BLOSSOM) || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN) || state.is(Blocks.DEAD_BUSH);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        if (!player.mayBuild() || player.isSpectator()) return false;
        var center = player.blockPosition();
        int r = stats.range();
        boolean cleared = false;
        for (var pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (pos.distSqr(center) > r * r || !level.isInWorldBounds(pos) || !level.hasChunkAt(pos)) continue;
            var state = level.getBlockState(pos);
            if (state.isAir() || !canClear(state) || !level.mayInteract(player, pos)
                    || state.getDestroySpeed(level, pos) < 0 || !state.canEntityDestroy(level, pos, player)) continue;
            var target = pos.immutable();
            var event = new BlockEvent.BreakEvent(level, target, state, player);
            if (MinecraftForge.EVENT_BUS.post(event) || level.getBlockState(target) != state) continue;
            if (level.destroyBlock(target, !player.isCreative(), player)) cleared = true;
        }
        if (cleared) level.playSound(null, center, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8F, 1.3F);
        return cleared;
    }
}
