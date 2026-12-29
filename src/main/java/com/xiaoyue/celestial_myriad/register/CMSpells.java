package com.xiaoyue.celestial_myriad.register;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderMap;
import com.xiaoyue.celestial_myriad.content.magic.CMSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.astral.*;
import com.xiaoyue.celestial_myriad.content.magic.spell.firework.*;
import com.xiaoyue.celestial_myriad.content.magic.spell.lightning.*;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.BarkShieldSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.EntanglingRootsSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.LeylineDrillSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.MiningSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.WeedingSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.tide.HealingRainSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.tide.TidalSurgeSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.tide.WaterFormSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.tide.WhirlpoolSpell;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class CMSpells {

    private static final Map<String, CMSpell> SPELLS = new LinkedHashMap<>();
    private static final BiMap<String, CMSpell> LEGACY = HashBiMap.create();

    public static final CMSpell VORTEX = register(new WhirlpoolSpell(), "vortex");
    public static final CMSpell RAIN = register(new HealingRainSpell(), "rain");
    public static final CMSpell TIDAL_SURGE = register(new TidalSurgeSpell());
    public static final CMSpell WATER_FORM = register(new WaterFormSpell());

    public static final CMSpell DRAW = register(new StarRecallSpell(), "draw");
    public static final CMSpell STAR_BOLT = register(new StarlightSpell(), "star_bolt");
    public static final CMSpell STAR_SIGHT = register(new StarsightSpell(), "star_sight");
    public static final CMSpell STAR_CHAIN = register(new StarChainSpell());
    public static final CMSpell METEOR = register(new MeteorSpell());
    public static final CMSpell STAR_LANCE = register(new PiercingStarlightSpell(), "star_lance");
    public static final CMSpell STAR_PRISM = register(new StarPrismSpell());
    public static final CMSpell STAR_MELODY = register(new MelodyOfTheStarsSpell(), "star_melody");

    public static final CMSpell SKY_ROCKET = register(new FlameArrowSpell(), "sky_rocket");
    public static final CMSpell FLARE = register(new FanOfFlamesSpell(), "flare");
    public static final CMSpell SKY_LEAP = register(new SkyLeapSpell());
    public static final CMSpell FIRE_BLOOM = register(new FireworkBloomSpell(), "fire_bloom");
    public static final CMSpell DAWN_SPEAR = register(new SpearOfDawnSpell(), "dawn_spear");
    public static final CMSpell FLAME_STORM = register(new FlameStormSpell());
    public static final CMSpell TORCH_THROW = register(new TorchThrowSpell());

    public static final CMSpell LIGHTNING_STRIKE = register(new LightningStrikeSpell());
    public static final CMSpell SCATTER_LIGHTNING = register(new ScatteredLightningStrikesSpell(), "scatter_lightning");
    public static final CMSpell DRAGON_SPEAR = register(new RagingDragonLightningSpearSpell(), "dragon_spear");
    public static final CMSpell HURRICANE = register(new TempestSpell(), "hurricane");
    public static final CMSpell SKYBREAKER = register(new SkyPiercingDragonLightningSpell(), "skybreaker");
    public static final CMSpell THUNDER_DASH = register(new ThunderDashSpell());

    public static final CMSpell LEYLINE_DRILL = register(new LeylineDrillSpell());
    public static final CMSpell ENTANGLING_ROOTS = register(new EntanglingRootsSpell());
    public static final CMSpell BARK_SHIELD = register(new BarkShieldSpell());
    public static final CMSpell WEEDING = register(new WeedingSpell());
    public static final CMSpell MINING = register(new MiningSpell());

    private static CMSpell register(CMSpell spell, String oldId) {
        LEGACY.put(oldId, spell);
        return register(spell);
    }

    public static CMSpell register(CMSpell spell) {
        if (SPELLS.putIfAbsent(spell.id(), spell) != null) {
            throw new IllegalArgumentException("Duplicate spell: " + spell.id());
        }
        return spell;
    }

    public static void onConfig(ConfigHolderMap configs) {
        // 沿用旧配置分组，保留玩家调整过的数值
        for (var spell : SPELLS.values()) {
            spell.addConfig(configs, LEGACY.inverse().getOrDefault(spell, spell.id()));
        }
    }

    @Nullable
    public static CMSpell byId(String id) {
        var spell = SPELLS.get(id);
        return spell == null ? LEGACY.get(id) : spell;
    }

    @Nullable
    public static CMSpell fromSeal(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (var spell : SPELLS.values()) if (stack.is(spell.seal())) return spell;
        return null;
    }
}
