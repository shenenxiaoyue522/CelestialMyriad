package com.xiaoyue.celestial_myriad.content.menu;

import com.xiaoyue.celestial_myriad.content.magic.WandSpells;
import com.xiaoyue.celestial_myriad.register.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WandDeskMenu extends AbstractContainerMenu {

    public static final int FIRST_X = 58;
    public static final int MAIN_Y = 34;
    public static final int SPACING_X = 27;
    public static final int SPACING_Y = 23;
    public static final int CELLS = WandSpells.SIZE * 3;

    private final SimpleContainer desk = new SimpleContainer(2);
    private final ContainerLevelAccess access;

    public WandDeskMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public WandDeskMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(CMObjects.WAND_DESK.get(), id);
        this.access = access;
        addSlot(new Slot(desk, 0, 19, 34) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(CMItems.WAND.get());
            }
        });
        addSlot(new Slot(desk, 1, 19, 68) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isSeal(stack);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, 9 + row * 9 + col, 18 + col * 18, 115 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 18 + col * 18, 173));
    }

    public ItemStack wand() {
        return desk.getItem(0);
    }

    private static boolean isSeal(ItemStack stack) {
        return CMSpells.fromSeal(stack) != null || CMSpellExtensions.fromSeal(stack) != null;
    }

    public ItemStack sealAt(int column, int row) {
        var loadout = WandSpells.get(wand(), column);
        if (row == 0) return loadout.spell() == null ? ItemStack.EMPTY : loadout.spell().seal().getDefaultInstance();
        var extension = row == 1 ? loadout.first() : loadout.second();
        return extension == null ? ItemStack.EMPTY : extension.seal().getDefaultInstance();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player.level().isClientSide() || !stillValid(player) || id < 0 || id >= CELLS * 2 || !wand().is(CMItems.WAND.get())) return false;
        boolean remove = id >= CELLS;
        int cell = id % CELLS;
        int column = cell % WandSpells.SIZE;
        int row = cell / WandSpells.SIZE;
        var loadout = WandSpells.stored(wand(), column);
        ItemStack feed = desk.getItem(1);
        if (remove) {
            ItemStack seal = sealAt(column, row);
            if (seal.isEmpty() || (row == 0 && (loadout.first() != null || loadout.second() != null))) return false;
            WandSpells.set(wand(), column, row == 0 ? new WandSpells.Loadout(null, null, null) : loadout.withExtension(row, null));
            player.getInventory().placeItemBackInInventory(seal);
        } else if (row == 0) {
            if (loadout.spell() != null) {
                WandSpells.select(wand(), column);
            } else {
                var spell = CMSpells.fromSeal(feed);
                if (spell == null) return false;
                WandSpells.set(wand(), column, new WandSpells.Loadout(spell, null, null));
                WandSpells.select(wand(), column);
                feed.shrink(1);
                // 旧存档的主法术已移除，退回该栏剩余的扩展圣印。
                if (loadout.first() != null) player.getInventory().placeItemBackInInventory(loadout.first().seal().getDefaultInstance());
                if (loadout.second() != null) player.getInventory().placeItemBackInInventory(loadout.second().seal().getDefaultInstance());
            }
        } else {
            var extension = CMSpellExtensions.fromSeal(feed);
            if (extension == null || !loadout.canInstall(extension) || !sealAt(column, row).isEmpty()) return false;
            WandSpells.set(wand(), column, loadout.withExtension(row, extension));
            feed.shrink(1);
        }
        desk.setChanged();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, CMBlocks.WAND_DESK.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 2, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, desk);
    }
}
