package com.xiaoyue.celestial_myriad.content.client.screen;

import com.xiaoyue.celestial_core.register.CCItems;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonBlessing;
import com.xiaoyue.celestial_myriad.content.menu.MoonAltarMenu;
import com.xiaoyue.celestial_myriad.content.network.MoonBlessingPayload;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.registries.ForgeRegistries;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MoonAltarScreen extends AbstractContainerScreen<MoonAltarMenu> {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/moon_altar.png");
    private static final int ROWS = 6;
    private final DecimalFormat format = new DecimalFormat("0.######", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private final List<String> keys = new ArrayList<>();
    private CompoundTag values;
    private Button prev, next, confirm;
    private int page;
    private String selected;

    public MoonAltarScreen(MoonAltarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 246;
        imageHeight = 232;
    }

    @Override
    protected void init() {
        super.init();
        prev = addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1))
                .bounds(leftPos + 10, topPos + 109, 20, 20).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1))
                .bounds(leftPos + 146, topPos + 109, 20, 20).build());
        confirm = addRenderableWidget(Button.builder(CMTooltips.moonConfirmTooltip.get(), b -> {
            if (selected != null) CelestialMyriad.HANDLER.toServer(new MoonBlessingPayload(menu.containerId, selected));
        }).bounds(leftPos + 174, topPos + 109, 62, 20).build());
        confirm.active = false;
    }

    private void turn(int delta) {
        int target = page + delta;
        if (target < 0 || target * ROWS >= keys.size()) return;
        page = target;
        selected = null;
    }

    private String attributeAt(double x, double y) {
        if (x < leftPos + 11 || x >= leftPos + 165 || y < topPos + 24 || y >= topPos + 24 + ROWS * 14) return null;
        int i = page * ROWS + (int) (y - topPos - 24) / 14;
        return i < keys.size() ? keys.get(i) : null;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        var key = attributeAt(x, y);
        if (key != null && button == 0) {
            selected = key;
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        if (isHovering(10, 23, 156, 106, x, y)) {
            turn(delta > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(x, y, delta);
    }

    private Component status() {
        if (menu.count.get() >= MoonBlessing.LIMIT) return CMTooltips.moonLimitTooltip.get();
        if (menu.fullMoon.get() == 0) return CMTooltips.moonWaitTooltip.get();
        if (menu.used.get() != 0) return CMTooltips.moonUsedTooltip.get();
        if (!menu.getSlot(0).hasItem()) return CMTooltips.moonFragmentTooltip.get();
        if (selected == null) return CMTooltips.moonSelectTooltip.get();
        if (preview(selected) == values.getDouble(selected)) return CMTooltips.moonUnchangedTooltip.get();
        return CMTooltips.moonReadyTooltip.get();
    }

    private static Attribute attribute(String key) {
        return ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(key));
    }

    private Component name(String key) {
        var attr = attribute(key);
        return attr == null ? Component.literal(key) : Component.translatableWithFallback(attr.getDescriptionId(), key);
    }

    private double preview(String key) {
        var attr = attribute(key);
        double value = values.getDouble(key) * (1 + MoonBlessing.BONUS);
        return attr == null ? value : attr.sanitizeValue(value);
    }

    private void centered(GuiGraphics g, Component text, int x, int y, int width, int color) {
        String s = text.getString();
        if (font.width(s) > width) s = font.plainSubstrByWidth(s, width - font.width("…")) + "…";
        g.drawString(font, s, x - font.width(s) / 2, y, color, false);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        if (values != menu.attributes) {
            values = menu.attributes;
            keys.clear();
            keys.addAll(values.getAllKeys());
            keys.sort(String::compareTo);
            page = Math.min(page, Math.max(0, (keys.size() - 1) / ROWS));
            if (selected != null && !values.contains(selected)) selected = null;
        }
        prev.active = page > 0;
        next.active = (page + 1) * ROWS < keys.size();
        confirm.active = selected != null && menu.fullMoon.get() == 1 && menu.used.get() == 0
                && menu.count.get() < MoonBlessing.LIMIT && menu.getSlot(0).hasItem();
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawCenteredString(font, title, 123, 8, 0xFFE9AD);
        var hover = attributeAt(mouseX, mouseY);
        for (int row = 0; row < ROWS && page * ROWS + row < keys.size(); row++) {
            var key = keys.get(page * ROWS + row);
            int y = 24 + row * 14;
            boolean active = key.equals(selected);
            if (active || key.equals(hover)) g.fill(11, y, 165, y + 13, active ? 0xFF3C597B : 0xFF303F60);
            if (active) g.fill(11, y, 13, y + 13, 0xFFFFDA88);
            var value = format.format(values.getDouble(key));
            if (font.width(value) > 56) value = font.plainSubstrByWidth(value, 48) + "…";
            int x = 161 - font.width(value);
            var label = name(key).getString();
            if (font.width(label) > x - 21) label = font.plainSubstrByWidth(label, x - 29) + "…";
            g.drawString(font, label, 16, y + 3, active ? 0xFFE4A2 : 0xE0E7FF, false);
            g.drawString(font, value, x, y + 3, 0x94E7FF, false);
        }
        g.drawCenteredString(font, (page + 1) + " / " + Math.max(1, (keys.size() + ROWS - 1) / ROWS), 88, 115, 0xBECDED);
        centered(g, CMTooltips.moonCountTooltip.get(menu.count.get(), MoonBlessing.LIMIT), 205, 68, 68, 0xFADE9F);
        for (int i = 0; i < MoonBlessing.LIMIT; i++) {
            int x = 176 + i * 6;
            g.fill(x, 81, x + 4, 85, i < menu.count.get() ? 0xFFFFDF92 : 0xFF485275);
        }
        var result = selected == null ? "×1.05" : "→ " + format.format(preview(selected));
        centered(g, Component.literal(result), 205, 93, 62, 0xA1EBFF);
        int color = !confirm.active ? 0xE0DCFF : preview(selected) == values.getDouble(selected) ? 0xFFCE82 : 0xA8F2D3;
        centered(g, status(), 123, 134, 224, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (!menu.getCarried().isEmpty()) return;
        if (hoveredSlot == menu.getSlot(0) && !hoveredSlot.hasItem()) {
            g.renderTooltip(font, CCItems.CELESTIAL_FRAGMENT.get().getDescription(), mouseX, mouseY);
        }
        var key = attributeAt(mouseX, mouseY);
        if (key == null) return;
        var lines = new ArrayList<Component>();
        lines.add(name(key));
        double current = values.getDouble(key);
        double result = preview(key);
        lines.add(CMTooltips.moonPreviewTooltip.get(format.format(current), format.format(result)));
        if (result == current) lines.add(CMTooltips.moonUnchangedTooltip.withColor(ChatFormatting.GOLD));
        lines.add(Component.literal(key).withStyle(ChatFormatting.DARK_GRAY));
        g.renderComponentTooltip(font, lines, mouseX, mouseY);
    }
}
