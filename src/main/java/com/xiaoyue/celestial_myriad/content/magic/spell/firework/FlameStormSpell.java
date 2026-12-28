package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.content.network.FlameStormPayload;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FlameStormSpell extends CMSpell {

    @ConfigHolderEntry(category = "flame_storm")
    public static IntConfigEntry fireTime = IntConfigEntry.define("Fire Seconds", 4, 1, 60, "Burn duration in seconds");

    @SubscribeTooltip(id = "flame_storm")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Launch a spiral of fire that widens as it travels."),
            TooltipEntry.define("Aim into open space."),
            TooltipEntry.define("Ignites targets for %s seconds."),
            TooltipEntry.define("Maximum radius [%s] blocks"));

    public FlameStormSpell() {
        super("flame_storm", CMItems.FLAME_STORM_SEAL, new SpellStats(40, 16, 10, 0.8), 80, 24, tooltips);
    }

    public static double radius(double distance) {
        return 0.3 + distance * 0.2;
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(tooltips.get(2).withGray(fireTime.get()));
        appendProjectileStats(lines, stats, CMTooltips.damageTooltip);
        lines.add(stat(tooltips.get(3), radius(stats.range()), 0xF1DB9F));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var start = player.getEyePosition().subtract(0, 0.12, 0);
        var dir = player.getLookAngle().normalize();
        if (level.clip(new ClipContext(start, start.add(dir.scale(0.5)), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.BLOCK) return false;
        var storm = new Storm(player, stats, start, dir);
        SpellTaskManager.get(level).add(() -> storm.advance(level));
        level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.3F, 0.65F);
        return true;
    }

    private static class Storm {
        private final Player player;
        private final SpellStats stats;
        private final Vec3 start, dir;
        private final float pitch, yaw;
        private final Set<Integer> hit = new HashSet<>();
        private double distance;

        Storm(Player player, SpellStats stats, Vec3 start, Vec3 dir) {
            this.player = player;
            this.stats = stats;
            this.start = start;
            this.dir = dir;
            pitch = player.getXRot();
            yaw = player.getYRot();
        }

        boolean advance(ServerLevel level) {
            if (!player.isAlive() || player.isRemoved() || player.level() != level) return false;
            double next = Math.min(stats.range(), distance + stats.speed());
            var from = start.add(dir.scale(distance));
            var to = start.add(dir.scale(next));
            var pos = BlockPos.containing(to);
            if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
            var ray = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            boolean blocked = ray.getType() == HitResult.Type.BLOCK;
            if (blocked) next = start.distanceTo(ray.getLocation());
            if (next > distance) {
                var segment = new FlameStormPayload(start, pitch, yaw, distance, next);
                CelestialMyriad.HANDLER.sendToNear(level, BlockPos.containing(ray.getLocation()), 32, segment);
            }

            // 只判定本刻扫过的锥段，按目标在轴线上的投影计算半径。
            var source = CCDamageTypes.magic(player);
            for (var mob : level.getEntitiesOfClass(Mob.class, new AABB(from, ray.getLocation()).inflate(radius(next)))) {
                if (hit.contains(mob.getId())) continue;
                var box = mob.getBoundingBox();
                double depth = box.getCenter().subtract(start).dot(dir);
                if (depth < distance || depth > next) continue;
                var center = start.add(dir.scale(depth));
                double r = radius(depth);
                if (box.distanceToSqr(center) > r * r || !SpellEffects.canTarget(player, mob)
                        || !SpellEffects.visible(level, player, start, mob) || !SpellEffects.visible(level, player, center, mob)) continue;
                hit.add(mob.getId());
                if (mob.hurt(source, stats.damage())) mob.setSecondsOnFire(fireTime.get());
            }
            distance = next;
            return !blocked && distance < stats.range();
        }
    }
}
