package com.xiaoyue.celestial_myriad.content.magic.spell.firework;

import com.xiaoyue.celestial_myriad.content.magic.projectile.SpellProjectile;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

public class ThrownTorchProjectile extends SpellProjectile implements ItemSupplier {

    private final ItemStack torch = new ItemStack(Items.TORCH);

    public ThrownTorchProjectile(EntityType<? extends ThrownTorchProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public ItemStack getItem() {
        return torch;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        if (!(hit instanceof BlockHitResult block) || !(getOwner() instanceof ServerPlayer player)
                || player.level() != level || !player.isAlive() || player.isSpectator() || !player.mayBuild()) return;
        var face = block.getDirection();
        if (face == Direction.DOWN) return;
        var pos = block.getBlockPos().relative(face);
        if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos) || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, face, torch) || !level.isEmptyBlock(pos)) return;
        var state = face == Direction.UP ? Blocks.TORCH.defaultBlockState()
                : Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, face);
        if (!state.canSurvive(level, pos)) return;

        var snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, state, Block.UPDATE_KNOWN_SHAPE)) return;
        if (ForgeEventFactory.onBlockPlace(player, snapshot, face)) {
            if (level.getBlockState(pos) == state) level.setBlock(pos, snapshot.getReplacedBlock(), Block.UPDATE_KNOWN_SHAPE);
            return;
        }
        level.markAndNotifyBlock(pos, level.getChunkAt(pos), snapshot.getReplacedBlock(), state, Block.UPDATE_ALL, 512);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
        var sound = state.getSoundType(level, pos, player);
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, 1, 0.8F);
    }

    @Override
    protected void trail(Level level) {
        level.addParticle(ParticleTypes.SMALL_FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
        if (tickCount % 2 == 0) level.addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.02, 0);
    }
}
