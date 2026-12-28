package com.xiaoyue.celestial_myriad.content;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class StructureAPI {

    private static final List<StructureBuilder> STRUCTURES = new ArrayList<>();
    private static final Set<ResourceLocation> LAND_ONLY = new HashSet<>();

    private StructureAPI() {}

    public static StructureBuilder structure(ResourceLocation id) {
        StructureBuilder builder = new StructureBuilder(id);
        STRUCTURES.add(builder);
        return builder;
    }

    /** 标记某结构只能在陆地上生成（由 Mixin 在生成前检查地表） */
    public static void markLandOnly(ResourceLocation id) {
        LAND_ONLY.add(id);
    }

    public static boolean isLandOnly(ResourceLocation id) {
        return LAND_ONLY.contains(id);
    }

    public static void registerAll(RegistrySetBuilder builder) {
        builder.add(Registries.TEMPLATE_POOL, bootstrap -> {
            for (StructureBuilder s : STRUCTURES) {
                s.registerTemplatePool(bootstrap);
            }
        });
        builder.add(Registries.STRUCTURE, bootstrap -> {
            for (StructureBuilder s : STRUCTURES) {
                s.registerStructure(bootstrap);
            }
        });
        builder.add(Registries.STRUCTURE_SET, bootstrap -> {
            for (StructureBuilder s : STRUCTURES) {
                s.registerStructureSet(bootstrap);
            }
        });
    }
}
