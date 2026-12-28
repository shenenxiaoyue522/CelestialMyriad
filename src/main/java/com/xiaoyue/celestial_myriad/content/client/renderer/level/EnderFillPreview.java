package com.xiaoyue.celestial_myriad.content.client.renderer.level;

import com.mojang.blaze3d.vertex.PoseStack;
import com.xiaoyue.celestial_myriad.content.item.EnderFillWand;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class EnderFillPreview {

    public static void render(PoseStack pose, Vec3 camera, Frustum frustum) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var level = mc.level;
        if (level == null || player == null || player.isSpectator() || !player.mayBuild() || mc.options.hideGui) return;
        var wand = player.getMainHandItem();
        if (!wand.is(CMItems.ENDER_FILL_WAND.get())) return;

        var tag = EnderFillWand.selection(level, wand);
        var blocks = player.getOffhandItem();
        boolean material = EnderFillWand.isMaterial(blocks);
        BlockPos target = null;
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            target = hit.getBlockPos().relative(hit.getDirection());
        }
        if (tag == null && (!material || target == null || player.isShiftKeyDown())) return;
        var start = tag == null ? target : BlockPos.of(tag.getLong("Start"));
        boolean resume = tag != null && tag.contains("End");
        var end = resume ? BlockPos.of(tag.getLong("End")) : target;
        if (end == null) end = start;
        var bounds = new AABB(start).minmax(new AABB(end));
        if (!frustum.isVisible(bounds)) return;
        var lines = mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        if (EnderFillWand.checkArea(level, start, end) != null) {
            var box = bounds.move(-camera.x, -camera.y, -camera.z);
            LevelRenderer.renderLineBox(pose, lines, box, 1, 0.2F, 0.25F, 0.9F);
            return;
        }

        var state = material ? ((BlockItem) blocks.getItem()).getBlock().defaultBlockState() : null;
        var collision = CollisionContext.of(player);
        var entities = level.getEntitiesOfClass(Entity.class, bounds, e -> e.blocksBuilding);
        int available = material ? blocks.getCount() : 0;
        if (material && player.getAbilities().instabuild) available = Integer.MAX_VALUE;
        int next = resume ? tag.getInt("Next") : 0;
        int index = 0;
        cells:
        for (var pos : BlockPos.betweenClosed(start, end)) {
            if (index++ < next || !EnderFillWand.canFill(level, pos)) continue;
            var box = new AABB(pos);
            if (state != null) {
                for (var entity : entities) {
                    if (entity.getBoundingBox().intersects(box) && !level.isUnobstructed(state, pos, collision)) continue cells;
                }
            }
            boolean enough = available-- > 0;
            if (!frustum.isVisible(box)) continue;
            box = box.move(-camera.x, -camera.y, -camera.z);
            float alpha = pos.equals(start) || pos.equals(end) ? 0.95F : 0.35F;
            if (enough) LevelRenderer.renderLineBox(pose, lines, box, 0.15F, 1, 0.85F, alpha);
            else LevelRenderer.renderLineBox(pose, lines, box, 1, 0.6F, 0.12F, alpha);
        }
    }
}
