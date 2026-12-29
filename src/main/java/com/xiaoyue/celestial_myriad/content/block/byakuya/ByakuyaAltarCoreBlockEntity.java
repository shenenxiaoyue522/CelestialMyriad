package com.xiaoyue.celestial_myriad.content.block.byakuya;

import com.xiaoyue.celestial_invoker.content.client.helper.SimpleParticleHelper;
import com.xiaoyue.celestial_myriad.content.item.DevouringJar;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.content.recipe.InfusionRecipe;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMRecipes;
import dev.xkmc.l2library.base.tile.BaseBlockEntity;
import dev.xkmc.l2library.base.tile.BaseContainerListener;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@SerialClass
public class ByakuyaAltarCoreBlockEntity extends BaseBlockEntity implements BaseContainerListener {

    /** 每种材料贡献的注魔时长（tick），材料越多合成越慢 */
    private static final int TICKS_PER_MATERIAL = 60;

    private long nextStructureCheck;

    @SerialClass.SerialField
    private int altarLevel = 1;

    @SerialClass.SerialField
    private final ByakuyaAltarCoreContainer container = new ByakuyaAltarCoreContainer().add(this).setMax(1);

    @SerialClass.SerialField
    public long craftStartTick = 0;

    @SerialClass.SerialField
    public int craftTotal = 0;

    @SerialClass.SerialField
    public ItemStack craftResult = ItemStack.EMPTY;

    @SerialClass.SerialField
    public List<BlockPos> activePedestals = new ArrayList<>();

    @SerialClass.SerialField
    public List<ItemStack> craftMaterials = new ArrayList<>();

    public ByakuyaAltarCoreBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ByakuyaAltarCoreBlockEntity be) {
        if (!(level instanceof ServerLevel server)) {
            if (be.isCrafting()) be.spawnCraftParticles(level);
            return;
        }
        if (server.getGameTime() >= be.nextStructureCheck) {
            be.nextStructureCheck = server.getGameTime() + 10;
            int tier = be.getAltarLevel();
            if (be.altarLevel != tier) {
                be.altarLevel = tier;
                be.notifyTile();
            }
        }
        if (!be.isCrafting()) return;
        if (be.craftMaterials.isEmpty()) be.removePedestalItems(server);
        if (server.getGameTime() - be.craftStartTick >= be.craftTotal) {
            be.finishCraft(server);
        }
    }

    @Override
    public void notifyTile() {
        sync();
        setChanged();
    }

    public boolean isCrafting() {
        return craftTotal > 0;
    }

    @Override
    public AABB getRenderBoundingBox() {
        double radius = isCrafting() ? 3.5 : altarLevel >= 3 ? 2 : altarLevel == 2 ? 1 : 0.5;
        return new AABB(worldPosition).inflate(radius, 0, radius).expandTowards(0, 2, 0);
    }

    public double getProgress(double time) {
        if (craftTotal <= 0) return 0;
        return Math.max(0, Math.min(1, (time - craftStartTick) / craftTotal));
    }

    /** 第 index 个基座的吸收进度：0 未开始，1 已抵达核心 */
    public double getPedestalProgress(int index, double time) {
        int n = activePedestals.size();
        if (n == 0 || craftTotal <= 0 || index < 0 || index >= n) return 0;
        double start = index / (double) (n + 1);
        double end = (index + 1.0) / (n + 1);
        double p = getProgress(time);
        if (p <= start) return 0;
        if (p >= end) return 1;
        return (p - start) / (end - start);
    }

    public ItemStack getItem() {
        return container.getItem(0);
    }

    public void setItem(ItemStack stack) {
        container.setItem(0, stack);
        notifyTile();
    }

    public int getAltarLevel() {
        return level instanceof ServerLevel server ? ByakuyaAltarStructure.getLevel(server, worldPosition) : altarLevel;
    }

    public void tryCraft(Player player) {
        if (level == null || level.isClientSide()) return;
        if (isCrafting()) {
            player.displayClientMessage(CMTooltips.altarBusyTooltip.get(), true);
            return;
        }
        ItemStack center = getItem();
        if (center.isEmpty()) {
            player.displayClientMessage(CMTooltips.altarEmptyTooltip.get(), true);
            return;
        }
        List<ByakuyaAltarPedestalBlockEntity> pedestals = scanPedestals();
        Component failure = null;
        for (InfusionRecipe recipe : level.getRecipeManager().getAllRecipesFor(CMRecipes.RT_INFUSION.get())) {
            if (recipe.isIncomplete() || !recipe.input.test(center)) continue;
            var matched = tryMatch(recipe.ingredients, pedestals);
            if (matched == null) continue;
            if (recipe.altarLevel > 1 && getAltarLevel() < recipe.altarLevel) {
                if (failure == null) failure = CMTooltips.altarRequiredTooltip.get(
                        CMTooltips.altarLevel(recipe.altarLevel));
                continue;
            }
            var mana = PlayerMana.get(player);
            if (recipe.manaCost > 0 && !mana.spendMana(recipe.manaCost)) {
                failure = CMTooltips.noManaTooltip.get(
                        (int) Math.ceil(recipe.manaCost - mana.availableMana()));
                continue;
            }
            craftResult = recipe.getResultItem(level.registryAccess());
            DevouringJar.copyMarks(center, craftResult);
            craftTotal = recipe.ingredients.size() * TICKS_PER_MATERIAL;
            craftStartTick = level.getGameTime();
            for (var pedestal : matched) {
                activePedestals.add(pedestal.getBlockPos().subtract(worldPosition));
                craftMaterials.add(pedestal.getItem().copy());
                pedestal.setItem(ItemStack.EMPTY);
            }
            level.playSound(null, worldPosition, SoundEvents.EVOKER_CAST_SPELL, SoundSource.BLOCKS, 1.0F, 1.0F);
            notifyTile();
            return;
        }
        if (failure != null) player.displayClientMessage(failure, true);
        level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    public void dropContents(Level level) {
        Block.popResource(level, worldPosition, getItem());
        for (var stack : craftMaterials) Block.popResource(level, worldPosition, stack);
    }

    private void finishCraft(ServerLevel level) {
        setItem(ItemStack.EMPTY);
        Block.popResource(level, worldPosition.above(), craftResult.copy());
        craftResult = ItemStack.EMPTY;
        activePedestals.clear();
        craftMaterials.clear();
        craftTotal = 0;
        craftStartTick = 0;
        level.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.3,
                worldPosition.getZ() + 0.5, 24, 0.12, 0.08, 0.12, 0.08);
        level.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        notifyTile();
    }

    /** 基座物品逐个被吸收，抵达核心时从基座消失 */
    private void removePedestalItems(ServerLevel server) {
        long time = server.getGameTime();
        for (int i = 0; i < activePedestals.size(); i++) {
            if (getPedestalProgress(i, time) < 1) continue;
            BlockPos p = worldPosition.offset(activePedestals.get(i));
            if (server.getBlockEntity(p) instanceof ByakuyaAltarPedestalBlockEntity be
                    && be.getBlockState().is(CMBlocks.PEDESTAL.get()) && !be.getItem().isEmpty()) {
                be.setItem(ItemStack.EMPTY);
            }
        }
    }

    private void spawnCraftParticles(Level level) {
        double cx = worldPosition.getX() + 0.5;
        double cy = worldPosition.getY() + 1.3;
        double cz = worldPosition.getZ() + 0.5;
        long time = level.getGameTime();
        for (int i = 0; i < activePedestals.size(); i++) {
            double p = getPedestalProgress(i, time);
            if (p <= 0 || p >= 1) continue;
            BlockPos off = activePedestals.get(i);
            double px = worldPosition.getX() + off.getX() + 0.5;
            double py = worldPosition.getY() + off.getY() + ByakuyaAltarPedestalBlockEntity.ITEM_HEIGHT;
            double pz = worldPosition.getZ() + off.getZ() + 0.5;
            double x = px + (cx - px) * p;
            double y = py + (cy - py) * p + Math.sin(p * Math.PI) * 0.8;
            double z = pz + (cz - pz) * p;
            new SimpleParticleHelper(level).particle(ParticleTypes.PORTAL)
                    .position(x, y, z).count(5).spread(0, 0.45).speed(0.085).spawn();
        }
    }

    /** 扫描以核心为中心的 7x7 范围内自由摆放的基座 */
    private List<ByakuyaAltarPedestalBlockEntity> scanPedestals() {
        List<ByakuyaAltarPedestalBlockEntity> pedestals = new ArrayList<>();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos pos = worldPosition.offset(dx, 0, dz);
                if (level != null && level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof ByakuyaAltarPedestalBlockEntity be
                        && be.getBlockState().is(CMBlocks.PEDESTAL.get()) && !be.getItem().isEmpty()) {
                    pedestals.add(be);
                }
            }
        }
        return pedestals;
    }

    @Nullable
    private List<ByakuyaAltarPedestalBlockEntity> tryMatch(List<Ingredient> ingredients, List<ByakuyaAltarPedestalBlockEntity> pedestals) {
        boolean[] used = new boolean[pedestals.size()];
        for (Ingredient ingredient : ingredients) {
            boolean found = false;
            for (int i = 0; i < pedestals.size(); i++) {
                if (!used[i] && ingredient.test(pedestals.get(i).getItem())) {
                    used[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) return null;
        }
        List<ByakuyaAltarPedestalBlockEntity> matched = new ArrayList<>();
        for (int i = 0; i < pedestals.size(); i++) {
            if (used[i]) {
                matched.add(pedestals.get(i));
            }
        }
        return matched;
    }
}
