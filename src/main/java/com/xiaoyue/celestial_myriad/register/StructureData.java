package com.xiaoyue.celestial_myriad.register;

import com.xiaoyue.celestial_myriad.content.StructureAPI;
import com.xiaoyue.celestial_myriad.data.CSTagGen;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

import static com.xiaoyue.celestial_myriad.CelestialMyriad.loc;

public final class StructureData {
    private static boolean initialized = false;

    private StructureData() {
    }

    public static void init() {
        if (initialized) return;
        initialized = true;

        StructureAPI.structure(loc("plains/timber_pile"))
                .element(loc("plains/timber_pile"))
                .biomes(BiomeTags.IS_FOREST)
                .terrain(TerrainAdjustment.NONE)
                .maxDepth(5)
                .startHeight(-1)
                .maxDistanceFromCenter(65)
                .spacing(18).separation(6).salt(202552201);

        StructureAPI.structure(loc("plains/cave_house"))
                .element(loc("plains/cave_house"))
                .biomes(CSTagGen.GENERIC_PLAINS)
                .terrain(TerrainAdjustment.NONE)
                .startHeight(-12)
                .maxDistanceFromCenter(80)
                .spacing(32).separation(16).salt(202552202);

        StructureAPI.structure(loc("taiga/tower"))
                .element(loc("taiga/tower"))
                .biomes(BiomeTags.IS_TAIGA)
                .terrain(TerrainAdjustment.BEARD_THIN)
                .useExpansionHack(true)
                .maxDistanceFromCenter(80)
                .spacing(32).separation(16).salt(202552203);

        StructureAPI.structure(loc("taiga/ruined_camp"))
                .element(loc("taiga/ruined_camp"))
                .biomes(BiomeTags.IS_TAIGA)
                .terrain(TerrainAdjustment.NONE)
                .startHeight(-1)
                .maxDistanceFromCenter(80)
                .spacing(32).separation(16).salt(202552204);

        StructureAPI.structure(loc("taiga/church"))
                .element(loc("taiga/church"))
                .biomes(BiomeTags.IS_TAIGA)
                .terrain(TerrainAdjustment.BEARD_THIN)
                .useExpansionHack(true)
                .maxDistanceFromCenter(70)
                .spacing(28).separation(10).salt(202552205);

        StructureAPI.structure(loc("birch/white_fountain"))
                .element(loc("birch/white_fountain"))
                .biomes(CSTagGen.IS_BIRCH)
                .terrain(TerrainAdjustment.NONE)
                .startHeight(1)
                .maxDistanceFromCenter(60)
                .spacing(18).separation(9).salt(202552206);

        StructureAPI.structure(loc("desert/house_ruins"))
                .element(loc("desert/house_ruins"))
                .biomes(BiomeTags.HAS_DESERT_PYRAMID)
                .terrain(TerrainAdjustment.NONE)
                .maxDepth(4)
                .maxDistanceFromCenter(55)
                .spacing(18).separation(7).salt(202552208);

        StructureAPI.structure(loc("desert/well_ruins"))
                .element(loc("desert/well_ruins"))
                .biomes(BiomeTags.HAS_DESERT_PYRAMID)
                .terrain(TerrainAdjustment.NONE)
                .startHeight(-1)
                .maxDistanceFromCenter(65)
                .spacing(21).separation(12).salt(202552209);

        StructureAPI.structure(loc("jungle/tree_house"))
                .element(loc("jungle/tree_house"))
                .biomes(CSTagGen.GENERIC_JUNGLE)
                .terrain(TerrainAdjustment.BEARD_THIN)
                .maxDistanceFromCenter(75)
                .spacing(26).separation(10).salt(202552210);

        StructureAPI.structure(loc("sky/air_pavilion"))
                .element(loc("sky/air_pavilion"))
                .biomes(BiomeTags.IS_OVERWORLD)
                .terrain(TerrainAdjustment.NONE)
                .startHeight(UniformHeight.of(VerticalAnchor.absolute(180), VerticalAnchor.absolute(222)))
                .maxDistanceFromCenter(85)
                .spacing(38).separation(16).salt(202552211);

        StructureAPI.structure(loc("nether/black_tower"))
                .element(loc("nether/black_tower"))
                .biomes(BiomeTags.HAS_BASTION_REMNANT)
                .terrain(TerrainAdjustment.BEARD_THIN)
                .startHeight(33)
                .noHeightmapProjection()
                .maxDistanceFromCenter(80)
                .spacing(35).separation(13).salt(202552212);

        StructureAPI.structure(loc("snowy/small_grave"))
                .element(loc("snowy/small_grave"))
                .biomes(BiomeTags.HAS_VILLAGE_SNOWY)
                .terrain(TerrainAdjustment.NONE)
                .landOnly()
                .startHeight(-2)
                .maxDistanceFromCenter(45)
                .spacing(22).separation(13).salt(202552213);
    }
}
