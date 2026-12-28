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
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class MelodyOfTheStarsSpell extends CMSpell {

    @ConfigHolderEntry(category = "star_melody")
    public static IntConfigEntry radius = IntConfigEntry.define("Burst Radius", 2, 1, 8, "Radius of the star burst");

    @SubscribeTooltip(id = "melody_of_the_stars")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Hold use to send twin stars through walls toward your aim."),
            TooltipEntry.define("The stars cannot reach that location."),
            TooltipEntry.define("Mana per second [%s]"),
            TooltipEntry.define("Burst damage [%s]"),
            TooltipEntry.define("The stars burst every half second within %s blocks."));

    public static final int FLIGHT = 7;
    public MelodyOfTheStarsSpell() {
        super("melody_of_the_stars", CMItems.STAR_MELODY_SEAL, new SpellStats(9, 24, 7, 0), 16, 32, tooltips);
    }

    @Override
    public int channelInterval() {
        return 10;
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        lines.add(description());
        lines.add(tooltips.get(4).withGray(radius.get()));
        lines.add(stat(tooltips.get(2), (double) (stats.mana() * 20) / channelInterval(), 0x9CDAF2));
        appendCooldownAndRange(lines, stats);
        lines.add(stat(tooltips.get(3), stats.damage(), 0xF29292));
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        var eye = player.getEyePosition();
        var end = eye.add(player.getLookAngle().scale(stats.range()));
        // 双星可以穿墙，准星未指向生物时才以方块表面为落点。
        var hit = ProjectileUtil.getEntityHitResult(level, player, eye, end, new AABB(eye, end).inflate(0.6),
                e -> e instanceof Mob mob && SpellEffects.canTarget(player, mob), 0.4F);
        var pos = hit == null ? level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getLocation() : hit.getEntity().getBoundingBox().getCenter();
        var block = BlockPos.containing(pos);
        if (!level.hasChunkAt(block) || !level.getWorldBorder().isWithinBounds(block)) return false;

        int size = radius.get();
        SpellTaskManager.get(level).schedule(level.getGameTime() + FLIGHT, () -> burst(level, player, pos, stats.damage(), size));
        var start = SpellEffects.wandTip(player);
        new SimpleParticleHelper(level).particle(CMObjects.STAR_MELODY_PARTICLE.get())
                .position(start).count(1).spread(0, 0).velocity(pos.subtract(start)).spawn();
        float pitch = (float) (0.65 + Math.min(1, eye.distanceTo(pos) / stats.range()));
        level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_GUITAR.value(), SoundSource.PLAYERS, 1.5F, pitch);
        return true;
    }

    private static void burst(ServerLevel level, Player player, Vec3 pos, float damage, int size) {
        if (player.isRemoved() || !player.isAlive() || player.level() != level || !level.hasChunkAt(BlockPos.containing(pos))) return;
        var source = CCDamageTypes.magic(player);
        for (var mob : level.getEntitiesOfClass(Mob.class, new AABB(pos, pos).inflate(size))) {
            if (mob.getBoundingBox().distanceToSqr(pos) <= size * size && SpellEffects.canTarget(player, mob)) {
                mob.hurt(source, damage);
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 10, 0.15, 0.15, 0.15, 0.11);
        level.sendParticles(ParticleTypes.NOTE, pos.x, pos.y + 0.45, pos.z, 0, level.random.nextDouble(), 0, 0, 1);
    }
}
