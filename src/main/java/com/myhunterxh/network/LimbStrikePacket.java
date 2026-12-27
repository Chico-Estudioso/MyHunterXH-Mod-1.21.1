package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.race.LimbLayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien lo ve, y él mismo: uno de sus mollogones ({@code limb}, de 0 a 3) sale hacia alguien. */
public record LimbStrikePacket(int entityId, int targetId, int limb) implements CustomPacketPayload {

    public static final Type<LimbStrikePacket> TYPE = new Type<>(MyHunterXH.id("limb_strike"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LimbStrikePacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LimbStrikePacket::entityId, ByteBufCodecs.VAR_INT, LimbStrikePacket::targetId,
            ByteBufCodecs.VAR_INT, LimbStrikePacket::limb, LimbStrikePacket::new);

    public static void handleClient(LimbStrikePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> LimbLayer.strike(payload));
    }

    @Override
    public Type<LimbStrikePacket> type() { return TYPE; }
}
