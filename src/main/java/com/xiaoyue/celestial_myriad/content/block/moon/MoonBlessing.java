package com.xiaoyue.celestial_myriad.content.block.moon;

import com.xiaoyue.celestial_core.utils.CCUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class MoonBlessing {

    public static final int LIMIT = 10;
    public static final double BONUS = 0.05;
    private static final String KEY = "celestial_myriad:moon_blessings";

    public static boolean fullMoon(Level level) {
        long time = Math.floorMod(level.getDayTime(), 24000L);
        return level.dimensionType().natural() && time >= 13000 && time < 23000 && CCUtils.isFullMoon(level);
    }

    public static ListTag history(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getList(KEY, Tag.TAG_COMPOUND);
    }

    public static boolean used(Level level, ListTag history) {
        long day = Math.floorDiv(level.getDayTime(), 24000L);
        for (int i = 0; i < history.size(); i++) {
            if (history.getCompound(i).getLong("Day") == day) return true;
        }
        return false;
    }

    public static boolean grant(ServerPlayer player, Attribute attr) {
        var level = player.serverLevel();
        var history = history(player);
        if (history.size() >= LIMIT || !fullMoon(level) || used(level, history)) return false;
        var key = ForgeRegistries.ATTRIBUTES.getKey(attr);
        if (key == null || !apply(player, attr, history.size())) return false;

        var entry = new CompoundTag();
        entry.putString("Attribute", key.toString());
        entry.putLong("Day", Math.floorDiv(level.getDayTime(), 24000L));
        history.add(entry);
        var data = player.getPersistentData();
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(KEY, history);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        return true;
    }

    public static void restore(ServerPlayer player) {
        var history = history(player);
        for (int i = 0; i < history.size(); i++) {
            var id = ResourceLocation.tryParse(history.getCompound(i).getString("Attribute"));
            if (id == null) continue;
            var attr = ForgeRegistries.ATTRIBUTES.getValue(id);
            if (attr != null) apply(player, attr, i);
        }
    }

    private static boolean apply(ServerPlayer player, Attribute attr, int index) {
        var instance = player.getAttribute(attr);
        // 每次祝福单独乘算，重生时按原顺序补回缺失的修饰符。
        var id = UUID.nameUUIDFromBytes((KEY + "/" + index).getBytes(StandardCharsets.UTF_8));
        if (instance == null || instance.getModifier(id) != null) return false;
        instance.addPermanentModifier(new AttributeModifier(id, "Full Moon Blessing", BONUS,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
        return true;
    }
}
