package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientScreenOpener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: una escena de «¿De dónde vengo?»: la visión, el reflejo o la hoja. Y, desde el medallón, los de la aldea. */
public record OpenTalePacket(String scene) implements CustomPacketPayload {

    public static final Type<OpenTalePacket> TYPE = new Type<>(MyHunterXH.id("open_tale"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenTalePacket> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, OpenTalePacket::scene, OpenTalePacket::new);

    public static void handleClient(OpenTalePacket payload, IPayloadContext context) { context.enqueueWork(() -> ClientScreenOpener.openTale(payload.scene())); }

    @Override
    public Type<OpenTalePacket> type() { return TYPE; }
}
