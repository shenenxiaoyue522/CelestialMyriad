package com.xiaoyue.celestial_myriad.content.block.warp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class WarpAltarBlockEntity extends BlockEntity {

    private long lastCheck = Long.MIN_VALUE;
    private Direction.Axis eyeAxis;

    public WarpAltarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Nullable
    public Direction.Axis getEyeAxis() {
        if (level == null) return null;
        long tick = level.getGameTime();
        if (lastCheck != tick) {
            eyeAxis = WarpStructure.axis(level, worldPosition);
            lastCheck = tick;
        }
        return eyeAxis;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1, 0, 1).expandTowards(0, 3, 0);
    }
}
