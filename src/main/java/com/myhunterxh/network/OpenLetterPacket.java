package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: ha sacado el Pincel de Nen. {@code ground}, si mira a un suelo donde se pueda escribir; {@code hidden}, si lo que escriba ahí saldrá con In. */
public record OpenLetterPacket(boolean ground, boolean hidden) implements CustomPacketPayload {

    public static final Type<OpenLetterPacket> TYPE = new Type<>(MyHunterXH.id("open_letter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenLetterPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.ground);
                buf.writeBoolean(p.hidden);
            },
            buf -> new OpenLetterPacket(buf.readBoolean(), buf.readBoolean()));

    public static void handleClient(OpenLetterPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.ClientScreenOpener.openLetters(payload));
    }

    @Override
    public Type<OpenLetterPacket> type() { return TYPE; }
}
