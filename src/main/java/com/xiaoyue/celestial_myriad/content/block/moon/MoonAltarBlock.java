package com.xiaoyue.celestial_myriad.content.block.moon;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.menu.MoonAltarMenu;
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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MoonAltarBlock extends HorizontalDirectionalBlock implements EntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(box(1, 0, 1, 15, 3, 15),
            box(3, 3, 3, 13, 5, 13), box(4, 7, 4, 12, 15, 12));
    private static final VoxelShape NORTH_SOUTH = Shapes.or(SHAPE,
            box(0, 3, 6, 3, 10, 10), box(13, 3, 6, 16, 10, 10));
    private static final VoxelShape EAST_WEST = Shapes.or(SHAPE,
            box(6, 3, 0, 10, 10, 3), box(6, 3, 13, 10, 10, 16));

    @SubscribeTooltip(id = "moon_altar")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Offer 1 Celestial Fragment under a full moon to permanently multiply an attribute by 1.05."),
            TooltipEntry.define("Once per full moon, up to 10 blessings per player."));

    public MoonAltarBlock(Properties props) {
        super(props);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MoonAltarBlockEntity(CMBlocks.BE_MOON_ALTAR.get(), pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> lines, TooltipFlag flag) {
        lines.add(CMTooltips.altarBuildTooltip.withGray());
        lines.add(tooltips.get(0).withColor(ChatFormatting.AQUA));
        lines.add(tooltips.get(1).withColor(ChatFormatting.GOLD));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // 旧存档中已经放下的核心需要补建方块实体。
        var entity = level.getChunkAt(pos).getBlockEntity(pos);
        if (entity == null) {
            entity = level.getBlockEntity(pos);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        if (!(entity instanceof MoonAltarBlockEntity be) || !MoonBlessing.fullMoon(level) || !be.isComplete()) return;
        var center = pos.getCenter();
        double angle = random.nextDouble() * Math.PI;
        for (int i = 0; i < 4; i++) {
            level.addParticle(ParticleTypes.END_ROD, center.x + Math.cos(angle) * 0.75, center.y + random.nextDouble(),
                    center.z + Math.sin(angle) * 0.75, 0, 0.025, 0);
            angle += Math.PI / 2;
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (MoonStructure.matches(level, pos)) {
                player.openMenu(new SimpleMenuProvider((id, inv, p) ->
                        new MoonAltarMenu(id, inv, ContainerLevelAccess.create(level, pos)), CMTooltips.moonTitleTooltip.get()));
            } else {
                player.displayClientMessage(CMTooltips.warpIncompleteTooltip.get(), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
