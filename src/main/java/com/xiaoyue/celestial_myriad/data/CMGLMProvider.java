package com.xiaoyue.celestial_myriad.data;

import com.xiaoyue.celestial_core.content.loot.AddLootTableModifier;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;

public class CMGLMProvider extends GlobalLootModifierProvider {

    public CMGLMProvider(PackOutput output) {
        super(output, CelestialMyriad.MODID);
    }

    @Override
    protected void start() {
        addSeal(BuiltInLootTables.ABANDONED_MINESHAFT, CMLootTableGen.DRAW_SEAL, 0.32F);
        addSeal(BuiltInLootTables.ANCIENT_CITY, CMLootTableGen.DRAW_SEAL, 0.45F);
        addSeal(BuiltInLootTables.STRONGHOLD_LIBRARY, CMLootTableGen.DRAW_SEAL, 0.55F);
        addSeal(BuiltInLootTables.RUINED_PORTAL, CMLootTableGen.STAR_BOLT_SEAL, 0.35F);
        addSeal(BuiltInLootTables.END_CITY_TREASURE, CMLootTableGen.STAR_BOLT_SEAL, 0.55F);
        addSeal(BuiltInLootTables.PILLAGER_OUTPOST, CMLootTableGen.SKY_ROCKET_SEAL, 0.42F);
        addSeal(BuiltInLootTables.NETHER_BRIDGE, CMLootTableGen.SKY_ROCKET_SEAL, 0.50F);
        addSeal(BuiltInLootTables.UNDERWATER_RUIN_SMALL, CMLootTableGen.VORTEX_SEAL, 0.28F);
        addSeal(BuiltInLootTables.SHIPWRECK_MAP, CMLootTableGen.VORTEX_SEAL, 0.42F);
        addSeal(BuiltInLootTables.SHIPWRECK_SUPPLY, CMLootTableGen.RAIN_SEAL, 0.38F);
        addSeal(BuiltInLootTables.IGLOO_CHEST, CMLootTableGen.RAIN_SEAL, 0.55F);
        addSeal(BuiltInLootTables.STRONGHOLD_CORRIDOR, CMLootTableGen.STAR_SIGHT_SEAL, 0.40F);
        addSeal(BuiltInLootTables.ANCIENT_CITY_ICE_BOX, CMLootTableGen.STAR_SIGHT_SEAL, 0.55F);
        addSeal(BuiltInLootTables.STRONGHOLD_CROSSING, CMLootTableGen.STAR_CHAIN_SEAL, 0.50F);
        addSeal(BuiltInLootTables.WOODLAND_MANSION, CMLootTableGen.STAR_CHAIN_SEAL, 0.32F);
        addSeal("meteor_ancient_city", BuiltInLootTables.ANCIENT_CITY, CMLootTableGen.METEOR_SEAL, 0.24F);
        addSeal("meteor_end_city", BuiltInLootTables.END_CITY_TREASURE, CMLootTableGen.METEOR_SEAL, 0.36F);
        addSeal(BuiltInLootTables.BASTION_OTHER, CMLootTableGen.FLARE_SEAL, 0.36F);
        addSeal(BuiltInLootTables.BASTION_HOGLIN_STABLE, CMLootTableGen.FLARE_SEAL, 0.42F);
        addSeal(BuiltInLootTables.BASTION_BRIDGE, CMLootTableGen.SKY_LEAP_SEAL, 0.46F);
        addSeal(BuiltInLootTables.BASTION_TREASURE, CMLootTableGen.SKY_LEAP_SEAL, 0.65F);
        addSeal("tidal_surge_underwater_ruin_big", BuiltInLootTables.UNDERWATER_RUIN_BIG, CMLootTableGen.TIDAL_SURGE_SEAL, 0.28F);
        addSeal("tidal_surge_buried_treasure", BuiltInLootTables.BURIED_TREASURE, CMLootTableGen.TIDAL_SURGE_SEAL, 0.36F);
        addSeal("piercing_starlight_stronghold_library", BuiltInLootTables.STRONGHOLD_LIBRARY, CMLootTableGen.STAR_LANCE_SEAL, 0.32F);
        addSeal("piercing_starlight_end_city_treasure", BuiltInLootTables.END_CITY_TREASURE, CMLootTableGen.STAR_LANCE_SEAL, 0.28F);
        addSeal("star_prism_ancient_city", BuiltInLootTables.ANCIENT_CITY, CMLootTableGen.STAR_PRISM_SEAL, 0.16F);
        addSeal("star_prism_end_city", BuiltInLootTables.END_CITY_TREASURE, CMLootTableGen.STAR_PRISM_SEAL, 0.24F);
        addSeal("firework_bloom_woodland_mansion", BuiltInLootTables.WOODLAND_MANSION, CMLootTableGen.FIRE_BLOOM_SEAL, 0.32F);
        addSeal("firework_bloom_nether_bridge", BuiltInLootTables.NETHER_BRIDGE, CMLootTableGen.FIRE_BLOOM_SEAL, 0.28F);
        addSeal("spear_of_dawn_nether_bridge", BuiltInLootTables.NETHER_BRIDGE, CMLootTableGen.DAWN_SPEAR_SEAL, 0.26F);
        addSeal("spear_of_dawn_bastion_treasure", BuiltInLootTables.BASTION_TREASURE, CMLootTableGen.DAWN_SPEAR_SEAL, 0.32F);
        addSeal("flame_storm_bastion_bridge", BuiltInLootTables.BASTION_BRIDGE, CMLootTableGen.FLAME_STORM_SEAL, 0.28F);
        addSeal("flame_storm_woodland_mansion", BuiltInLootTables.WOODLAND_MANSION, CMLootTableGen.FLAME_STORM_SEAL, 0.24F);
        addSeal("lightning_strike_pillager_outpost", BuiltInLootTables.PILLAGER_OUTPOST, CMLootTableGen.LIGHTNING_STRIKE_SEAL, 0.38F);
        addSeal("lightning_strike_ruined_portal", BuiltInLootTables.RUINED_PORTAL, CMLootTableGen.LIGHTNING_STRIKE_SEAL, 0.3F);
        addSeal("scattered_lightning_strikes_jungle_temple", BuiltInLootTables.JUNGLE_TEMPLE, CMLootTableGen.SCATTER_LIGHTNING_SEAL, 0.36F);
        addSeal("scattered_lightning_strikes_stronghold_crossing", BuiltInLootTables.STRONGHOLD_CROSSING, CMLootTableGen.SCATTER_LIGHTNING_SEAL, 0.32F);
        addSeal("raging_dragon_lightning_spear_bastion_treasure", BuiltInLootTables.BASTION_TREASURE, CMLootTableGen.DRAGON_SPEAR_SEAL, 0.24F);
        addSeal("raging_dragon_lightning_spear_end_city_treasure", BuiltInLootTables.END_CITY_TREASURE, CMLootTableGen.DRAGON_SPEAR_SEAL, 0.22F);
        addSeal("tempest_shipwreck_treasure", BuiltInLootTables.SHIPWRECK_TREASURE, CMLootTableGen.HURRICANE_SEAL, 0.24F);
        addSeal("tempest_woodland_mansion", BuiltInLootTables.WOODLAND_MANSION, CMLootTableGen.HURRICANE_SEAL, 0.28F);
        addSeal("sky_piercing_dragon_lightning_ancient_city", BuiltInLootTables.ANCIENT_CITY, CMLootTableGen.SKYBREAKER_SEAL, 0.22F);
        addSeal("sky_piercing_dragon_lightning_end_city_treasure", BuiltInLootTables.END_CITY_TREASURE, CMLootTableGen.SKYBREAKER_SEAL, 0.26F);
        addSeal("thunder_dash_pillager_outpost", BuiltInLootTables.PILLAGER_OUTPOST, CMLootTableGen.THUNDER_DASH_SEAL, 0.32F);
        addSeal("thunder_dash_desert_pyramid", BuiltInLootTables.DESERT_PYRAMID, CMLootTableGen.THUNDER_DASH_SEAL, 0.25F);
        addSeal("melody_of_the_stars_stronghold_library", BuiltInLootTables.STRONGHOLD_LIBRARY, CMLootTableGen.STAR_MELODY_SEAL, 0.28F);
        addSeal("melody_of_the_stars_ancient_city", BuiltInLootTables.ANCIENT_CITY, CMLootTableGen.STAR_MELODY_SEAL, 0.2F);
        addSeal("entangling_roots_jungle_temple", BuiltInLootTables.JUNGLE_TEMPLE, CMLootTableGen.ENTANGLING_ROOTS_SEAL, 0.42F);
        addSeal("entangling_roots_mineshaft", BuiltInLootTables.ABANDONED_MINESHAFT, CMLootTableGen.ENTANGLING_ROOTS_SEAL, 0.24F);
        addSeal("bark_shield_woodland_mansion", BuiltInLootTables.WOODLAND_MANSION, CMLootTableGen.BARK_SHIELD_SEAL, 0.36F);
        addSeal("bark_shield_pillager_outpost", BuiltInLootTables.PILLAGER_OUTPOST, CMLootTableGen.BARK_SHIELD_SEAL, 0.28F);
    }

    private void addSeal(ResourceLocation chest, ResourceLocation seal, float chance) {
        String path = chest.getPath();
        addSeal(path.substring(path.lastIndexOf('/') + 1), chest, seal, chance);
    }

    private void addSeal(String name, ResourceLocation chest, ResourceLocation seal, float chance) {
        add("seal_" + name, new AddLootTableModifier(seal,
                new LootTableIdCondition.Builder(chest).build(), LootItemRandomChanceCondition.randomChance(chance).build()));
    }
}
