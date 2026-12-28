package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class MeteorSpell extends CMSpell {

    @ConfigHolderEntry(category = "meteor")
    public static DoubleConfigEntry meteorRadius = DoubleConfigEntry.define("Blast Radius", 3.5, 0.5, 16,
            "Impact radius in blocks");

    @SubscribeTooltip(id = "meteor")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Call down a meteor to strike a %s-block radius."),
            TooltipEntry.define("Aim at a mob or ground within %s blocks with 4 blocks of clearance."));

    public MeteorSpell() {
        super("meteor", CMItems.METEOR_SEAL, new SpellStats(36, 24, 12, 1.25), 60, 32, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.num(meteorRadius.get()));
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        appendProjectileStats(lines, stats, CMTooltips.maxDamageTooltip);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var from = player.getEyePosition();
        var end = from.add(player.getLookAngle().scale(stats.range()));
        var block = level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        var stop = block.getLocation();
        var hit = ProjectileUtil.getEntityHitResult(level, player, from, stop, new AABB(from, stop).inflate(0.5),
                e -> e instanceof Mob mob && SpellEffects.canTarget(player, mob), 0.15F);
        Vec3 target;
        if (hit != null && SpellEffects.visible(level, player, hit.getEntity())) {
            target = hit.getEntity().position();
        } else if (block.getType() == HitResult.Type.BLOCK && block.getDirection() == Direction.UP) {
            target = stop;
        } else return false;

        var pos = BlockPos.containing(target);
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
        var sky = target.add(0, Math.min(19, level.getMaxBuildHeight() - target.y), 0);
        var ceiling = level.clip(new ClipContext(target.add(0, 0.01, 0), sky, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        double height = ceiling.getLocation().y - target.y;
        if (height < 4) return false;
        var meteor = CMObjects.METEOR.get().create(level);
        if (meteor == null || !meteor.drop(level, player, stats, target, height - 1)) return false;

        var ring = new ArrayList<Vec3>(24);
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.PI / 12;
            ring.add(target.add(Math.cos(angle) * meteorRadius.get(), 0.1, Math.sin(angle) * meteorRadius.get()));
        }
        SpellEffects.sendPoints(level, ParticleTypes.END_ROD, target, ring);
        return true;
    }
}
