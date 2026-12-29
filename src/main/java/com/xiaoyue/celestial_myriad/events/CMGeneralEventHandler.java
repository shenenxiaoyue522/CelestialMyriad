package com.xiaoyue.celestial_myriad.events;

import com.xiaoyue.celestial_myriad.content.block.moon.MoonBlessing;
import com.xiaoyue.celestial_myriad.content.item.DevouringJar;
import com.xiaoyue.celestial_myriad.content.magic.SpellTaskManager;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.BarkShieldSpell;
import com.xiaoyue.celestial_myriad.content.magic.spell.tide.WaterClone;
import com.xiaoyue.celestial_myriad.content.recipe.LeylineRecipe;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import com.xiaoyue.celestial_myriad.register.CMSpellExtensions;
import com.xiaoyue.celestial_myriad.register.CMSpells;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.MissingMappingsEvent;

import static com.xiaoyue.celestial_myriad.CelestialMyriad.MODID;

@Mod.EventBusSubscriber(modid = MODID)
public class CMGeneralEventHandler {

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(Registries.ITEM, MODID)) {
            String path = mapping.getKey().getPath();
            if (!path.endsWith("_seal")) continue;
            String id = path.substring(0, path.length() - "_seal".length());
            var spell = CMSpells.byId(id);
            if (spell != null) {
                mapping.remap(spell.seal());
                continue;
            }
            var ext = CMSpellExtensions.byId(id);
            if (ext != null) mapping.remap(ext.seal());
        }
        for (var mapping : event.getMappings(Registries.ENTITY_TYPE, MODID)) {
            switch (mapping.getKey().getPath()) {
                case "star_bolt" -> mapping.remap(CMObjects.STAR_BOLT.get());
                case "sky_rocket" -> mapping.remap(CMObjects.SKY_ROCKET.get());
                case "dawn_spear" -> mapping.remap(CMObjects.DAWN_SPEAR.get());
                case "dragon_spear" -> mapping.remap(CMObjects.DRAGON_SPEAR.get());
                case "skybreaker" -> mapping.remap(CMObjects.SKYBREAKER.get());
                case "leyline_drill" -> mapping.remap(CMObjects.LEYLINE_DRILL.get());
            }
        }
        for (var mapping : event.getMappings(Registries.PARTICLE_TYPE, MODID)) {
            switch (mapping.getKey().getPath()) {
                case "star_bolt" -> mapping.remap(CMObjects.STAR_BOLT_PARTICLE.get());
                case "star_lance" -> mapping.remap(CMObjects.STAR_LANCE_PARTICLE.get());
                case "star_melody" -> mapping.remap(CMObjects.STAR_MELODY_PARTICLE.get());
                case "skybreaker" -> mapping.remap(CMObjects.SKYBREAKER_PARTICLE.get());
                case "fire_bloom" -> mapping.remap(CMObjects.FIRE_BLOOM_PARTICLE.get());
                case "dragon_spear" -> mapping.remap(CMObjects.DRAGON_SPEAR_PARTICLE.get());
                case "hurricane" -> mapping.remap(CMObjects.HURRICANE_PARTICLE.get());
            }
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) MoonBlessing.restore(player);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) MoonBlessing.restore(player);
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        SpellTaskManager.tick(level);
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) SpellTaskManager.unload(level);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPickup(EntityItemPickupEvent event) {
        if (event.getResult() == Event.Result.DEFAULT && event.getEntity() instanceof ServerPlayer player
                && DevouringJar.devour(player, event.getItem())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttack(LivingAttackEvent event) {
        if (event.getAmount() > 0 && event.getEntity() instanceof ServerPlayer player
                && BarkShieldSpell.block(player, event.getSource())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (event.getAmount() > 0) WaterClone.assist(event.getSource(), event.getEntity());
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.shouldUpdateStaticData()) LeylineRecipe.reload(event.getRegistryAccess());
    }
}
