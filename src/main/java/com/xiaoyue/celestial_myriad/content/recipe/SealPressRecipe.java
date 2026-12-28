package com.xiaoyue.celestial_myriad.content.recipe;

import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMRecipes;
import com.xiaoyue.celestial_myriad.register.CMSpellExtensions;
import com.xiaoyue.celestial_myriad.register.CMSpells;
import dev.xkmc.l2library.serial.recipe.BaseRecipe;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

@SerialClass
public class SealPressRecipe extends BaseRecipe<SealPressRecipe, SealPressRecipe, SealPressRecipe.Inv> {

    @SerialClass.SerialField
    public Ingredient material = Ingredient.EMPTY;

    @SerialClass.SerialField
    public ItemStack result = ItemStack.EMPTY;

    public SealPressRecipe(ResourceLocation id) {
        super(id, CMRecipes.RS_SEAL_PRESS.get());
    }

    @Override
    public boolean isIncomplete() {
        return material.isEmpty() || result.getCount() != 1
                || CMSpellExtensions.fromSeal(result) == null && CMSpells.fromSeal(result) == null;
    }

    @Override
    public boolean matches(Inv inv, Level level) {
        return inv.getItem(0).is(CMItems.BLANK_SEAL.get()) && material.test(inv.getItem(1)) && !isIncomplete();
    }

    @Override
    public ItemStack assemble(Inv inv, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return result.copy();
    }

    public static class Serializer extends BaseRecipe.RecType<SealPressRecipe, SealPressRecipe, Inv> {

        public Serializer() {
            super(SealPressRecipe.class, CMRecipes.RT_SEAL_PRESS);
        }
    }

    public static class Inv extends SimpleContainer implements BaseRecipe.RecInv<SealPressRecipe> {
        public Inv(Container slots) {
            super(slots.getItem(0), slots.getItem(1));
        }
    }
}
