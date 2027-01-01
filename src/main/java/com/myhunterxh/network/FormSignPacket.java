package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien va con un cuervo, y él mismo: el sitio que acaba de señalar graznando. Solo se ve. */
public record FormSignPacket(Vec3 at, String who, int color, int ticks) implements CustomPacketPayload {

    public static final Type<FormSignPacket> TYPE = new Type<>(MyHunterXH.id("form_sign"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FormSignPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVec3(p.at);
                buf.writeUtf(p.who);
                buf.writeInt(p.color);
                buf.writeVarInt(p.ticks);
            },
            buf -> new FormSignPacket(buf.readVec3(), buf.readUtf(), buf.readInt(), buf.readVarInt()));

    public static void handleClient(FormSignPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.race.form.FormSigns.receive(payload));
    }

    @Override
    public Type<FormSignPacket> type() { return TYPE; }
}
