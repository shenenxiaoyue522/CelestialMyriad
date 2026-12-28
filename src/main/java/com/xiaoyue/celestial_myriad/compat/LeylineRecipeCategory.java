package com.xiaoyue.celestial_myriad.compat;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.leyline.LeylineAltarBlock;
import com.xiaoyue.celestial_myriad.content.recipe.LeylineRecipe;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import dev.xkmc.l2library.serial.recipe.BaseRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class LeylineRecipeCategory extends BaseRecipeCategory<LeylineRecipe, LeylineRecipeCategory> {

    public LeylineRecipeCategory() {
        super(CelestialMyriad.loc("leyline"), LeylineRecipe.class);
    }

    public LeylineRecipeCategory init(IGuiHelper gui) {
        background = gui.createBlankDrawable(170, 46);
        icon = gui.createDrawableItemStack(CMBlocks.LEYLINE_ALTAR.asStack());
        return this;
    }

    @Override
    public Component getTitle() {
        return CMTooltips.jeiLeylineTooltip.get();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LeylineRecipe recipe, IFocusGroup group) {
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 6, 5).addItemStack(Items.BARREL.getDefaultInstance());
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 6, 25).addItemStack(CMBlocks.LEYLINE_PEDESTAL.asStack());
        builder.addSlot(RecipeIngredientRole.INPUT, 27, 5).addItemStack(Items.STONE.getDefaultInstance())
                .addTooltipCallback((view, lines) -> lines.add(LeylineAltarBlock.tooltips.get(1).withColor(ChatFormatting.GOLD)));
        builder.addSlot(RecipeIngredientRole.INPUT, 27, 25).addItemStack(recipe.ore().getDefaultInstance())
                .addTooltipCallback((view, lines) -> lines.add(LeylineAltarBlock.tooltips.get(0).withColor(ChatFormatting.AQUA)));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 147, 15).addItemStack(recipe.ore().getDefaultInstance());
    }

    @Override
    public void draw(LeylineRecipe recipe, IRecipeSlotsView view, GuiGraphics g, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        g.fill(0, 0, 170, 46, 0xFF15252B);
        g.fill(3, 3, 46, 43, 0xFF294447);
        g.fill(24, 4, 25, 42, 0xFFCAAA69);
        g.fill(144, 12, 166, 34, 0xFFCAAA69);
        g.fill(145, 13, 165, 33, 0xFF294447);
        String time = recipe.minSeconds() == recipe.maxSeconds() ? String.valueOf(recipe.minSeconds())
                : recipe.minSeconds() + "–" + recipe.maxSeconds();
        g.drawCenteredString(font, CMTooltips.jeiLeylineTimeTooltip.get(time), 95, 19, 0xA7ECD1);
    }
}
