package com.xiaoyue.celestial_myriad.content.menu;

import com.xiaoyue.celestial_myriad.content.block.warp.WarpStructure;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class WarpAltarMenu extends AbstractContainerMenu {

    private final SimpleContainer pearl = new SimpleContainer(1);
    private final ContainerLevelAccess access;
    public final DataSlot failures = DataSlot.standalone();

    public WarpAltarMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public WarpAltarMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(CMObjects.WARP_ALTAR.get(), id);
        this.access = access;
        addDataSlot(failures);
        addSlot(new Slot(pearl, 0, 17, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(CMItems.WARP_PEARL.get());
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, 9 + row * 9 + col, 20 + col * 18, 116 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 20 + col * 18, 174));
    }

    public static int cost(Player player, BlockPos pos) {
        if (pos.equals(player.blockPosition())) return 0;
        return (int) Math.ceil(player.position().distanceTo(Vec3.atBottomCenterOf(pos)) / 2);
    }

    public static boolean inBounds(Level level, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.isInWorldBounds(pos.above())
                && level.getWorldBorder().isWithinBounds(pos);
    }

    private static boolean canLand(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        for (int i = 0; i < 2; i++) {
            var state = level.getBlockState(pos.above(i));
            if (state.is(BlockTags.FIRE) || state.getFluidState().is(FluidTags.LAVA) || state.is(Blocks.POWDER_SNOW)
                    || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.NETHER_PORTAL) || state.is(Blocks.END_PORTAL)) return false;
        }
        var box = player.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(pos));
        return level.noCollision(player, box);
    }

    public void warp(ServerPlayer player, BlockPos pos) {
        if (player.containerMenu != this || !player.isAlive() || player.isSpectator() || !stillValid(player)) return;
        if (!pearl.getItem(0).is(CMItems.WARP_PEARL.get()) || !inBounds(player.level(), pos)) return;
        var mana = PlayerMana.get(player);
        int cost = cost(player, pos);
        if (cost == 0 || mana.availableMana() < cost) return;
        if (!canLand(player, pos)) {
            failures.set(failures.get() + 1);
            return;
        }

        var level = player.serverLevel();
        var from = player.position();
        var to = Vec3.atBottomCenterOf(pos);
        if (!mana.spendMana(cost)) return;
        if (!player.teleportTo(level, to.x, to.y, to.z, Set.of(), player.getYRot(), player.getXRot())) {
            mana.addMana(cost);
            failures.set(failures.get() + 1);
            return;
        }
        pearl.removeItem(0, 1);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        player.closeContainer();
        effect(level, from);
        effect(level, to);
    }

    private static void effect(ServerLevel level, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.15F);
        level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 0.9, pos.z, 36, 0.25, 0.5, 0.25, 0.6);
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level == player.level() && player.distanceToSqr(pos.getCenter()) <= 64
                && level.getBlockState(pos).is(CMBlocks.WARP_ALTAR.get()) && WarpStructure.matches(level, pos), true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, pearl);
    }
}
