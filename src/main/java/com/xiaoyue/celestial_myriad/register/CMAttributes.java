package com.xiaoyue.celestial_myriad.register;

import com.tterrag.registrate.util.entry.RegistryEntry;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public class CMAttributes {

    public static final RegistryEntry<Attribute> MAX_MANA = CelestialMyriad.REGISTRATE
            .simple("max_mana", Registries.ATTRIBUTE, () -> new RangedAttribute("attribute.celestial_myriad.max_mana", 100, 0, 100000).setSyncable(true));

    public static final RegistryEntry<Attribute> MANA_REGEN = CelestialMyriad.REGISTRATE
            .simple("mana_regen", Registries.ATTRIBUTE, () -> new RangedAttribute("attribute.celestial_myriad.mana_regen", 100, 0, 100000).setSyncable(true));

    public static final RegistryEntry<Attribute> SPELL_DAMAGE = CelestialMyriad.REGISTRATE
            .simple("spell_damage", Registries.ATTRIBUTE, () -> new RangedAttribute("attribute.celestial_myriad.spell_damage", 100, 0, 100000).setSyncable(true));

    public static void register() {
        CelestialMyriad.REGISTRATE.addRawLang("attribute.celestial_myriad.max_mana", "Max Mana");
        CelestialMyriad.REGISTRATE.addRawLang("attribute.celestial_myriad.mana_regen", "Mana Regeneration");
        CelestialMyriad.REGISTRATE.addRawLang("attribute.celestial_myriad.spell_damage", "Spell Damage");
    }
}
