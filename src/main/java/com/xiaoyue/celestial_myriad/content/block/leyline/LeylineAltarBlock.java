package com.xiaoyue.celestial_myriad.content.block.leyline;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LeylineAltarBlock extends BaseEntityBlock {

    @ConfigHolderEntry(category = "leyline")
    public static IntConfigEntry cyclePercent = IntConfigEntry.define("Cycle Percent", 100, 1, 10000,
            "Mineral growth time as a percentage of the base duration");

    @ConfigHolderEntry(category = "leyline")
    public static IntConfigEntry variationPercent = IntConfigEntry.define("Variation Percent", 20, 0, 99,
            "Maximum percentage above or below the growth time for each new cycle");

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 3, 15), Block.box(3, 3, 3, 13, 6, 13),
            Block.box(1, 6, 1, 15, 9, 15), Block.box(5, 9, 5, 11, 16, 11));

    @SubscribeTooltip(id = "leyline_altar")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Place a Leyline or Byakuya pedestal on chiseled stone bricks and add an ore block to produce more of it."),
            TooltipEntry.define("Each ore block consumes 1 stone from the barrel."),
            TooltipEntry.define("Use to open the barrel. Sneak and use with an empty hand to check growth."));

    public LeylineAltarBlock(Properties props) {
        super(props);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LeylineAltarBlockEntity(CMBlocks.BE_LEYLINE_ALTAR.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, CMBlocks.BE_LEYLINE_ALTAR.get(), LeylineAltarBlockEntity::tick);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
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
        lines.add(tooltips.get(2).withGray());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LeylineAltarBlockEntity be) {
            if (!player.isShiftKeyDown() && level.getBlockEntity(pos.below()) instanceof BarrelBlockEntity barrel) {
                player.openMenu(barrel);
            } else if (LeylineStructure.matches(level, pos)) {
                be.showProgress(player);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
