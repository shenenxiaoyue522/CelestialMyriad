package com.xiaoyue.celestial_myriad.content.network;

import com.xiaoyue.celestial_myriad.content.menu.MoonAltarMenu;
import dev.xkmc.l2serial.network.SerialPacketBase;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

@SerialClass
public class MoonBlessingPayload extends SerialPacketBase {

    @SerialClass.SerialField
    public int id;

    @SerialClass.SerialField
    public String attribute;

    public MoonBlessingPayload() {
    }

    public MoonBlessingPayload(int id, String attribute) {
        this.id = id;
        this.attribute = attribute;
    }

    @Override
    public void handle(NetworkEvent.Context ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player != null && player.containerMenu instanceof MoonAltarMenu menu && menu.containerId == id) {
                var key = ResourceLocation.tryParse(attribute);
                if (key != null) menu.bless(player, key);
            }
        });
        ctx.setPacketHandled(true);
    }
}
