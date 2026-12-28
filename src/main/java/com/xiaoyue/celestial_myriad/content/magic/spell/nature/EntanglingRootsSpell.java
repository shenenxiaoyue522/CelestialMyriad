package com.xiaoyue.celestial_myriad.content.magic.spell.nature;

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
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class EntanglingRootsSpell extends CMSpell {

    @ConfigHolderEntry(category = "entangling_roots")
    public static IntConfigEntry duration = IntConfigEntry.define("Duration Seconds", 2, 1, 60, "Root duration in seconds");

    @SubscribeTooltip(id = "entangling_roots")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Summon roots to hold a mob in place for %ss."),
            TooltipEntry.define("Aim at a mob within %s blocks."));

    public EntanglingRootsSpell() {
        super("entangling_roots", CMItems.ENTANGLING_ROOTS_SEAL, new SpellStats(18, 16, 0, 0), 60, 24, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(duration.get());
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var target = SpellEffects.aimedMob(level, player, stats.range());
        if (target == null) return false;
        if (target.isPassenger()) target.stopRiding();
        int ticks = duration.get() * 20;
        var roots = new Roots(target.position(), level.getGameTime() + ticks);
        var tasks = SpellTaskManager.get(level);
        tasks.add(this, target, () -> {
            if (!target.isAlive() || target.level() != level || level.getGameTime() >= roots.until) return false;
            tasks.claimMovement(target);
            roots.hold(target);
            return true;
        });
        roots.hold(target);
        new SimpleParticleHelper(level).particle(CMObjects.ENTANGLING_ROOTS_PARTICLE.get())
                .position(roots.pos).count(1).spread(0, 0).velocity(new Vec3(target.getId(), ticks, 0)).spawn();
        level.playSound(null, target.blockPosition(), SoundEvents.ROOTED_DIRT_PLACE, SoundSource.PLAYERS, 1, 0.75F);
        return true;
    }

    private record Roots(Vec3 pos, long until) {

        void hold(Mob mob) {
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
            if (!mob.position().equals(pos)) mob.setPos(pos);
        }
    }
}
