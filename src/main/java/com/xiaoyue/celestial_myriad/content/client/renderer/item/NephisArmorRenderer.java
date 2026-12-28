package com.xiaoyue.celestial_myriad.content.client.renderer.item;

import com.xiaoyue.celestial_myriad.content.item.NephisArmorItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class NephisArmorRenderer extends GeoArmorRenderer<NephisArmorItem> {

    public NephisArmorRenderer(NephisArmorItem item) {
        super(item);
    }

    @Override
    protected void applyBaseTransformations(HumanoidModel<?> baseModel) {
        super.applyBaseTransformations(baseModel);
        if (currentSlot != EquipmentSlot.CHEST) return;

        // 抵消潜行时的上身前倾，让裙摆自然垂下。
        model.getBone("split_skirt").ifPresent(b -> b.setRotX(baseModel.body.xRot));
    }
}
