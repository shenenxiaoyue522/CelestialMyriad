package com.xiaoyue.celestial_myriad.content.block;

import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class AltarBuilder {

    public static boolean matchesState(BlockState state, BlockState expected) {
        if (!state.is(expected.getBlock())) return false;
        for (var entry : expected.getValues().entrySet()) {
            var property = entry.getKey();
            // 含水状态和楼梯连接形状不影响结构，朝向与上下半部仍需一致
            if (property == BlockStateProperties.WATERLOGGED || property == BlockStateProperties.STAIRS_SHAPE) continue;
            if (!entry.getValue().equals(state.getValue(property))) return false;
        }
        return true;
    }

    public static void build(ServerLevel level, Player player, Map<BlockPos, BlockState> blocks, Component name) {
        if (blocks.isEmpty()) {
            player.displayClientMessage(CMTooltips.altarCompleteTooltip.get(name), true);
            return;
        }
        var cost = new LinkedHashMap<Item, Integer>();
        for (var entry : blocks.entrySet()) {
            var pos = entry.getKey();
            var state = entry.getValue();
            if (!level.hasChunkAt(pos) || level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.isEmptyBlock(pos) || level.getBlockEntity(pos) != null || !level.getFluidState(pos).isEmpty()
                    || !level.isUnobstructed(state, pos, CollisionContext.empty())) {
                blocked(player, pos);
                return;
            }
            if (!player.mayBuild() || !level.mayInteract(player, pos)) {
                player.displayClientMessage(CMTooltips.altarDeniedTooltip.get(), true);
                return;
            }
            var item = state.getBlock().asItem();
            if (item == Blocks.AIR.asItem()) {
                player.displayClientMessage(CMTooltips.altarTemplateTooltip.get(), true);
                return;
            }
            cost.merge(item, 1, Integer::sum);
        }

        var inventory = player.getInventory();
        var payment = new LinkedHashMap<ItemStack, Integer>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (i >= Inventory.INVENTORY_SIZE && i != Inventory.SLOT_OFFHAND) continue;
            var stack = inventory.getItem(i);
            int need = cost.getOrDefault(stack.getItem(), 0);
            if (need == 0 || stack.getTagElement("BlockEntityTag") != null) continue;
            int count = Math.min(need, stack.getCount());
            payment.put(stack, count);
            cost.put(stack.getItem(), need - count);
        }
        var missing = Component.empty();
        for (var entry : cost.entrySet()) {
            if (entry.getValue() == 0) continue;
            if (!missing.getSiblings().isEmpty()) missing.append(", ");
            missing.append(entry.getKey().getDescription()).append("×" + entry.getValue());
        }
        if (!missing.getSiblings().isEmpty()) {
            player.displayClientMessage(CMTooltips.altarMaterialsTooltip.get(name, missing), false);
            return;
        }

        // 只写入空气格，不触发周围方块的形状更新。保护模组取消搭建时还原本次放置。
        var placed = new ArrayList<BlockSnapshot>();
        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        boolean success = false;
        try {
            for (var entry : blocks.entrySet()) {
                var pos = entry.getKey();
                var snapshot = BlockSnapshot.create(level.dimension(), level, pos, flags);
                if (!level.isEmptyBlock(pos) || !level.setBlock(pos, entry.getValue(), flags)) {
                    blocked(player, pos);
                    return;
                }
                placed.add(snapshot);
            }
            boolean canceled = placed.size() == 1 ? ForgeEventFactory.onBlockPlace(player, placed.get(0), Direction.UP)
                    : ForgeEventFactory.onMultiBlockPlace(player, placed, Direction.UP);
            if (canceled) {
                player.displayClientMessage(CMTooltips.altarDeniedTooltip.get(), true);
                return;
            }
            success = true;
        } finally {
            if (!success) {
                for (int i = placed.size() - 1; i >= 0; i--) {
                    var snap = placed.get(i);
                    if (level.getBlockState(snap.getPos()) == blocks.get(snap.getPos())) {
                        level.setBlock(snap.getPos(), snap.getReplacedBlock(), flags);
                    }
                }
            }
        }
        payment.forEach(ItemStack::shrink);
        inventory.setChanged();
        player.displayClientMessage(CMTooltips.altarBuiltTooltip.get(name, placed.size()), true);
    }

    private static void blocked(Player player, BlockPos pos) {
        player.displayClientMessage(CMTooltips.altarBlockedTooltip.get(
                pos.getX(), pos.getY(), pos.getZ()), true);
    }
}
