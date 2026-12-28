package com.xiaoyue.celestial_myriad.content.block.leyline;

import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarPedestalBlockEntity;
import com.xiaoyue.celestial_myriad.content.recipe.LeylineRecipe;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import dev.xkmc.l2library.base.tile.BaseBlockEntity;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

@SerialClass
public class LeylineAltarBlockEntity extends BaseBlockEntity {

    @SerialClass.SerialField
    private CompoundTag growth = new CompoundTag();

    private long lastCheck = Long.MIN_VALUE;
    private boolean complete;

    public LeylineAltarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isComplete() {
        if (level == null) return false;
        long tick = level.getGameTime();
        if (lastCheck != tick) {
            complete = LeylineStructure.matches(level, worldPosition);
            lastCheck = tick;
        }
        return complete;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1.1, 0, 1.1).expandTowards(0, 0.65, 0);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LeylineAltarBlockEntity be) {
        if ((level.getGameTime() + pos.hashCode()) % 20 != 0 || !LeylineStructure.matches(level, pos)) return;
        if (level.hasNeighborSignal(pos) || !(level.getBlockEntity(pos.below()) instanceof BarrelBlockEntity barrel)) return;
        int stone = findStone(barrel);
        var center = Vec3.atCenterOf(pos).add(0, 0.4, 0);
        for (var dir : Direction.Plane.HORIZONTAL) {
            var recipe = getRecipe(level, pos.relative(dir, 2));
            String key = dir.getName();
            var data = be.growth.getCompound(key);
            if (recipe == null || !recipe.source().equals(data.getString("source"))) {
                if (be.growth.contains(key)) {
                    be.growth.remove(key);
                    be.setChanged();
                }
                if (recipe == null) continue;
                data = new CompoundTag();
            }
            if (stone < 0) continue;
            if (data.getInt("duration") <= 0) {
                data.putString("source", recipe.source());
                data.putInt("duration", recipe.rollDuration(level.random));
                data.putInt("time", 0);
                be.growth.put(key, data);
                be.setChanged();
            }
            int time = data.getInt("time");
            int duration = data.getInt("duration");
            if (time < duration) {
                data.putInt("time", ++time);
                be.setChanged();
            }
            if (time >= duration) {
                if (!produce(barrel, stone, recipe.ore())) continue;
                stone = findStone(barrel);
                be.growth.remove(key);
                be.setChanged();
                new SimpleParticleHelper(level).particle(ParticleTypes.HAPPY_VILLAGER)
                        .position(center).count(6).spread(0, 0.25).speed(0.02).spawn();
            } else {
                new SimpleParticleHelper(level).particle(ParticleTypes.ENCHANT).position(center).spread(0, 0.08)
                        .velocity(Vec3.atLowerCornerOf(dir.getNormal()).scale(2)).count(1).spawn();
            }
        }
    }

    private static int findStone(BarrelBlockEntity barrel) {
        int slot = -1;
        for (int i = 0; i < barrel.getContainerSize(); i++) {
            var stack = barrel.getItem(i);
            if (!stack.is(Items.STONE)) continue;
            if (stack.getCount() == 1) return i;
            if (slot < 0) slot = i;
        }
        return slot;
    }

    private static boolean produce(BarrelBlockEntity barrel, int stone, Item result) {
        var ore = new ItemStack(result);
        if (ItemHandlerHelper.insertItemStacked(new InvWrapper(barrel), ore, false).isEmpty()) {
            barrel.removeItem(stone, 1);
            return true;
        }
        // 满桶时最后一块石头可以直接原位换成矿石
        if (barrel.getItem(stone).getCount() != 1) return false;
        barrel.setItem(stone, ore);
        return true;
    }

    @Nullable
    private static LeylineRecipe getRecipe(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ByakuyaAltarPedestalBlockEntity be) return LeylineRecipe.find(be.getItem().getItem());
        return null;
    }

    public void showProgress(Player player) {
        if (level == null) return;
        if (level.hasNeighborSignal(worldPosition)) {
            player.displayClientMessage(CMTooltips.leylinePausedTooltip.get(), true);
            return;
        }
        boolean missingStone = level.getBlockEntity(worldPosition.below()) instanceof BarrelBlockEntity barrel && findStone(barrel) < 0;
        if (missingStone) player.displayClientMessage(CMTooltips.leylineNoStoneTooltip.withColor(ChatFormatting.YELLOW), false);
        for (var dir : Direction.Plane.HORIZONTAL) {
            var pos = worldPosition.relative(dir, 2);
            var recipe = getRecipe(level, pos);
            var data = growth.getCompound(dir.getName());
            var line = CMTooltips.leylineDirectionTooltips.get(dir.get2DDataValue()).withColor(ChatFormatting.GOLD);
            if (recipe == null) {
                var hint = level.getBlockEntity(pos) instanceof ByakuyaAltarPedestalBlockEntity
                        ? CMTooltips.leylineSampleTooltip : CMTooltips.leylineSlotTooltip;
                line.append(hint.withGray());
            } else if (!recipe.source().equals(data.getString("source")) || data.getInt("duration") <= 0) {
                line.append(CMTooltips.leylineStartTooltip.withColor(ChatFormatting.AQUA, recipe.ore().getDescription()));
            } else {
                int left = data.getInt("duration") - data.getInt("time");
                var status = left > 0 ? CMTooltips.leylineTimeTooltip.get(left)
                        : missingStone ? CMTooltips.leylineReadyTooltip.get()
                        : CMTooltips.leylineFullTooltip.get();
                line.append(CMTooltips.leylineGrowthTooltip.withColor(ChatFormatting.AQUA,
                        recipe.ore().getDescription(), status));
            }
            player.displayClientMessage(line, false);
        }
    }
}
