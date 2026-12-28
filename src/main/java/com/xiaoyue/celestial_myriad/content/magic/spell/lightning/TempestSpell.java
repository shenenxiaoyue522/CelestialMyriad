package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TempestSpell extends CMSpell {

    @ConfigHolderEntry(category = "hurricane")
    public static IntConfigEntry duration = IntConfigEntry.define("Duration Seconds", 10, 1, 60, "Lifetime of the hurricane");

    @SubscribeTooltip(id = "tempest")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Send out a storm that slowly tracks mobs for %s seconds."),
            TooltipEntry.define("There is no room ahead for the storm."),
            TooltipEntry.define("Trapped mobs travel with the storm and cannot walk out."),
            TooltipEntry.define("Magic damage per second [%s]"));

    public static final double RADIUS = 2.4;
    public static final int PARTICLE_INTERVAL = 3;
    public TempestSpell() {
        super("tempest", CMItems.HURRICANE_SEAL, new SpellStats(52, 24, 5, 0.16), 240, 32, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(duration.get());
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(tooltips.get(2).withGray());
        appendProjectileStats(lines, stats, tooltips.get(3));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var dir = Vec3.directionFromRotation(0, player.getYRot());
        var start = player.position().add(0, 0.9, 0);
        var pos = start.add(dir.scale(1.5));
        if (!level.noCollision(new AABB(pos, pos).inflate(0.4)) || !level.getWorldBorder().isWithinBounds(BlockPos.containing(pos))
                || level.clip(new ClipContext(start, pos, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) return false;
        var storm = new Hurricane(player, pos, dir, stats);
        var tasks = SpellTaskManager.get(level);
        tasks.add(() -> storm.tick(level, tasks));
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 1, 0.65F);
        level.playSound(null, BlockPos.containing(pos), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.85F, 0.78F);
        return true;
    }

    private static class Hurricane {

        private final Player player;
        private final SpellStats stats;
        private int age;
        private final int lifetime = duration.get() * 20;
        private final Set<Mob> caught = new HashSet<>();
        private Vec3 pos, dir;
        private double remaining;

        Hurricane(Player player, Vec3 pos, Vec3 dir, SpellStats stats) {
            this.player = player;
            this.pos = pos;
            this.dir = dir;
            this.stats = stats;
            remaining = stats.range() - 1.5;
        }

        boolean tick(ServerLevel level, SpellTaskManager tasks) {
            if (!player.isAlive() || player.isRemoved() || player.level() != level
                    || !level.hasChunkAt(BlockPos.containing(pos))) return false;
            if (age % 5 == 0 && remaining > 0) steer(level);
            var last = pos;
            advance(level);

            var box = new AABB(pos, pos).inflate(RADIUS, 2, RADIUS);
            for (var mob : level.getEntitiesOfClass(Mob.class, box)) {
                if (caught.contains(mob) || !SpellEffects.canTarget(player, mob)
                        || mob.position().subtract(pos).horizontalDistanceSqr() > RADIUS * RADIUS
                        || !SpellEffects.visible(level, player, pos, mob)) continue;
                if (mob.isPassenger()) mob.stopRiding();
                caught.add(mob);
            }
            var source = age % 20 == 0 && !caught.isEmpty() ? CCDamageTypes.magic(player) : null;
            for (var it = caught.iterator(); it.hasNext(); ) {
                var mob = it.next();
                if (mob.level() != level || !SpellEffects.canTarget(player, mob)) {
                    it.remove();
                    continue;
                }
                if (source != null) mob.hurt(source, stats.damage());
                // 多个飓风重叠时分别结算伤害，同一生物每刻只跟随最先施放的飓风移动。
                if (!mob.isAlive() || !tasks.claimMovement(mob)) continue;
                double angle = age * 0.18 + mob.getId() * 2.4;
                var orbit = pos.add(Math.cos(angle) * 0.85, 0.25 * Math.sin(angle * 2), Math.sin(angle) * 0.85);
                var offset = orbit.subtract(mob.position());
                if (!mob.getNavigation().isDone()) mob.getNavigation().stop();
                mob.fallDistance = 0;
                mob.move(MoverType.SELF, offset.scale(Math.min(0.55, 1 / Math.max(1, offset.length()))));
                mob.setDeltaMovement(Vec3.ZERO);
            }
            if (age % PARTICLE_INTERVAL == 0) {
                // 水平位移用于客户端插值，纵向参数同步旋转和放电时机。
                new SimpleParticleHelper(level).particle(CMObjects.HURRICANE_PARTICLE.get())
                        .position(pos).count(1).spread(0, 0).velocity(new Vec3(pos.x - last.x, age, pos.z - last.z)).spawn();
            }
            if (age % 20 == 0) {
                var center = BlockPos.containing(pos);
                level.playSound(null, center, SoundEvents.TRIDENT_RIPTIDE_1, SoundSource.PLAYERS,
                        0.85F, 0.55F + level.random.nextFloat() * 0.2F);
                if (!caught.isEmpty()) level.playSound(null, center, SoundEvents.LIGHTNING_BOLT_IMPACT,
                        SoundSource.PLAYERS, 0.6F, 0.85F + level.random.nextFloat() * 0.25F);
                new SimpleParticleHelper(level).particle(ParticleTypes.ELECTRIC_SPARK)
                        .position(pos).count(16).spread(0, 0.8).speed(0.12).spawn();
            }
            if (++age < lifetime) return true;
            level.playSound(null, BlockPos.containing(pos), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1, 0.55F);
            new SimpleParticleHelper(level).particle(ParticleTypes.CLOUD)
                    .position(pos).count(22).spread(0, 0.65).speed(0.24).spawn();
            return false;
        }

        private void steer(ServerLevel level) {
            double best = 64;
            Vec3 aim = null;
            for (var mob : level.getEntitiesOfClass(Mob.class, new AABB(pos, pos).inflate(8, 3, 8))) {
                if (caught.contains(mob) || !SpellEffects.canTarget(player, mob)) continue;
                var delta = mob.position().subtract(pos).multiply(1, 0, 1);
                if (delta.lengthSqr() >= best || delta.dot(dir) <= 0 || !SpellEffects.visible(level, player, pos, mob)) continue;
                best = delta.lengthSqr();
                aim = delta.normalize();
            }
            if (aim != null) dir = dir.lerp(aim, 0.2).normalize();
        }

        private void advance(ServerLevel level) {
            if (remaining <= 0) return;
            double step = Math.min(remaining, stats.speed());
            var next = pos.add(dir.scale(step));
            var block = BlockPos.containing(next);
            if (!level.hasChunkAt(block) || !level.getWorldBorder().isWithinBounds(block)) return;
            var ground = level.clip(new ClipContext(next.add(0, 0.4, 0), next.add(0, -2, 0),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (ground.getType() == HitResult.Type.BLOCK) next = ground.getLocation().add(0, 0.9, 0);
            if (level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
                    .getType() == HitResult.Type.BLOCK || !level.noCollision(new AABB(next, next).inflate(0.2))) return;
            pos = next;
            remaining -= step;
        }
    }
}
