package com.xiaoyue.celestial_myriad.content.block.leyline;

import com.xiaoyue.celestial_myriad.content.block.AltarBuilder;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.Map;

public class LeylineStructure {

    private static final Map<BlockPos, Block> BLOCKS = new LinkedHashMap<>();

    private static final Map<Block, Block> LEGACY = Map.of(
            CMBlocks.LEYLINE_BRICKS.get(), Blocks.STONE_BRICKS,
            CMBlocks.LEYLINE_TILE.get(), Blocks.CUT_SANDSTONE,
            CMBlocks.LEYLINE_PILLAR.get(), Blocks.MOSSY_COBBLESTONE_WALL,
            CMBlocks.LEYLINE_LAMP.get(), Blocks.LANTERN);

    static {
        BLOCKS.put(BlockPos.ZERO.below(), Blocks.BARREL);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                int a = Math.abs(x), b = Math.abs(z);
                if (a + b > 4 || a + b == 0) continue;
                var pos = new BlockPos(x, -1, z);
                if (a == 2 && b == 2) {
                    BLOCKS.put(pos, CMBlocks.LEYLINE_BRICKS.get());
                    BLOCKS.put(pos.above(), Blocks.CHISELED_STONE_BRICKS);
                    BLOCKS.put(pos.above(2), CMBlocks.LEYLINE_PILLAR.get());
                    BLOCKS.put(pos.above(3), CMBlocks.LEYLINE_LAMP.get());
                } else if (a + b == 2 && a != b) {
                    BLOCKS.put(pos, Blocks.CHISELED_STONE_BRICKS);
                } else if (a + b == 1) {
                    BLOCKS.put(pos, CMBlocks.LEYLINE_TILE.get());
                } else {
                    BLOCKS.put(pos, Math.max(a, b) == 3 ? CMBlocks.LEYLINE_BRICKS.get() : Blocks.MOSS_BLOCK);
                }
            }
        }
    }

    public static void build(ServerLevel level, BlockPos core, Player player) {
        var plan = new LinkedHashMap<BlockPos, BlockState>();
        for (var entry : BLOCKS.entrySet()) {
            var pos = core.offset(entry.getKey());
            if (level.hasChunkAt(pos) && matches(level.getBlockState(pos), entry.getValue())) continue;
            plan.put(pos, entry.getValue().defaultBlockState());
        }
        AltarBuilder.build(level, player, plan, CMBlocks.LEYLINE_ALTAR.get().getName());
    }

    private static boolean matches(BlockState state, Block expected) {
        return state.is(expected) || state.getBlock() == LEGACY.get(expected);
    }

    public static boolean matches(Level level, BlockPos core) {
        for (var entry : BLOCKS.entrySet()) {
            var pos = core.offset(entry.getKey());
            if (!level.hasChunkAt(pos) || !matches(level.getBlockState(pos), entry.getValue())) return false;
        }
        return true;
    }
}
