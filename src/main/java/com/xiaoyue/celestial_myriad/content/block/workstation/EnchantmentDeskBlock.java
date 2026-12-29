package com.xiaoyue.celestial_myriad.content.block.workstation;

import com.xiaoyue.celestial_myriad.content.menu.EnchantmentDeskMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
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

public class EnchantmentDeskBlock extends HorizontalDirectionalBlock {

    private static final VoxelShape FRAME = makeFrame();
    private static final VoxelShape SOUTH = Shapes.or(FRAME,
            box(5, 4.5, 15.5, 11, 10.5, 16),
            box(3, 10.5, 7, 13, 12.5, 14), box(3, 12.5, 7, 13, 14, 10.5),
            box(0.5, 10.5, 3.75, 3.5, 13.5, 6.75), box(0, 13.5, 5, 2.5, 16, 5.5),
            box(13.25, 10.5, 5, 15.25, 14, 7), box(11.75, 10.5, 1.5, 13.75, 16, 3.5));
    private static final VoxelShape WEST = rotateClockwise(SOUTH);
    private static final VoxelShape NORTH = rotateClockwise(WEST);
    private static final VoxelShape EAST = rotateClockwise(NORTH);

    public EnchantmentDeskBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    private static VoxelShape makeFrame() {
        var shape = Shapes.or(box(0, 8.5, 0.5, 16, 10.5, 15.5), box(1, 7, 1, 15, 8.5, 15));
        for (int x = 1; x <= 12; x += 11) {
            for (int z = 1; z <= 12; z += 11) {
                shape = Shapes.or(shape, box(x, 0, z, x + 3, 2, z + 3),
                        box(x + 0.5, 2, z + 0.5, x + 2.5, 6, z + 2.5), box(x, 6, z, x + 3, 7, z + 3));
            }
        }
        return shape;
    }

    private static VoxelShape rotateClockwise(VoxelShape shape) {
        var result = Shapes.empty();
        for (var box : shape.toAabbs()) {
            result = Shapes.or(result, Shapes.box(1 - box.maxZ, box.minY, box.minX, 1 - box.minZ, box.maxY, box.maxX));
        }
        return result;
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
        return switch (state.getValue(FACING)) {
            case WEST -> WEST;
            case NORTH -> NORTH;
            case EAST -> EAST;
            default -> SOUTH;
        };
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        var facing = state.getValue(FACING);
        flame(level, pos, facing, 4.75, 16.5, 5.5);
        flame(level, pos, facing, 6.25, 14.5, 2);
    }

    private static void flame(Level level, BlockPos pos, Direction facing, double right, double height, double back) {
        double x = facing.getStepZ() * right - facing.getStepX() * back;
        double z = -facing.getStepX() * right - facing.getStepZ() * back;
        level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5 + x / 16, pos.getY() + height / 16,
                pos.getZ() + 0.5 + z / 16, 0, 0, 0);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) ->
                    new EnchantmentDeskMenu(id, inv, ContainerLevelAccess.create(level, pos)), getName()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
