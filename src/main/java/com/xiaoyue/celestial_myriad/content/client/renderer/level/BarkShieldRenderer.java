package com.xiaoyue.celestial_myriad.content.client.renderer.level;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.model.data.ModelData;

public class BarkShieldRenderer {

    public static final ResourceLocation SHIELD = CelestialMyriad.loc("effect/bark_shield");

    public static void render(PoseStack pose, Camera camera, float pTick) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var buffers = mc.renderBuffers().bufferSource();
        for (var player : mc.level.players()) {
            if (!player.isAlive() || player.isSpectator() || player.isInvisibleTo(mc.player)) continue;
            int count = PlayerMana.get(player).barkShieldExpiry.size();
            if (count <= 0) continue;
            var pos = player.getPosition(pTick).subtract(camera.getPosition());
            if (pos.lengthSqr() > 64 * 64) continue;
            boolean firstPerson = camera.getEntity() == player && !camera.isDetached();
            float height = firstPerson ? player.getEyeHeight() - 0.85F : player.getBbHeight() * 0.56F;
            float size = firstPerson ? 0.52F : 0.78F;
            float time = player.tickCount + pTick;
            int light = mc.getEntityRenderDispatcher().getPackedLightCoords(player, pTick);
            var model = mc.getModelManager().getModel(SHIELD);
            var vc = buffers.getBuffer(Sheets.cutoutBlockSheet());
            for (int i = 0; i < count; i++) {
                float angle = time * 0.055F + Mth.TWO_PI * i / count;
                pose.pushPose();
                pose.translate(pos.x, pos.y + height + 0.06 * Mth.sin(time * 0.13F + angle), pos.z);
                pose.mulPose(Axis.YP.rotation(angle));
                pose.translate(0, 0, 0.88);
                pose.scale(size, size, size);
                pose.translate(-0.5, -0.5, -0.5);
                mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), vc, null, model,
                        1, 1, 1, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                pose.popPose();
            }
        }
        buffers.endBatch(Sheets.cutoutBlockSheet());
    }
}
