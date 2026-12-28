package com.xiaoyue.celestial_myriad.content.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.spell.lightning.SkyPiercingDragonLightningProjectile;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;

public class SkyPiercingDragonLightningRenderer extends EntityRenderer<SkyPiercingDragonLightningProjectile> {

    private static final ResourceLocation TEXTURE = CelestialMyriad.loc("textures/entity/sky_piercing_dragon_lightning.png");

    public SkyPiercingDragonLightningRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(SkyPiercingDragonLightningProjectile spear, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        var motion = spear.getDeltaMovement();
        var camera = entityRenderDispatcher.camera;
        float distance = (float) camera.getPosition().distanceTo(spear.getPosition(partial));
        if (distance < 0.6F || motion.lengthSqr() < 1.0E-8) return;

        float heading = (float) Mth.atan2(motion.x, motion.z);
        float pitch = (float) Mth.atan2(motion.y, motion.horizontalDistance());
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotationYXZ(heading, Mth.HALF_PI - pitch, 0));
        // 第一人称从持杖侧送出枪尾，枪尖始终对准弹道。
        if (!camera.isDetached() && camera.getEntity() instanceof Player player && spear.getOwner() == player) {
            float launch = Mth.clamp((10 - distance) / 5, 0, 1);
            int side = player.getMainArm() == HumanoidArm.RIGHT ? -1 : 1;
            pose.mulPose(Axis.ZP.rotationDegrees(side * 6 * launch));
            pose.mulPose(Axis.XP.rotationDegrees(-4 * launch));
        }
        float scale = Math.min(1, distance / 6.5F);
        pose.scale(scale, scale, scale);
        pose.mulPose(Axis.YP.rotationDegrees(45));
        var vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (int i = 0; i < 2; i++) {
            vertex(vc, pose, -0.5F, -5, 0, 0, 1);
            vertex(vc, pose, 0.5F, -5, 0, 1, 1);
            vertex(vc, pose, 0.5F, 0, 0, 1, 0);
            vertex(vc, pose, -0.5F, 0, 0, 0, 0);
            pose.mulPose(Axis.YP.rotationDegrees(90));
        }
        // 从正后方看也能看到枪尾的晶体。
        vertex(vc, pose, -0.14F, -4.5F, -0.14F, 0.25F, 0.85F);
        vertex(vc, pose, 0.14F, -4.5F, -0.14F, 0.75F, 0.85F);
        vertex(vc, pose, 0.14F, -4.5F, 0.14F, 0.75F, 0.95F);
        vertex(vc, pose, -0.14F, -4.5F, 0.14F, 0.25F, 0.95F);
        pose.popPose();
    }

    private static void vertex(VertexConsumer vc, PoseStack pose, float x, float y, float z, float u, float v) {
        var last = pose.last();
        vc.vertex(last.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(last.normal(), 0, 0, 1).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(SkyPiercingDragonLightningProjectile spear) {
        return TEXTURE;
    }
}
