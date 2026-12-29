package com.xiaoyue.celestial_myriad;

import com.mojang.logging.LogUtils;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.xiaoyue.celestial_invoker.content.common.RegistrateExtra;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderMap;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigLoader;
import com.xiaoyue.celestial_myriad.content.StructureAPI;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.content.network.*;
import com.xiaoyue.celestial_myriad.data.*;
import com.xiaoyue.celestial_myriad.register.*;
import dev.xkmc.l2library.base.L2Registrate;
import dev.xkmc.l2library.serial.config.PacketHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static com.xiaoyue.celestial_myriad.CelestialMyriad.MODID;

@Mod(MODID)
@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CelestialMyriad {

    public static final String MODID = "celestial_myriad";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final L2Registrate REGISTRATE = new L2Registrate(MODID);
    public static final RegistrateExtra<L2Registrate> EXTRA = new RegistrateExtra<>(REGISTRATE);
    public static final ConfigHolderMap CONFIG = ConfigLoader.mapConfig(MODID);
    public static final PacketHandler HANDLER = new PacketHandler(loc("main"), 4,
            e -> e.create(CycleSpellPayload.class, NetworkDirection.PLAY_TO_SERVER),
            e -> e.create(WarpPayload.class, NetworkDirection.PLAY_TO_SERVER),
            e -> e.create(MoonAttributesPayload.class, NetworkDirection.PLAY_TO_CLIENT),
            e -> e.create(MoonBlessingPayload.class, NetworkDirection.PLAY_TO_SERVER),
            e -> e.create(FlameStormPayload.class, FlameStormPayload::new, NetworkDirection.PLAY_TO_CLIENT));

    public static final RegistryEntry<CreativeModeTab> TAB = REGISTRATE.buildModCreativeTab("tab", "Celestial Myriad",
            e -> e.icon(() -> CMItems.WAND.get().getDefaultInstance()).build());

    public CelestialMyriad() {
        CMObjects.register();
        CMBlocks.register();
        CMItems.register();
        CMRecipes.register();
        CMAttributes.register();
        PlayerMana.register();
        CONFIG.addExtra(CMSpells::onConfig).initCelestialConfigs(ModConfig.Type.COMMON);
        EXTRA.genSubscribeTooltips();
        REGISTRATE.addDataGenerator(ProviderType.RECIPE, CMRecipeGen::onRecipeGen);
        REGISTRATE.addDataGenerator(ProviderType.LOOT, CMLootTableGen::onLootGen);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void modifyAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, CMAttributes.MAX_MANA.get());
        event.add(EntityType.PLAYER, CMAttributes.MANA_REGEN.get());
        event.add(EntityType.PLAYER, CMAttributes.SPELL_DAMAGE.get());
        var clone = CMObjects.WATER_CLONE.get();
        for (var attr : ForgeRegistries.ATTRIBUTES) {
            if (event.has(EntityType.PLAYER, attr) && !event.has(clone, attr)) event.add(clone, attr);
        }
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput output = gen.getPackOutput();
        boolean server = event.includeServer();
        RegistrySetBuilder builder = new RegistrySetBuilder();
        StructureData.init();
        StructureAPI.registerAll(builder);
        DataPackProvider.register(builder);
        CompletableFuture<HolderLookup.Provider> pvd = event.getLookupProvider();
        DatapackBuiltinEntriesProvider datapack = new DatapackBuiltinEntriesProvider(output, pvd, builder, Set.of(MODID));
        gen.addProvider(server, datapack);
        gen.addProvider(server, new CSTagGen(output, pvd, event.getExistingFileHelper()));
        gen.addProvider(server, new CMGLMProvider(output));
        gen.addProvider(server, new CMSlotGen(gen));
    }

    public static ResourceLocation loc(String s) {
        return new ResourceLocation(MODID, s);
    }
}
