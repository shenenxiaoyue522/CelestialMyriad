package com.xiaoyue.celestial_myriad.register;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.byakuya.*;
import com.xiaoyue.celestial_myriad.content.block.leyline.*;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonAltarBlock;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonAltarBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.warp.WarpAltarBlock;
import com.xiaoyue.celestial_myriad.content.block.warp.WarpAltarBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.workstation.EnchantmentDeskBlock;
import com.xiaoyue.celestial_myriad.content.block.workstation.SealPressBlock;
import com.xiaoyue.celestial_myriad.content.block.workstation.WandDeskBlock;
import com.xiaoyue.celestial_myriad.content.client.renderer.block.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.Tags;

public class CMBlocks {

    public static final BlockEntry<ByakuyaAltarPedestalBlock> PEDESTAL;
    public static final BlockEntry<LeylinePedestalBlock> LEYLINE_PEDESTAL;
    public static final BlockEntry<ByakuyaAltarCoreBlock> CORE;
    public static final BlockEntry<LeylineAltarBlock> LEYLINE_ALTAR;
    public static final BlockEntry<WarpAltarBlock> WARP_ALTAR;
    public static final BlockEntry<MoonAltarBlock> MOON_ALTAR;
    public static final BlockEntry<Block> MOON_BRICKS;
    public static final BlockEntry<Block> MOON_LAMP;
    public static final BlockEntry<Block> LEYLINE_BRICKS;
    public static final BlockEntry<Block> LEYLINE_TILE;
    public static final BlockEntry<LeylinePillarBlock> LEYLINE_PILLAR;
    public static final BlockEntry<LeylineLampBlock> LEYLINE_LAMP;
    public static final BlockEntry<Block> WARP_BRICKS;
    public static final BlockEntry<Block> WARP_RUNE;
    public static final BlockEntry<Block> WARP_LAMP;
    public static final BlockEntry<GlazedTerracottaBlock> STAR_TILE;
    public static final BlockEntry<GlazedTerracottaBlock> STAR_CORNER;
    public static final BlockEntry<ByakuyaStarLampBlock> STAR_LAMP;
    public static final BlockEntry<ByakuyaStarPillarBlock> STAR_PILLAR;
    public static final BlockEntry<WandDeskBlock> WAND_DESK;
    public static final BlockEntry<SealPressBlock> SEAL_PRESS;
    public static final BlockEntry<EnchantmentDeskBlock> ENCHANTMENT_DESK;
    public static final BlockEntry<DropExperienceBlock> RADIANT_CRYSTAL_ORE;
    public static final BlockEntityEntry<ByakuyaAltarPedestalBlockEntity> BE_PEDESTAL;
    public static final BlockEntityEntry<ByakuyaAltarPedestalBlockEntity> BE_LEYLINE_PEDESTAL;
    public static final BlockEntityEntry<ByakuyaAltarCoreBlockEntity> BE_CORE;
    public static final BlockEntityEntry<LeylineAltarBlockEntity> BE_LEYLINE_ALTAR;
    public static final BlockEntityEntry<WarpAltarBlockEntity> BE_WARP_ALTAR;
    public static final BlockEntityEntry<MoonAltarBlockEntity> BE_MOON_ALTAR;

    static {
        RADIANT_CRYSTAL_ORE = CelestialMyriad.REGISTRATE.block("radiant_crystal_ore", p -> new DropExperienceBlock(p, UniformInt.of(2, 5)))
                .initialProperties(() -> Blocks.DEEPSLATE_DIAMOND_ORE)
                .lang("Skyglow Crystal Ore")
                .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL)
                .tag(Tags.Blocks.ORES, Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, Tags.Blocks.ORE_RATES_SINGULAR)
                .loot((pvd, block) -> pvd.add(block, pvd.createOreDrop(block, CMItems.RADIANT_CRYSTAL_SHARD.get())))
                .item()
                .tag(Tags.Items.ORES, Tags.Items.ORES_IN_GROUND_DEEPSLATE, Tags.Items.ORE_RATES_SINGULAR)
                .build()
                .register();

        WAND_DESK = CelestialMyriad.REGISTRATE.block("wand_desk", WandDeskBlock::new)
                .initialProperties(() -> Blocks.SMITHING_TABLE)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .tag(BlockTags.MINEABLE_WITH_AXE)
                .blockstate((ctx, pvd) -> pvd.horizontalBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName())), 0))
                .defaultLoot()
                .simpleItem()
                .register();

        SEAL_PRESS = CelestialMyriad.REGISTRATE.block("seal_press", SealPressBlock::new)
                .initialProperties(() -> Blocks.POLISHED_DEEPSLATE)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.horizontalBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName())), 0))
                .defaultLoot()
                .simpleItem()
                .register();

        ENCHANTMENT_DESK = CelestialMyriad.REGISTRATE.block("enchantment_desk", EnchantmentDeskBlock::new)
                .initialProperties(() -> Blocks.POLISHED_DEEPSLATE)
                .properties(p -> p.noOcclusion().lightLevel(state -> 6))
                .lang("Enchantment Manipulation Table")
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.horizontalBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName())), 0))
                .defaultLoot()
                .simpleItem()
                .register();

        PEDESTAL = CelestialMyriad.REGISTRATE.block("byakuya_altar_pedestal", ByakuyaAltarPedestalBlock::new)
                .initialProperties(() -> Blocks.CRAFTING_TABLE)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .tag(BlockTags.MINEABLE_WITH_AXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();

        LEYLINE_PEDESTAL = CelestialMyriad.REGISTRATE.block("leyline_pedestal", LeylinePedestalBlock::new)
                .lang("Leyline Altar Pedestal")
                .initialProperties(() -> Blocks.STONE_BRICKS)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();

        CORE = CelestialMyriad.REGISTRATE.block("byakuya_altar_core", ByakuyaAltarCoreBlock::new)
                .initialProperties(() -> Blocks.SMITHING_TABLE)
                .properties(p -> p.noOcclusion().lightLevel(s -> 9))
                .tag(BlockTags.MINEABLE_WITH_AXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/byakuya_altar_frame"))))
                .defaultLoot()
                .item()
                .model((ctx, pvd) -> pvd.blockItem(ctx))
                .build()
                .register();

        LEYLINE_ALTAR = CelestialMyriad.REGISTRATE.block("leyline_altar", LeylineAltarBlock::new)
                .lang("Leyline Altar Core")
                .initialProperties(() -> Blocks.STONE_BRICKS)
                .properties(p -> p.noOcclusion().lightLevel(s -> 10))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();

        WARP_ALTAR = CelestialMyriad.REGISTRATE.block("warp_altar", WarpAltarBlock::new)
                .lang("Ender Warp Altar Core")
                .initialProperties(() -> Blocks.POLISHED_BLACKSTONE)
                .properties(p -> p.noOcclusion().lightLevel(s -> 11))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();

        MOON_ALTAR = CelestialMyriad.REGISTRATE.block("moon_altar", MoonAltarBlock::new)
                .lang("Full Moon Blessing Altar Core")
                .initialProperties(() -> Blocks.QUARTZ_BLOCK)
                .properties(p -> p.noOcclusion().lightLevel(s -> 12))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.horizontalBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName())), 0))
                .defaultLoot()
                .simpleItem()
                .register();
        MOON_BRICKS = CelestialMyriad.REGISTRATE.block("moon_bricks", Block::new)
                .initialProperties(() -> Blocks.QUARTZ_BRICKS)
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(), pvd.models().cubeColumn(ctx.getName(),
                        pvd.modLoc("block/moon_bricks_side"), pvd.modLoc("block/moon_bricks"))))
                .defaultLoot()
                .simpleItem()
                .register();
        MOON_LAMP = altarBlock("moon_lamp", Blocks.QUARTZ_BLOCK, 14);

        LEYLINE_BRICKS = altarBlock("leyline_bricks", Blocks.STONE_BRICKS, 0);
        LEYLINE_TILE = altarBlock("leyline_tile", Blocks.STONE_BRICKS, 5);
        LEYLINE_PILLAR = CelestialMyriad.REGISTRATE.block("leyline_pillar", LeylinePillarBlock::new)
                .initialProperties(() -> Blocks.STONE_BRICKS)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();
        LEYLINE_LAMP = CelestialMyriad.REGISTRATE.block("leyline_lamp", LeylineLampBlock::new)
                .initialProperties(() -> Blocks.STONE_BRICKS)
                .properties(p -> p.noOcclusion().lightLevel(s -> 14))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();
        WARP_BRICKS = altarBlock("warp_bricks", Blocks.POLISHED_BLACKSTONE, 0);
        WARP_RUNE = altarBlock("warp_rune", Blocks.POLISHED_BLACKSTONE, 5);
        WARP_LAMP = altarBlock("warp_lamp", Blocks.POLISHED_BLACKSTONE, 14);

        STAR_TILE = starTile("byakuya_star_tile");
        STAR_CORNER = starTile("byakuya_star_corner");
        STAR_LAMP = CelestialMyriad.REGISTRATE.block("byakuya_star_lamp", ByakuyaStarLampBlock::new)
                .initialProperties(() -> Blocks.LANTERN)
                .properties(p -> p.noOcclusion().lightLevel(s -> 14))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();

        STAR_PILLAR = CelestialMyriad.REGISTRATE.block("byakuya_star_pillar", ByakuyaStarPillarBlock::new)
                .initialProperties(() -> Blocks.QUARTZ_PILLAR)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.simpleBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();

        BE_PEDESTAL = CelestialMyriad.REGISTRATE.blockEntity("byakuya_altar_pedestal", ByakuyaAltarPedestalBlockEntity::new)
                .validBlock(PEDESTAL)
                .renderer(() -> ByakuyaAltarPedestalRenderer::new)
                .register();

        BE_LEYLINE_PEDESTAL = CelestialMyriad.REGISTRATE.blockEntity("leyline_pedestal", ByakuyaAltarPedestalBlockEntity::new)
                .validBlock(LEYLINE_PEDESTAL)
                .renderer(() -> ByakuyaAltarPedestalRenderer::new)
                .register();

        BE_CORE = CelestialMyriad.REGISTRATE.blockEntity("byakuya_altar_core", ByakuyaAltarCoreBlockEntity::new)
                .validBlock(CORE)
                .renderer(() -> ByakuyaAltarCoreRenderer::new)
                .register();

        BE_LEYLINE_ALTAR = CelestialMyriad.REGISTRATE.blockEntity("leyline_altar", LeylineAltarBlockEntity::new)
                .validBlock(LEYLINE_ALTAR)
                .renderer(() -> LeylineAltarRenderer::new)
                .register();

        BE_WARP_ALTAR = CelestialMyriad.REGISTRATE.blockEntity("warp_altar", WarpAltarBlockEntity::new)
                .validBlock(WARP_ALTAR)
                .renderer(() -> WarpAltarRenderer::new)
                .register();

        BE_MOON_ALTAR = CelestialMyriad.REGISTRATE.blockEntity("moon_altar", MoonAltarBlockEntity::new)
                .validBlock(MOON_ALTAR)
                .renderer(() -> MoonAltarRenderer::new)
                .register();
    }

    private static BlockEntry<Block> altarBlock(String name, Block base, int light) {
        return CelestialMyriad.REGISTRATE.block(name, Block::new)
                .initialProperties(() -> base)
                .properties(p -> p.lightLevel(s -> light))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .defaultLoot()
                .simpleItem()
                .register();
    }

    private static BlockEntry<GlazedTerracottaBlock> starTile(String name) {
        return CelestialMyriad.REGISTRATE.block(name, GlazedTerracottaBlock::new)
                .initialProperties(() -> Blocks.POLISHED_BLACKSTONE)
                .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .blockstate((ctx, pvd) -> pvd.horizontalBlock(ctx.get(),
                        pvd.models().getExistingFile(pvd.modLoc("block/" + ctx.getName()))))
                .defaultLoot()
                .simpleItem()
                .register();
    }

    public static void register() {
    }
}
