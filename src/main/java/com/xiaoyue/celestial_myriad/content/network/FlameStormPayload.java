package com.xiaoyue.celestial_myriad.content.network;

import com.xiaoyue.celestial_myriad.content.client.particle.FlameStormParticle;
import dev.xkmc.l2serial.network.SimplePacketBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class FlameStormPayload extends SimplePacketBase {

    private final Vec3 start;
    private final float pitch, yaw;
    private final double from, to;

    public FlameStormPayload(Vec3 start, float pitch, float yaw, double from, double to) {
        this.start = start;
        this.pitch = pitch;
        this.yaw = yaw;
        this.from = from;
        this.to = to;
    }

    public FlameStormPayload(FriendlyByteBuf buf) {
        this(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readFloat(),
                buf.readDouble(), buf.readDouble());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeDouble(start.x).writeDouble(start.y).writeDouble(start.z);
        buf.writeFloat(pitch).writeFloat(yaw);
        buf.writeDouble(from).writeDouble(to);
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> context) {
        var ctx = context.get();
        ctx.enqueueWork(() -> FlameStormParticle.draw(start, pitch, yaw, from, to));
        ctx.setPacketHandled(true);
    }
}
