package com.xiaoyue.celestial_myriad.register;

import com.tterrag.registrate.util.entry.RegistryEntry;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.recipe.InfusionRecipe;
import com.xiaoyue.celestial_myriad.content.recipe.SealPressRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

public class CMRecipes {

    public static final RegistryEntry<RecipeType<InfusionRecipe>> RT_INFUSION = CelestialMyriad.REGISTRATE.recipe("infusion");

    public static final RegistryEntry<InfusionRecipe.Serializer> RS_INFUSION = CelestialMyriad.REGISTRATE
            .simple("infusion", ForgeRegistries.Keys.RECIPE_SERIALIZERS, InfusionRecipe.Serializer::new);

    public static final RegistryEntry<RecipeType<SealPressRecipe>> RT_SEAL_PRESS = CelestialMyriad.REGISTRATE.recipe("seal_press");

    public static final RegistryEntry<SealPressRecipe.Serializer> RS_SEAL_PRESS = CelestialMyriad.REGISTRATE
            .simple("seal_press", ForgeRegistries.Keys.RECIPE_SERIALIZERS, SealPressRecipe.Serializer::new);

    public static void register() {
    }
}
