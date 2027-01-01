package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Por dónde va quien está dentro de una tumba.
 *
 * @param room  en qué galería, desde uno; cero, en ninguna; negativo, ya no está dentro
 * @param rooms cuántas hay
 * @param pots  las vasijas que siguen enteras; negativo, si no las hay
 * @param line  lo que pone en la pared de esa galería
 */
public record TombPacket(int room, int rooms, int pots, Component line) implements CustomPacketPayload {

    public static final TombPacket NONE = new TombPacket(-1, 0, -1, CommonComponents.EMPTY);

    public static final Type<TombPacket> TYPE = new Type<>(MyHunterXH.id("tomb"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TombPacket> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeVarInt(p.room);
        buf.writeVarInt(p.rooms);
        buf.writeVarInt(p.pots);
        ComponentSerialization.STREAM_CODEC.encode(buf, p.line);
    }, buf -> new TombPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), ComponentSerialization.STREAM_CODEC.decode(buf)));

    public static void handleClient(TombPacket payload, IPayloadContext context) { context.enqueueWork(() -> ClientNenData.setTomb(payload.room < 0 ? null : payload)); }

    @Override
    public Type<TombPacket> type() { return TYPE; }
}
