package com.xiaoyue.celestial_myriad.content.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.spell.firework.SpearOfDawnProjectile;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SpearOfDawnRenderer extends EntityRenderer<SpearOfDawnProjectile> {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/entity/spear_of_dawn.png");

    public SpearOfDawnRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(SpearOfDawnProjectile spear, float yaw, float pTick, PoseStack pose, MultiBufferSource buffer, int light) {
        if (spear.tickCount < 2 && entityRenderDispatcher.distanceToSqr(spear) < 4) return;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(spear.getYRot()));
        pose.mulPose(Axis.XP.rotationDegrees(90 - spear.getXRot() + (spear.isEmbedded() ? 18 : 0)));
        if (!spear.isEmbedded()) pose.mulPose(Axis.YP.rotationDegrees((spear.tickCount + pTick) * 8));
        var vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (int side = 0; side < 2; side++) {
            var last = pose.last();
            for (int i = 0; i < 4; i++) {
                int u = i == 1 || i == 2 ? 1 : 0;
                int v = i < 2 ? 1 : 0;
                vc.vertex(last.pose(), (u - 0.5F) * 0.75F, 0.5F - v * 3, 0)
                        .color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT).normal(last.normal(), 0, 0, 1).endVertex();
            }
            pose.mulPose(Axis.YP.rotationDegrees(90));
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SpearOfDawnProjectile spear) {
        return TEXTURE;
    }
}
