package com.xiaoyue.celestial_myriad.content.client.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.content.magic.WandSpells;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class SpellOverlay implements IGuiOverlay {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/gui/spell_bar.png");
    private static final ResourceLocation CHARGE = CelestialMyriad.loc("textures/gui/charge_bar.png");
    private static final int SIZE = 23;
    private static final int STEP = 24;

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || player.isSpectator() || mc.options.hideGui || mc.screen != null) return;
        var wand = WandSpells.held(player);
        if (wand.isEmpty()) return;

        int x = width - SIZE - 2;
        int bottom = height - 2;
        int hotbarRight = width / 2 + 91;
        int side = 0;
        if (player.getMainArm() == HumanoidArm.LEFT && !player.getOffhandItem().isEmpty()) side = 29;
        if (player.getMainArm() == HumanoidArm.RIGHT && mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) side = 24;
        if (x < hotbarRight + 4) bottom -= gui.rightHeight + 4;
        else if (x < hotbarRight + side + 4) bottom -= 27;
        bottom = Math.max(bottom, SIZE + (WandSpells.SIZE - 1) * STEP);

        gui.setupOverlayRenderState(true, false);
        int selected = WandSpells.selected(wand);
        var spell = WandSpells.active(wand).spell();
        if (player.getUseItem() == wand && spell != null && spell.chargeTicks() > 0) {
            int left = width / 2 - 20;
            int top = height / 2 + 14;
            int age = player.getTicksUsingItem();
            int duration = spell.chargeTicks();
            g.blit(CHARGE, left, top, 0, age >= duration ? 16 : 0, 40, 8, 40, 24);
            if (age < duration) {
                int progress = (int) ((age + partialTick) * 28 / duration);
                if (progress > 0) g.blit(CHARGE, left + 6, top + 2, 6, 10, progress, 3, 40, 24);
            }
        }
        for (int i = 0; i < WandSpells.SIZE; i++) {
            int y = bottom - SIZE - i * STEP;
            var loadout = WandSpells.get(wand, i);
            boolean active = loadout.spell() != null && selected == i;
            int u = active ? 24 : 0;
            g.blit(TEXTURE, x, y, u, 0, SIZE, SIZE, 64, 32);
            if (loadout.spell() != null) {
                var seal = loadout.spell().seal().getDefaultInstance();
                g.renderItem(seal, x + 2, y + 2);
                g.renderItemDecorations(mc.font, seal, x + 2, y + 2);
            }
            g.drawString(mc.font, Integer.toString(i + 1), x + 16, y + 1, active ? 0xFFE5A4 : 0xA2B3C7, true);
            pip(g, x + 6, y + 19, loadout.first());
            pip(g, x + 13, y + 19, loadout.second());
        }
        RenderSystem.disableBlend();
    }

    private static void pip(GuiGraphics g, int x, int y, SpellExtension extension) {
        if (extension != null) g.fill(x, y, x + 4, y + 2, 0xFF000000 | extension.color);
    }
}
