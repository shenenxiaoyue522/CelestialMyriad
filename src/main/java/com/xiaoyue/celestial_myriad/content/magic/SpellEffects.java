package com.xiaoyue.celestial_myriad.content.magic;

import com.xiaoyue.celestial_invoker.content.network.SpawnParticlePayload;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SpellEffects {

    public static Vec3 wandTip(Player player) {
        var arm = player.getMainArm();
        if (!player.getMainHandItem().is(CMItems.WAND.get()) && player.getOffhandItem().is(CMItems.WAND.get())) {
            arm = arm.getOpposite();
        }
        var look = player.getLookAngle();
        var up = player.getUpVector(1);
        return player.getEyePosition().add(look.scale(0.5)).add(look.cross(up).scale(arm == HumanoidArm.RIGHT ? 0.26 : -0.26))
                .subtract(up.scale(0.28));
    }

    public static boolean canMove(ItemEntity item, Player player) {
        Entity thrower = item.getOwner();
        return item.isAlive() && (!(thrower instanceof Player) || thrower == player);
    }

    public static boolean visible(ServerLevel level, Player player, Entity target) {
        return visible(level, player, player.getEyePosition(), target);
    }

    public static boolean visible(ServerLevel level, Player player, Vec3 from, Entity target) {
        return level.clip(new ClipContext(from, target.getBoundingBox().getCenter(),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    public static boolean canTarget(Player player, Mob mob) {
        if (mob instanceof TamableAnimal pet && pet.isTame()) return false;
        return mob.isAlive() && !mob.isInvulnerable() && !mob.isAlliedTo(player) && !player.isAlliedTo(mob);
    }

    @Nullable
    public static Mob aimedMob(ServerLevel level, Player player, int range) {
        var from = player.getEyePosition();
        var end = from.add(player.getLookAngle().scale(range));
        var stop = level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(level, player, from, stop, new AABB(from, stop).inflate(0.5),
                e -> e instanceof Mob mob && canTarget(player, mob), 0.15F);
        if (hit == null || !(hit.getEntity() instanceof Mob target) || !visible(level, player, target)) return null;
        return target;
    }

    public static List<Mob> nearbyMobs(ServerLevel level, Player player, int range, double minDot) {
        var look = player.getLookAngle();
        var mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(range), mob -> {
            if (!canTarget(player, mob) || mob.distanceToSqr(player) > range * range) return false;
            var offset = mob.getBoundingBox().getCenter().subtract(player.getEyePosition());
            return offset.normalize().dot(look) >= minDot && visible(level, player, mob);
        });
        mobs.sort(Comparator.comparingDouble(player::distanceToSqr));
        return mobs.subList(0, Math.min(8, mobs.size()));
    }

    // SimpleParticleHelper.drawPoints 会逐点发包，这里一次发送整组坐标。
    public static void sendPoints(ServerLevel level, SimpleParticleType particle, Vec3 center, List<Vec3> points) {
        new SpawnParticlePayload(particle, points, Collections.nCopies(points.size(), Vec3.ZERO)).toNear(level, center);
    }

    public static void move(Entity entity, Vec3 speed) {
        entity.setDeltaMovement(speed);
        entity.hasImpulse = true;
        if (entity instanceof LivingEntity) entity.hurtMarked = true;
    }
}
