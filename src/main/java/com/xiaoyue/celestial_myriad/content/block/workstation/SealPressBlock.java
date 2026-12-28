package com.xiaoyue.celestial_myriad.content.block.workstation;

import com.xiaoyue.celestial_myriad.content.menu.SealPressMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SealPressBlock extends HorizontalDirectionalBlock {

    private static final VoxelShape BASE = Shapes.or(
            box(1, 0, 1, 15, 3, 15), box(2, 3, 2, 14, 6, 14),
            box(0.5, 6, 0.5, 15.5, 8, 15.5), box(4.5, 8, 4.5, 11.5, 9, 11.5),
            box(4.5, 11, 4.5, 11.5, 13, 11.5));
    private static final VoxelShape NORTH_SOUTH = Shapes.or(BASE,
            box(1, 8, 5, 4.5, 9, 11), box(11.5, 8, 5, 15, 9, 11),
            box(1.5, 9, 5.5, 4, 12, 10.5), box(12, 9, 5.5, 14.5, 12, 10.5),
            box(1, 12, 5, 4.5, 13, 11), box(11.5, 12, 5, 15, 13, 11),
            box(1, 13, 4, 15, 15, 12), box(5, 13, 3.875, 11, 15, 12.125));
    private static final VoxelShape EAST_WEST = Shapes.or(BASE,
            box(5, 8, 1, 11, 9, 4.5), box(5, 8, 11.5, 11, 9, 15),
            box(5.5, 9, 1.5, 10.5, 12, 4), box(5.5, 9, 12, 10.5, 12, 14.5),
            box(5, 12, 1, 11, 13, 4.5), box(5, 12, 11.5, 11, 13, 15),
            box(4, 13, 1, 12, 15, 15), box(3.875, 13, 5, 12.125, 15, 11));

    public SealPressBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                    new SealPressMenu(id, inventory, ContainerLevelAccess.create(level, pos)), getName()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
