package com.xiaoyue.celestial_myriad.compat;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.recipe.LeylineRecipe;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMRecipes;
import dev.xkmc.l2library.util.Proxy;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class CMJeiPlugin implements IModPlugin {

    private final SealPressRecipeCategory press = new SealPressRecipeCategory();
    private final InfusionRecipeCategory infusion = new InfusionRecipeCategory();
    private final LeylineRecipeCategory leyline = new LeylineRecipeCategory();

    @Override
    public ResourceLocation getPluginUid() {
        return CelestialMyriad.loc("main");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(press.init(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(infusion.init(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(leyline.init(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(leyline.getRecipeType(), LeylineRecipe.all());
        var level = Proxy.getClientWorld();
        if (level == null) return;
        registration.addRecipes(infusion.getRecipeType(), level.getRecipeManager().getAllRecipesFor(CMRecipes.RT_INFUSION.get()));
        registration.addRecipes(press.getRecipeType(), level.getRecipeManager().getAllRecipesFor(CMRecipes.RT_SEAL_PRESS.get()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(CMBlocks.SEAL_PRESS.asStack(), press.getRecipeType());
        registration.addRecipeCatalyst(CMBlocks.LEYLINE_ALTAR.asStack(), leyline.getRecipeType());
        registration.addRecipeCatalyst(CMBlocks.LEYLINE_PEDESTAL.asStack(), leyline.getRecipeType());
        registration.addRecipeCatalyst(CMBlocks.PEDESTAL.asStack(), leyline.getRecipeType());
        registration.addRecipeCatalyst(CMBlocks.CORE.asStack(), infusion.getRecipeType());
        registration.addRecipeCatalyst(CMBlocks.PEDESTAL.asStack(), infusion.getRecipeType());
        registration.addRecipeCatalyst(CMItems.WAND.asStack(), infusion.getRecipeType());
    }
}
