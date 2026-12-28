package com.xiaoyue.celestial_myriad.content.recipe;

import com.xiaoyue.celestial_myriad.register.CMRecipes;
import dev.xkmc.l2library.serial.recipe.BaseRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class SealPressRecipeBuilder extends BaseRecipeBuilder<SealPressRecipeBuilder, SealPressRecipe, SealPressRecipe, SealPressRecipe.Inv> {

    public SealPressRecipeBuilder(ItemLike material, ItemLike seal) {
        super(CMRecipes.RS_SEAL_PRESS.get());
        recipe.material = Ingredient.of(material);
        recipe.result = new ItemStack(seal);
    }
}
