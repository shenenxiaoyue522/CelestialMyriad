package com.xiaoyue.celestial_myriad.content.block.byakuya;

import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ByakuyaAltarCoreBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 2, 16),
            Block.box(1, 2, 1, 15, 3, 15),
            Block.box(2, 3, 2, 14, 6, 14),
            Block.box(4, 6, 4, 12, 7, 12),
            Block.box(5, 7, 5, 11, 15.5, 11),
            corners(4, 2, 8), corners(3, 8, 10), corners(2, 10, 13),
            wings(0, 4), wings(0, 10), wings(14, 4), wings(14, 10));

    private static VoxelShape corners(int width, int bottom, int top) {
        int far = 16 - width;
        return Shapes.or(
                Block.box(0, bottom, 0, width, top, width),
                Block.box(far, bottom, 0, 16, top, width),
                Block.box(0, bottom, far, width, top, 16),
                Block.box(far, bottom, far, 16, top, 16));
    }

    private static VoxelShape wings(int x, int z) {
        return Shapes.or(Block.box(x, 5, z, x + 2, 7, z + 2), Block.box(z, 5, x, z + 2, 7, x + 2));
    }

    public ByakuyaAltarCoreBlock(Properties props) {
        super(props);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ByakuyaAltarCoreBlockEntity(CMBlocks.BE_CORE.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, CMBlocks.BE_CORE.get(), ByakuyaAltarCoreBlockEntity::tick);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> lines, TooltipFlag flag) {
        lines.add(CMTooltips.altarBuildTooltip.withGray());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(CMItems.ALTAR_WAND.get())) return InteractionResult.PASS;
        if (held.is(CMItems.WAND.get())) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (level.getBlockEntity(pos) instanceof ByakuyaAltarCoreBlockEntity be) {
                if (!player.isShiftKeyDown()) be.tryCraft(player);
            }
            return InteractionResult.CONSUME;
        }
        if (level.getBlockEntity(pos) instanceof ByakuyaAltarCoreBlockEntity be) {
            if (be.isCrafting()) return InteractionResult.sidedSuccess(level.isClientSide());
            if (held.isEmpty()) {
                if (!level.isClientSide() && !be.getItem().isEmpty()) {
                    player.setItemInHand(hand, be.getItem().copy());
                    be.setItem(ItemStack.EMPTY);
                }
                return InteractionResult.SUCCESS;
            } else if (be.getItem().isEmpty()) {
                if (!level.isClientSide()) {
                    be.setItem(held.split(1));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof ByakuyaAltarCoreBlockEntity be) {
                if (!level.isClientSide()) be.dropContents(level);
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
