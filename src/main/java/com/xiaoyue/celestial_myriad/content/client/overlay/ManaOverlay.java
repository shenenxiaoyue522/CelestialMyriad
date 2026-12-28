package com.xiaoyue.celestial_myriad.content.client.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.register.CMAttributes;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class ManaOverlay implements IGuiOverlay {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/mana.png");
    private static final int WIDTH = 116;
    private static final int HEIGHT = 22;
    private static final int BAR_X = 22;
    private static final int BAR_Y = 12;
    private static final int BAR_WIDTH = 90;
    private static final int BAR_HEIGHT = 5;
    private static final int FRAME_X = 19;

    private Player lastPlayer;
    private long lastTime;
    private double displayed;

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || player.isSpectator() || mc.options.hideGui || mc.screen instanceof ChatScreen) return;
        PlayerMana mana = PlayerMana.get(player);
        double max = player.getAttributeValue(CMAttributes.MAX_MANA.get());
        if (!Double.isFinite(max) || max <= 0) return;
        double cur = Double.isFinite(mana.mana) ? Mth.clamp(mana.mana, 0, max) : 0;
        double ratio = cur / max;

        long time = Util.getMillis();
        if (player != lastPlayer || time - lastTime > 250) {
            displayed = ratio;
        } else {
            displayed = Mth.lerp(1 - Math.exp(-(time - lastTime) / 80.0), displayed, ratio);
            if (Math.abs(displayed - ratio) < 0.5 / BAR_WIDTH) displayed = ratio;
        }
        lastPlayer = player;
        lastTime = time;

        int x = 8;
        int y = height - HEIGHT;
        int hotbarLeft = width / 2 - 91;
        if (!player.getOffhandItem().isEmpty() && player.getMainArm() == HumanoidArm.RIGHT) hotbarLeft -= 29;
        int available = hotbarLeft - x - 4;
        // 优先缩短横条，极窄时才抬高避让快捷栏。
        if (available < 20) {
            y = Math.max(2, height - gui.leftHeight - HEIGHT - 6);
            available = Math.min(WIDTH, width - x);
        }
        int start = available < 54 ? FRAME_X : 0;
        int barWidth = Math.min(BAR_WIDTH, available - (WIDTH - BAR_WIDTH - start));
        if (barWidth <= 0) return;
        int barX = x + BAR_X - start;
        int end = barX + barWidth;

        boolean low = ratio <= 0.2;
        int filled = Mth.clamp((int) Math.round(barWidth * displayed), 0, barWidth);
        gui.setupOverlayRenderState(true, false);
        g.blit(TEXTURE, x, y, start, 0, BAR_X - start + barWidth, HEIGHT, 128, 64);
        g.blit(TEXTURE, end, y, BAR_X + BAR_WIDTH, 0, WIDTH - BAR_X - BAR_WIDTH, HEIGHT, 128, 64);
        if (filled > 0) {
            g.blit(TEXTURE, barX, y + BAR_Y, 0, low ? 32 : 24, filled, BAR_HEIGHT, 128, 64);
        }
        g.blit(TEXTURE, barX, y + BAR_Y, 0, 56, barWidth, BAR_HEIGHT, 128, 64);
        if (low && start == 0) {
            g.blit(TEXTURE, x, y, 96, 24, 20, HEIGHT, 128, 64);
        } else if (start == 0 && cur >= max) {
            int frame = player.tickCount / 8 % 4;
            g.blit(TEXTURE, x + 12, y + 5, frame * 6, 48, 5, 5, 128, 64);
        }
        String value = String.valueOf(Mth.floor(cur));
        String text = value + " / " + Mth.ceil(max);
        int textWidth = mc.font.width(text);
        if (textWidth > barWidth) {
            text = value;
            textWidth = mc.font.width(text);
        }
        if (textWidth <= barWidth) {
            g.drawString(mc.font, text, end - textWidth, y + 1, low ? 0xF0B56A : 0xDBEDF1, true);
        }
        RenderSystem.disableBlend();
    }
}
