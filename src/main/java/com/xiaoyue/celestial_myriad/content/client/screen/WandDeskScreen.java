package com.xiaoyue.celestial_myriad.content.client.screen;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.WandSpells;
import com.xiaoyue.celestial_myriad.content.menu.WandDeskMenu;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMSpellExtensions;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;

public class WandDeskScreen extends AbstractContainerScreen<WandDeskMenu> {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/wand_desk.png");

    public WandDeskScreen(WandDeskMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 198;
        imageHeight = 198;
        titleLabelX = 12;
        titleLabelY = 7;
        inventoryLabelX = 18;
        inventoryLabelY = 103;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int active = WandSpells.selected(menu.wand());
        for (int col = 0; col < WandSpells.SIZE; col++) {
            int x = leftPos + WandDeskMenu.FIRST_X + col * WandDeskMenu.SPACING_X;
            var loadout = WandSpells.get(menu.wand(), col);
            boolean selected = loadout.spell() != null && active == col;
            g.drawCenteredString(font, Integer.toString(col + 1), x + 8, topPos + 20, selected ? 0xFFE5A4 : 0xA4B7C9);
            if (selected) g.blit(TEXTURE, x - 2, topPos + WandDeskMenu.MAIN_Y - 2, 200, 0, 20, 20);
            for (int row = 0; row < 3; row++) {
                int y = topPos + WandDeskMenu.MAIN_Y + row * WandDeskMenu.SPACING_Y;
                var seal = menu.sealAt(col, row);
                if (!seal.isEmpty()) {
                    g.renderItem(seal, x, y);
                } else if (row > 0 && loadout.spell() == null) {
                    g.blit(TEXTURE, x, y, 224, 0, 16, 16);
                }
                if (inside(mouseX, mouseY, x - 2, y - 2, 20)) g.fill(x, y, x + 16, y + 16, 0x30CFEDF8);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0xF1DB9F, false);
        var hint = CMTooltips.deskControlsTooltip.get();
        g.drawString(font, hint, 174 - font.width(hint), titleLabelY, 0xA4B7C9, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xC5D2DA, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        int cell = cellAt(mouseX, mouseY);
        if (cell >= 0) {
            renderCellTooltip(g, mouseX, mouseY, cell);
        } else if (menu.getSlot(0).getItem().isEmpty() && inside(mouseX, mouseY, leftPos + 19, topPos + 34, 16)) {
            g.renderTooltip(font, CMTooltips.deskWandTooltip.get(), mouseX, mouseY);
        } else if (menu.getSlot(1).getItem().isEmpty() && inside(mouseX, mouseY, leftPos + 19, topPos + 68, 16)) {
            g.renderTooltip(font, CMTooltips.deskSealTooltip.get(), mouseX, mouseY);
        }
    }

    private void renderCellTooltip(GuiGraphics g, int mouseX, int mouseY, int cell) {
        int row = cell / WandSpells.SIZE;
        int col = cell % WandSpells.SIZE;
        var loadout = WandSpells.get(menu.wand(), col);
        var seal = menu.sealAt(col, row);
        var lines = new ArrayList<Component>();
        if (!seal.isEmpty()) {
            lines.add(seal.getHoverName());
            if (row == 0) {
                loadout.spell().appendTooltip(lines, loadout.stats(minecraft.player));
                lines.add(CMTooltips.deskSelectTooltip.withColor(ChatFormatting.YELLOW));
            } else {
                var extension = CMSpellExtensions.fromSeal(seal);
                if (extension != null) extension.appendTooltip(lines);
            }
            boolean locked = row == 0 && (loadout.first() != null || loadout.second() != null);
            lines.add((locked ? CMTooltips.deskRemoveExtensionsTooltip : CMTooltips.deskRemoveTooltip)
                    .withColor(locked ? ChatFormatting.RED : ChatFormatting.YELLOW));
        } else {
            lines.add((row == 0 ? CMTooltips.deskMainTooltip : CMTooltips.deskExtensionTooltip).get(col + 1));
            if (!menu.wand().isEmpty()) {
                if (row > 0 && loadout.spell() == null) {
                    lines.add(CMTooltips.deskNeedsMainTooltip.get());
                } else {
                    var ext = row > 0 ? CMSpellExtensions.fromSeal(menu.getSlot(1).getItem()) : null;
                    lines.add((ext != null && !loadout.canInstall(ext) ? CMTooltips.deskIncompatibleTooltip : CMTooltips.deskInstallTooltip).get());
                }
            }
        }
        g.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int cell = cellAt(x, y);
        if (cell >= 0 && (button == 0 || button == 1) && minecraft != null && minecraft.gameMode != null) {
            if (menu.getCarried().isEmpty()) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, cell + (button == 1 ? WandDeskMenu.CELLS : 0));
            }
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    private int cellAt(double x, double y) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < WandSpells.SIZE; col++) {
                if (inside(x, y, leftPos + WandDeskMenu.FIRST_X + col * WandDeskMenu.SPACING_X - 2,
                        topPos + WandDeskMenu.MAIN_Y + row * WandDeskMenu.SPACING_Y - 2, 20)) return row * WandSpells.SIZE + col;
            }
        }
        return -1;
    }

    private static boolean inside(double x, double y, int left, int top, int size) {
        return x >= left && x < left + size && y >= top && y < top + size;
    }
}
