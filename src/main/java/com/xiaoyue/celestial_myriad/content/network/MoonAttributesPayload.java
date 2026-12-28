package com.xiaoyue.celestial_myriad.content.network;

import com.xiaoyue.celestial_myriad.content.menu.MoonAltarMenu;
import dev.xkmc.l2serial.network.SerialPacketBase;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.network.NetworkEvent;

@SerialClass
public class MoonAttributesPayload extends SerialPacketBase {

    @SerialClass.SerialField
    public int id;

    @SerialClass.SerialField
    public CompoundTag values;

    public MoonAttributesPayload() {
    }

    public MoonAttributesPayload(int id, CompoundTag values) {
        this.id = id;
        this.values = values;
    }

    @Override
    public void handle(NetworkEvent.Context ctx) {
        ctx.enqueueWork(() -> {
            var player = Minecraft.getInstance().player;
            if (player != null && player.containerMenu instanceof MoonAltarMenu menu && menu.containerId == id) {
                menu.attributes = values;
            }
        });
        ctx.setPacketHandled(true);
    }
}
