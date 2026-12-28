package com.xiaoyue.celestial_myriad.data;

import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

import static com.xiaoyue.celestial_myriad.CelestialMyriad.loc;

public class DataPackProvider {

    public static void register(RegistrySetBuilder builder) {
        var id = loc("radiant_crystal_ore");
        var ore = ResourceKey.create(Registries.CONFIGURED_FEATURE, id);
        var placed = ResourceKey.create(Registries.PLACED_FEATURE, id);
        builder.add(Registries.CONFIGURED_FEATURE, ctx -> {
            var config = new OreConfiguration(new BlockMatchTest(Blocks.DEEPSLATE),
                    CMBlocks.RADIANT_CRYSTAL_ORE.getDefaultState(), 6);
            ctx.register(ore, new ConfiguredFeature<>(Feature.ORE, config));
        });
        builder.add(Registries.PLACED_FEATURE, ctx -> {
            var feature = ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(ore);
            ctx.register(placed, new PlacedFeature(feature, List.of(CountPlacement.of(6), InSquarePlacement.spread(),
                    HeightRangePlacement.uniform(VerticalAnchor.absolute(-60), VerticalAnchor.absolute(-4)),
                    BiomeFilter.biome())));
        });
        builder.add(ForgeRegistries.Keys.BIOME_MODIFIERS, ctx -> {
            var biomes = ctx.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_OVERWORLD);
            var feature = ctx.lookup(Registries.PLACED_FEATURE).getOrThrow(placed);
            ctx.register(ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, id),
                    new ForgeBiomeModifiers.AddFeaturesBiomeModifier(biomes, HolderSet.direct(feature), GenerationStep.Decoration.UNDERGROUND_ORES));
        });
    }
}
