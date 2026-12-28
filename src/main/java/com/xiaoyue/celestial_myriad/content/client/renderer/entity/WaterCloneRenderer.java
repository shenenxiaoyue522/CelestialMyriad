package com.xiaoyue.celestial_myriad.content.client.renderer.entity;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.xiaoyue.celestial_myriad.content.magic.spell.tide.WaterClone;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.Util;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.model.pipeline.VertexConsumerWrapper;

import java.util.function.Function;

public class WaterCloneRenderer extends MobRenderer<WaterClone, PlayerModel<WaterClone>> {

    private static final Function<RenderType, RenderType> WATER = Util.memoize(WaterLayer::new);
    private final PlayerModel<WaterClone> normal, slim;

    public WaterCloneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.45F);
        normal = model;
        slim = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffer, int light, WaterClone clone, float swing,
                               float amount, float pTick, float age, float yaw, float pitch) {
                renderArmWithItem(clone, CMItems.WAND.get().getDefaultInstance(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                        HumanoidArm.RIGHT, pose, buffer, light);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(WaterClone clone) {
        if (clone.getOwner() instanceof AbstractClientPlayer player) return player.getSkinTextureLocation();
        return DefaultPlayerSkin.getDefaultSkin(clone.getOwnerUUID() == null ? clone.getUUID() : clone.getOwnerUUID());
    }

    @Override
    public void render(WaterClone clone, float yaw, float pTick, PoseStack pose, MultiBufferSource buffer, int light) {
        MultiBufferSource water = type -> {
            if (type.format() != DefaultVertexFormat.NEW_ENTITY || type.mode() != VertexFormat.Mode.QUADS) return buffer.getBuffer(type);
            return new VertexConsumerWrapper(buffer.getBuffer(WATER.apply(type))) {
                @Override
                public VertexConsumer color(int r, int g, int b, int a) {
                    return super.color(r * 3 / 10, g * 4 / 5, b, a * 3 / 5);
                }
            };
        };
        model = clone.getOwner() instanceof AbstractClientPlayer player && "slim".equals(player.getModelName()) ? slim : normal;
        model.rightArmPose = HumanoidModel.ArmPose.ITEM;
        super.render(clone, yaw, pTick, pose, water, light);
    }

    private static class WaterLayer extends RenderType {

        private WaterLayer(RenderType type) {
            super("water_clone", type.format(), type.mode(), type.bufferSize(), false, true, () -> {
                type.setupRenderState();
                TRANSLUCENT_TRANSPARENCY.setupRenderState();
            }, () -> {
                TRANSLUCENT_TRANSPARENCY.clearRenderState();
                type.clearRenderState();
            });
        }
    }
}
