package com.xiaoyue.celestial_myriad.data;

import com.tterrag.registrate.providers.loot.RegistrateLootTableProvider;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class CMLootTableGen {

    public static final ResourceLocation DRAW_SEAL = CMItems.DRAW_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation STAR_BOLT_SEAL = CMItems.STAR_BOLT_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation SKY_ROCKET_SEAL = CMItems.SKY_ROCKET_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation VORTEX_SEAL = CMItems.VORTEX_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation RAIN_SEAL = CMItems.RAIN_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation STAR_SIGHT_SEAL = CMItems.STAR_SIGHT_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation STAR_CHAIN_SEAL = CMItems.STAR_CHAIN_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation METEOR_SEAL = CMItems.METEOR_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation FLARE_SEAL = CMItems.FLARE_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation SKY_LEAP_SEAL = CMItems.SKY_LEAP_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation TIDAL_SURGE_SEAL = CMItems.TIDAL_SURGE_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation STAR_LANCE_SEAL = CMItems.STAR_LANCE_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation STAR_PRISM_SEAL = CMItems.STAR_PRISM_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation FIRE_BLOOM_SEAL = CMItems.FIRE_BLOOM_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation DAWN_SPEAR_SEAL = CMItems.DAWN_SPEAR_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation FLAME_STORM_SEAL = CMItems.FLAME_STORM_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation LIGHTNING_STRIKE_SEAL = CMItems.LIGHTNING_STRIKE_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation SCATTER_LIGHTNING_SEAL = CMItems.SCATTER_LIGHTNING_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation DRAGON_SPEAR_SEAL = CMItems.DRAGON_SPEAR_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation HURRICANE_SEAL = CMItems.HURRICANE_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation SKYBREAKER_SEAL = CMItems.SKYBREAKER_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation THUNDER_DASH_SEAL = CMItems.THUNDER_DASH_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation STAR_MELODY_SEAL = CMItems.STAR_MELODY_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation ENTANGLING_ROOTS_SEAL = CMItems.ENTANGLING_ROOTS_SEAL.getId().withPrefix("chests/");
    public static final ResourceLocation BARK_SHIELD_SEAL = CMItems.BARK_SHIELD_SEAL.getId().withPrefix("chests/");

    public static void onLootGen(RegistrateLootTableProvider pvd) {
        pvd.addLootAction(LootContextParamSets.CHEST, cons -> {
            cons.accept(DRAW_SEAL, seal(CMItems.DRAW_SEAL.get()));
            cons.accept(STAR_BOLT_SEAL, seal(CMItems.STAR_BOLT_SEAL.get()));
            cons.accept(SKY_ROCKET_SEAL, seal(CMItems.SKY_ROCKET_SEAL.get()));
            cons.accept(VORTEX_SEAL, seal(CMItems.VORTEX_SEAL.get()));
            cons.accept(RAIN_SEAL, seal(CMItems.RAIN_SEAL.get()));
            cons.accept(STAR_SIGHT_SEAL, seal(CMItems.STAR_SIGHT_SEAL.get()));
            cons.accept(STAR_CHAIN_SEAL, seal(CMItems.STAR_CHAIN_SEAL.get()));
            cons.accept(METEOR_SEAL, seal(CMItems.METEOR_SEAL.get()));
            cons.accept(FLARE_SEAL, seal(CMItems.FLARE_SEAL.get()));
            cons.accept(SKY_LEAP_SEAL, seal(CMItems.SKY_LEAP_SEAL.get()));
            cons.accept(TIDAL_SURGE_SEAL, seal(CMItems.TIDAL_SURGE_SEAL.get()));
            cons.accept(STAR_LANCE_SEAL, seal(CMItems.STAR_LANCE_SEAL.get()));
            cons.accept(STAR_PRISM_SEAL, seal(CMItems.STAR_PRISM_SEAL.get()));
            cons.accept(FIRE_BLOOM_SEAL, seal(CMItems.FIRE_BLOOM_SEAL.get()));
            cons.accept(DAWN_SPEAR_SEAL, seal(CMItems.DAWN_SPEAR_SEAL.get()));
            cons.accept(FLAME_STORM_SEAL, seal(CMItems.FLAME_STORM_SEAL.get()));
            cons.accept(LIGHTNING_STRIKE_SEAL, seal(CMItems.LIGHTNING_STRIKE_SEAL.get()));
            cons.accept(SCATTER_LIGHTNING_SEAL, seal(CMItems.SCATTER_LIGHTNING_SEAL.get()));
            cons.accept(DRAGON_SPEAR_SEAL, seal(CMItems.DRAGON_SPEAR_SEAL.get()));
            cons.accept(HURRICANE_SEAL, seal(CMItems.HURRICANE_SEAL.get()));
            cons.accept(SKYBREAKER_SEAL, seal(CMItems.SKYBREAKER_SEAL.get()));
            cons.accept(THUNDER_DASH_SEAL, seal(CMItems.THUNDER_DASH_SEAL.get()));
            cons.accept(STAR_MELODY_SEAL, seal(CMItems.STAR_MELODY_SEAL.get()));
            cons.accept(ENTANGLING_ROOTS_SEAL, seal(CMItems.ENTANGLING_ROOTS_SEAL.get()));
            cons.accept(BARK_SHIELD_SEAL, seal(CMItems.BARK_SHIELD_SEAL.get()));
        });
    }

    private static LootTable.Builder seal(Item item) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item)));
    }
}
