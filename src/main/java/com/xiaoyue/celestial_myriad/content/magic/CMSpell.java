package com.xiaoyue.celestial_myriad.content.magic;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderMap;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.item.MageArmorItem;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.config.ModConfig;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public abstract class CMSpell {

    private final String id;
    private final Supplier<? extends Item> seal;
    private final IntConfigEntry mana, range, cooldown, rangeBonus;
    private final DoubleConfigEntry damage, speed;

    public TooltipHolder tooltip;

    protected CMSpell(String id, Supplier<? extends Item> seal, SpellStats stats, int cooldown, int extendedRange, TooltipHolder tooltip) {
        this.id = id;
        this.seal = seal;
        this.tooltip = tooltip;
        this.mana = IntConfigEntry.define("Mana", stats.mana(), 1, 100000, "Mana per cast");
        this.range = stats.range() > 0 ? IntConfigEntry.define("Range", stats.range(), 1, 64, "Base range in blocks") : null;
        this.rangeBonus = range == null ? null : IntConfigEntry.defineFromZero("Range Bonus", extendedRange - stats.range(), 32, "Extra blocks with Reach");
        this.cooldown = IntConfigEntry.define("Cooldown", cooldown, 1, 12000, "Cooldown in ticks");
        this.damage = stats.damage() > 0 ? DoubleConfigEntry.defineBigRange("Damage", stats.damage(), "Base damage") : null;
        this.speed = stats.speed() > 0 ? DoubleConfigEntry.define("Speed", stats.speed(), 0.1, 3, "Projectile speed or movement strength") : null;
    }

    public void addConfig(ConfigHolderMap configs, String category) {
        var type = ModConfig.Type.COMMON;
        configs.addConfig(category, mana, type);
        if (range != null) {
            configs.addConfig(category, range, type);
            configs.addConfig(category, rangeBonus, type);
        }
        configs.addConfig(category, cooldown, type);
        if (damage != null) configs.addConfig(category, damage, type);
        if (speed != null) configs.addConfig(category, speed, type);
    }

    public final String id() {
        return id;
    }

    public final Item seal() {
        return seal.get();
    }

    public final SpellStats baseStats() {
        return baseStats(null);
    }

    final SpellStats baseStats(@Nullable Player player) {
        int ticks = player == null ? cooldown.get() : MageArmorItem.cooldownTicks(player, cooldown.get());
        return new SpellStats(mana.get(), range == null ? 0 : range.get(), damage == null ? 0 : damage.floatValue(),
                speed == null ? 0 : speed.get(), false, false, ticks);
    }

    public final int rangeBonus() {
        return rangeBonus == null ? 0 : rangeBonus.get();
    }

    public int channelInterval() {
        return 0;
    }

    public int chargeTicks() {
        return 0;
    }

    public boolean isOnCooldown(Player player) {
        return player.getCooldowns().isOnCooldown(seal());
    }

    public void startCooldown(Player player) {
        player.getCooldowns().addCooldown(seal(), MageArmorItem.cooldownTicks(player, cooldown.get()));
    }

    public Component title() {
        return seal().getDescription();
    }

    protected Component description() {
        return tooltip.get(0).withGray();
    }

    public void appendTooltip(List<Component> lines, SpellStats stats) {
        lines.add(description());
        lines.add(stat(CMTooltips.manaTooltip, stats.mana(), 0x9CDAF2));
        appendCooldownAndRange(lines, stats);
    }

    protected final void appendCooldownAndRange(List<Component> lines, SpellStats stats) {
        lines.add(stat(CMTooltips.cooldownTooltip, stats.cooldown() / 20.0, 0xC4B5FD));
        if (range != null) lines.add(stat(CMTooltips.rangeTooltip, stats.range(), 0x9CE4DE));
    }

    protected final void appendProjectileStats(List<Component> lines, SpellStats stats, TooltipEntry damageTip) {
        lines.add(stat(damageTip, stats.damage(), 0xF29292));
        lines.add(stat(CMTooltips.speedTooltip, stats.speed() * 20, 0xF1DB9F));
    }

    protected static Component stat(TooltipEntry tip, double value, int color) {
        var number = Component.literal(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(value)).withStyle(s -> s.withColor(color));
        return tip.withGray(number);
    }

    public final boolean cast(ServerLevel level, Player player) {
        return cast(level, player, new WandSpells.Loadout(this, null, null));
    }

    public final boolean hasMana(Player player, int cost) {
        double missing = cost - PlayerMana.get(player).availableMana();
        if (missing <= 0) return true;
        player.displayClientMessage(CMTooltips.noManaTooltip.get((int) Math.ceil(missing)), true);
        return false;
    }

    public final boolean cast(ServerLevel level, Player player, WandSpells.Loadout loadout) {
        if (loadout.spell() != this || isOnCooldown(player) || player.getTicksUsingItem() < chargeTicks()) return false;
        var stats = loadout.stats(player);
        if (!hasMana(player, stats.mana())) return false;
        if (!apply(level, player, stats)) {
            player.displayClientMessage(tooltip.get(1).get(stats.range()), true);
            return false;
        }
        PlayerMana.get(player).spendMana(stats.mana(), true);
        if (channelInterval() == 0) player.getCooldowns().addCooldown(seal(), stats.cooldown());
        if (player.getTicksUsingItem() == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.15F);
        }
        return true;
    }

    protected abstract boolean apply(ServerLevel level, Player player, SpellStats stats);
}
