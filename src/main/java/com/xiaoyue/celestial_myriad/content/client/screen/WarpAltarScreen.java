package com.xiaoyue.celestial_myriad.content.client.screen;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.content.menu.WarpAltarMenu;
import com.xiaoyue.celestial_myriad.content.network.WarpPayload;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

public class WarpAltarScreen extends AbstractContainerScreen<WarpAltarMenu> {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/warp_altar.png");
    private static final int FIELD_WIDTH = 48;
    private final EditBox[] fields = new EditBox[3];
    private Button button;
    private BlockPos target;
    private int failures, warningTicks;

    public WarpAltarScreen(WarpAltarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = imageHeight = 200;
    }

    @Override
    protected void init() {
        super.init();
        var pos = minecraft.player.blockPosition();
        int[] coords = {pos.getX(), pos.getY(), pos.getZ()};
        for (int i = 0; i < 3; i++) {
            String value = fields[i] == null ? String.valueOf(coords[i]) : fields[i].getValue();
            var field = new EditBox(font, leftPos + 18 + 62 * i, topPos + 54, FIELD_WIDTH, 11,
                    Component.literal("XYZ".substring(i, i + 1)));
            field.setBordered(false);
            field.setFilter(s -> s.matches("-?[0-9]{0,8}"));
            field.setValue(value);
            field.setResponder(s -> updateTarget());
            fields[i] = addRenderableWidget(field);
        }
        button = addRenderableWidget(Button.builder(CMTooltips.warpTravelTooltip.get(), b -> {
            if (target != null) CelestialMyriad.HANDLER.toServer(new WarpPayload(menu.containerId, target));
        }).bounds(leftPos + 129, topPos + 72, 60, 20).build());
        updateTarget();
    }

    private void updateTarget() {
        warningTicks = 0;
        target = null;
        for (var field : fields) {
            if (field.getValue().isEmpty() || field.getValue().equals("-")) return;
        }
        var pos = new BlockPos(Integer.parseInt(fields[0].getValue()), Integer.parseInt(fields[1].getValue()),
                Integer.parseInt(fields[2].getValue()));
        if (WarpAltarMenu.inBounds(minecraft.level, pos)) target = pos;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        for (var field : fields) field.tick();
        if (warningTicks > 0) warningTicks--;
        if (failures != menu.failures.get()) {
            failures = menu.failures.get();
            warningTicks = 60;
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (getFocused() instanceof EditBox field && key != GLFW.GLFW_KEY_ESCAPE && key != GLFW.GLFW_KEY_TAB) {
            return field.keyPressed(key, scan, mods) || field.canConsumeInput();
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawCenteredString(font, title, 100, 8, 0xFFE3AC);
        g.drawString(font, playerInventoryTitle, 19, 102, 0xCEC2E4, false);
        for (int i = 0; i < 3; i++) {
            int x = fields[i].getX() - leftPos;
            g.drawString(font, "XYZ".substring(i, i + 1), x - 10, 54, 0x70E5D3, false);
            if (fields[i].isFocused()) g.fill(x - 1, 66, x + FIELD_WIDTH, 67, 0xFF77E9DB);
        }

        int cost = target == null ? 0 : WarpAltarMenu.cost(minecraft.player, target);
        int mana = (int) PlayerMana.get(minecraft.player).availableMana();
        boolean pearl = menu.getSlot(0).hasItem();
        button.active = pearl && cost > 0 && cost <= mana;
        Component status;
        if (!pearl) status = CMTooltips.warpPearlTooltip.get();
        else if (target == null) status = CMTooltips.warpInvalidTooltip.get();
        else if (cost > mana) status = CMTooltips.warpManaTooltip.get(cost - mana);
        else if (warningTicks > 0) status = CMTooltips.warpUnsafeTooltip.get();
        else status = CMTooltips.warpReadyTooltip.get();
        g.drawString(font, status, 44, 28, pearl && (target == null || cost > mana || warningTicks > 0) ? 0xFF988C : 0xD5C9ED, false);
        var price = CMTooltips.warpCostTooltip.get(target == null ? "-" : cost, mana);
        if (font.width(price) > 108) price = Component.literal(cost + " / " + mana);
        g.drawString(font, price, 13, 78, cost > mana ? 0xFF988C : 0x81EBDD, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (hoveredSlot == menu.getSlot(0) && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            g.renderTooltip(font, CMItems.WARP_PEARL.get().getDescription(), mouseX, mouseY);
        }
    }
}
