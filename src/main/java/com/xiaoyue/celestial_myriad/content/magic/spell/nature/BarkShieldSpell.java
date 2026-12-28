package com.xiaoyue.celestial_myriad.content.magic.spell.nature;

import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class BarkShieldSpell extends CMSpell {

    @ConfigHolderEntry(category = "bark_shield")
    public static IntConfigEntry duration = IntConfigEntry.define("Duration Seconds", 30, 1, 600, "Lifetime of each bark shield");

    @SubscribeTooltip(id = "bark_shield")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Summon a bark shield that orbits you for %s seconds."),
            TooltipEntry.define("You already have three bark shields."),
            TooltipEntry.define("Each shield blocks one attack. Up to three can orbit you."));

    public BarkShieldSpell() {
        super("bark_shield", CMItems.BARK_SHIELD_SEAL, new SpellStats(24, 0, 0, 0), 80, 0, tooltips);
    }

    @Override
    protected Component description() {
        return tooltips.get(0).withGray(duration.get());
    }

    @Override
    public void appendTooltip(List<Component> lines, SpellStats stats) {
        super.appendTooltip(lines, stats);
        lines.add(tooltips.get(2).withGray());
    }

    @Override
    protected boolean apply(ServerLevel level, Player player, SpellStats stats) {
        if (!(player instanceof ServerPlayer sp)) return false;
        var mana = PlayerMana.get(player);
        mana.expireBarkShields();
        if (mana.barkShieldExpiry.size() >= 3) return false;
        mana.barkShieldExpiry.add(level.getGameTime() + duration.get() * 20L);
        PlayerMana.HOLDER.network.toTracking(sp);
        level.playSound(null, player.blockPosition(), SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 1, 0.9F);
        new SimpleParticleHelper(level).particle(ParticleTypes.HAPPY_VILLAGER)
                .position(player.getBoundingBox().getCenter()).count(8).spread(0.2, 0.65).spawn();
        return true;
    }

    public static boolean block(ServerPlayer player, DamageSource source) {
        if (!player.isAlive() || player.getAbilities().invulnerable || player.isInvulnerableTo(source)
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.getEntity() == player) return false;
        if (source.getEntity() == null && !source.is(DamageTypeTags.IS_PROJECTILE)
                && !source.is(DamageTypeTags.IS_EXPLOSION)) return false;
        var mana = PlayerMana.get(player);
        mana.expireBarkShields();
        if (mana.barkShieldExpiry.isEmpty()) return false;
        mana.barkShieldExpiry.remove(0);
        PlayerMana.HOLDER.network.toClientSyncAll(player);
        PlayerMana.HOLDER.network.toTracking(player);
        var level = player.serverLevel();
        level.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1, 0.8F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_WOOD.defaultBlockState()),
                player.getX(), player.getY(0.5), player.getZ(), 16, 0.45, 0.35, 0.45, 0.1);
        return true;
    }
}
