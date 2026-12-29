package com.xiaoyue.celestial_myriad.content.magic;

import com.xiaoyue.celestial_myriad.content.item.CrystalCurio;
import com.xiaoyue.celestial_myriad.content.magic.extension.MeleeExtension;
import com.xiaoyue.celestial_myriad.register.CMAttributes;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMSpellExtensions;
import com.xiaoyue.celestial_myriad.register.CMSpells;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class WandSpells {

    public static final int SIZE = 5;
    private static final int LEGACY_DRAW_SLOT = 1;

    public static ItemStack held(Player player) {
        if (player.getMainHandItem().is(CMItems.WAND.get())) return player.getMainHandItem();
        if (player.getOffhandItem().is(CMItems.WAND.get())) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    public static Loadout get(ItemStack wand, int slot) {
        var loadout = stored(wand, slot);
        if (loadout.spell == null && (loadout.first != null || loadout.second != null)) return new Loadout(null, null, null);
        return loadout;
    }

    public static Loadout stored(ItemStack wand, int slot) {
        CompoundTag tag = wand.getTag();
        if (tag == null || slot < 0 || slot >= SIZE) return new Loadout(null, null, null);
        if (!tag.contains("Loadouts")) return new Loadout(legacySpell(tag, slot), null, null);
        CompoundTag data = tag.getCompound("Loadouts").getCompound(Integer.toString(slot));
        var spell = CMSpells.byId(data.getString("Main"));
        var first = CMSpellExtensions.byId(data.getString("First"));
        var second = CMSpellExtensions.byId(data.getString("Second"));
        return new Loadout(spell, first, first == second ? null : second);
    }

    public static int selected(ItemStack wand) {
        CompoundTag tag = wand.getTag();
        if (tag != null && tag.contains("Loadouts")) {
            int slot = tag.getInt("ActiveLoadout");
            if (get(wand, slot).spell != null) return slot;
        }
        for (int i = 0; i < SIZE; i++) if (get(wand, i).spell != null) return i;
        return 0;
    }

    public static Loadout active(ItemStack wand) {
        return get(wand, selected(wand));
    }

    public static void select(ItemStack wand, int slot) {
        if (get(wand, slot).spell == null) return;
        loadouts(wand);
        wand.getOrCreateTag().putInt("ActiveLoadout", slot);
    }

    public static void set(ItemStack wand, int slot, Loadout loadout) {
        if (slot < 0 || slot >= SIZE || wand.isEmpty()) return;
        var slots = loadouts(wand);
        String key = Integer.toString(slot);
        if (loadout.spell == null) {
            slots.remove(key);
            return;
        }
        CompoundTag data = new CompoundTag();
        data.putString("Main", loadout.spell.id());
        if (loadout.first != null) data.putString("First", loadout.first.id());
        if (loadout.second != null && loadout.second != loadout.first) data.putString("Second", loadout.second.id());
        slots.put(key, data);
    }

    private static CompoundTag loadouts(ItemStack wand) {
        var tag = wand.getOrCreateTag();
        if (tag.contains("Loadouts")) return tag.getCompound("Loadouts");
        CompoundTag slots = new CompoundTag();
        var spell = legacySpell(tag, LEGACY_DRAW_SLOT);
        if (spell != null) {
            CompoundTag entry = new CompoundTag();
            entry.putString("Main", spell.id());
            slots.put(Integer.toString(LEGACY_DRAW_SLOT), entry);
        }
        tag.putInt("ActiveLoadout", spell == null ? 0 : LEGACY_DRAW_SLOT);
        tag.put("Loadouts", slots);
        tag.remove("Spells");
        tag.remove("SelectedSpell");
        return slots;
    }

    @Nullable
    private static CMSpell legacySpell(CompoundTag tag, int slot) {
        return slot == LEGACY_DRAW_SLOT && (tag.getInt("Spells") & (1 << slot)) != 0 ? CMSpells.DRAW : null;
    }

    public record Loadout(@Nullable CMSpell spell, @Nullable SpellExtension first, @Nullable SpellExtension second) {

        public boolean has(SpellExtension extension) {
            return first == extension || second == extension;
        }

        @Nullable
        public MeleeExtension melee() {
            if (first instanceof MeleeExtension melee) return melee;
            return second instanceof MeleeExtension melee ? melee : null;
        }

        public boolean canInstall(SpellExtension extension) {
            if (spell == null || has(extension) || !extension.canApply(spell)) return false;
            return !(extension instanceof MeleeExtension) || melee() == null;
        }

        public int cost() {
            return spell == null ? 0 : stats().mana();
        }

        public SpellStats stats() {
            return stats(null);
        }

        public SpellStats stats(@Nullable Player player) {
            if (spell == null) return new SpellStats(0, 0, 0, 0);
            var stats = spell.baseStats(player);
            if (first != null && first.canApply(spell)) stats = first.apply(spell, stats);
            if (second != null && second != first && second.canApply(spell)) stats = second.apply(spell, stats);
            var melee = melee();
            if (melee != null && stats.damage() > 0) stats = stats.withDamage(stats.damage() + melee.spellDamageBonus());
            if (player == null || stats.damage() <= 0) return stats;
            float damage = CrystalCurio.spellDamage(player, spell.seal(), stats.damage());
            return stats.withDamage((float) (damage * (player.getAttributeValue(CMAttributes.SPELL_DAMAGE.get()) / 100)));
        }

        public Loadout withExtension(int socket, @Nullable SpellExtension extension) {
            return socket == 1 ? new Loadout(spell, extension, second) : new Loadout(spell, first, extension);
        }
    }
}
