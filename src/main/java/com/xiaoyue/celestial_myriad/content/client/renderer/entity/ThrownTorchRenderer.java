package com.xiaoyue.celestial_myriad.content.client.renderer.entity;

import com.xiaoyue.celestial_myriad.content.magic.spell.firework.ThrownTorchProjectile;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class ThrownTorchRenderer extends ThrownItemRenderer<ThrownTorchProjectile> {

    public ThrownTorchRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, 1, true);
    }
}
