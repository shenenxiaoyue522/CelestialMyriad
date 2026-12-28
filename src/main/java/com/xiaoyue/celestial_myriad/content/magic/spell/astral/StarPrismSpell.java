package com.xiaoyue.celestial_myriad.content.magic.spell.astral;

import com.xiaoyue.celestial_core.data.CCDamageTypes;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class StarPrismSpell extends CMSpell {

    @ConfigHolderEntry(category = "star_prism")
    public static IntConfigEntry prismFocus = IntConfigEntry.define("Focus Ticks", 24, 1, 200,
            "Ticks until the six beams converge");

    @SubscribeTooltip(id = "star_prism")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Hold use to focus six rays into one beam over %ss."),
            TooltipEntry.define("Mana per second [%s]"),
            TooltipEntry.define("Focused magic damage per second [%s]"),
            TooltipEntry.define("Release to stop. Ends when mana runs low."));

    public StarPrismSpell() {
        super("star_prism", CMItems.STAR_PRISM_SEAL, new SpellStats(4, 28, 4, 0), 12, 36, tooltips);
    }

    @Override
    public int channelInterval() {
        return 4;
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        int pulses = 20 / channelInterval();
        lines.add(tooltips.get(0).withGray(TooltipEntry.num(prismFocus.get() / 20.0)));
        lines.add(stat(tooltips.get(1), stats.mana() * pulses, 0x9CDAF2));
        appendCooldownAndRange(lines, stats);
        lines.add(stat(tooltips.get(2), stats.damage() * pulses, 0xF29292));
        lines.add(tooltips.get(3).withGray());
    }

    public static Vec3[] rays(Player player, Vec3 from, int range, float age, float partial) {
        var look = player.getViewVector(partial);
        var up = player.getUpVector(partial);
        var right = look.cross(up);
        double spread = 0.14 * Math.max(0, 1 - age / prismFocus.get());
        var ends = new Vec3[spread > 0 ? 6 : 1];
        for (int i = 0; i < ends.length; i++) {
            double angle = age * 0.24 + i * Math.PI / 3;
            var dir = look.add(right.scale(Math.cos(angle) * spread)).add(up.scale(Math.sin(angle) * spread));
            var end = from.add(dir.normalize().scale(range));
            ends[i] = player.level().clip(new ClipContext(from, end, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, player)).getLocation();
        }
        return ends;
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        int age = player.getTicksUsingItem();
        int focus = prismFocus.get();
        if (age >= focus && age < focus + channelInterval()) {
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1, 1.5F);
        }
        var from = player.getEyePosition();
        var ends = rays(player, from, stats.range(), age, 1);
        var bounds = new AABB(from, ends[0]);
        for (var end : ends) bounds = bounds.minmax(new AABB(from, end));
        var source = CCDamageTypes.magic(player);
        double width = age >= focus ? 0.32 : 0.12;
        float damage = stats.damage() * (0.5F + 0.5F * Math.min(1, (float) age / focus));
        for (var mob : level.getEntitiesOfClass(Mob.class, bounds.inflate(width))) {
            if (!SpellEffects.canTarget(player, mob)) continue;
            var box = mob.getBoundingBox().inflate(width);
            for (var end : ends) {
                if (!box.contains(from) && box.clip(from, end).isEmpty()) continue;
                if (SpellEffects.visible(level, player, mob) && mob.hurt(source, damage)) {
                    var hit = mob.getBoundingBox().getCenter();
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 4, 0.15, 0.2, 0.15, 0.06);
                }
                break;
            }
        }
        return true;
    }
}
