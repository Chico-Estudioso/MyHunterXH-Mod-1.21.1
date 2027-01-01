package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: te han cortado lo que estabas cargando. La barra y el cuerpo lo sueltan. */
public record ChargeCutPacket() implements CustomPacketPayload {

    public static final Type<ChargeCutPacket> TYPE = new Type<>(MyHunterXH.id("charge_cut"));
    public static final ChargeCutPacket INSTANCE = new ChargeCutPacket();
    public static final StreamCodec<RegistryFriendlyByteBuf, ChargeCutPacket> CODEC = StreamCodec.unit(INSTANCE);

    public static void handleClient(ChargeCutPacket packet, IPayloadContext context) { context.enqueueWork(com.myhunterxh.client.ClientMinds::cut); }

    @Override
    public Type<ChargeCutPacket> type() { return TYPE; }
}
