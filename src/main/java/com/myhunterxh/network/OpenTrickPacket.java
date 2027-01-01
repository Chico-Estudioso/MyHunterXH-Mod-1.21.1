package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: abre la pantalla donde se elige cómo sale ese Hatsu, con lo que ya tiene elegido. */
public record OpenTrickPacket(String trick, CompoundTag state) implements CustomPacketPayload {

    public static final Type<OpenTrickPacket> TYPE = new Type<>(MyHunterXH.id("open_trick"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenTrickPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.trick);
                buf.writeNbt(p.state);
            },
            buf -> new OpenTrickPacket(buf.readUtf(), HostLookPacket.tag(buf)));

    public static void handleClient(OpenTrickPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.ClientScreenOpener.openTrick(payload));
    }

    @Override
    public Type<OpenTrickPacket> type() { return TYPE; }
}
