package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.race.gift.Puddles;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: marca el charco que está mirando. No dice cuál: lo mira el servidor. */
public record PuddlePacket() implements CustomPacketPayload {

    public static final Type<PuddlePacket> TYPE = new Type<>(MyHunterXH.id("puddle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PuddlePacket> CODEC = StreamCodec.unit(new PuddlePacket());

    public static void handleServer(PuddlePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) Puddles.mark(p);
        });
    }

    @Override
    public Type<PuddlePacket> type() { return TYPE; }
}
