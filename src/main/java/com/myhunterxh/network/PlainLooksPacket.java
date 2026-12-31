package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.HatsuLook;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: tiene lo 3D apagado, o ya no. A él se le mandan las chispas de antes. */
public record PlainLooksPacket(boolean plain) implements CustomPacketPayload {

    public static final Type<PlainLooksPacket> TYPE = new Type<>(MyHunterXH.id("plain_looks"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlainLooksPacket> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, PlainLooksPacket::plain, PlainLooksPacket::new);

    public static void handleServer(PlainLooksPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> { if (context.player() instanceof ServerPlayer p) HatsuLook.setPlain(p, payload.plain); });
    }

    @Override
    public Type<PlainLooksPacket> type() { return TYPE; }
}
