package com.xiaoyue.celestial_myriad.data;

import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.DataIngredient;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.xiaoyue.celestial_core.register.CCItems;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.item.MageArmorItem;
import com.xiaoyue.celestial_myriad.content.item.SpellRing;
import com.xiaoyue.celestial_myriad.content.item.SpellSeal;
import com.xiaoyue.celestial_myriad.content.recipe.InfusionRecipeBuilder;
import com.xiaoyue.celestial_myriad.content.recipe.SealPressRecipeBuilder;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMSpellExtensions;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.BiFunction;

public class CMRecipeGen {

    public static void onRecipeGen(RegistrateRecipeProvider pvd) {
        starterRecipes(pvd);
        potionRecipes(pvd);
        crystalCurios(pvd);
        mageArmor(pvd, CMItems.SUNDIAL_CROWN, CMItems.SUNDIAL_ROBE, Items.GOLD_INGOT, Items.LAPIS_LAZULI);
        mageArmor(pvd, CMItems.EMBERWING_HAT, CMItems.EMBERWING_ROBE, Items.BLAZE_POWDER, Items.FEATHER);
        mageArmor(pvd, CMItems.GROVE_HOOD, CMItems.GROVE_ROBE, Items.MOSS_BLOCK, Items.SPORE_BLOSSOM);
        altarBlocks(pvd);
        mainSeals(pvd);
        for (var ext : CMSpellExtensions.values()) {
            unlock(pvd, new SealPressRecipeBuilder(ext.material, ext.seal())::unlockedBy, CMItems.BLANK_SEAL.get())
                    .save(pvd, CelestialMyriad.loc("seal_press/" + ext.id()));
        }

        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.STAR_TILE.get(), 8)
                .pattern("BGB").pattern("BAB").pattern("BGB")
                .define('B', Items.POLISHED_BLACKSTONE)
                .define('G', Items.GOLD_NUGGET)
                .define('A', Items.AMETHYST_SHARD)::unlockedBy, Items.POLISHED_BLACKSTONE).save(pvd);
        unlock(pvd, ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, CMBlocks.STAR_CORNER.get())
                .requires(CMBlocks.STAR_TILE.get())::unlockedBy, CMBlocks.STAR_TILE.asItem()).save(pvd);
        unlock(pvd, ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, CMBlocks.STAR_TILE.get())
                .requires(CMBlocks.STAR_CORNER.get())::unlockedBy, CMBlocks.STAR_CORNER.asItem())
                .save(pvd, CelestialMyriad.loc("byakuya_star_tile_from_corner"));
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.STAR_PILLAR.get(), 2)
                .pattern(" B ").pattern("GQG").pattern(" B ")
                .define('B', Items.POLISHED_BLACKSTONE)
                .define('G', Items.GOLD_NUGGET)
                .define('Q', Items.QUARTZ_PILLAR)::unlockedBy, Items.QUARTZ_PILLAR).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.STAR_LAMP.get())
                .pattern(" G ").pattern("QLQ").pattern(" B ")
                .define('G', Items.GOLD_NUGGET)
                .define('Q', Items.QUARTZ)
                .define('L', Items.SOUL_LANTERN)
                .define('B', Items.POLISHED_BLACKSTONE)::unlockedBy, Items.SOUL_LANTERN).save(pvd);

        unlock(pvd, new InfusionRecipeBuilder(CMItems.WARP_PEARL.get(), CMItems.ENDER_FILL_WAND.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(CMItems.RADIANT_CRYSTAL_SHARD.get()).ingredient(Items.STICK)::unlockedBy, CMItems.WARP_PEARL.get())
                .save(pvd, CelestialMyriad.loc("infusion_ender_fill_wand"));
        unlock(pvd, new InfusionRecipeBuilder(CMItems.WARP_PEARL.get(), CMBlocks.WARP_ALTAR.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(Items.QUARTZ).ingredient(Items.CRYING_OBSIDIAN)
                .ingredient(Items.GOLD_INGOT).ingredient(Items.POLISHED_BLACKSTONE_BRICKS)::unlockedBy, CMItems.WARP_PEARL.get())
                .save(pvd, CelestialMyriad.loc("infusion_warp_altar"));
        unlock(pvd, new InfusionRecipeBuilder(CCItems.CELESTIAL_FRAGMENT.get(), CMBlocks.MOON_ALTAR.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(CMItems.RADIANT_CRYSTAL_SHARD.get()).ingredient(Items.GOLD_INGOT)
                .ingredient(Items.AMETHYST_SHARD).ingredient(Items.QUARTZ_BLOCK)::unlockedBy, CCItems.CELESTIAL_FRAGMENT.get())
                .save(pvd, CelestialMyriad.loc("infusion_moon_altar"));
        unlock(pvd, new InfusionRecipeBuilder(Items.HEART_OF_THE_SEA, CMBlocks.LEYLINE_ALTAR.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(Items.HONEYCOMB).ingredient(Items.MOSS_BLOCK)
                .ingredient(Items.GLOWSTONE_DUST).ingredient(Items.STONE_BRICKS)::unlockedBy, Items.HEART_OF_THE_SEA)
                .save(pvd, CelestialMyriad.loc("infusion_leyline_altar"));
        unlock(pvd, new InfusionRecipeBuilder(Items.IRON_INGOT, new ItemStack(Items.NETHERITE_INGOT))
                .altarLevel(2).manaCost(40)
                .ingredient(Items.BLACK_DYE).ingredient(Items.BLACK_DYE)
                .ingredient(Items.BLACK_DYE).ingredient(Items.BLACK_DYE)::unlockedBy, Items.IRON_INGOT)
                .save(pvd, CelestialMyriad.loc("infusion_netherite"));
    }

    private static void mageArmor(RegistrateRecipeProvider pvd, ItemEntry<MageArmorItem> hat, ItemEntry<MageArmorItem> robe, Item first, Item second) {
        unlock(pvd, new InfusionRecipeBuilder(Items.LEATHER_HELMET, hat.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(CMItems.RADIANT_CRYSTAL.get()).ingredient(first).ingredient(second)::unlockedBy, CMItems.RADIANT_CRYSTAL.get())
                .save(pvd, CelestialMyriad.loc("infusion_" + hat.getId().getPath()));
        unlock(pvd, new InfusionRecipeBuilder(Items.LEATHER_CHESTPLATE, robe.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(CMItems.RADIANT_INGOT.get()).ingredient(first).ingredient(second)::unlockedBy, CMItems.RADIANT_INGOT.get())
                .save(pvd, CelestialMyriad.loc("infusion_" + robe.getId().getPath()));
    }

    private static void crystalCurios(RegistrateRecipeProvider pvd) {
        var shard = CMItems.RADIANT_CRYSTAL_SHARD.get();
        unlock(pvd, new InfusionRecipeBuilder(shard, CMItems.CRYSTAL_CHARM.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(Items.GOLD_INGOT).ingredient(Items.DIAMOND)
                .ingredient(Items.BLAZE_POWDER).ingredient(Items.BLAZE_POWDER)::unlockedBy, shard)
                .save(pvd, CelestialMyriad.loc("infusion_crystal_charm"));
        unlock(pvd, new InfusionRecipeBuilder(shard, CMItems.CRYSTAL_RING.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(Items.GOLD_INGOT).ingredient(Items.GOLD_INGOT)
                .ingredient(Items.LAPIS_LAZULI).ingredient(Items.LAPIS_LAZULI)::unlockedBy, shard)
                .save(pvd, CelestialMyriad.loc("infusion_crystal_ring"));
        unlock(pvd, new InfusionRecipeBuilder(shard, CMItems.CRYSTAL_NECKLACE.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(Items.GOLD_INGOT).ingredient(Items.CHAIN)
                .ingredient(Items.AMETHYST_SHARD).ingredient(Items.GLOWSTONE_DUST)::unlockedBy, shard)
                .save(pvd, CelestialMyriad.loc("infusion_crystal_necklace"));

        spellRing(pvd, CMItems.TIDE_RING, Items.PRISMARINE_SHARD, Items.NAUTILUS_SHELL);
        spellRing(pvd, CMItems.ASTRAL_RING, Items.AMETHYST_SHARD, Items.ENDER_PEARL);
        spellRing(pvd, CMItems.FIREWORK_RING, Items.FIRE_CHARGE, Items.BLAZE_ROD);
        spellRing(pvd, CMItems.LIGHTNING_RING, Items.COPPER_INGOT, Items.LIGHTNING_ROD);
        spellRing(pvd, CMItems.NATURE_RING, Items.MOSS_BLOCK, Items.SPORE_BLOSSOM);
    }

    private static void spellRing(RegistrateRecipeProvider pvd, ItemEntry<SpellRing> ring, Item material, Item focus) {
        var shard = CMItems.RADIANT_CRYSTAL_SHARD.get();
        unlock(pvd, new InfusionRecipeBuilder(shard, ring.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(Items.GOLD_INGOT).ingredient(material).ingredient(material).ingredient(focus)::unlockedBy, shard)
                .save(pvd, CelestialMyriad.loc("infusion_" + ring.getId().getPath()));
    }

    private static void mainSeals(RegistrateRecipeProvider pvd) {
        mainSeal(pvd, CMItems.STAR_BOLT_SEAL, 1, 30, Items.AMETHYST_SHARD, Items.LAPIS_LAZULI);
        mainSeal(pvd, CMItems.SKY_ROCKET_SEAL, 1, 30, Items.FIREWORK_ROCKET, Items.FLINT);
        mainSeal(pvd, CMItems.VORTEX_SEAL, 1, 30, Items.KELP, Items.INK_SAC);
        mainSeal(pvd, CMItems.RAIN_SEAL, 1, 30, Items.LILY_PAD, Items.HONEYCOMB);
        mainSeal(pvd, CMItems.FLARE_SEAL, 1, 30, Items.GUNPOWDER, Items.FEATHER);
        mainSeal(pvd, CMItems.WEEDING_SEAL, 1, 30, Items.WHEAT_SEEDS, Items.DANDELION);
        mainSeal(pvd, CMItems.TORCH_THROW_SEAL, 1, 30, Items.TORCH, Items.FEATHER);
        mainSeal(pvd, CMItems.MINING_SEAL, 1, 30, Items.STONE_PICKAXE, Items.AMETHYST_SHARD);

        mainSeal(pvd, CMItems.METEOR_SEAL, 2, 50, Items.MAGMA_BLOCK, Items.OBSIDIAN, Items.BLAZE_POWDER, Items.AMETHYST_SHARD);
        mainSeal(pvd, CMItems.SKY_LEAP_SEAL, 2, 50, Items.FIREWORK_ROCKET, Items.FEATHER, Items.FEATHER, Items.BLAZE_POWDER);
        mainSeal(pvd, CMItems.WATER_FORM_SEAL, 2, 30, CCItems.OCEAN_INGOT.get(), CMItems.RADIANT_CRYSTAL_SHARD.get());
        mainSeal(pvd, CMItems.TIDAL_SURGE_SEAL, 2, 50, Items.NAUTILUS_SHELL, Items.KELP, Items.PRISMARINE_SHARD, Items.PRISMARINE_SHARD);
        mainSeal(pvd, CMItems.STAR_SIGHT_SEAL, 2, 50, Items.SPYGLASS, Items.GLOW_INK_SAC, Items.GLOWSTONE_DUST, Items.AMETHYST_SHARD);
        mainSeal(pvd, CMItems.STAR_LANCE_SEAL, 2, 50, Items.SPECTRAL_ARROW, Items.QUARTZ, Items.QUARTZ, CMItems.RADIANT_CRYSTAL_SHARD.get());
        mainSeal(pvd, CMItems.LIGHTNING_STRIKE_SEAL, 2, 50, Items.LIGHTNING_ROD, Items.COPPER_INGOT, Items.REDSTONE, Items.GLOWSTONE_DUST);
        mainSeal(pvd, CMItems.SCATTER_LIGHTNING_SEAL, 2, 50, Items.LIGHTNING_ROD, Items.LIGHTNING_ROD, Items.REDSTONE, Items.REDSTONE);
        mainSeal(pvd, CMItems.LEYLINE_DRILL_SEAL, 2, 50, Items.IRON_PICKAXE, Items.MOSS_BLOCK, Items.AMETHYST_SHARD, Items.MOSS_BLOCK);
    }

    private static void mainSeal(RegistrateRecipeProvider pvd, ItemEntry<SpellSeal> seal, int level, int mana, Item... materials) {
        var blank = CMItems.BLANK_SEAL.get();
        var builder = new InfusionRecipeBuilder(blank, seal.asStack()).altarLevel(level).manaCost(mana);
        for (var item : materials) builder.ingredient(item);
        unlock(pvd, builder::unlockedBy, blank).save(pvd, CelestialMyriad.loc("infusion_" + seal.getId().getPath()));
    }

    private static void altarBlocks(RegistrateRecipeProvider pvd) {
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.MOON_BRICKS.get(), 9)
                .pattern("BBB").pattern("BAB").pattern("BBB")
                .define('B', Items.CALCITE)
                .define('A', Items.AMETHYST_SHARD)::unlockedBy, Items.CALCITE).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.MOON_LAMP.get(), 4)
                .pattern(" Q ").pattern("QLQ").pattern(" Q ")
                .define('Q', Items.QUARTZ)
                .define('L', Items.SEA_LANTERN)::unlockedBy, Items.SEA_LANTERN).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.LEYLINE_BRICKS.get(), 8)
                .pattern("BBB").pattern("BCB").pattern("BBB")
                .define('B', Items.STONE_BRICKS)
                .define('C', Items.COPPER_INGOT)::unlockedBy, Items.STONE_BRICKS).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.LEYLINE_TILE.get(), 4)
                .pattern(" S ").pattern("SMS").pattern(" S ")
                .define('S', Items.CUT_SANDSTONE)
                .define('M', Items.MOSS_BLOCK)::unlockedBy, Items.CUT_SANDSTONE).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.LEYLINE_PILLAR.get(), 4)
                .pattern(" B ").pattern("BCB").pattern(" B ")
                .define('B', Items.STONE_BRICKS)
                .define('C', Items.MOSSY_COBBLESTONE)::unlockedBy, Items.STONE_BRICKS).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.LEYLINE_LAMP.get(), 4)
                .pattern(" A ").pattern("GLG").pattern(" C ")
                .define('L', Items.LANTERN)
                .define('A', Items.AMETHYST_SHARD)
                .define('G', Items.GLOWSTONE_DUST)
                .define('C', Items.COPPER_INGOT)::unlockedBy, Items.LANTERN).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.WARP_BRICKS.get(), 6)
                .pattern("BBB").pattern("QAQ").pattern("BBB")
                .define('B', Items.POLISHED_BLACKSTONE_BRICKS)
                .define('Q', Items.QUARTZ)
                .define('A', Items.AMETHYST_SHARD)::unlockedBy, Items.POLISHED_BLACKSTONE_BRICKS).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.WARP_RUNE.get(), 9)
                .pattern("BBB").pattern("BPB").pattern("BBB")
                .define('B', Items.CHISELED_POLISHED_BLACKSTONE)
                .define('P', Items.ENDER_PEARL)::unlockedBy, Items.CHISELED_POLISHED_BLACKSTONE).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CMBlocks.WARP_LAMP.get(), 3)
                .pattern(" Q ").pattern("OPO").pattern(" Q ")
                .define('O', Items.CRYING_OBSIDIAN)
                .define('P', Items.ENDER_PEARL)
                .define('Q', Items.GLOWSTONE_DUST)::unlockedBy, Items.CRYING_OBSIDIAN).save(pvd);
    }

    private static void potionRecipes(RegistrateRecipeProvider pvd) {
        unlock(pvd, ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, CMItems.LESSER_MANA_POTION.get())
                .requires(Items.GLASS_BOTTLE).requires(Items.LAPIS_LAZULI).requires(Items.SUGAR)::unlockedBy, Items.GLASS_BOTTLE).save(pvd);
        unlock(pvd, new InfusionRecipeBuilder(CMItems.LESSER_MANA_POTION.get(), CMItems.MANA_POTION.asStack())
                .altarLevel(1).manaCost(20)
                .ingredient(Items.AMETHYST_SHARD).ingredient(Items.AMETHYST_SHARD)::unlockedBy, CMItems.LESSER_MANA_POTION.get())
                .save(pvd, CelestialMyriad.loc("infusion_mana_potion"));
        unlock(pvd, new InfusionRecipeBuilder(CMItems.MANA_POTION.get(), CMItems.GREATER_MANA_POTION.asStack())
                .altarLevel(2).manaCost(40)
                .ingredient(Items.AMETHYST_SHARD).ingredient(Items.AMETHYST_SHARD)
                .ingredient(Items.GLOWSTONE_DUST).ingredient(Items.GLOWSTONE_DUST)::unlockedBy, CMItems.MANA_POTION.get())
                .save(pvd, CelestialMyriad.loc("infusion_greater_mana_potion"));
    }

    private static void starterRecipes(RegistrateRecipeProvider pvd) {
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.MISC, CMItems.RADIANT_CRYSTAL.get())
                .pattern("SS").pattern("SS")
                .define('S', CMItems.RADIANT_CRYSTAL_SHARD.get())::unlockedBy, CMItems.RADIANT_CRYSTAL_SHARD.get()).save(pvd);
        unlock(pvd, new InfusionRecipeBuilder(CMItems.RADIANT_CRYSTAL.get(), CMItems.RADIANT_INGOT.asStack())
                .altarLevel(2).manaCost(50)
                .ingredient(Items.IRON_INGOT).ingredient(Items.GLOWSTONE_DUST)::unlockedBy, CMItems.RADIANT_CRYSTAL.get())
                .save(pvd, CelestialMyriad.loc("infusion_radiant_ingot"));
        unlock(pvd, ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CMItems.WARP_PEARL.get(), 2)
                .requires(Items.ENDER_PEARL).requires(Items.QUARTZ).requires(Items.BLAZE_POWDER)::unlockedBy, Items.ENDER_PEARL).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.LEYLINE_PEDESTAL.get(), 2)
                .pattern("BBB").pattern(" M ").pattern("BBB")
                .define('B', Items.STONE_BRICKS).define('M', Items.MOSS_BLOCK)::unlockedBy, Items.STONE_BRICKS).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.WAND_DESK.get())
                .pattern("ACA").pattern("DTD").pattern("D D")
                .define('A', Items.AMETHYST_SHARD).define('C', Items.COPPER_INGOT)
                .define('D', Items.POLISHED_DEEPSLATE).define('T', Items.CRAFTING_TABLE)::unlockedBy, Items.AMETHYST_SHARD).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.CORE.get())
                .pattern(" A ").pattern("CGC").pattern("DDD")
                .define('A', Items.AMETHYST_SHARD).define('C', Items.COPPER_INGOT)
                .define('G', Items.GLASS).define('D', Items.POLISHED_DEEPSLATE)::unlockedBy, Items.AMETHYST_SHARD).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.PEDESTAL.get(), 2)
                .pattern("DDD").pattern(" C ").pattern("DDD")
                .define('C', Items.COPPER_INGOT).define('D', Items.POLISHED_DEEPSLATE)::unlockedBy, Items.POLISHED_DEEPSLATE).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, CMItems.DEVOURING_JAR.get())
                .pattern(" H ").pattern("B B").pattern("BBB")
                .define('H', Items.HOPPER).define('B', Items.BRICK)::unlockedBy, Items.BRICK).save(pvd);
        unlock(pvd, new InfusionRecipeBuilder(CMItems.DEVOURING_JAR.get(), CMItems.MAGIC_DEVOURING_JAR.asStack())
                .manaCost(40).ingredient(CMItems.RADIANT_CRYSTAL.get()).ingredient(Items.AMETHYST_SHARD)::unlockedBy, CMItems.DEVOURING_JAR.get())
                .save(pvd, CelestialMyriad.loc("infusion_magic_devouring_jar"));
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, CMItems.WAND.get())
                .pattern("  A").pattern(" C ").pattern("S  ")
                .define('A', CMItems.RADIANT_CRYSTAL_SHARD.get()).define('C', Items.COPPER_INGOT)
                .define('S', Items.STICK)::unlockedBy, CMItems.RADIANT_CRYSTAL_SHARD.get()).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, CMItems.ALTAR_WAND.get())
                .pattern("  A").pattern(" C ").pattern("S  ")
                .define('A', Items.AMETHYST_SHARD).define('C', Items.COPPER_INGOT)
                .define('S', Items.STICK)::unlockedBy, Items.AMETHYST_SHARD).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.ENCHANTMENT_DESK.get())
                .pattern("LCL").pattern("GEG").pattern("DDD")
                .define('L', Items.LAPIS_LAZULI).define('C', CMItems.RADIANT_CRYSTAL.get())
                .define('G', Items.GOLD_INGOT).define('E', Items.ENCHANTING_TABLE)
                .define('D', Items.POLISHED_DEEPSLATE)::unlockedBy, Items.ENCHANTING_TABLE).save(pvd);
        unlock(pvd, ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, CMBlocks.SEAL_PRESS.get())
                .pattern("CAC").pattern("I I").pattern("DTD")
                .define('C', Items.COPPER_INGOT).define('A', Items.AMETHYST_SHARD)
                .define('I', Items.IRON_INGOT).define('D', Items.POLISHED_DEEPSLATE)
                .define('T', Items.CRAFTING_TABLE)::unlockedBy, Items.AMETHYST_SHARD).save(pvd);
        unlock(pvd, ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CMItems.BLANK_SEAL.get(), 2)
                .requires(Items.CLAY_BALL).requires(Items.AMETHYST_SHARD)::unlockedBy, Items.AMETHYST_SHARD).save(pvd);
    }

    private static <T> T unlock(RegistrateRecipeProvider pvd, BiFunction<String, InventoryChangeTrigger.TriggerInstance, T> func, Item item) {
        return func.apply("has_" + pvd.safeName(item), DataIngredient.items(item).getCritereon(pvd));
    }
}
