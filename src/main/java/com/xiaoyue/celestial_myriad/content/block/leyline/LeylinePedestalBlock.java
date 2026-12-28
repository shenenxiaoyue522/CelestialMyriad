package com.xiaoyue.celestial_myriad.content.block.leyline;

import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarPedestalBlock;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarPedestalBlockEntity;
import com.xiaoyue.celestial_myriad.content.recipe.LeylineRecipe;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LeylinePedestalBlock extends ByakuyaAltarPedestalBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            box(1, 0, 3, 15, 2, 13), box(3, 0, 1, 13, 2, 15),
            box(3, 2, 3, 13, 7, 13), box(2, 7, 2, 14, 9, 14),
            box(5, 2, 0, 11, 7, 16), box(0, 2, 5, 16, 7, 11),
            box(6, 7, 0, 10, 11, 2), box(6, 7, 14, 10, 11, 16),
            box(0, 7, 6, 2, 11, 10), box(14, 7, 6, 16, 11, 10),
            box(7, 11, 0, 9, 12, 2), box(7, 11, 14, 9, 12, 16),
            box(0, 11, 7, 2, 12, 9), box(14, 11, 7, 16, 12, 9));

    public LeylinePedestalBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && LeylineRecipe.find(stack.getItem()) == null) {
            if (!level.isClientSide()) player.displayClientMessage(CMTooltips.leylineSampleTooltip.get(), true);
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ByakuyaAltarPedestalBlockEntity(CMBlocks.BE_LEYLINE_PEDESTAL.get(), pos, state);
    }
}
