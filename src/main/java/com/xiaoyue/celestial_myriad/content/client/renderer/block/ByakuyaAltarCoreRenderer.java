package com.xiaoyue.celestial_myriad.content.client.renderer.block;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarCoreBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarPedestalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeRenderTypes;
import net.minecraftforge.client.model.data.ModelData;

import java.util.LinkedHashMap;
import java.util.List;

public class ByakuyaAltarCoreRenderer implements BlockEntityRenderer<ByakuyaAltarCoreBlockEntity> {

    public static final ResourceLocation CRYSTAL = CelestialMyriad.loc("block/byakuya_altar_crystal");
    private static final ResourceLocation MOON = CelestialMyriad.loc("textures/effect/byakuya_moon.png");
    private static final ResourceLocation STAR = CelestialMyriad.loc("textures/effect/byakuya_star.png");
    private static final ResourceLocation TRAIL = CelestialMyriad.loc("textures/effect/byakuya_star_trail.png");
    private static final ResourceLocation GOLD_TRAIL = CelestialMyriad.loc("textures/effect/byakuya_gold_trail.png");
    private static final ResourceLocation FLARE = CelestialMyriad.loc("textures/effect/byakuya_flare.png");

    private static final MultiBufferSource.BufferSource EFFECTS;

    static {
        // 分开缓存各张贴图，切换星轨时不能提前绘制上一层。
        var buffers = new LinkedHashMap<RenderType, BufferBuilder>();
        for (var texture : List.of(TRAIL, GOLD_TRAIL, MOON, STAR, FLARE)) {
            buffers.put(ForgeRenderTypes.getUnlitTranslucent(texture), new BufferBuilder(2048));
        }
        EFFECTS = MultiBufferSource.immediateWithBuffers(buffers, new BufferBuilder(256));
    }

    public static void flush() {
        EFFECTS.endBatch();
    }

    public ByakuyaAltarCoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ByakuyaAltarCoreBlockEntity be, float pTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        var level = be.getLevel();
        if (level == null) return;
        var mc = Minecraft.getInstance();
        long tick = level.getGameTime();
        float time = Math.floorMod(tick, 240) + pTick;
        float progress = (float) be.getProgress(tick + (double) pTick);
        int count = be.activePedestals.size();
        float stage = progress * (count + 1);
        float pulse = be.isCrafting() ? Mth.square(Math.max(0, 1 - Math.abs(stage - Math.round(stage)) * 5)) : 0;

        // 每份材料多转一圈，结束时与待机角度衔接
        float angle = time * 1.5F + count * 360F * progress * progress;
        float scale = 0.92F + pulse * 0.1F;
        pose.pushPose();
        pose.translate(0.5, (11.5 + 0.35 * Mth.sin(time * Mth.TWO_PI / 80)) / 16, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.scale(scale, scale, scale);
        pose.translate(-0.5, -11.5 / 16, -0.5);
        var crystal = mc.getModelManager().getModel(CRYSTAL);
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffer.getBuffer(Sheets.solidBlockSheet()),
                be.getBlockState(), crystal, 1, 1, 1, LightTexture.FULL_BRIGHT, overlay, ModelData.EMPTY, null);
        pose.popPose();

        if (be.isCrafting()) {
            float end = Mth.clamp(stage - count, 0, 1);
            float spread = Math.min(1, stage * 4) * (1 - end * end);
            float radius = (0.81F + 0.1F * pulse) * spread;
            float y = 1.06F + 0.24F * end;
            float alpha = Math.min(1, spread * 3) * (0.76F + 0.24F * pulse);
            renderCircle(pose, MOON, y, radius, time * 1.5F, alpha);
            renderCircle(pose, STAR, y + 0.05F, radius * 0.76F, -time * 3F - 180F * end, alpha);
        }

        int tier = be.getAltarLevel();
        if (tier >= 2) {
            float orbit = time * 1.5F;
            float glow = 0.68F + 0.075F * Mth.sin(time * Mth.TWO_PI / 80);
            renderCircle(pose, TRAIL, 0.08F, 1.5F, -orbit * 2, glow);
            if (tier >= 3) renderCircle(pose, GOLD_TRAIL, 0.12F, 2.5F, orbit, glow * 0.83F);

            var vc = EFFECTS.getBuffer(ForgeRenderTypes.getUnlitTranslucent(FLARE));
            renderStars(pose, vc, orbit * 2, false, pulse);
            if (tier >= 3) renderStars(pose, vc, -orbit, true, pulse * 0.8F);
        }

        for (int i = 0; i < Math.min(count, be.craftMaterials.size()); i++) {
            double p = be.getPedestalProgress(i, tick + (double) pTick);
            if (p >= 1) continue;
            var off = be.activePedestals.get(i);
            double py = off.getY() + ByakuyaAltarPedestalBlockEntity.ITEM_HEIGHT;
            pose.pushPose();
            pose.translate(0.5 + off.getX() * (1 - p), py + (1.3 - py) * p + Math.sin(p * Math.PI) * 0.8,
                    0.5 + off.getZ() * (1 - p));
            pose.mulPose(Axis.YP.rotationDegrees(time * (p == 0 ? 9F : 36F)));
            float size = (float) (1 - 0.6 * p);
            pose.scale(size, size, size);
            mc.getItemRenderer().renderStatic(be.craftMaterials.get(i), ItemDisplayContext.GROUND,
                    LightTexture.FULL_BRIGHT, overlay, pose, buffer, level, 0);
            pose.popPose();
        }

        ItemStack stack = be.getItem();
        if (stack.isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5, 1.3, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(time * 9F + progress * be.craftTotal * 27F));
        mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, overlay, pose, buffer, level, 0);
        pose.popPose();
    }

    private static void renderStars(PoseStack pose, VertexConsumer vc, float angle, boolean outer, float pulse) {
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
        // 两张星轨贴图的中心线距圆心分别为24和40像素。
        float radius = outer ? 5F * 40 / 96 : 3F * 24 / 64;
        float y = outer ? 0.38F : 0.34F;
        int stars = outer ? 3 : 2;
        float step = Mth.TWO_PI / stars;
        float u = outer ? 0.5F : 0;
        for (int i = 0; i < stars; i++) {
            float head = angle * Mth.DEG_TO_RAD + i * step;
            for (int j = 0; j < 2; j++) {
                float phase = head * 5 + j * 2;
                float a = head + (outer ? 1 : -1) * j * step * 0.14F;
                float r = radius + (j == 0 ? 0 : 0.1F * Mth.sin(phase));
                float h = y + j * 0.07F + 0.035F * Mth.sin(phase);
                float size = j == 0 ? 0.17F + 0.025F * Mth.cos(phase) + 0.05F * pulse
                        : 0.065F + 0.02F * Mth.cos(phase);
                pose.pushPose();
                pose.translate(0.5F + r * Mth.cos(a), h, 0.5F + r * Mth.sin(a));
                pose.mulPose(camera);
                var mat = pose.last().pose();
                for (int k = 0; k < 4; k++) {
                    int x = k < 2 ? 0 : 1;
                    int v = k == 1 || k == 2 ? 1 : 0;
                    vc.vertex(mat, x == 0 ? -size : size, v == 0 ? size : -size, 0)
                            .color(1F, 1F, 1F, 0.86F - j * 0.2F).uv(u + x * 0.5F, v)
                            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 0, 1).endVertex();
                }
                pose.popPose();
            }
        }
    }

    private void renderCircle(PoseStack pose, ResourceLocation texture, float y, float r, float angle, float alpha) {
        pose.pushPose();
        pose.translate(0.5, y, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        var mat = pose.last().pose();
        var vc = EFFECTS.getBuffer(ForgeRenderTypes.getUnlitTranslucent(texture));
        for (int i = 0; i < 4; i++) {
            int u = i < 2 ? 0 : 1;
            int v = i == 1 || i == 2 ? 1 : 0;
            vc.vertex(mat, u == 0 ? -r : r, 0, v == 0 ? -r : r).color(1F, 1F, 1F, alpha).uv(u, v)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 1, 0).endVertex();
        }
        pose.popPose();
    }
}
