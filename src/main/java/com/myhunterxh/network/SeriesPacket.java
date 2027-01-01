package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> cliente: cómo va la serie a compás de quien lo recibe.
 *
 * @param foe   id de quien la recibe
 * @param every ticks entre dos compases
 */
public record SeriesPacket(State state, int foe, int every, int beats) implements CustomPacketPayload {

    /** PERFECT: sin fallar ninguno. OVER: entera, con fallos. CUT: se ha cortado a medias. */
    public enum State { START, PERFECT, OVER, CUT }

    public static final Type<SeriesPacket> TYPE = new Type<>(MyHunterXH.id("series"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SeriesPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeEnum(p.state);
                buf.writeInt(p.foe);
                buf.writeVarInt(p.every);
                buf.writeVarInt(p.beats);
            },
            buf -> new SeriesPacket(buf.readEnum(State.class), buf.readInt(), buf.readVarInt(), buf.readVarInt()));

    public static void handleClient(SeriesPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.nodes.ClientSeries.receive(payload));
    }

    @Override
    public Type<SeriesPacket> type() { return TYPE; }
}
