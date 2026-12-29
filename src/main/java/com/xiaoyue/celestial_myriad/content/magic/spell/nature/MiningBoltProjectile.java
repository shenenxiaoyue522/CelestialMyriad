package com.xiaoyue.celestial_myriad.content.magic.spell.nature;

import com.xiaoyue.celestial_myriad.content.magic.SpellStats;
import com.xiaoyue.celestial_myriad.content.magic.projectile.SpellProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.event.level.BlockEvent;
import org.joml.Vector3f;

public class MiningBoltProjectile extends SpellProjectile {

    private static final DustParticleOptions LEAF = new DustParticleOptions(new Vector3f(0.34F, 0.85F, 0.38F), 1.25F);
    private static final DustParticleOptions CORE = new DustParticleOptions(new Vector3f(0.86F, 1, 0.53F), 1.8F);
    protected boolean extended;
    private boolean ignoreTier;

    public MiningBoltProjectile(EntityType<? extends MiningBoltProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean launch(ServerLevel level, Player player, SpellStats stats) {
        extended = stats.extended();
        ignoreTier = stats.ignoreTier();
        return super.launch(level, player, stats);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        if (!(hit instanceof BlockHitResult block) || !(getOwner() instanceof ServerPlayer player)
                || player.level() != level || !player.isAlive() || player.isSpectator() || !player.mayBuild()) return;
        var tool = new ItemStack(ignoreTier ? Items.NETHERITE_PICKAXE : Items.IRON_PICKAXE);
        mineBlocks(level, player, block.getBlockPos(), tool);
    }

    protected void mineBlocks(ServerLevel level, ServerPlayer player, BlockPos center, ItemStack tool) {
        var state = level.getBlockState(center);
        if (mine(level, player, center, tool)) level.levelEvent(2001, center, Block.getId(state));
    }

    protected boolean mine(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack tool) {
        if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos) || !level.mayInteract(player, pos)) return false;
        var state = level.getBlockState(pos);
        var block = state.getBlock();
        if (state.isAir() || block instanceof LiquidBlock || block instanceof GameMasterBlock
                || state.getDestroySpeed(level, pos) < 0 || !state.canEntityDestroy(level, pos, player)) return false;
        if (!ignoreTier && !TierSortingRegistry.isCorrectTierForDrops(Tiers.IRON, state)) return false;

        // 飞弹独立结算采掘与掉落，不能使用命中时玩家手里切换到的工具。
        var event = new BlockEvent.BreakEvent(level, pos, state, player);
        event.setExpToDrop(player.isCreative() ? 0 : state.getExpDrop(level, level.random, pos, 0, 0));
        if (MinecraftForge.EVENT_BUS.post(event) || level.getBlockState(pos) != state) return false;
        var be = level.getBlockEntity(pos);
        if (!state.onDestroyedByPlayer(level, pos, player, !player.isCreative(), state.getFluidState())) return false;
        block.destroy(level, pos, state);
        if (player.isCreative()) return true;
        block.playerDestroy(level, player, pos, state, be, tool);
        if (event.getExpToDrop() > 0) block.popExperience(level, pos, event.getExpToDrop());
        return true;
    }

    @Override
    protected void trail(Level level) {
        var motion = getDeltaMovement();
        level.addParticle(CORE, getX(), getY(), getZ(), 0, 0, 0);
        for (int i = 0; i < 5; i++) {
            var pos = position().subtract(motion.scale(i / 5.0));
            level.addParticle(LEAF, pos.x, pos.y, pos.z, random.nextGaussian() * 0.1,
                    random.nextGaussian() * 0.1, random.nextGaussian() * 0.1);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Extended", extended);
        tag.putBoolean("IgnoreTier", ignoreTier);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        extended = tag.getBoolean("Extended");
        ignoreTier = tag.getBoolean("IgnoreTier");
    }
}
