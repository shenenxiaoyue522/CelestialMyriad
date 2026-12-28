package com.xiaoyue.celestial_myriad.content.network;

import com.xiaoyue.celestial_myriad.content.menu.WarpAltarMenu;
import dev.xkmc.l2serial.network.SerialPacketBase;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.core.BlockPos;
import net.minecraftforge.network.NetworkEvent;

@SerialClass
public class WarpPayload extends SerialPacketBase {

    @SerialClass.SerialField
    public int id, x, y, z;

    public WarpPayload() {
    }

    public WarpPayload(int id, BlockPos pos) {
        this.id = id;
        x = pos.getX();
        y = pos.getY();
        z = pos.getZ();
    }

    @Override
    public void handle(NetworkEvent.Context ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player != null && player.containerMenu instanceof WarpAltarMenu menu && menu.containerId == id) {
                menu.warp(player, new BlockPos(x, y, z));
            }
        });
        ctx.setPacketHandled(true);
    }
}
