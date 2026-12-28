package com.xiaoyue.celestial_myriad.content.block.leyline;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LeylineLampBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(3, 2, 3, 13, 3, 13),
            Block.box(5, 3, 5, 11, 13, 11),
            Block.box(6, 13, 6, 10, 15, 10),
            Block.box(7, 15, 7, 9, 16, 9),
            Block.box(2, 3, 5, 5, 8, 8),
            Block.box(5, 3, 11, 8, 8, 14),
            Block.box(11, 3, 8, 14, 8, 11),
            Block.box(8, 3, 2, 11, 8, 5),
            Block.box(3, 8, 6, 4, 10, 7),
            Block.box(6, 8, 12, 7, 10, 13),
            Block.box(12, 8, 9, 13, 10, 10),
            Block.box(9, 8, 3, 10, 10, 4));

    public LeylineLampBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }
}
