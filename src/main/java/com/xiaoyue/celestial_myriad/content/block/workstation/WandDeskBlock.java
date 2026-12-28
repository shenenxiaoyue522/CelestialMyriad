package com.xiaoyue.celestial_myriad.content.block.workstation;

import com.xiaoyue.celestial_myriad.content.menu.WandDeskMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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

public class WandDeskBlock extends HorizontalDirectionalBlock {

    private static final VoxelShape FRAME = makeFrame();
    private static final VoxelShape NORTH_SOUTH = Shapes.or(FRAME,
            Block.box(5, 5, 1, 11, 11, 1.5), Block.box(5, 5, 14.5, 11, 11, 15),
            Block.box(7, 4, 1, 9, 5, 1.5), Block.box(7, 4, 14.5, 9, 5, 15));
    private static final VoxelShape EAST_WEST = Shapes.or(FRAME,
            Block.box(1, 5, 5, 1.5, 11, 11), Block.box(14.5, 5, 5, 15, 11, 11),
            Block.box(1, 4, 7, 1.5, 5, 9), Block.box(14.5, 4, 7, 15, 5, 9));

    public WandDeskBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    private static VoxelShape makeFrame() {
        VoxelShape shape = Shapes.or(
                Block.box(0.5, 11, 1.5, 15.5, 15, 14.5),
                Block.box(1.5, 11, 0.5, 14.5, 15, 15.5),
                Block.box(1.5, 9, 1.5, 5, 11, 14.5),
                Block.box(11, 9, 1.5, 14.5, 11, 14.5),
                Block.box(5, 9, 1.5, 11, 11, 4),
                Block.box(5, 9, 12, 11, 11, 14.5));
        for (int x = 1; x <= 11; x += 10) {
            for (int z = 1; z <= 11; z += 10) {
                shape = Shapes.or(shape,
                        Block.box(x, 0, z, x + 4, 1, z + 4),
                        Block.box(x + 0.5, 1, z + 0.5, x + 3.5, 2, z + 3.5),
                        Block.box(x + 1, 2, z + 1, x + 3, 8, z + 3),
                        Block.box(x + 0.5, 8, z + 0.5, x + 3.5, 9, z + 3.5));
            }
        }
        return shape;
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
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FRAME;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                    new WandDeskMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                    Component.translatable("block.celestial_myriad.wand_desk")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
