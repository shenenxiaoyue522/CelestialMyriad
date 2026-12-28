package com.xiaoyue.celestial_myriad.content.block.byakuya;

import dev.xkmc.l2library.base.tile.BaseBlockEntity;
import dev.xkmc.l2library.base.tile.BaseContainerListener;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

@SerialClass
public class ByakuyaAltarPedestalBlockEntity extends BaseBlockEntity implements BaseContainerListener {

    public static final double ITEM_HEIGHT = 1.075;

    @SerialClass.SerialField
    private final ByakuyaAltarPedestalContainer container = new ByakuyaAltarPedestalContainer().add(this).setMax(1);

    public ByakuyaAltarPedestalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void notifyTile() {
        sync();
        setChanged();
    }

    public ItemStack getItem() {
        return container.getItem(0);
    }

    public void setItem(ItemStack stack) {
        container.setItem(0, stack);
        notifyTile();
    }
}
