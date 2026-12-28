package com.xiaoyue.celestial_myriad.content.block.moon;

import com.xiaoyue.celestial_myriad.content.block.AltarBuilder;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.Map;

public class MoonStructure {

    private static final Map<BlockPos, BlockState> LAYOUT = new LinkedHashMap<>();

    static {
        var bricks = CMBlocks.MOON_BRICKS.get().defaultBlockState();
        var lamp = CMBlocks.MOON_LAMP.get().defaultBlockState();
        var slab = Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                int outer = Math.max(Math.abs(x), Math.abs(z));
                int inner = Math.min(Math.abs(x), Math.abs(z));
                LAYOUT.put(new BlockPos(x, -3, z), inner == 3 ? lamp : bricks);
                if (outer == 3) {
                    if (inner <= 1) LAYOUT.put(new BlockPos(x, -2, z), slab);
                    continue;
                }
                LAYOUT.put(new BlockPos(x, -2, z), inner == 2 ? lamp : bricks);
                if (outer <= 1) LAYOUT.put(new BlockPos(x, -1, z), outer == 0 ? lamp : slab);
            }
        }
    }

    public static void build(ServerLevel level, BlockPos core, Player player) {
        var plan = new LinkedHashMap<BlockPos, BlockState>();
        for (var entry : LAYOUT.entrySet()) {
            var pos = core.offset(entry.getKey());
            if (level.hasChunkAt(pos) && AltarBuilder.matchesState(level.getBlockState(pos), entry.getValue())) continue;
            plan.put(pos, entry.getValue());
        }
        AltarBuilder.build(level, player, plan, CMBlocks.MOON_ALTAR.get().getName());
    }

    public static boolean matches(Level level, BlockPos core) {
        if (!level.getBlockState(core).is(CMBlocks.MOON_ALTAR.get())) return false;
        for (var entry : LAYOUT.entrySet()) {
            var pos = core.offset(entry.getKey());
            if (!level.hasChunkAt(pos) || !AltarBuilder.matchesState(level.getBlockState(pos), entry.getValue())) return false;
        }
        return true;
    }
}
