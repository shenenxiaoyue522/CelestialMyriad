package com.xiaoyue.celestial_myriad.content;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class StructureBuilder {

    private final ResourceLocation id;

    private final List<PoolElementEntry> elements = new ArrayList<>();
    private ResourceLocation fallbackPool = new ResourceLocation("minecraft", "empty");
    private ResourceLocation externalPool = null;

    private HeightProvider startHeightProvider = ConstantHeight.of(VerticalAnchor.absolute(0));
    private TerrainAdjustment terrainAdaptation = TerrainAdjustment.NONE;
    private GenerationStep.Decoration step = GenerationStep.Decoration.SURFACE_STRUCTURES;
    private TagKey<Biome> biomeTag = BiomeTags.IS_OVERWORLD;
    private int maxDepth = 7;
    private boolean useExpansionHack = false;
    private Optional<Heightmap.Types> projectStartToHeightmap = Optional.of(Heightmap.Types.WORLD_SURFACE_WG);
    private int maxDistanceFromCenter = 80;

    private int spacing = 34;
    private int separation = 8;
    private int salt = 12345;
    private RandomSpreadType spreadType = RandomSpreadType.TRIANGULAR;

    StructureBuilder(ResourceLocation id) {
        this.id = id;
    }

    public StructureBuilder element(ResourceLocation nbtLocation, int weight) {
        elements.add(new PoolElementEntry(nbtLocation, weight));
        return this;
    }

    public StructureBuilder element(ResourceLocation nbtLocation) {
        return element(nbtLocation, 1);
    }

    public StructureBuilder fallback(ResourceLocation fallbackPool) {
        this.fallbackPool = fallbackPool;
        return this;
    }

    public StructureBuilder useExternalPool(ResourceLocation pool) {
        this.externalPool = pool;
        return this;
    }

    public StructureBuilder startHeight(int height) {
        this.startHeightProvider = ConstantHeight.of(VerticalAnchor.absolute(height));
        return this;
    }

    public StructureBuilder startHeight(HeightProvider provider) {
        this.startHeightProvider = provider;
        return this;
    }

    public StructureBuilder terrain(TerrainAdjustment terrain) {
        this.terrainAdaptation = terrain;
        return this;
    }

    public StructureBuilder step(GenerationStep.Decoration step) {
        this.step = step;
        return this;
    }

    public StructureBuilder biomes(TagKey<Biome> biomeTag) {
        this.biomeTag = biomeTag;
        return this;
    }

    public StructureBuilder maxDepth(int depth) {
        this.maxDepth = depth;
        return this;
    }

    public StructureBuilder useExpansionHack(boolean hack) {
        this.useExpansionHack = hack;
        return this;
    }

    public StructureBuilder noHeightmapProjection() {
        this.projectStartToHeightmap = Optional.empty();
        return this;
    }

    public StructureBuilder heightmap(Heightmap.Types heightmap) {
        this.projectStartToHeightmap = Optional.of(heightmap);
        return this;
    }

    public StructureBuilder spacing(int spacing) {
        this.spacing = spacing;
        return this;
    }

    public StructureBuilder separation(int separation) {
        this.separation = separation;
        return this;
    }

    public StructureBuilder salt(int salt) {
        this.salt = salt;
        return this;
    }

    public StructureBuilder maxDistanceFromCenter(int distance) {
        this.maxDistanceFromCenter = distance;
        return this;
    }

    public StructureBuilder spreadType(RandomSpreadType spreadType) {
        this.spreadType = spreadType;
        return this;
    }

    /** 只在陆地上生成（由 Mixin 在生成前检查地表，跳过水面/冰面位置） */
    public StructureBuilder landOnly() {
        StructureAPI.markLandOnly(id);
        return this;
    }

    private ResourceLocation internalPoolId() {
        return new ResourceLocation(id.getNamespace(), id.getPath() + "/start");
    }

    private ResourceLocation resolvedPoolId() {
        return externalPool != null ? externalPool : internalPoolId();
    }

    void registerTemplatePool(BootstapContext<StructureTemplatePool> bootstrap) {
        if (externalPool != null || elements.isEmpty()) return;
        var fallbackKey = ResourceKey.create(Registries.TEMPLATE_POOL, fallbackPool);
        Holder<StructureTemplatePool> fallbackHolder = bootstrap.lookup(Registries.TEMPLATE_POOL).getOrThrow(fallbackKey);
        List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>> poolElements = new ArrayList<>();
        for (PoolElementEntry entry : elements) {
            poolElements.add(Pair.of(SinglePoolElement.single(entry.nbtLocation().toString()), entry.weight()));
        }
        var key = ResourceKey.create(Registries.TEMPLATE_POOL, internalPoolId());
        bootstrap.register(key, new StructureTemplatePool(fallbackHolder, poolElements, StructureTemplatePool.Projection.RIGID));
    }

    void registerStructure(BootstapContext<Structure> bootstrap) {
        if (externalPool == null && elements.isEmpty()) {
            throw new IllegalStateException("结构 " + id + " 既没有配置元素，也没有指定外部模板池！");
        }
        var poolKey = ResourceKey.create(Registries.TEMPLATE_POOL, resolvedPoolId());
        Holder<StructureTemplatePool> poolHolder = bootstrap.lookup(Registries.TEMPLATE_POOL).getOrThrow(poolKey);
        HolderSet<Biome> biomes = bootstrap.lookup(Registries.BIOME).getOrThrow(biomeTag);
        JigsawStructure structure = structureSettings(biomes, poolHolder);
        var key = ResourceKey.create(Registries.STRUCTURE, id);
        bootstrap.register(key, structure);
    }

    private @NotNull JigsawStructure structureSettings(HolderSet<Biome> biomes, Holder<StructureTemplatePool> poolHolder) {
        Structure.StructureSettings settings = new Structure.StructureSettings(biomes, Map.of(), step, terrainAdaptation);
        return new JigsawStructure(settings, poolHolder, Optional.empty(), maxDepth, startHeightProvider, useExpansionHack, projectStartToHeightmap, maxDistanceFromCenter);
    }

    void registerStructureSet(BootstapContext<StructureSet> bootstrap) {
        var structureKey = ResourceKey.create(Registries.STRUCTURE, id);
        Holder<Structure> structureHolder = bootstrap.lookup(Registries.STRUCTURE).getOrThrow(structureKey);
        StructureSet set = new StructureSet(structureHolder, new RandomSpreadStructurePlacement(spacing, separation, spreadType, salt));
        var key = ResourceKey.create(Registries.STRUCTURE_SET, id);
        bootstrap.register(key, set);
    }

    private record PoolElementEntry(ResourceLocation nbtLocation, int weight) {
    }
}
