package com.xiaoyue.celestial_myriad.content.magic.spell.nature;

import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LeylineDrillBoltProjectile extends MiningBoltProjectile {

    public LeylineDrillBoltProjectile(EntityType<? extends LeylineDrillBoltProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void mineBlocks(ServerLevel level, ServerPlayer player, BlockPos center, ItemStack tool) {
        int r = LeylineDrillSpell.miningRadius(extended);
        for (var pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            mine(level, player, pos.immutable(), tool);
        }
        level.playSound(null, center, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 1.2F, 0.8F);
        new SimpleParticleHelper(level).particle(ParticleTypes.HAPPY_VILLAGER)
                .position(position()).count(16).spread(0, 0.65).speed(0.1).spawn();
    }

    @Override
    protected void trail(Level level) {
        super.trail(level);
        level.addParticle(ParticleTypes.HAPPY_VILLAGER, getX(), getY(), getZ(), 0, 0, 0);
    }
}
