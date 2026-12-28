package com.xiaoyue.celestial_myriad.content.block.warp;

import com.xiaoyue.celestial_myriad.content.block.AltarBuilder;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class WarpStructure {

    private static final Map<BlockPos, BlockState> EAST_WEST = new LinkedHashMap<>();
    private static final Map<BlockPos, BlockState> NORTH_SOUTH = new LinkedHashMap<>();

    private static final Map<Block, Block> LEGACY = Map.of(
            CMBlocks.WARP_BRICKS.get(), Blocks.POLISHED_BLACKSTONE_BRICKS,
            CMBlocks.WARP_RUNE.get(), Blocks.CHISELED_POLISHED_BLACKSTONE,
            CMBlocks.WARP_LAMP.get(), Blocks.CRYING_OBSIDIAN);

    static {
        var bricks = CMBlocks.WARP_BRICKS.get().defaultBlockState();
        var chiseled = CMBlocks.WARP_RUNE.get().defaultBlockState();
        var lamp = CMBlocks.WARP_LAMP.get().defaultBlockState();
        var obsidian = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                int a = Math.abs(x), b = Math.abs(z);
                if (a == 2 && b == 2) continue;
                var pos = new BlockPos(x, -1, z);
                if (a == 1 && b == 1) EAST_WEST.put(pos, obsidian);
                else if (a + b == 0 || a + b == 2) EAST_WEST.put(pos, chiseled);
                else EAST_WEST.put(pos, bricks);
            }
        }

        for (int side : new int[]{-1, 1}) {
            var stair = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, side < 0 ? Direction.EAST : Direction.WEST);
            EAST_WEST.put(new BlockPos(side * 2, 0, 0), chiseled);
            EAST_WEST.put(new BlockPos(side * 3, 0, 0), stair.setValue(StairBlock.HALF, Half.TOP));
            EAST_WEST.put(new BlockPos(side * 3, 1, 0), bricks);
            EAST_WEST.put(new BlockPos(side * 3, 2, 0), lamp);
            EAST_WEST.put(new BlockPos(side * 3, 3, 0), bricks);
            EAST_WEST.put(new BlockPos(side * 3, 4, 0), stair);
            EAST_WEST.put(new BlockPos(side * 2, 4, 0), chiseled);
            EAST_WEST.put(new BlockPos(side * 2, 5, 0), stair);
            EAST_WEST.put(new BlockPos(side, 5, 0), bricks);
        }
        EAST_WEST.put(new BlockPos(0, 5, 0), lamp);
        var rotation = Rotation.CLOCKWISE_90;
        EAST_WEST.forEach((pos, state) -> NORTH_SOUTH.put(pos.rotate(rotation), state.rotate(rotation)));
    }

    public static void build(ServerLevel level, BlockPos core, Player player) {
        var eastWest = missing(level, core, EAST_WEST);
        var northSouth = missing(level, core, NORTH_SOUTH);
        // 优先补齐已有的环，首次搭建时让环面朝向玩家。
        boolean alongX = eastWest.size() == northSouth.size() ? player.getDirection().getAxis() == Direction.Axis.Z
                : eastWest.size() < northSouth.size();
        AltarBuilder.build(level, player, alongX ? eastWest : northSouth, CMBlocks.WARP_ALTAR.get().getName());
    }

    private static Map<BlockPos, BlockState> missing(Level level, BlockPos core, Map<BlockPos, BlockState> layout) {
        var plan = new LinkedHashMap<BlockPos, BlockState>();
        for (var entry : layout.entrySet()) {
            var pos = core.offset(entry.getKey());
            if (level.hasChunkAt(pos) && matches(level.getBlockState(pos), entry.getValue())) continue;
            plan.put(pos, entry.getValue());
        }
        return plan;
    }

    private static boolean matches(BlockState state, BlockState expected) {
        return state.getBlock() == LEGACY.get(expected.getBlock()) || AltarBuilder.matchesState(state, expected);
    }

    private static boolean matches(Level level, BlockPos core, Map<BlockPos, BlockState> layout) {
        for (var entry : layout.entrySet()) {
            var pos = core.offset(entry.getKey());
            if (!level.hasChunkAt(pos) || !matches(level.getBlockState(pos), entry.getValue())) return false;
        }
        return true;
    }

    @Nullable
    static Direction.Axis axis(Level level, BlockPos core) {
        if (matches(level, core, EAST_WEST)) return Direction.Axis.X;
        if (matches(level, core, NORTH_SOUTH)) return Direction.Axis.Z;
        return null;
    }

    public static boolean matches(Level level, BlockPos core) {
        return axis(level, core) != null;
    }
}
