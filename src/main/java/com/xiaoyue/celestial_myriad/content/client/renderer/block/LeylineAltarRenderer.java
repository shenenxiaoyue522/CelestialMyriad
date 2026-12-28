package com.xiaoyue.celestial_myriad.content.client.renderer.block;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.leyline.LeylineAltarBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.ForgeRenderTypes;

public class LeylineAltarRenderer implements BlockEntityRenderer<LeylineAltarBlockEntity> {

    private static final ResourceLocation BLOOM = CelestialMyriad.loc("textures/effect/leyline_bloom.png");
    private static final MultiBufferSource.BufferSource EFFECTS = MultiBufferSource.immediate(new BufferBuilder(2048));

    public LeylineAltarRenderer(BlockEntityRendererProvider.Context context) {
    }

    // 水面绘制完成后再混合叶脉，避免后方的水覆盖半透明像素。
    public static void flush() {
        EFFECTS.endBatch();
    }

    @Override
    public void render(LeylineAltarBlockEntity be, float pTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        var level = be.getLevel();
        if (level == null || !be.isComplete()) return;

        float phase = (Math.floorMod(level.getGameTime() + be.getBlockPos().hashCode(), 80) + pTick) / 80F;
        float bloom = 0.5F + 0.5F * Mth.cos(phase * Mth.TWO_PI);
        float rise = Math.max(0, phase * 2 - 1);
        float distance = 1.45F - phase * 1.25F;
        float height = 0.08F + 1.12F * rise * rise * (3 - 2 * rise);
        float glow = Math.min(1, Math.min(phase, 1 - phase) * 8);
        var vc = EFFECTS.getBuffer(ForgeRenderTypes.getUnlitTranslucent(BLOOM));
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i * 90));
            pose.translate(0.5, 0.025, 0);
            renderQuad(pose, vc, 1, 0, 0, 0.72F - 0.32F * bloom);
            pose.popPose();

            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i * 90 + 45));
            pose.translate(0.04, 1.02, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(63 - 42 * bloom));
            renderQuad(pose, vc, 0.48F, 0.5F, 0, 0.7F + 0.2F * bloom);
            pose.popPose();

            if (glow <= 0) continue;
            float angle = i * Mth.HALF_PI;
            pose.pushPose();
            pose.translate(distance * Mth.cos(angle), height, distance * Mth.sin(angle));
            renderGem(pose, vc, 0.26F, 0, glow);
            pose.popPose();
        }
        pose.translate(0, 1.24 + 0.09 * bloom, 0);
        renderGem(pose, vc, 0.32F, 0.5F, 0.8F + 0.2F * bloom);
        pose.popPose();
    }

    private static void renderGem(PoseStack pose, VertexConsumer vc, float size, float u, float alpha) {
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.translate(-size / 2, 0, 0);
        renderQuad(pose, vc, size, u, 0.5F, alpha);
    }

    private static void renderQuad(PoseStack pose, VertexConsumer vc, float size, float u, float v, float alpha) {
        var mat = pose.last().pose();
        for (int i = 0; i < 4; i++) {
            int x = i < 2 ? 0 : 1;
            int z = i == 1 || i == 2 ? 1 : 0;
            vc.vertex(mat, x * size, 0, (z - 0.5F) * size).color(1F, 1F, 1F, alpha).uv(u + x * 0.5F, v + z * 0.5F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 1, 0).endVertex();
        }
    }
}
