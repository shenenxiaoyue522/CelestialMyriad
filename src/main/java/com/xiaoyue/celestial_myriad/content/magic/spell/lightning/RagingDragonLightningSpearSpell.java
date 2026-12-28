package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class RagingDragonLightningSpearSpell extends CMSpell {

    @ConfigHolderEntry(category = "dragon_spear")
    public static IntConfigEntry arcRadius = IntConfigEntry.define("Arc Radius", 6, 3, 16, "Reach of the red arcs on impact");

    @SubscribeTooltip(id = "raging_dragon_lightning_spear")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Drop a crimson lightning spear that explodes on impact."),
            TooltipEntry.define("Aim at a mob or block within %s blocks with room overhead."),
            TooltipEntry.define("Arcs spread up to %s blocks, dealing %s damage."));

    public RagingDragonLightningSpearSpell() {
        super("raging_dragon_lightning_spear", CMItems.DRAGON_SPEAR_SEAL, new SpellStats(46, 24, 16, 1.4), 90, 32, tooltips);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        appendProjectileStats(lines, stats, CMTooltips.damageTooltip);
        lines.add(tooltips.get(2).withGray(arcRadius.get(), TooltipEntry.num(stats.damage() / 2)));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var target = LightningStrikeSpell.target(level, player, stats.range());
        if (target == null) return false;
        var sky = target.add(0, Math.min(16, level.getMaxBuildHeight() - target.y), 0);
        var roof = level.clip(new ClipContext(target, sky, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double height = roof.getLocation().y - target.y - 0.5;
        if (height < 2) return false;
        var spear = CMObjects.DRAGON_SPEAR.get().create(level);
        if (spear == null || !spear.drop(level, player, stats, target, height)) return false;

        var ring = new ArrayList<Vec3>();
        for (int i = 0; i < 32; i++) {
            double angle = i * Math.PI / 16;
            ring.add(target.add(Math.cos(angle) * 3, 0.05, Math.sin(angle) * 3));
        }
        SpellEffects.sendPoints(level, ParticleTypes.ELECTRIC_SPARK, target, ring);
        level.playSound(null, spear.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.2F, 1.35F);
        return true;
    }
}
