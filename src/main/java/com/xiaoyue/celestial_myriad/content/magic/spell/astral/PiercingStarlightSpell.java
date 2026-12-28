package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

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
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

public class PiercingStarlightSpell extends CMSpell {

    @ConfigHolderEntry(category = "star_lance")
    public static IntConfigEntry lanceCount = IntConfigEntry.define("Targets", 6, 1, 32,
            "Maximum targets pierced");

    @SubscribeTooltip(id = "piercing_starlight")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Pierce up to %s targets before hitting a wall."),
            TooltipEntry.define("Aim into open space."));

    public PiercingStarlightSpell() {
        super("piercing_starlight", CMItems.STAR_LANCE_SEAL, new SpellStats(32, 24, 9, 0), 45, 32, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(lanceCount.get());
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var from = player.getEyePosition();
        var look = player.getLookAngle();
        var ray = from.add(look.scale(stats.range()));
        var end = level.clip(new ClipContext(from, ray, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        if (end.distanceToSqr(from) < 0.25) return false;
        var mobs = level.getEntitiesOfClass(Mob.class, new AABB(from, end).inflate(0.45), mob -> {
            if (!SpellEffects.canTarget(player, mob)) return false;
            var box = mob.getBoundingBox().inflate(0.25);
            return (box.contains(from) || box.clip(from, end).isPresent()) && SpellEffects.visible(level, player, mob);
        });
        mobs.sort(Comparator.comparingDouble(mob -> mob.getBoundingBox().getCenter().subtract(from).dot(look)));
        var source = CCDamageTypes.magic(player);
        for (int i = 0; i < Math.min(mobs.size(), lanceCount.get()); i++) {
            var mob = mobs.get(i);
            if (!mob.hurt(source, stats.damage())) continue;
            var hit = mob.getBoundingBox().getCenter();
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 8, 0.15, 0.25, 0.15, 0.09);
        }

        var start = SpellEffects.wandTip(player);
        new SimpleParticleHelper(level).particle(CMObjects.STAR_LANCE_PARTICLE.get())
                .position(start).count(1).spread(0, 0).velocity(end.subtract(start)).spawn();
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2F, 0.65F);
        return true;
    }
}
