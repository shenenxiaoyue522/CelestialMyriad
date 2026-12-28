package com.xiaoyue.celestial_myriad.content.block.byakuya;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.AltarBuilder;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.*;

public class ByakuyaAltarStructure {

    private static final Map<StructureTemplate, Map<BlockPos, BlockState>> LAYOUTS = new WeakHashMap<>();

    public static int getLevel(ServerLevel level, BlockPos pos) {
        if (matches(level, pos, "grand")) return 3;
        if (matches(level, pos, "small")) return 2;
        return 1;
    }

    public static void build(ServerLevel level, BlockPos pos, Player player) {
        var blocks = layout(level, "grand");
        boolean grand = player.getInventory().countItem(CMBlocks.STAR_PILLAR.asItem()) > 0;
        for (var entry : blocks.entrySet()) {
            if (!entry.getValue().is(CMBlocks.STAR_PILLAR.get())) continue;
            var target = pos.offset(entry.getKey());
            if (level.hasChunkAt(target) && level.getBlockState(target).is(CMBlocks.STAR_PILLAR.get())) {
                grand = true;
                break;
            }
        }
        if (!grand) blocks = layout(level, "small");
        if (blocks.isEmpty()) {
            player.displayClientMessage(CMTooltips.altarTemplateTooltip.get(), true);
            return;
        }
        var rotation = rotation(level, pos, blocks, true);
        var plan = new LinkedHashMap<BlockPos, BlockState>();
        for (var entry : blocks.entrySet()) {
            var target = pos.offset(entry.getKey().rotate(rotation));
            var state = entry.getValue().rotate(rotation);
            if (!level.hasChunkAt(target) || !matchesState(level.getBlockState(target), state)) plan.put(target, state);
        }
        AltarBuilder.build(level, player, plan, CMTooltips.altarLevel(grand ? 3 : 2));
    }

    private static Map<BlockPos, BlockState> layout(ServerLevel level, String name) {
        var template = level.getStructureManager().get(CelestialMyriad.loc("byakuya/" + name)).orElse(null);
        if (template == null) return Map.of();
        return LAYOUTS.computeIfAbsent(template, t -> readLayout(level, t));
    }

    private static Map<BlockPos, BlockState> readLayout(ServerLevel level, StructureTemplate template) {
        var data = template.save(new CompoundTag());
        var tags = data.getList("palette", Tag.TAG_COMPOUND);
        List<BlockState> palette = new ArrayList<>();
        for (int i = 0; i < tags.size(); i++) {
            palette.add(NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), tags.getCompound(i)));
        }
        var entries = data.getList("blocks", Tag.TAG_COMPOUND);
        var blocks = new LinkedHashMap<BlockPos, BlockState>();
        BlockPos core = null;
        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.getCompound(i);
            var coords = entry.getList("pos", Tag.TAG_INT);
            var offset = new BlockPos(coords.getInt(0), coords.getInt(1), coords.getInt(2));
            var state = palette.get(entry.getInt("state"));
            if (state.isAir() || state.is(Blocks.STRUCTURE_VOID)) continue;
            if (state.is(CMBlocks.CORE.get())) {
                if (core != null) return Map.of();
                core = offset;
            }
            blocks.put(offset, state);
        }
        if (core == null) return Map.of();
        var layout = new LinkedHashMap<BlockPos, BlockState>();
        for (var entry : blocks.entrySet()) layout.put(entry.getKey().subtract(core), entry.getValue());
        return layout;
    }

    private static boolean matches(ServerLevel level, BlockPos pos, String name) {
        var blocks = layout(level, name);
        return !blocks.isEmpty() && rotation(level, pos, blocks, false) != null;
    }

    private static boolean matchesState(BlockState state, BlockState expected) {
        if (expected.is(CMBlocks.STAR_TILE.get()) || expected.is(CMBlocks.STAR_CORNER.get())) return state.is(expected.getBlock());
        return AltarBuilder.matchesState(state, expected);
    }

    private static Rotation rotation(ServerLevel level, BlockPos pos, Map<BlockPos, BlockState> blocks, boolean allowAir) {
        for (Rotation rotation : Rotation.values()) {
            boolean matched = true;
            for (var entry : blocks.entrySet()) {
                var target = pos.offset(entry.getKey().rotate(rotation));
                if (!level.hasChunkAt(target)) {
                    matched = false;
                    break;
                }
                var state = level.getBlockState(target);
                if (allowAir && state.isAir()) continue;
                if (!matchesState(state, entry.getValue().rotate(rotation))) {
                    matched = false;
                    break;
                }
            }
            if (matched) return rotation;
        }
        return allowAir ? Rotation.NONE : null;
    }
}
