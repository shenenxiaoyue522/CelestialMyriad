package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ThunderDashSpell extends CMSpell {

    @ConfigHolderEntry(category = "thunder_dash")
    public static IntConfigEntry duration = IntConfigEntry.define("Speed Seconds", 5, 1, 120, "Duration of Speed II");

    @SubscribeTooltip(id = "thunder_dash")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Dash forward, damage mobs in your path and gain %s."),
            TooltipEntry.define("There is no room to dash forward."));

    public ThunderDashSpell() {
        super("thunder_dash", CMItems.THUNDER_DASH_SEAL, new SpellStats(22, 8, 8, 0), 60, 12, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.eff(MobEffects.MOVEMENT_SPEED));
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        if (!(player instanceof ServerPlayer sp) || player.isPassenger() || player.isSleeping()) return false;
        var dir = Vec3.directionFromRotation(0, player.getYRot());
        var box = player.getBoundingBox();
        var from = box.getCenter();
        var side = new Vec3(-dir.z, 0, dir.x);
        var trail = new ArrayList<Vec3>();
        double length = 0;
        for (double d = 0.25; d <= stats.range(); d += 0.25) {
            var next = box.move(dir.scale(d));
            if (!level.hasChunkAt(BlockPos.containing(next.getCenter())) || !level.getWorldBorder().isWithinBounds(next)
                    || !level.noCollision(player, next)) break;
            length = d;
            var center = from.add(dir.scale(d));
            var offset = side.scale(0.4 * Math.cos(d * 2)).add(0, 0.55 * Math.sin(d * 2), 0);
            trail.add(center.add(offset));
            trail.add(center.subtract(offset));
        }
        if (length < 0.5) return false;
        var delta = dir.scale(length);
        var to = player.position().add(delta);
        if (!sp.teleportTo(level, to.x, to.y, to.z, Set.of(), sp.getYRot(), sp.getXRot())) return false;
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration.get() * 20, 1));
        var source = CCDamageTypes.magic(player);
        for (var mob : level.getEntitiesOfClass(Mob.class, box.expandTowards(delta).inflate(0.5))) {
            if (!SpellEffects.canTarget(player, mob)) continue;
            var hitbox = mob.getBoundingBox().inflate(0.7, box.getYsize() / 2, 0.7);
            if (!hitbox.contains(from) && hitbox.clip(from, from.add(delta)).isEmpty()) continue;
            double d = mob.position().subtract(from).dot(dir);
            var closest = from.add(dir.scale(Math.max(0, Math.min(d, length))));
            if (SpellEffects.visible(level, player, closest, mob)) mob.hurt(source, stats.damage());
        }
        SpellEffects.sendPoints(level, ParticleTypes.ELECTRIC_SPARK, from.lerp(to, 0.5), trail);
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.PLAYERS, 1, 1.5F);
        return true;
    }
}
