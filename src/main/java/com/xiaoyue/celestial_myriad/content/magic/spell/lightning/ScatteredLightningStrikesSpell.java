package com.xiaoyue.celestial_myriad.content.magic.spell.lightning;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class ScatteredLightningStrikesSpell extends CMSpell {

    @ConfigHolderEntry(category = "scatter_lightning")
    public static IntConfigEntry area = IntConfigEntry.define("Area Radius", 4, 1, 12, "Radius of the marked area");

    @SubscribeTooltip(id = "scattered_lightning_strikes")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Call down %s lightning strikes at random inside the ring."),
            TooltipEntry.define("Aim at a mob or block within %s blocks."),
            TooltipEntry.define("Marked radius [%s] blocks"));

    private static final int STRIKES = 5;
    public ScatteredLightningStrikesSpell() {
        super("scattered_lightning_strikes", CMItems.SCATTER_LIGHTNING_SEAL, new SpellStats(34, 20, 8, 0), 65, 28, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(STRIKES);
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
        lines.add(stat(tooltips.get(2), area.get(), 0x9CE4DE));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var center = LightningStrikeSpell.target(level, player, stats.range());
        if (center == null) return false;
        var storm = new Storm(player, center, stats.damage(), area.get(), level.getGameTime());
        SpellTaskManager.get(level).add(() -> storm.tick(level));
        storm.mark(level);
        return true;
    }

    private record Storm(Player player, Vec3 center, float damage, int radius, long start) {

        boolean tick(ServerLevel level) {
            if (!player.isAlive() || player.isRemoved() || player.level() != level
                    || !level.hasChunkAt(BlockPos.containing(center))) return false;
            long age = level.getGameTime() - start;
            if (age <= 0 || age % 10 != 0) return true;
            LightningStrikeSpell.strike(level, player, spot(level), damage);
            if (age >= STRIKES * 10) return false;
            mark(level);
            return true;
        }

        void mark(ServerLevel level) {
            var ring = new ArrayList<Vec3>();
            for (int i = 0; i < radius * 10; i++) {
                double angle = i * Math.PI / (radius * 5);
                ring.add(center.add(Math.cos(angle) * radius, 0.08, Math.sin(angle) * radius));
            }
            SpellEffects.sendPoints(level, ParticleTypes.ELECTRIC_SPARK, center, ring);
        }

        Vec3 spot(ServerLevel level) {
            for (int i = 0; i < 10; i++) {
                double angle = level.random.nextDouble() * Math.PI * 2;
                double r = radius * Math.sqrt(level.random.nextDouble());
                var pos = center.add(Math.cos(angle) * r, 0, Math.sin(angle) * r);
                var block = BlockPos.containing(pos);
                if (!level.hasChunkAt(block) || !level.getWorldBorder().isWithinBounds(block)) continue;
                if (level.clip(new ClipContext(center, pos, ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.BLOCK) continue;
                var ground = level.clip(new ClipContext(pos, pos.add(0, -3, 0), ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, player));
                return ground.getType() == HitResult.Type.BLOCK ? ground.getLocation().add(0, 0.05, 0) : pos;
            }
            return center;
        }
    }
}
