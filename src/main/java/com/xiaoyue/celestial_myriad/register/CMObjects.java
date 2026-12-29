package com.xiaoyue.celestial_myriad.register;

import com.tterrag.registrate.util.entry.EntityEntry;
import com.tterrag.registrate.util.entry.MenuEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.client.renderer.entity.FlameArrowFireworkRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.entity.SkyPiercingDragonLightningRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.entity.SpearOfDawnRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.entity.ThrownTorchRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.entity.WaterCloneRenderer;
import com.xiaoyue.celestial_myriad.content.client.screen.DevouringJarScreen;
import com.xiaoyue.celestial_myriad.content.client.screen.EnchantmentDeskScreen;
import com.xiaoyue.celestial_myriad.content.client.screen.MoonAltarScreen;
import com.xiaoyue.celestial_myriad.content.client.screen.SealPressScreen;
import com.xiaoyue.celestial_myriad.content.client.screen.WandDeskScreen;
import com.xiaoyue.celestial_myriad.content.client.screen.WarpAltarScreen;
import com.xiaoyue.celestial_myriad.content.magic.spell.astral.MeteorProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.astral.StarlightBoltProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.firework.FlameArrowFireworkProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.firework.SpearOfDawnProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.firework.ThrownTorchProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.lightning.RagingDragonLightningSpearProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.lightning.SkyPiercingDragonLightningProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.LeylineDrillBoltProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.nature.MiningBoltProjectile;
import com.xiaoyue.celestial_myriad.content.magic.spell.tide.WaterClone;
import com.xiaoyue.celestial_myriad.content.menu.DevouringJarMenu;
import com.xiaoyue.celestial_myriad.content.menu.EnchantmentDeskMenu;
import com.xiaoyue.celestial_myriad.content.menu.MoonAltarMenu;
import com.xiaoyue.celestial_myriad.content.menu.SealPressMenu;
import com.xiaoyue.celestial_myriad.content.menu.WandDeskMenu;
import com.xiaoyue.celestial_myriad.content.menu.WarpAltarMenu;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;

public class CMObjects {

    public static final MenuEntry<WandDeskMenu> WAND_DESK;
    public static final MenuEntry<SealPressMenu> SEAL_PRESS;
    public static final MenuEntry<EnchantmentDeskMenu> ENCHANTMENT_DESK;
    public static final MenuEntry<WarpAltarMenu> WARP_ALTAR;
    public static final MenuEntry<MoonAltarMenu> MOON_ALTAR;
    public static final MenuEntry<DevouringJarMenu> DEVOURING_JAR;
    public static final RegistryEntry<SimpleParticleType> STAR_BOLT_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> STAR_CHAIN_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> METEOR_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> TIDAL_SURGE_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> STAR_LANCE_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> STAR_PRISM_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> STAR_MELODY_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> SKYBREAKER_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> FIRE_BLOOM_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> DRAGON_SPEAR_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> RED_ARC_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> HURRICANE_PARTICLE;
    public static final RegistryEntry<SimpleParticleType> ENTANGLING_ROOTS_PARTICLE;
    public static final EntityEntry<RagingDragonLightningSpearProjectile> DRAGON_SPEAR;
    public static final EntityEntry<SkyPiercingDragonLightningProjectile> SKYBREAKER;
    public static final EntityEntry<StarlightBoltProjectile> STAR_BOLT;
    public static final EntityEntry<MeteorProjectile> METEOR;
    public static final EntityEntry<FlameArrowFireworkProjectile> SKY_ROCKET;
    public static final EntityEntry<SpearOfDawnProjectile> DAWN_SPEAR;
    public static final EntityEntry<ThrownTorchProjectile> THROWN_TORCH;
    public static final EntityEntry<LeylineDrillBoltProjectile> LEYLINE_DRILL;
    public static final EntityEntry<MiningBoltProjectile> MINING_BOLT;
    public static final EntityEntry<WaterClone> WATER_CLONE;

    static {
        WAND_DESK = CelestialMyriad.REGISTRATE.menu("wand_desk",
                (type, id, inv) -> new WandDeskMenu(id, inv), () -> WandDeskScreen::new).register();
        SEAL_PRESS = CelestialMyriad.REGISTRATE.menu("seal_press",
                (type, id, inv) -> new SealPressMenu(id, inv), () -> SealPressScreen::new).register();
        ENCHANTMENT_DESK = CelestialMyriad.REGISTRATE.menu("enchantment_desk",
                (type, id, inv) -> new EnchantmentDeskMenu(id, inv), () -> EnchantmentDeskScreen::new).register();
        WARP_ALTAR = CelestialMyriad.REGISTRATE.menu("warp_altar",
                (type, id, inv) -> new WarpAltarMenu(id, inv), () -> WarpAltarScreen::new).register();
        MOON_ALTAR = CelestialMyriad.REGISTRATE.menu("moon_altar",
                (type, id, inv) -> new MoonAltarMenu(id, inv), () -> MoonAltarScreen::new).register();
        DEVOURING_JAR = CelestialMyriad.REGISTRATE.menu("devouring_jar",
                (type, id, inv) -> new DevouringJarMenu(id, inv, ItemStack.EMPTY), () -> DevouringJarScreen::new).register();

        STAR_BOLT_PARTICLE = CelestialMyriad.REGISTRATE.simple("starlight", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        TIDAL_SURGE_PARTICLE = CelestialMyriad.REGISTRATE.simple("tidal_surge", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(false));
        STAR_LANCE_PARTICLE = CelestialMyriad.REGISTRATE.simple("piercing_starlight", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(false));
        STAR_PRISM_PARTICLE = CelestialMyriad.REGISTRATE.simple("star_prism", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        STAR_MELODY_PARTICLE = CelestialMyriad.REGISTRATE.simple("melody_of_the_stars", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        SKYBREAKER_PARTICLE = CelestialMyriad.REGISTRATE.simple("sky_piercing_dragon_lightning", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        FIRE_BLOOM_PARTICLE = CelestialMyriad.REGISTRATE.simple("firework_bloom", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(false));
        DRAGON_SPEAR_PARTICLE = CelestialMyriad.REGISTRATE.simple("raging_dragon_lightning_spear", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        RED_ARC_PARTICLE = CelestialMyriad.REGISTRATE.simple("red_arc", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        HURRICANE_PARTICLE = CelestialMyriad.REGISTRATE.simple("tempest", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        ENTANGLING_ROOTS_PARTICLE = CelestialMyriad.REGISTRATE.simple("entangling_roots", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));
        STAR_CHAIN_PARTICLE = CelestialMyriad.REGISTRATE.simple("star_chain", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(false));
        METEOR_PARTICLE = CelestialMyriad.REGISTRATE.simple("meteor", Registries.PARTICLE_TYPE,
                () -> new SimpleParticleType(true));

        WATER_CLONE = CelestialMyriad.REGISTRATE.entity("water_clone", WaterClone::new, MobCategory.MISC)
                .properties(p -> p.sized(0.6F, 1.8F).noSave().noSummon().clientTrackingRange(8).updateInterval(2))
                .attributes(WaterClone::createAttributes)
                .renderer(() -> WaterCloneRenderer::new)
                .lang("Water Clone")
                .register();

        STAR_BOLT = CelestialMyriad.REGISTRATE.entity("starlight_bolt", StarlightBoltProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(1))
                .renderer(() -> NoopRenderer::new)
                .lang("Starlight Bolt")
                .register();

        METEOR = CelestialMyriad.REGISTRATE.entity("meteor", MeteorProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.8F, 0.8F).clientTrackingRange(6).updateInterval(1))
                .renderer(() -> NoopRenderer::new)
                .lang("Meteor")
                .register();

        SKY_ROCKET = CelestialMyriad.REGISTRATE.entity("flame_arrow_firework", FlameArrowFireworkProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(1))
                .renderer(() -> FlameArrowFireworkRenderer::new)
                .lang("Flame Arrow Firework")
                .register();

        DAWN_SPEAR = CelestialMyriad.REGISTRATE.entity("spear_of_dawn", SpearOfDawnProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.25F, 0.25F).noSave().noSummon().clientTrackingRange(6).updateInterval(1))
                .renderer(() -> SpearOfDawnRenderer::new)
                .lang("Spear of Dawn")
                .register();

        THROWN_TORCH = CelestialMyriad.REGISTRATE.entity("thrown_torch", ThrownTorchProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(1))
                .renderer(() -> ThrownTorchRenderer::new)
                .lang("Thrown Torch")
                .register();

        DRAGON_SPEAR = CelestialMyriad.REGISTRATE.entity("raging_dragon_lightning_spear", RagingDragonLightningSpearProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(1))
                .renderer(() -> NoopRenderer::new)
                .lang("Raging Dragon Lightning Spear")
                .register();

        SKYBREAKER = CelestialMyriad.REGISTRATE.entity("sky_piercing_dragon_lightning", SkyPiercingDragonLightningProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.3F, 0.3F).noSave().noSummon().clientTrackingRange(6).updateInterval(1))
                .renderer(() -> SkyPiercingDragonLightningRenderer::new)
                .lang("Sky-Piercing Dragon Lightning")
                .register();

        LEYLINE_DRILL = CelestialMyriad.REGISTRATE.entity("leyline_drill_bolt", LeylineDrillBoltProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(1))
                .renderer(() -> NoopRenderer::new)
                .lang("Leyline Drill Bolt")
                .register();

        MINING_BOLT = CelestialMyriad.REGISTRATE.entity("mining_bolt", MiningBoltProjectile::new, MobCategory.MISC)
                .properties(p -> p.sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(1))
                .renderer(() -> NoopRenderer::new)
                .lang("Mining Bolt")
                .register();
    }

    public static void register() {
    }
}
