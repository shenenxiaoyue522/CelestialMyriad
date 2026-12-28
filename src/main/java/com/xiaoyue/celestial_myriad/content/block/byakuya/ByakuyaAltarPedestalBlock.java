package com.xiaoyue.celestial_myriad.content.block.byakuya;

import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ByakuyaAltarPedestalBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(3, 2, 3, 13, 3, 13),
            Block.box(4, 3, 4, 12, 4, 12),
            Block.box(5, 4, 5, 11, 9, 11),
            Block.box(4, 9, 4, 12, 10, 12),
            Block.box(3, 10, 3, 13, 11, 13),
            Block.box(2, 11, 2, 14, 12, 14),
            Block.box(2, 12, 2, 4, 13, 4),
            Block.box(2, 12, 12, 4, 13, 14),
            Block.box(12, 12, 2, 14, 13, 4),
            Block.box(12, 12, 12, 14, 13, 14));

    public ByakuyaAltarPedestalBlock(Properties props) {
        super(props);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ByakuyaAltarPedestalBlockEntity(CMBlocks.BE_PEDESTAL.get(), pos, state);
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
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof ByakuyaAltarPedestalBlockEntity be) {
            ItemStack held = player.getItemInHand(hand);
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
            if (level.getBlockEntity(pos) instanceof ByakuyaAltarPedestalBlockEntity be) {
                Block.popResource(level, pos, be.getItem());
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
