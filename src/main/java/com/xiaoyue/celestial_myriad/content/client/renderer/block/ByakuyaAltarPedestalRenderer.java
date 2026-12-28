package com.xiaoyue.celestial_myriad.content.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarCoreBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarPedestalBlockEntity;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ByakuyaAltarPedestalRenderer implements BlockEntityRenderer<ByakuyaAltarPedestalBlockEntity> {

    public ByakuyaAltarPedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ByakuyaAltarPedestalBlockEntity be, float pTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        ItemStack stack = be.getItem();
        if (stack.isEmpty()) return;
        var level = be.getLevel();
        if (level == null) return;
        float time = (float) Math.floorMod(level.getGameTime(), 40L) + pTick;

        ByakuyaAltarCoreBlockEntity core = findCore(be);
        double absorb = 0;
        BlockPos diff = BlockPos.ZERO;
        if (core != null) {
            diff = core.getBlockPos().subtract(be.getBlockPos());
            int index = core.activePedestals.indexOf(be.getBlockPos().subtract(core.getBlockPos()));
            absorb = core.getPedestalProgress(index, level.getGameTime() + (double) pTick);
        }

        pose.pushPose();
        if (absorb <= 0) {
            double height = ByakuyaAltarPedestalBlockEntity.ITEM_HEIGHT;
            if (be.getBlockState().is(CMBlocks.LEYLINE_PEDESTAL.get())) height -= 3 / 16.0;
            pose.translate(0.5, height, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(time * 9F));
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, overlay, pose, buffer, level, 0);
        } else {
            // 物品浮起飘向核心，逐渐缩小
            double px = 0.5, py = ByakuyaAltarPedestalBlockEntity.ITEM_HEIGHT, pz = 0.5;
            double cx = diff.getX() + 0.5, cy = diff.getY() + 1.3, cz = diff.getZ() + 0.5;
            double x = px + (cx - px) * absorb;
            double y = py + (cy - py) * absorb + Math.sin(absorb * Math.PI) * 0.8;
            double z = pz + (cz - pz) * absorb;
            float scale = (float) (1 - 0.6 * absorb);
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotationDegrees(time * 36F));
            pose.scale(scale, scale, scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, overlay, pose, buffer, level, 0);
        }
        pose.popPose();
    }

    @Nullable
    private static ByakuyaAltarCoreBlockEntity findCore(ByakuyaAltarPedestalBlockEntity be) {
        var level = be.getLevel();
        if (level == null || !be.getBlockState().is(CMBlocks.PEDESTAL.get())) return null;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (level.getBlockEntity(be.getBlockPos().offset(dx, 0, dz)) instanceof ByakuyaAltarCoreBlockEntity core
                        && core.isCrafting()
                        && core.craftMaterials.isEmpty()
                        && core.activePedestals.contains(be.getBlockPos().subtract(core.getBlockPos()))) {
                    return core;
                }
            }
        }
        return null;
    }
}
