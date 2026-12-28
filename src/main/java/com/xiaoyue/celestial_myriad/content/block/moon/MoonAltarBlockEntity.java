package com.xiaoyue.celestial_myriad.content.block.moon;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class MoonAltarBlockEntity extends BlockEntity {

    private long lastCheck = Long.MIN_VALUE;
    private boolean complete;

    public MoonAltarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isComplete() {
        if (level == null) return false;
        long tick = level.getGameTime();
        if (lastCheck != tick) {
            complete = MoonStructure.matches(level, worldPosition);
            lastCheck = tick;
        }
        return complete;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(3, 0, 3).expandTowards(0, -1, 0).expandTowards(0, 4, 0);
    }
}
