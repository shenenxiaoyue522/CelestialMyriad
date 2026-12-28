package com.xiaoyue.celestial_myriad.content.block.byakuya;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ByakuyaStarLampBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3, 0, 3, 13, 12, 13),
            Block.box(4, 12, 4, 12, 14, 12),
            Block.box(6, 14, 6, 10, 16, 10));

    public ByakuyaStarLampBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }
}
