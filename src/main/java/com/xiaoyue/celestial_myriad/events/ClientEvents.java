package com.xiaoyue.celestial_myriad.events;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.client.renderer.block.ByakuyaAltarCoreRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.block.LeylineAltarRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.level.BarkShieldRenderer;
import com.xiaoyue.celestial_myriad.content.client.renderer.level.EnderFillPreview;
import com.xiaoyue.celestial_myriad.content.magic.SpellEffects;
import com.xiaoyue.celestial_myriad.content.magic.WandSpells;
import com.xiaoyue.celestial_myriad.content.network.CycleSpellPayload;
import com.xiaoyue.celestial_myriad.register.CMItems;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import com.xiaoyue.celestial_myriad.register.CMSpells;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.xiaoyue.celestial_myriad.CelestialMyriad.MODID;

@Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
public class ClientEvents {

    private static InteractionHand castingHand;

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.screen != null || player.isSpectator() || event.getScrollDelta() == 0) return;
        boolean holdingSneak = !mc.options.toggleCrouch().get() && mc.options.keyShift.isDown();
        if (!holdingSneak && !Screen.hasShiftDown()) return;
        if (WandSpells.held(player).isEmpty()) return;
        event.setCanceled(true);
        CelestialMyriad.HANDLER.toServer(new CycleSpellPayload(event.getScrollDelta() > 0));
    }

    @SubscribeEvent
    public static void tickWand(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.keyUse.isDown()) castingHand = null;
        if (mc.level == null || mc.isPaused()) return;
        for (var player : mc.level.players()) {
            var stack = player.getUseItem();
            if (!stack.is(CMItems.WAND.get())) continue;
            var loadout = WandSpells.active(stack);
            if (player == mc.player && mc.options.keyUse.isDown()) castingHand = player.getUsedItemHand();
            if (loadout.spell() != null && loadout.spell().chargeTicks() > 0) {
                int age = player.getTicksUsingItem();
                if (age % 3 != 0 || mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(player.position()) > 1024) continue;
                var up = player.getUpVector(1);
                var side = player.getLookAngle().cross(up);
                var tip = SpellEffects.wandTip(player).add(player.getLookAngle().scale(0.14));
                double angle = age * 0.8;
                var pos = tip.add(side.scale(Math.cos(angle) * 0.07)).add(up.scale(Math.sin(angle) * 0.055));
                mc.level.addParticle(ParticleTypes.ENCHANTED_HIT, pos.x, pos.y, pos.z, 0, 0.015, 0);
                continue;
            }
            if (loadout.spell() != CMSpells.STAR_PRISM) continue;
            mc.level.addParticle(CMObjects.STAR_PRISM_PARTICLE.get(), player.getX(), player.getEyeY(), player.getZ(),
                    player.getId(), loadout.stats().range(), 0);
        }
    }

    // 耗尽魔力或切换栏位后，等玩家松开按键再施法。
    @SubscribeEvent
    public static void useWand(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || castingHand != event.getHand()) return;
        var stack = Minecraft.getInstance().player.getItemInHand(castingHand);
        if (!stack.is(CMItems.WAND.get())) return;
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void renderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            BarkShieldRenderer.render(event.getPoseStack(), event.getCamera(), event.getPartialTick());
            EnderFillPreview.render(event.getPoseStack(), event.getCamera().getPosition(), event.getFrustum());
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            ByakuyaAltarCoreRenderer.flush();
            LeylineAltarRenderer.flush();
        }
    }
}
