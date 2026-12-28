package com.xiaoyue.celestial_myriad.content.item;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EnderFillWand extends Item {

    private static final int LIMIT = 4096;

    @SubscribeTooltip(id = "ender_fill_wand")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Hold blocks in your off hand and right-click two faces to select opposite corners."),
            TooltipEntry.define("Fills empty spaces with blocks from your off hand."),
            TooltipEntry.define("Sneak and right-click a block to clear the selection."));

    public EnderFillWand(Properties props) {
        super(props);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(tooltips.get(0).withColor(ChatFormatting.AQUA));
        lines.add(tooltips.get(1).withGray());
        lines.add(tooltips.get(2).withGray());
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        var player = ctx.getPlayer();
        if (player == null || ctx.getHand() != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (ctx.getLevel() instanceof ServerLevel level && player.mayBuild()) {
            player.displayClientMessage(select(level, player, stack, ctx), true);
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide());
    }

    public static boolean isMaterial(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && !(item instanceof BedItem) && !(item instanceof DoubleHighBlockItem)
                && !(item instanceof SolidBucketItem) && !(item instanceof PlaceOnWaterBlockItem) && !item.isEdible()
                && !item.getBlock().defaultBlockState().hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF);
    }

    @Nullable
    public static CompoundTag selection(Level level, ItemStack stack) {
        var tag = stack.getTagElement("Fill");
        return tag != null && level.dimension().location().toString().equals(tag.getString("Dimension")) ? tag : null;
    }

    private Component select(ServerLevel level, Player player, ItemStack stack, UseOnContext ctx) {
        if (player.isShiftKeyDown()) {
            stack.removeTagKey("Fill");
            return CMTooltips.fillCancelTooltip.get();
        }
        if (!isMaterial(player.getOffhandItem())) {
            return CMTooltips.fillBlockTooltip.get();
        }
        var pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        var tag = selection(level, stack);
        if (tag == null) {
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.hasChunkAt(pos)) {
                return CMTooltips.fillBoundsTooltip.get();
            }
            tag = new CompoundTag();
            tag.putString("Dimension", level.dimension().location().toString());
            tag.putLong("Start", pos.asLong());
            tag.putInt("Face", ctx.getClickedFace().get3DDataValue());
            stack.addTagElement("Fill", tag);
            return CMTooltips.fillStartTooltip.get(pos.toShortString());
        }
        return fill(level, player, stack, tag, tag.contains("End") ? BlockPos.of(tag.getLong("End")) : pos);
    }

    @Nullable
    public static Component checkArea(Level level, BlockPos start, BlockPos end) {
        var box = BoundingBox.fromCorners(start, end);
        if ((long) box.getXSpan() * box.getYSpan() * box.getZSpan() > LIMIT) {
            return CMTooltips.fillLimitTooltip.get(LIMIT);
        }
        if (!level.isInWorldBounds(start) || !level.isInWorldBounds(end) || !level.getWorldBorder().isWithinBounds(start)
                || !level.getWorldBorder().isWithinBounds(end) || !level.hasChunksAt(box.minX(), box.minZ(), box.maxX(), box.maxZ())) {
            return CMTooltips.fillBoundsTooltip.get();
        }
        return null;
    }

    public static boolean canFill(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.isAir() && state.getFluidState().isEmpty();
    }

    private Component fill(ServerLevel level, Player player, ItemStack stack, CompoundTag tag, BlockPos end) {
        var start = BlockPos.of(tag.getLong("Start"));
        var error = checkArea(level, start, end);
        if (error != null) return error;
        var face = Direction.from3DDataValue(tag.getInt("Face"));
        var blocks = player.getOffhandItem();
        int resume = tag.getInt("Next");
        int index = 0, placed = 0;
        for (var target : BlockPos.betweenClosed(start, end)) {
            if (index++ < resume || !canFill(level, target)) continue;
            if (!level.mayInteract(player, target)) continue;
            if (blocks.isEmpty() || player.getOffhandItem() != blocks) {
                tag.putLong("End", end.asLong());
                tag.putInt("Next", index - 1);
                return CMTooltips.fillRefillTooltip.get(placed);
            }
            var hit = new BlockHitResult(target.getCenter(), face, target.immutable(), false);
            var place = new UseOnContext(player, InteractionHand.OFF_HAND, hit);
            if (blocks.useOn(place).consumesAction()) placed++;
        }
        stack.removeTagKey("Fill");
        return CMTooltips.fillDoneTooltip.get(placed);
    }
}
