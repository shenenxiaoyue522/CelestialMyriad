package com.xiaoyue.celestial_myriad.content.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.warp.WarpAltarBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.ForgeRenderTypes;

public class WarpAltarRenderer implements BlockEntityRenderer<WarpAltarBlockEntity> {

    private static final ResourceLocation EYE = CelestialMyriad.loc("textures/effect/warp_eye.png");
    private static final ResourceLocation GLOW = CelestialMyriad.loc("textures/effect/warp_eye_glow.png");

    public WarpAltarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WarpAltarBlockEntity be, float pTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        var axis = be.getEyeAxis();
        var level = be.getLevel();
        if (axis == null || level == null) return;
        float time = Math.floorMod(level.getGameTime() + be.getBlockPos().hashCode(), 240) + pTick;
        // 每6秒眨眼一次，合眼快，睁眼稍慢。
        float blink = time % 120;
        int frame = Mth.clamp((int) Math.min(blink * 1.5F, 10 - blink), 0, 5);
        float brightness = 0.88F + 0.12F * Mth.sin(time * Mth.TWO_PI / 40);

        pose.pushPose();
        pose.translate(0.5, 2.55 + 0.08 * Mth.sin(time * Mth.TWO_PI / 80), 0.5);
        if (axis == Direction.Axis.Z) pose.mulPose(Axis.YP.rotationDegrees(90));
        // 眼睛主体写入深度，半透明光晕不遮挡后方的水和云。
        draw(pose, buffer.getBuffer(ForgeRenderTypes.getUnlitTranslucent(EYE)), frame, brightness, 1);
        draw(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(GLOW, false)), frame, 1, brightness);
        pose.popPose();
    }

    private static void draw(PoseStack pose, VertexConsumer vc, int frame, float brightness, float alpha) {
        var mat = pose.last().pose();
        for (int i = 0; i < 4; i++) {
            int u = i < 2 ? 0 : 1;
            int v = i == 1 || i == 2 ? 1 : 0;
            vc.vertex(mat, u == 0 ? -1.25F : 1.25F, v == 0 ? 0.9375F : -0.9375F, 0)
                    .color(brightness, brightness, brightness, alpha).uv(u, (frame + v) / 6F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
        }
    }
}
