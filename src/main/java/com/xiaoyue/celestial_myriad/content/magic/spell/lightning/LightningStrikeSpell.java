package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LightningStrikeSpell extends CMSpell {

    @SubscribeTooltip(id = "lightning_strike")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Call down lightning on a mob or block."),
            TooltipEntry.define("Aim at a mob or block within %s blocks."));

    public LightningStrikeSpell() {
        super("lightning_strike", CMItems.LIGHTNING_STRIKE_SEAL, new SpellStats(18, 24, 9, 0), 24, 32, tooltips);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var pos = target(level, player, stats.range());
        return pos != null && strike(level, player, pos, stats.damage());
    }

    @Nullable
    static Vec3 target(ServerLevel level, Player player, int range) {
        var from = player.getEyePosition();
        var end = from.add(player.getLookAngle().scale(range));
        var block = level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        var stop = block.getLocation();
        var hit = ProjectileUtil.getEntityHitResult(level, player, from, stop, new AABB(from, stop).inflate(0.5),
                e -> e instanceof Mob mob && SpellEffects.canTarget(player, mob), 0.15F);
        if (hit != null && SpellEffects.visible(level, player, hit.getEntity())) {
            stop = hit.getEntity().position().add(0, 0.05, 0);
        } else if (block.getType() == HitResult.Type.BLOCK) {
            stop = stop.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(0.05));
        } else return null;
        var pos = BlockPos.containing(stop);
        return level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos) ? stop : null;
    }

    static boolean strike(ServerLevel level, Player player, Vec3 pos, float damage) {
        return strike(level, player, pos, damage, null);
    }

    static boolean strike(ServerLevel level, Player player, Vec3 pos, float damage, @Nullable Mob direct) {
        var bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return false;
        // 原版雷电只负责表现，避免额外结算一次无来源伤害。
        bolt.setVisualOnly(true);
        if (player instanceof ServerPlayer sp) bolt.setCause(sp);
        bolt.setPos(pos);
        if (!level.addFreshEntity(bolt)) return false;

        var source = CCDamageTypes.magic(player);
        for (var mob : level.getEntitiesOfClass(Mob.class, new AABB(pos, pos).inflate(2))) {
            if (mob != direct && SpellEffects.canTarget(player, mob) && mob.getBoundingBox().distanceToSqr(pos) <= 4
                    && SpellEffects.visible(level, player, pos, mob)) mob.hurt(source, damage);
        }
        return true;
    }
}
