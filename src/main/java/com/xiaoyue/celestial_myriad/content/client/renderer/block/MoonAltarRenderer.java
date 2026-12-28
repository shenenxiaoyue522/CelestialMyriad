package com.xiaoyue.celestial_myriad.content.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonAltarBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonBlessing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.ForgeRenderTypes;
import net.minecraftforge.client.model.data.ModelData;

public class MoonAltarRenderer implements BlockEntityRenderer<MoonAltarBlockEntity> {

    public static final ResourceLocation CRESCENT = CelestialMyriad.loc("block/moon_crescent");
    private static final ResourceLocation DIAL = CelestialMyriad.loc("textures/effect/moon_dial.png");
    private static final ResourceLocation HALO = CelestialMyriad.loc("textures/effect/moon_halo.png");
    private static final ResourceLocation PHASES = CelestialMyriad.loc("textures/effect/moon_phases.png");

    public MoonAltarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MoonAltarBlockEntity be, float pTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        var level = be.getLevel();
        if (level == null || !be.isComplete()) return;
        var mc = Minecraft.getInstance();
        float time = (Math.floorMod(level.getGameTime(), 160) + pTick) * Mth.TWO_PI / 160;
        boolean full = MoonBlessing.fullMoon(level);

        var model = mc.getModelManager().getModel(CRESCENT);
        var vc = buffer.getBuffer(Sheets.solidBlockSheet());
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(45 + i * 90));
            pose.translate(Math.sqrt(8) - 0.5, -0.95 + 0.04 * Mth.sin(time * 2 + i * Mth.PI), -0.5);
            mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), vc, be.getBlockState(), model,
                    1, 1, 1, LightTexture.FULL_BRIGHT, overlay, ModelData.EMPTY, null);
            pose.popPose();
        }

        pose.pushPose();
        pose.translate(0, -0.495, 0);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        draw(pose, buffer.getBuffer(ForgeRenderTypes.getUnlitTranslucent(DIAL)), 1.5F, 0, 1, 1);
        pose.popPose();

        pose.translate(0, 2.95 + 0.08 * Mth.sin(time), 0);
        pose.mulPose(mc.gameRenderer.getMainCamera().rotation());
        float glow = full ? 0.95F + 0.05F * Mth.sin(time * 4) : 0.8F;
        draw(pose, buffer.getBuffer(ForgeRenderTypes.getUnlitTranslucent(HALO)), 1.68F, 0, 1, glow);
        draw(pose, buffer.getBuffer(ForgeRenderTypes.getUnlitTranslucent(PHASES)), 0.84F, level.getMoonPhase(), 8, full ? 1 : 0.88F);
        pose.popPose();
    }

    private static void draw(PoseStack pose, VertexConsumer vc, float radius, int frame, int frames, float brightness) {
        var mat = pose.last().pose();
        for (int i = 0; i < 4; i++) {
            int u = i < 2 ? 0 : 1;
            int v = i == 1 || i == 2 ? 1 : 0;
            vc.vertex(mat, u == 0 ? -radius : radius, v == 0 ? radius : -radius, 0)
                    .color(brightness, brightness, brightness, 1F).uv(u, (frame + v) / (float) frames)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        }
    }
}
