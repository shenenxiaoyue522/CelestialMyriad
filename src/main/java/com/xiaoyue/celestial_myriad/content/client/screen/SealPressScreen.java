package com.xiaoyue.celestial_myriad.content.client.screen;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.menu.SealPressMenu;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SealPressScreen extends AbstractContainerScreen<SealPressMenu> {

    public static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/seal_press.png");

    public SealPressScreen(SealPressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        inventoryLabelY = 68;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0xF1DB9F, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xC5D2DA, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (hoveredSlot == null || hoveredSlot.hasItem() || !menu.getCarried().isEmpty()) return;
        if (hoveredSlot == menu.getSlot(0)) {
            g.renderTooltip(font, CMItems.BLANK_SEAL.get().getDescription(), mouseX, mouseY);
        } else if (hoveredSlot == menu.getSlot(1)) {
            g.renderTooltip(font, CMTooltips.pressMaterialTooltip.get(), mouseX, mouseY);
        }
    }
}
