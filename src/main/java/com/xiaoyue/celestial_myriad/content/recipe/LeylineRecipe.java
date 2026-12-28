package com.xiaoyue.celestial_myriad.content.recipe;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.leyline.LeylineAltarBlock;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record LeylineRecipe(Item ore, int baseSeconds) {

    private static final TagKey<Item> SAMPLES = ItemTags.create(CelestialMyriad.loc("leyline_samples"));
    private static final TagKey<Item> EXCLUDED = ItemTags.create(CelestialMyriad.loc("leyline_excluded"));
    private static Map<Item, LeylineRecipe> pedestals = Map.of();

    public static void reload(RegistryAccess access) {
        var times = new LinkedHashMap<Item, Integer>();
        times.put(Items.COAL_ORE, 20);
        times.put(Items.COPPER_ORE, 20);
        times.put(Items.IRON_ORE, 30);
        times.put(Items.GOLD_ORE, 60);
        times.put(Items.REDSTONE_ORE, 20);
        times.put(Items.LAPIS_ORE, 30);
        times.put(Items.NETHER_QUARTZ_ORE, 45);
        times.put(Items.DEEPSLATE_GOLD_ORE, 60);
        times.put(CMBlocks.RADIANT_CRYSTAL_ORE.asItem(), 120);
        times.put(Items.EMERALD_ORE, 180);
        times.put(Items.DIAMOND_ORE, 300);
        times.put(Items.ANCIENT_DEBRIS, 1800);
        var items = access.registryOrThrow(Registries.ITEM);
        items.getTags().forEach(pair -> {
            var tag = pair.getFirst();
            if (tag.equals(SAMPLES) || isOreTag(tag.location())) {
                for (var holder : pair.getSecond()) times.putIfAbsent(holder.value(), 300);
            }
        });
        access.registryOrThrow(Registries.BLOCK).getTags().forEach(pair -> {
            if (isOreTag(pair.getFirst().location())) {
                for (var holder : pair.getSecond()) times.putIfAbsent(holder.value().asItem(), 300);
            }
        });

        var recipes = new LinkedHashMap<Item, LeylineRecipe>();
        for (var item : times.keySet()) {
            if (!(item instanceof BlockItem) || item == Items.STONE) continue;
            var stack = item.getDefaultInstance();
            if (stack.isEmpty() || !stack.isStackable() || stack.is(EXCLUDED)) continue;
            recipes.put(item, new LeylineRecipe(item, times.get(item)));
        }
        pedestals = recipes;
    }

    private static boolean isOreTag(ResourceLocation id) {
        if (!id.getNamespace().equals("forge") && !id.getNamespace().equals("c")) return false;
        return id.getPath().equals("ores") || id.getPath().startsWith("ores/");
    }

    public static List<LeylineRecipe> all() {
        return List.copyOf(pedestals.values());
    }

    @Nullable
    public static LeylineRecipe find(Item sample) {
        return pedestals.get(sample);
    }

    public String source() {
        return ForgeRegistries.ITEMS.getKey(ore).toString();
    }

    private int seconds() {
        return (baseSeconds * LeylineAltarBlock.cyclePercent.get() + 99) / 100;
    }

    public int minSeconds() {
        int time = seconds();
        return time - time * LeylineAltarBlock.variationPercent.get() / 100;
    }

    public int maxSeconds() {
        int time = seconds();
        return time + time * LeylineAltarBlock.variationPercent.get() / 100;
    }

    public int rollDuration(RandomSource random) {
        return random.nextIntBetweenInclusive(minSeconds(), maxSeconds());
    }
}
