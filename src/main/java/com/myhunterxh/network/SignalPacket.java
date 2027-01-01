package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: cuánto se le oye a quien se ha perdido, de 0 a 100, y si se ha quedado sin batería. {@link #NONE} quita las rayas de la pantalla. */
public record SignalPacket(int strength, boolean dead) implements CustomPacketPayload {

    public static final SignalPacket NONE = new SignalPacket(-1, false);

    public static final Type<SignalPacket> TYPE = new Type<>(MyHunterXH.id("signal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SignalPacket> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeVarInt(p.strength);
        buf.writeBoolean(p.dead);
    }, buf -> new SignalPacket(buf.readVarInt(), buf.readBoolean()));

    public static void handleClient(SignalPacket payload, IPayloadContext context) { context.enqueueWork(() -> ClientNenData.setSignal(payload.strength < 0 ? null : payload)); }

    @Override
    public Type<SignalPacket> type() { return TYPE; }
}
