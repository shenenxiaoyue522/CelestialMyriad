package com.xiaoyue.celestial_myriad;

import com.xiaoyue.celestial_myriad.content.client.overlay.ManaOverlay;
import com.xiaoyue.celestial_myriad.content.client.overlay.SpellOverlay;
import com.xiaoyue.celestial_myriad.content.client.particle.*;
import com.xiaoyue.celestial_myriad.content.client.renderer.block.ByakuyaAltarCoreRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.block.MoonAltarRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.level.BarkShieldRenderer;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.xiaoyue.celestial_myriad.CelestialMyriad.MODID;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CMyriadClient {

    public static Player player() {
        return Minecraft.getInstance().player;
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(ByakuyaAltarCoreRenderer.CRYSTAL);
        event.register(MoonAltarRenderer.CRESCENT);
        event.register(BarkShieldRenderer.SHIELD);
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSprite(CMObjects.STAR_BOLT_PARTICLE.get(), StarlightParticle::new);
        event.registerSprite(CMObjects.STAR_CHAIN_PARTICLE.get(), StarChainParticle::new);
        event.registerSprite(CMObjects.METEOR_PARTICLE.get(), StarlightParticle::new);
        event.registerSprite(CMObjects.TIDAL_SURGE_PARTICLE.get(), TidalSurgeParticle::new);
        event.registerSpecial(CMObjects.STAR_LANCE_PARTICLE.get(), PiercingStarlightParticle::new);
        event.registerSprite(CMObjects.STAR_PRISM_PARTICLE.get(), StarPrismParticle::new);
        event.registerSprite(CMObjects.STAR_MELODY_PARTICLE.get(), MelodyOfTheStarsParticle::new);
        event.registerSprite(CMObjects.SKYBREAKER_PARTICLE.get(), StormParticle::new);
        event.registerSprite(CMObjects.DRAGON_SPEAR_PARTICLE.get(), StormParticle::new);
        event.registerSprite(CMObjects.RED_ARC_PARTICLE.get(), StormParticle::new);
        event.registerSprite(CMObjects.HURRICANE_PARTICLE.get(), TempestParticle::new);
        event.registerSprite(CMObjects.ENTANGLING_ROOTS_PARTICLE.get(), EntanglingRootsParticle::new);
        event.registerSpecial(CMObjects.FIRE_BLOOM_PARTICLE.get(), FireworkBloomParticle::new);
    }

    @SubscribeEvent
    public static void registerOverlay(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.EXPERIENCE_BAR.id(), "mana", new ManaOverlay());
        event.registerAbove(VanillaGuiOverlay.EXPERIENCE_BAR.id(), "spells", new SpellOverlay());
    }
}
