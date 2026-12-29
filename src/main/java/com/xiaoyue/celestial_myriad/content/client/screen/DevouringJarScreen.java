package com.xiaoyue.celestial_myriad.content.client.screen;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.item.DevouringJar;
import com.xiaoyue.celestial_myriad.content.menu.DevouringJarMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class DevouringJarScreen extends AbstractContainerScreen<DevouringJarMenu> {

    public static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/devouring_jar.png");

    public DevouringJarScreen(DevouringJarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        inventoryLabelY = 70;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int count = 0;
        for (int i = 0; i < DevouringJar.LIMIT; i++) if (menu.getSlot(i).hasItem()) count++;
        boolean full = count == DevouringJar.LIMIT;
        boolean remove = hoveredSlot != null && hoveredSlot.index < DevouringJar.LIMIT && hoveredSlot.hasItem();
        var hint = DevouringJar.tooltips.get(full ? 5 : remove ? 4 : 3).get();
        String size = count + "/" + DevouringJar.LIMIT;
        g.drawString(font, title, titleLabelX, titleLabelY, 0xF1DB9F, false);
        g.drawString(font, size, imageWidth - 8 - font.width(size), titleLabelY, 0x82E3D9, false);
        g.drawString(font, hint, (imageWidth - font.width(hint)) / 2, 58, full ? 0xF1BD83 : 0xA4B7C9, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xC5D2DA, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
