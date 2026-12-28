package com.xiaoyue.celestial_myriad.content.recipe;

import com.xiaoyue.celestial_myriad.register.CMRecipes;
import dev.xkmc.l2library.serial.recipe.BaseRecipeBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class InfusionRecipeBuilder extends BaseRecipeBuilder<InfusionRecipeBuilder, InfusionRecipe, InfusionRecipe, InfusionRecipe.Inv> {

    public InfusionRecipeBuilder(ItemLike input, ItemStack result) {
        super(CMRecipes.RS_INFUSION.get());
        recipe.input = Ingredient.of(input);
        recipe.result = result;
    }

    public InfusionRecipeBuilder manaCost(int cost) {
        if (cost < 0) throw new IllegalArgumentException("Negative mana cost: " + cost);
        recipe.manaCost = cost;
        return this;
    }

    public InfusionRecipeBuilder altarLevel(int level) {
        if (level < 1 || level > 3) throw new IllegalArgumentException("Invalid altar level: " + level);
        recipe.altarLevel = level;
        return this;
    }

    public InfusionRecipeBuilder ingredient(Ingredient ingredient) {
        recipe.ingredients.add(ingredient);
        return this;
    }

    public InfusionRecipeBuilder ingredient(ItemLike item) {
        return ingredient(Ingredient.of(item));
    }

    public InfusionRecipeBuilder ingredient(TagKey<Item> tag) {
        return ingredient(Ingredient.of(tag));
    }
}
