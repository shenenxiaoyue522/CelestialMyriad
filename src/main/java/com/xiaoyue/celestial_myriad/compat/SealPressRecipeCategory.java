package com.xiaoyue.celestial_myriad.compat;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.client.screen.SealPressScreen;
import com.xiaoyue.celestial_myriad.content.recipe.SealPressRecipe;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMItems;
import dev.xkmc.l2library.serial.recipe.BaseRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.network.chat.Component;

public class SealPressRecipeCategory extends BaseRecipeCategory<SealPressRecipe, SealPressRecipeCategory> {

    public SealPressRecipeCategory() {
        super(CelestialMyriad.loc("seal_press"), SealPressRecipe.class);
    }

    public SealPressRecipeCategory init(IGuiHelper gui) {
        background = gui.createDrawable(SealPressScreen.TEXTURE, 12, 21, 152, 44);
        icon = gui.createDrawableItemStack(CMBlocks.SEAL_PRESS.asStack());
        return this;
    }

    @Override
    public Component getTitle() {
        return CMBlocks.SEAL_PRESS.get().getName();
    }

    @Override
    public boolean isHandled(SealPressRecipe recipe) {
        return !recipe.isIncomplete();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SealPressRecipe recipe, IFocusGroup group) {
        builder.addSlot(RecipeIngredientRole.INPUT, 16, 14).addItemStack(CMItems.BLANK_SEAL.asStack());
        builder.addSlot(RecipeIngredientRole.INPUT, 52, 14).addIngredients(recipe.material);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 120, 14).addItemStack(recipe.result.copy());
    }
}
