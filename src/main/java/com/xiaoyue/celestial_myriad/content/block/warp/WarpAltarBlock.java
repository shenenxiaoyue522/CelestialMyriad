package com.xiaoyue.celestial_myriad.content.block.warp;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.menu.WarpAltarMenu;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WarpAltarBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            box(2, 0, 2, 14, 2, 14), box(5, 2, 5, 11, 3, 11),
            box(4, 3, 4, 12, 13, 12), box(3, 4, 3, 13, 12, 13),
            box(3, 3, 6, 13, 13, 10), box(6, 3, 3, 10, 13, 13),
            box(2, 4, 4, 14, 12, 12), box(4, 4, 2, 12, 12, 14),
            box(1, 5, 5, 15, 11, 11), box(5, 5, 1, 11, 11, 15),
            box(5, 13, 5, 11, 15, 11), box(6, 15, 6, 10, 16, 10));

    @SubscribeTooltip(id = "warp_altar")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Insert a Warp Pearl to travel within this dimension."),
            TooltipEntry.define("Costs 1 Warp Pearl per trip and 1 mana per 2 blocks, rounded up."));

    public WarpAltarBlock(Properties props) {
        super(props);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WarpAltarBlockEntity(CMBlocks.BE_WARP_ALTAR.get(), pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> lines, TooltipFlag flag) {
        lines.add(CMTooltips.altarBuildTooltip.withGray());
        lines.add(tooltips.get(0).withColor(ChatFormatting.AQUA));
        lines.add(tooltips.get(1).withColor(ChatFormatting.GOLD));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // 旧存档的核心没有方块实体，在客户端补建后刷新区块渲染。
        var entity = level.getChunkAt(pos).getBlockEntity(pos);
        if (entity == null) {
            entity = level.getBlockEntity(pos);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        if (!(entity instanceof WarpAltarBlockEntity be)) return;
        var axis = be.getEyeAxis();
        if (axis == null) return;
        var center = pos.getCenter();
        double angle = random.nextDouble() * Math.PI;
        for (int i = 0; i < 6; i++) {
            double offset = Math.cos(angle) * 2.2;
            double y = 0.75 + Math.sin(angle) * 2;
            level.addParticle(ParticleTypes.PORTAL, center.x, center.y + 0.2, center.z,
                    axis == Direction.Axis.X ? offset : 0, y, axis == Direction.Axis.Z ? offset : 0);
            angle += Math.PI / 3;
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (WarpStructure.matches(level, pos)) {
                player.openMenu(new SimpleMenuProvider((id, inv, p) ->
                        new WarpAltarMenu(id, inv, ContainerLevelAccess.create(level, pos)), getName()));
            } else {
                player.displayClientMessage(CMTooltips.warpIncompleteTooltip.get(), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
