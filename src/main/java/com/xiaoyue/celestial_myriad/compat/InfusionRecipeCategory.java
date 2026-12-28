package com.xiaoyue.celestial_myriad.compat;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.recipe.InfusionRecipe;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import dev.xkmc.l2library.serial.recipe.BaseRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class InfusionRecipeCategory extends BaseRecipeCategory<InfusionRecipe, InfusionRecipeCategory> {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/infusion.png");
    private IDrawable slot, core, output;

    public InfusionRecipeCategory() {
        super(CelestialMyriad.loc("infusion"), InfusionRecipe.class);
    }

    public InfusionRecipeCategory init(IGuiHelper gui) {
        background = gui.createDrawable(TEXTURE, 0, 0, 166, 136);
        icon = gui.createDrawableItemStack(CMBlocks.CORE.asStack());
        slot = gui.createDrawable(TEXTURE, 168, 0, 18, 18);
        core = gui.createDrawable(TEXTURE, 168, 20, 20, 20);
        output = gui.createDrawable(TEXTURE, 168, 42, 22, 22);
        return this;
    }

    @Override
    public Component getTitle() {
        return CMTooltips.jeiInfusionTooltip.get();
    }

    @Override
    public boolean isHandled(InfusionRecipe recipe) {
        return !recipe.isIncomplete();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, InfusionRecipe recipe, IFocusGroup group) {
        int count = recipe.ingredients.size();
        boolean grid = count > 8;
        builder.addSlot(RecipeIngredientRole.INPUT, grid ? 147 : 42, grid ? 8 : 46)
                .setBackground(core, -2, -2)
                .addTooltipCallback((view, lines) -> lines.add(CMTooltips.jeiCoreTooltip.withColor(ChatFormatting.GOLD)))
                .addIngredients(recipe.input);
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            int x = grid ? 2 + i % 8 * 18 : 42 + (int) Math.round(36 * Math.sin(angle));
            int y = grid ? 2 + i / 8 * 18 : 46 - (int) Math.round(36 * Math.cos(angle));
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                    .setBackground(slot, -1, -1)
                    .addTooltipCallback((view, lines) -> lines.add(CMTooltips.jeiPedestalTooltip.withColor(ChatFormatting.AQUA)))
                    .addIngredients(recipe.ingredients.get(i));
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, grid ? 147 : 131, grid ? 86 : 46)
                .setBackground(output, -3, -3)
                .addItemStack(recipe.result.copy());
    }

    @Override
    public void draw(InfusionRecipe recipe, IRecipeSlotsView view, GuiGraphics g, double mouseX, double mouseY) {
        if (recipe.ingredients.size() > 8) {
            g.blit(TEXTURE, 148, 40, 192, 0, 14, 28);
        } else {
            g.blit(TEXTURE, 0, 0, 0, 138, 166, 110);
        }
        var font = Minecraft.getInstance().font;
        g.drawCenteredString(font, CMTooltips.jeiLevelTooltip.get(), 49, 112, 0xA4B7C9);
        g.drawCenteredString(font, CMTooltips.jeiManaTooltip.get(), 132, 112, 0xA4B7C9);
        g.drawCenteredString(font, CMTooltips.altarLevel(recipe.altarLevel), 49, 124, 0xF1DB9F);
        g.drawCenteredString(font, Integer.toString(recipe.manaCost), 132, 124, 0x9CDAF2);
    }
}
