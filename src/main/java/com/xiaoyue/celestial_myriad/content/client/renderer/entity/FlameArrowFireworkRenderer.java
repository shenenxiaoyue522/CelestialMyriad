package com.xiaoyue.celestial_myriad.content.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.xiaoyue.celestial_myriad.content.magic.spell.firework.FlameArrowFireworkProjectile;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;

public class FlameArrowFireworkRenderer extends EntityRenderer<FlameArrowFireworkProjectile> {

    private final ItemRenderer itemRenderer;

    public FlameArrowFireworkRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(FlameArrowFireworkProjectile rocket, float yaw, float pTick, PoseStack pose, MultiBufferSource buffer, int light) {
        var motion = rocket.getDeltaMovement();
        var view = entityRenderDispatcher.camera.getPosition().subtract(rocket.getPosition(pTick));
        if (rocket.tickCount < 2 && view.lengthSqr() < 0.25) return;

        // 火箭头沿模型的 Y 轴，只绕弹道转动贴图来面向观察者
        float heading = (float) Mth.atan2(motion.x, motion.z);
        float pitch = (float) Mth.atan2(motion.y, motion.horizontalDistance());
        var rotation = new Quaternionf().rotationYXZ(heading, Mth.HALF_PI - pitch, 0);
        var local = rotation.transformInverse(view.toVector3f());
        pose.pushPose();
        pose.mulPose(rotation.rotateY((float) Mth.atan2(local.x, local.z)));
        pose.scale(0.6F, 0.6F, 2F);
        pose.translate(-0.5F / 16, 0.5F / 16, 0);
        itemRenderer.renderStatic(rocket.getItem(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                pose, buffer, rocket.level(), rocket.getId());
        pose.popPose();
        super.render(rocket, yaw, pTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FlameArrowFireworkProjectile rocket) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
