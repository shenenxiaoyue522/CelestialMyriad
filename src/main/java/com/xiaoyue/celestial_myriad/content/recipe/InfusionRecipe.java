package com.xiaoyue.celestial_myriad.content.recipe;

import com.google.gson.JsonObject;
import com.xiaoyue.celestial_myriad.register.CMRecipes;
import dev.xkmc.l2library.serial.recipe.BaseRecipe;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

@SerialClass
public class InfusionRecipe extends BaseRecipe<InfusionRecipe, InfusionRecipe, InfusionRecipe.Inv> {

    @SerialClass.SerialField
    public Ingredient input = Ingredient.EMPTY;

    @SerialClass.SerialField
    public List<Ingredient> ingredients = new ArrayList<>();

    @SerialClass.SerialField
    public ItemStack result = ItemStack.EMPTY;

    @SerialClass.SerialField
    public int manaCost;

    @SerialClass.SerialField
    public int altarLevel = 1;

    public InfusionRecipe(ResourceLocation id) {
        super(id, CMRecipes.RS_INFUSION.get());
    }

    @Override
    public boolean isIncomplete() {
        return manaCost < 0 || altarLevel < 1 || altarLevel > 3 || input.isEmpty() || result.isEmpty()
                || ingredients.isEmpty() || ingredients.size() > 48;
    }

    @Override
    public boolean matches(Inv inv, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(Inv inv, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return result.copy();
    }

    public static class Serializer extends BaseRecipe.RecType<InfusionRecipe, InfusionRecipe, Inv> {

        public Serializer() {
            super(InfusionRecipe.class, CMRecipes.RT_INFUSION);
        }

        @Override
        public InfusionRecipe fromJson(ResourceLocation id, JsonObject json) {
            var recipe = super.fromJson(id, json);
            // L2Serial 会将旧配方缺失的整数字段读为0。
            if (!json.has("altarLevel")) recipe.altarLevel = 1;
            return recipe;
        }
    }

    public static class Inv extends SimpleContainer implements BaseRecipe.RecInv<InfusionRecipe> {
        public Inv() {
            super(0);
        }
    }
}
