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
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class StarChainSpell extends CMSpell {

    @ConfigHolderEntry(category = "star_chain")
    public static IntConfigEntry chainCount = IntConfigEntry.define("Targets", 3, 1, 6,
            "Base number of targets");

    @ConfigHolderEntry(category = "star_chain")
    public static IntConfigEntry chainBonus = IntConfigEntry.define("Extra Targets", 2, 0, 3,
            "Extra jumps from a glowing target");

    @SubscribeTooltip(id = "star_chain")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Chain starlight through up to %s targets."),
            TooltipEntry.define("Aim at a mob within %s blocks."),
            TooltipEntry.define("If the first target has %s, the chain jumps %s more times."));

    public StarChainSpell() {
        super("star_chain", CMItems.STAR_CHAIN_SEAL, new SpellStats(24, 14, 5, 0), 32, 20, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(TooltipEntry.num(chainCount.get()));
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(stat(CMTooltips.damageTooltip, stats.damage(), 0xF29292));
        lines.add(tooltips.get(2).withColor(ChatFormatting.LIGHT_PURPLE,
                TooltipEntry.eff(MobEffects.GLOWING), TooltipEntry.num(chainBonus.get())));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var target = SpellEffects.aimedMob(level, player, stats.range());
        if (target == null) return false;

        int limit = chainCount.get() + (target.isCurrentlyGlowing() ? chainBonus.get() : 0);
        int reach = stats.range() > baseStats().range() ? 6 : 4;
        var visited = new ArrayList<Mob>();
        var source = CCDamageTypes.magic(player);
        var from = SpellEffects.wandTip(player);
        for (int i = 0; i < limit && target != null; i++) {
            visited.add(target);
            var to = target.getBoundingBox().getCenter();
            new SimpleParticleHelper(level).particle(CMObjects.STAR_CHAIN_PARTICLE.get())
                    .position(from.lerp(to, 0.5)).count(1).spread(0, 0).velocity(to.subtract(from)).spawn();
            target.hurt(source, stats.damage() * (1 - 0.12F * i));
            if (i + 1 == limit) break;

            from = to;
            Mob next = null;
            double distance = reach * reach;
            for (var mob : level.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(reach))) {
                if (visited.contains(mob) || !SpellEffects.canTarget(player, mob)) continue;
                double d = to.distanceToSqr(mob.getBoundingBox().getCenter());
                if (d > distance || !SpellEffects.visible(level, player, to, mob)) continue;
                next = mob;
                distance = d;
            }
            target = next;
        }
        return true;
    }
}
