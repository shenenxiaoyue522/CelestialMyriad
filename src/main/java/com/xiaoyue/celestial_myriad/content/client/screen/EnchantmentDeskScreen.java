package com.xiaoyue.celestial_myriad.content.client.screen;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.menu.EnchantmentDeskMenu;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class EnchantmentDeskScreen extends AbstractContainerScreen<EnchantmentDeskMenu> {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/enchantment_desk.png");
    private Button transfer;

    public EnchantmentDeskScreen(EnchantmentDeskMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        inventoryLabelY = 70;
    }

    @Override
    protected void init() {
        super.init();
        transfer = addRenderableWidget(Button.builder(CMTooltips.transferTooltip.get(), b ->
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0))
                .bounds(leftPos + 98, topPos + 49, 68, 18).build());
        transfer.active = false;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (!menu.preview().isEmpty()) {
            g.renderItem(menu.preview(), leftPos + 136, topPos + 25);
            g.renderItemDecorations(font, menu.preview(), leftPos + 136, topPos + 25);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0xF1DB9F, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xC5D2DA, false);
        if (menu.getSlot(2).hasItem()) {
            g.drawString(font, CMTooltips.takeGearTooltip.get(), 10, 54, 0x82E3D9, false);
        } else if (menu.preview().isEmpty() && menu.getSlot(0).hasItem() && menu.getSlot(1).hasItem()) {
            g.drawString(font, CMTooltips.noTransferTooltip.get(), 10, 54, 0xEF9988, false);
        } else if (menu.getSlot(1).hasItem()) {
            int color = minecraft.player.getAbilities().instabuild || minecraft.player.experienceLevel >= menu.cost()
                    ? 0xA5E478 : 0xEF9988;
            g.drawString(font, CMTooltips.transferCostTooltip.get(menu.cost()), 10, 54, color, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        transfer.active = menu.canTransfer();
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (hoveredSlot == null || hoveredSlot.hasItem() || !menu.getCarried().isEmpty()) return;
        if (hoveredSlot == menu.getSlot(0)) {
            g.renderTooltip(font, CMTooltips.sourceGearTooltip.get(), mouseX, mouseY);
        } else if (hoveredSlot == menu.getSlot(1)) {
            g.renderTooltip(font, CMTooltips.targetGearTooltip.get(), mouseX, mouseY);
        } else if (hoveredSlot == menu.getSlot(2)) {
            if (menu.preview().isEmpty()) g.renderTooltip(font, CMTooltips.previewGearTooltip.get(), mouseX, mouseY);
            else g.renderTooltip(font, menu.preview(), mouseX, mouseY);
        }
    }
}
