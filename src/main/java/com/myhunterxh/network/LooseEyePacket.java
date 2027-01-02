package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.mau.EyeCamera;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor → cliente: dónde se ha posado tu Ojo suelto y cuánto vas a mirar desde él. Con {@link #BACK}, ya has vuelto. */
public record LooseEyePacket(Vec3 at, int ticks) implements CustomPacketPayload {

    public static final LooseEyePacket BACK = new LooseEyePacket(Vec3.ZERO, 0);

    public static final Type<LooseEyePacket> TYPE = new Type<>(MyHunterXH.id("loose_eye"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LooseEyePacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVec3(p.at);
                buf.writeVarInt(p.ticks);
            },
            buf -> new LooseEyePacket(buf.readVec3(), buf.readVarInt()));

    public static void handleClient(LooseEyePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.ticks > 0) EyeCamera.out(payload.at, payload.ticks);
            else EyeCamera.back();
        });
    }

    @Override
    public Type<LooseEyePacket> type() { return TYPE; }
}
