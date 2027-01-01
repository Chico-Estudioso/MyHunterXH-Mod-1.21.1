package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.strike.Series;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: ha pegado en una serie a compás. {@code at} es el tick de su propio reloj, como en un choque. */
public record SeriesBeatPacket(int at) implements CustomPacketPayload {

    public static final Type<SeriesBeatPacket> TYPE = new Type<>(MyHunterXH.id("series_beat"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SeriesBeatPacket> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeVarInt(p.at), buf -> new SeriesBeatPacket(buf.readVarInt()));

    public static void handleServer(SeriesBeatPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) Series.press(p, payload.at);
        });
    }

    @Override
    public Type<SeriesBeatPacket> type() { return TYPE; }
}
