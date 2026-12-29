package com.xiaoyue.celestial_myriad.content.magic;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.item.MageArmorItem;
import com.xiaoyue.celestial_myriad.register.CMAttributes;
import com.xiaoyue.celestial_myriad.register.CMItems;
import dev.xkmc.l2library.capability.player.PlayerCapabilityHolder;
import dev.xkmc.l2library.capability.player.PlayerCapabilityNetworkHandler;
import dev.xkmc.l2library.capability.player.PlayerCapabilityTemplate;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

import java.util.ArrayList;
import java.util.List;

@SerialClass
public class PlayerMana extends PlayerCapabilityTemplate<PlayerMana> {

    @ConfigHolderEntry(category = "mana")
    public static DoubleConfigEntry regen = DoubleConfigEntry.define("Mana Regen", 0.5, 0, 100,
            "Mana restored per tick at 100% mana regeneration");

    public static final Capability<PlayerMana> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final PlayerCapabilityHolder<PlayerMana> HOLDER = new PlayerCapabilityHolder<>(
            CelestialMyriad.loc("mana"), CAPABILITY, PlayerMana.class, PlayerMana::new, PlayerCapabilityNetworkHandler::new);

    @SerialClass.SerialField
    public double mana = 100;

    @SerialClass.SerialField(toTracking = true)
    public List<Long> barkShieldExpiry = new ArrayList<>();

    @Override
    public void onClone(boolean wasDeath) {
        if (wasDeath) barkShieldExpiry.clear();
    }

    public static void register() {
    }

    public static PlayerMana get(Player player) {
        return HOLDER.get(player);
    }

    public double maxMana() {
        return player.getAttributeValue(CMAttributes.MAX_MANA.get());
    }

    public void addMana(double value) {
        mana = Math.max(0, Math.min(maxMana(), mana + value));
        if (player instanceof ServerPlayer sp) HOLDER.network.toClientSyncAll(sp);
    }

    public double availableMana() {
        return Math.min(mana, maxMana());
    }

    public boolean spendMana(int cost) {
        return spendMana(cost, false);
    }

    boolean spendMana(int cost, boolean spell) {
        if (!(player instanceof ServerPlayer sp) || cost <= 0 || availableMana() < cost) return false;
        mana = availableMana() - cost;
        if (spell) mana += MageArmorItem.onSpellCast(sp, cost);
        HOLDER.network.toClientSyncAll(sp);
        return true;
    }

    public void expireBarkShields() {
        if (barkShieldExpiry.isEmpty() || !(player instanceof ServerPlayer sp)) return;
        long time = player.level().getGameTime();
        if (barkShieldExpiry.removeIf(end -> end <= time)) {
            HOLDER.network.toClientSyncAll(sp);
            HOLDER.network.toTracking(sp);
        }
    }

    @Override
    public void tick() {
        if (!(player instanceof ServerPlayer)) return;
        expireBarkShields();
        if (player.getUseItem().is(CMItems.WAND.get()) || mana >= maxMana()) return;
        double amount = regen.get() * player.getAttributeValue(CMAttributes.MANA_REGEN.get()) / 100;
        if (amount > 0) addMana(amount);
    }
}
