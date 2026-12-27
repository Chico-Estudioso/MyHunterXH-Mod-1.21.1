package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientScreenOpener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: abre la mesa de su raza, donde se hacen las piezas del cuerpo. */
public record OpenRaceTablePacket() implements CustomPacketPayload {

    public static final Type<OpenRaceTablePacket> TYPE = new Type<>(MyHunterXH.id("open_race_table"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenRaceTablePacket> CODEC = StreamCodec.unit(new OpenRaceTablePacket());

    public static void handleClient(OpenRaceTablePacket payload, IPayloadContext context) { context.enqueueWork(ClientScreenOpener::openRaceTable); }

    @Override
    public Type<OpenRaceTablePacket> type() { return TYPE; }
}
