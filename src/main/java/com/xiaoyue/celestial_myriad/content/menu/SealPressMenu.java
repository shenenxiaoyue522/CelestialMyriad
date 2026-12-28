package com.xiaoyue.celestial_myriad.content.menu;

import com.xiaoyue.celestial_myriad.content.recipe.SealPressRecipe;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import com.xiaoyue.celestial_myriad.register.CMRecipes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class SealPressMenu extends ItemCombinerMenu {

    private long lastSound = -1;

    public SealPressMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public SealPressMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(CMObjects.SEAL_PRESS.get(), id, inventory, access);
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 28, 35, stack -> stack.is(CMItems.BLANK_SEAL.get()))
                .withSlot(1, 64, 35, this::isMaterial)
                .withResultSlot(2, 132, 35).build();
    }

    private boolean isMaterial(ItemStack stack) {
        for (var recipe : player.level().getRecipeManager().getAllRecipesFor(CMRecipes.RT_SEAL_PRESS.get())) {
            if (recipe.material.test(stack) && !recipe.isIncomplete()) return true;
        }
        return false;
    }

    @Override
    protected boolean canMoveIntoInputSlots(ItemStack stack) {
        return stack.is(CMItems.BLANK_SEAL.get()) || isMaterial(stack);
    }

    private ItemStack result() {
        var level = player.level();
        var inv = new SealPressRecipe.Inv(inputSlots);
        return level.getRecipeManager().getRecipeFor(CMRecipes.RT_SEAL_PRESS.get(), inv, level)
                .map(recipe -> recipe.assemble(inv, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    @Override
    public void createResult() {
        resultSlots.setItem(0, result());
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasStack) {
        if (!hasStack) return false;
        var stack = result();
        if (ItemStack.matches(stack, resultSlots.getItem(0))) return true;
        resultSlots.setItem(0, stack);
        return false;
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        inputSlots.removeItem(0, 1);
        inputSlots.removeItem(1, 1);
        access.execute((level, pos) -> {
            if (lastSound == level.getGameTime()) return;
            lastSound = level.getGameTime();
            level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.7F, 1.2F);
        });
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != resultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(CMBlocks.SEAL_PRESS.get());
    }
}
