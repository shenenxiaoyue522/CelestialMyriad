package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FireworkBloomSpell extends CMSpell {

    @ConfigHolderEntry(category = "fire_bloom")
    public static IntConfigEntry burstCount = IntConfigEntry.define("Burst Count", 6, 1, 8,
            "Number of fireworks per cast");

    @ConfigHolderEntry(category = "fire_bloom")
    public static DoubleConfigEntry bloomArea = DoubleConfigEntry.define("Area Radius", 4, 1, 12,
            "Radius of the marked ground in blocks");

    @ConfigHolderEntry(category = "fire_bloom")
    public static DoubleConfigEntry bloomRadius = DoubleConfigEntry.define("Blast Radius", 2.5, 0.5, 8,
            "Radius of each burst in blocks");

    @SubscribeTooltip(id = "firework_bloom")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Mark the ground for %s fireworks at random spots inside the ring."),
            TooltipEntry.define("Aim at the ground within %s blocks."),
            TooltipEntry.define("Marked radius [%s] blocks"),
            TooltipEntry.define("Burst radius [%s] blocks"),
            TooltipEntry.define("Each burst can damage the same target."));

    private static final int WINDUP = 16;
    private static final int INTERVAL = 6;
    public FireworkBloomSpell() {
        super("firework_bloom", CMItems.FIRE_BLOOM_SEAL, new SpellStats(34, 14, 8, 0), 55, 20, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(burstCount.get());
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
        lines.add(stat(tooltips.get(2), bloomArea.get(), 0xF1DB9F));
        lines.add(stat(tooltips.get(3), bloomRadius.get(), 0xF1DB9F));
        lines.add(tooltips.get(4).withGray());
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var from = player.getEyePosition();
        var hit = level.clip(new ClipContext(from, from.add(player.getLookAngle().scale(stats.range())),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP
                || !level.hasChunkAt(hit.getBlockPos()) || !level.getWorldBorder().isWithinBounds(hit.getBlockPos())) return false;

        var center = hit.getLocation();
        double area = bloomArea.get();
        int duration = WINDUP + (burstCount.get() - 1) * INTERVAL;
        var bloom = new Bloom(player, center.add(0, 0.8, 0), stats.damage(), area, bloomRadius.get(),
                level.getGameTime(), duration);
        SpellTaskManager.get(level).add(() -> bloom.tick(level));
        new SimpleParticleHelper(level).particle(CMObjects.FIRE_BLOOM_PARTICLE.get())
                .position(center).count(1).spread(0, 0).velocity(new Vec3(0, duration, area)).spawn();
        return true;
    }

    private record Bloom(Player player, Vec3 center, float damage, double area, double radius, long start, int duration) {

        boolean tick(ServerLevel level) {
            if (!player.isAlive() || player.isRemoved() || player.level() != level) return false;
            long age = level.getGameTime() - start;
            if (age >= WINDUP && age <= duration && (age - WINDUP) % INTERVAL == 0) {
                explode(level, (int) (age - WINDUP) / INTERVAL);
            }
            return age < duration;
        }

        private Vec3 pickSpot(ServerLevel level) {
            for (int i = 0; i < 12; i++) {
                double angle = level.random.nextDouble() * Math.PI * 2;
                double r = Math.sqrt(level.random.nextDouble()) * area;
                var pos = center.add(Math.cos(angle) * r, 0, Math.sin(angle) * r);
                var block = BlockPos.containing(pos);
                if (!level.hasChunkAt(block) || !level.getWorldBorder().isWithinBounds(block)) continue;
                var ray = new ClipContext(center, pos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
                if (level.clip(ray).getType() == HitResult.Type.MISS) return pos;
            }
            return center;
        }

        private void explode(ServerLevel level, int index) {
            if (!level.hasChunkAt(BlockPos.containing(center))) return;
            var pos = pickSpot(level);
            new SimpleParticleHelper(level).particle(CMObjects.FIRE_BLOOM_PARTICLE.get())
                    .position(pos).count(1).spread(0, 0).velocity(new Vec3(index, 0, 0)).spawn();
            var source = CCDamageTypes.magic(player);
            for (var mob : level.getEntitiesOfClass(Mob.class, new AABB(pos, pos).inflate(radius))) {
                double dx = mob.getX() - center.x;
                double dz = mob.getZ() - center.z;
                if (dx * dx + dz * dz > area * area || pos.distanceToSqr(mob.getBoundingBox().getCenter()) > radius * radius
                        || !SpellEffects.canTarget(player, mob) || !SpellEffects.visible(level, player, pos, mob)) continue;
                mob.hurt(source, damage);
            }
        }
    }
}
