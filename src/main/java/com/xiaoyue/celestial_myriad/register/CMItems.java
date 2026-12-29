package com.xiaoyue.celestial_myriad.register;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.Tags;

public class CMItems {

    public static final ItemEntry<Item> RADIANT_CRYSTAL_SHARD, RADIANT_CRYSTAL, RADIANT_INGOT;
    public static final ItemEntry<Item> WARP_PEARL;
    public static final ItemEntry<ManaWand> WAND;
    public static final ItemEntry<AltarWand> ALTAR_WAND;
    public static final ItemEntry<EnderFillWand> ENDER_FILL_WAND;
    public static final ItemEntry<DevouringJar> DEVOURING_JAR, MAGIC_DEVOURING_JAR;
    public static final ItemEntry<ManaPotion> LESSER_MANA_POTION, MANA_POTION, GREATER_MANA_POTION;
    public static final ItemEntry<SpellSeal> BLANK_SEAL, DRAW_SEAL;
    public static final ItemEntry<SpellSeal> STAR_BOLT_SEAL, SKY_ROCKET_SEAL;
    public static final ItemEntry<SpellSeal> VORTEX_SEAL, RAIN_SEAL, STAR_SIGHT_SEAL, STAR_CHAIN_SEAL, METEOR_SEAL;
    public static final ItemEntry<SpellSeal> FLARE_SEAL, SKY_LEAP_SEAL;
    public static final ItemEntry<SpellSeal> DAWN_SPEAR_SEAL, FLAME_STORM_SEAL, TORCH_THROW_SEAL;
    public static final ItemEntry<SpellSeal> TIDAL_SURGE_SEAL, STAR_LANCE_SEAL, STAR_PRISM_SEAL, FIRE_BLOOM_SEAL;
    public static final ItemEntry<SpellSeal> WATER_FORM_SEAL;
    public static final ItemEntry<SpellSeal> LIGHTNING_STRIKE_SEAL, SCATTER_LIGHTNING_SEAL, DRAGON_SPEAR_SEAL, HURRICANE_SEAL;
    public static final ItemEntry<SpellSeal> SKYBREAKER_SEAL, THUNDER_DASH_SEAL, STAR_MELODY_SEAL;
    public static final ItemEntry<SpellSeal> LEYLINE_DRILL_SEAL, ENTANGLING_ROOTS_SEAL, BARK_SHIELD_SEAL, WEEDING_SEAL, MINING_SEAL;
    public static final ItemEntry<SpellSeal> REACH_SEAL, FORCE_SEAL, THRIFT_SEAL, POWER_SEAL, OVERCHARGE_SEAL;
    public static final ItemEntry<SpellSeal> EDGE_SEAL, GREATER_EDGE_SEAL, HASTE_SEAL, HARVEST_SEAL, TILL_SEAL;
    public static final ItemEntry<MageArmorItem> NEPHIS_HAT, NEPHIS_ROBE;
    public static final ItemEntry<MageArmorItem> SUNDIAL_CROWN, SUNDIAL_ROBE;
    public static final ItemEntry<MageArmorItem> EMBERWING_HAT, EMBERWING_ROBE;
    public static final ItemEntry<MageArmorItem> GROVE_HOOD, GROVE_ROBE;
    public static final ItemEntry<CrystalCurio> CRYSTAL_CHARM, CRYSTAL_RING, CRYSTAL_NECKLACE;
    public static final ItemEntry<SpellRing> TIDE_RING, ASTRAL_RING, FIREWORK_RING, LIGHTNING_RING, NATURE_RING;

    static {
        RADIANT_CRYSTAL_SHARD = CelestialMyriad.REGISTRATE.item("radiant_crystal_shard", Item::new)
                .lang("Skyglow Crystal Shard")
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/material/" + ctx.getName())))
                .register();
        RADIANT_CRYSTAL = CelestialMyriad.REGISTRATE.item("radiant_crystal", Item::new)
                .lang("Skyglow Crystal")
                .tag(Tags.Items.GEMS, ItemTags.create(new ResourceLocation("forge", "gems/radiant_crystal")))
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/material/" + ctx.getName())))
                .register();
        RADIANT_INGOT = CelestialMyriad.REGISTRATE.item("radiant_ingot", Item::new)
                .lang("Skyglow Ingot")
                .tag(Tags.Items.INGOTS, ItemTags.create(new ResourceLocation("forge", "ingots/radiant")))
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/material/" + ctx.getName())))
                .register();
        WARP_PEARL = CelestialMyriad.REGISTRATE.item("warp_pearl", p -> new Item(p.stacksTo(16)))
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/material/" + ctx.getName())))
                .register();
        WAND = CelestialMyriad.REGISTRATE.item("infusion_wand", p -> new ManaWand(p.stacksTo(1)))
                .lang("Radiant Crystal Wand")
                .model((ctx, pvd) -> pvd.handheld(ctx, pvd.modLoc("item/tool/" + ctx.getName())))
                .register();
        ALTAR_WAND = CelestialMyriad.REGISTRATE.item("altar_wand", p -> new AltarWand(p.stacksTo(1)))
                .model((ctx, pvd) -> pvd.handheld(ctx, pvd.modLoc("item/tool/" + ctx.getName())))
                .register();
        ENDER_FILL_WAND = CelestialMyriad.REGISTRATE.item("ender_fill_wand", p -> new EnderFillWand(p.stacksTo(1)))
                .model((ctx, pvd) -> pvd.handheld(ctx, pvd.modLoc("item/tool/" + ctx.getName())))
                .register();
        DEVOURING_JAR = CelestialMyriad.REGISTRATE.item("devouring_jar", p -> new DevouringJar(p, false))
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/tool/" + ctx.getName())))
                .register();
        MAGIC_DEVOURING_JAR = CelestialMyriad.REGISTRATE.item("magic_devouring_jar", p -> new DevouringJar(p, true))
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/tool/" + ctx.getName())))
                .register();
        NEPHIS_HAT = armor("nephis_hat", "Nephis's Witch Hat", ArmorItem.Type.HELMET, MageArmorItem.Suit.NEPHIS);
        NEPHIS_ROBE = armor("nephis_robe", "Nephis's Robe", ArmorItem.Type.CHESTPLATE, MageArmorItem.Suit.NEPHIS);
        SUNDIAL_CROWN = armor("sundial_crown", "Sundial Wizard Hat", ArmorItem.Type.HELMET, MageArmorItem.Suit.SUNDIAL);
        SUNDIAL_ROBE = armor("sundial_robe", "Sundial Robe", ArmorItem.Type.CHESTPLATE, MageArmorItem.Suit.SUNDIAL);
        EMBERWING_HAT = armor("emberwing_hat", "Emberwing Hat", ArmorItem.Type.HELMET, MageArmorItem.Suit.EMBERWING);
        EMBERWING_ROBE = armor("emberwing_robe", "Emberwing Robe", ArmorItem.Type.CHESTPLATE, MageArmorItem.Suit.EMBERWING);
        GROVE_HOOD = armor("grove_hood", "Grove Wizard Hat", ArmorItem.Type.HELMET, MageArmorItem.Suit.GROVE);
        GROVE_ROBE = armor("grove_robe", "Grove Robe", ArmorItem.Type.CHESTPLATE, MageArmorItem.Suit.GROVE);
        CRYSTAL_CHARM = curio("charm");
        CRYSTAL_RING = curio("ring");
        CRYSTAL_NECKLACE = curio("necklace");
        TIDE_RING = spellRing("tide", 0);
        ASTRAL_RING = spellRing("astral", 1);
        FIREWORK_RING = spellRing("firework", 2);
        LIGHTNING_RING = spellRing("lightning", 3);
        NATURE_RING = spellRing("nature", 4);
        LESSER_MANA_POTION = potion("lesser_mana_potion", "Lesser Mana Potion", 25);
        MANA_POTION = potion("mana_potion", "Mana Potion", 50);
        GREATER_MANA_POTION = potion("greater_mana_potion", "Greater Mana Potion", 75);
        BLANK_SEAL = seal("seal", "blank_seal", "Blank Spell Seal");
        DRAW_SEAL = seal("seal/astral", "star_recall_seal", "Star Recall Seal");
        STAR_BOLT_SEAL = seal("seal/astral", "starlight_seal", "Starlight Seal");
        SKY_ROCKET_SEAL = seal("seal/firework", "flame_arrow_seal", "Flame Arrow Seal");
        VORTEX_SEAL = seal("seal/tide", "whirlpool_seal", "Whirlpool Seal");
        RAIN_SEAL = seal("seal/tide", "healing_rain_seal", "Healing Rain Seal");
        STAR_SIGHT_SEAL = seal("seal/astral", "starsight_seal", "Starsight Seal");
        STAR_CHAIN_SEAL = seal("seal/astral", "star_chain_seal", "Star Chain Seal");
        METEOR_SEAL = seal("seal/astral", "meteor_seal", "Meteor Seal");
        FLARE_SEAL = seal("seal/firework", "fan_of_flames_seal", "Fan of Flames Seal");
        SKY_LEAP_SEAL = seal("seal/firework", "sky_leap_seal", "Sky Leap Seal");
        TIDAL_SURGE_SEAL = seal("seal/tide", "tidal_surge_seal", "Tidal Surge Seal");
        WATER_FORM_SEAL = seal("seal/tide", "water_form_seal", "Water Form Seal");
        STAR_LANCE_SEAL = seal("seal/astral", "piercing_starlight_seal", "Piercing Starlight Seal");
        STAR_PRISM_SEAL = seal("seal/astral", "star_prism_seal", "Star Prism Seal");
        FIRE_BLOOM_SEAL = seal("seal/firework", "firework_bloom_seal", "Firework Bloom Seal");
        DAWN_SPEAR_SEAL = seal("seal/firework", "spear_of_dawn_seal", "Spear of Dawn Seal");
        FLAME_STORM_SEAL = seal("seal/firework", "flame_storm_seal", "Flame Storm Seal");
        TORCH_THROW_SEAL = seal("seal/firework", "torch_throw_seal", "Torch Throw Seal");
        LIGHTNING_STRIKE_SEAL = seal("seal/lightning", "lightning_strike_seal", "Lightning Strike Seal");
        SCATTER_LIGHTNING_SEAL = seal("seal/lightning", "scattered_lightning_strikes_seal", "Scattered Lightning Strikes Seal");
        DRAGON_SPEAR_SEAL = seal("seal/lightning", "raging_dragon_lightning_spear_seal", "Raging Dragon Lightning Spear Seal");
        HURRICANE_SEAL = seal("seal/lightning", "tempest_seal", "Tempest Seal");
        SKYBREAKER_SEAL = seal("seal/lightning", "sky_piercing_dragon_lightning_seal", "Sky-Piercing Dragon Lightning Seal");
        THUNDER_DASH_SEAL = seal("seal/lightning", "thunder_dash_seal", "Thunder Dash Seal");
        STAR_MELODY_SEAL = seal("seal/astral", "melody_of_the_stars_seal", "Melody of the Stars Seal");
        LEYLINE_DRILL_SEAL = seal("seal/nature", "leyline_drill_seal", "Leyline Drill Seal");
        ENTANGLING_ROOTS_SEAL = seal("seal/nature", "entangling_roots_seal", "Entangling Roots Seal");
        BARK_SHIELD_SEAL = seal("seal/nature", "bark_shield_seal", "Bark Shield Seal");
        WEEDING_SEAL = seal("seal/nature", "weeding_seal", "Weeding Seal");
        MINING_SEAL = seal("seal/nature", "mining_seal", "Mining Seal");
        REACH_SEAL = seal("seal/extension", "reach_extension_seal", "Reach Extension Seal");
        FORCE_SEAL = seal("seal/extension", "momentum_extension_seal", "Momentum Extension Seal");
        THRIFT_SEAL = seal("seal/extension", "thrift_extension_seal", "Thrift Extension Seal");
        POWER_SEAL = seal("seal/extension", "power_extension_seal", "Power Extension Seal");
        OVERCHARGE_SEAL = seal("seal/extension", "overcharge_extension_seal", "Overcharge Extension Seal");
        EDGE_SEAL = seal("seal/extension", "honed_edge_extension_seal", "Honed Edge Extension Seal");
        GREATER_EDGE_SEAL = seal("seal/extension", "warbreaker_extension_seal", "Warbreaker Extension Seal");
        HASTE_SEAL = seal("seal/extension", "swift_mining_extension_seal", "Swift Mining Extension Seal");
        HARVEST_SEAL = seal("seal/extension", "rockbreaker_extension_seal", "Rockbreaker Extension Seal");
        TILL_SEAL = seal("seal/extension", "tilling_extension_seal", "Tilling Extension Seal");
    }

    private static ItemEntry<CrystalCurio> curio(String slot) {
        return CelestialMyriad.REGISTRATE.item("crystal_" + slot, CrystalCurio::new)
                .tag(ItemTags.create(new ResourceLocation("curios", slot)))
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/curios/" + ctx.getName())))
                .register();
    }

    private static ItemEntry<SpellRing> spellRing(String series, int index) {
        return CelestialMyriad.REGISTRATE.item(series + "_ring", p -> new SpellRing(p, series, index))
                .tag(ItemTags.create(new ResourceLocation("curios", "ring")))
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/curios/" + ctx.getName())))
                .register();
    }

    private static ItemEntry<MageArmorItem> armor(String id, String lang, ArmorItem.Type type, MageArmorItem.Suit suit) {
        return CelestialMyriad.REGISTRATE.item(id, p -> new MageArmorItem(p, type, suit)).lang(lang)
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/armor/" + ctx.getName())))
                .register();
    }

    private static ItemEntry<ManaPotion> potion(String id, String lang, int percent) {
        return CelestialMyriad.REGISTRATE.item(id, p -> new ManaPotion(p.stacksTo(16), percent)).lang(lang)
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/potion/" + ctx.getName())))
                .register();
    }

    private static ItemEntry<SpellSeal> seal(String path, String id, String lang) {
        var builder = CelestialMyriad.REGISTRATE.item(id, SpellSeal::new).lang(lang)
                .model((ctx, pvd) -> pvd.generated(ctx, pvd.modLoc("item/" + path + "/" + ctx.getName())));
        if (!path.equals("seal") && !path.equals("seal/extension")) builder.tag(ItemTags.create(CelestialMyriad.loc(path)));
        return builder.register();
    }

    public static void register() {
    }
}
