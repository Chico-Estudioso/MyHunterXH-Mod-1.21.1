package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientScreenOpener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> cliente: abre la Prensa, o la pone al día si ya está abierta.
 *
 * @param left   las veces que le quedan hoy
 * @param extra  las veces que todavía se le puede echar carbón
 * @param cost   el carbón que pide esta
 * @param worked acaba de hacer lo que se le ha pedido
 */
public record OpenPressPacket(int left, int extra, int cost, boolean worked) implements CustomPacketPayload {

    public static final Type<OpenPressPacket> TYPE = new Type<>(MyHunterXH.id("open_press"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPressPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.left);
                buf.writeVarInt(p.extra);
                buf.writeVarInt(p.cost);
                buf.writeBoolean(p.worked);
            },
            buf -> new OpenPressPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));

    public static void handleClient(OpenPressPacket payload, IPayloadContext context) { context.enqueueWork(() -> ClientScreenOpener.openPress(payload)); }

    @Override
    public Type<OpenPressPacket> type() { return TYPE; }
}
