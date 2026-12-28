package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class StarRecallSpell extends CMSpell {

    @SubscribeTooltip(id = "star_recall")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Pull dropped items toward you."),
            TooltipEntry.define("No dropped items to pull within %s blocks."));

    public StarRecallSpell() {
        super("star_recall", CMItems.DRAW_SEAL, new SpellStats(16, 10, 0, 1), 22, 14, tooltips);
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        int range = stats.range();
        Vec3 from = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        var items = level.getEntitiesOfClass(ItemEntity.class, new AABB(from, from.add(look.scale(range))).inflate(2.2), item -> {
            Vec3 off = item.getBoundingBox().getCenter().subtract(from);
            return off.lengthSqr() <= range * range && off.lengthSqr() > 1.3 && off.normalize().dot(look) >= 0.84
                    && SpellEffects.canMove(item, player) && SpellEffects.visible(level, player, item);
        });
        if (items.isEmpty()) return false;
        items.sort(Comparator.comparingDouble(player::distanceToSqr));
        List<UUID> targets = new ArrayList<>();
        for (int i = 0; i < Math.min(8, items.size()); i++) {
            targets.add(items.get(i).getUUID());
        }
        long until = level.getGameTime() + (range > baseStats().range() ? 25 : 20);
        var pull = new Pull(targets, until, range + 2, 0.82 * stats.speed());
        SpellTaskManager.get(level).add(this, player, () -> tickPull(level, player, pull));
        return true;
    }

    private static boolean tickPull(ServerLevel level, Player player, Pull pull) {
        if (!player.isAlive() || player.isRemoved() || player.level() != level || level.getGameTime() >= pull.until) return false;
        pull.targets.removeIf(id -> {
            if (!(level.getEntity(id) instanceof ItemEntity item) || !SpellEffects.canMove(item, player)
                    || item.distanceToSqr(player) > pull.range * pull.range || !SpellEffects.visible(level, player, item)) return true;
            Vec3 off = player.position().add(0, 0.5, 0).subtract(item.position());
            if (off.lengthSqr() < 0.09) return true;
            var pos = item.position();
            SpellEffects.move(item, off.normalize().scale(Math.min(pull.speed, off.length())));
            if (level.getGameTime() % 3 == 0) {
                level.sendParticles(ParticleTypes.WAX_ON, pos.x, pos.y + 0.2, pos.z, 1, 0, 0, 0, 0);
            }
            return false;
        });
        return !pull.targets.isEmpty();
    }

    private record Pull(List<UUID> targets, long until, int range, double speed) {
    }
}
