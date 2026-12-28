package com.xiaoyue.celestial_myriad.content.network;

import com.xiaoyue.celestial_myriad.content.item.InfusionWand;
import dev.xkmc.l2serial.network.SerialPacketBase;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraftforge.network.NetworkEvent;

@SerialClass
public class CycleSpellPayload extends SerialPacketBase {

    @SerialClass.SerialField
    public boolean up;

    public CycleSpellPayload() {
    }

    public CycleSpellPayload(boolean up) {
        this.up = up;
    }

    @Override
    public void handle(NetworkEvent.Context ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player != null) InfusionWand.cycle(player, up);
        });
        ctx.setPacketHandled(true);
    }
}
