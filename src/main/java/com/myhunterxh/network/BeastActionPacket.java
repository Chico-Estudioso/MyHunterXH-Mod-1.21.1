package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.beast.BeastBonds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** El cliente solo indica qué pulsó y en qué ficha. */
public record BeastActionPacket(Kind kind, String id) implements CustomPacketPayload {
    public enum Kind { VIEW, DRAW, SELECT, DISMISS, ACCEPT, REFUSE, GIFT, LEFT, RIGHT, START, CANCEL, CONFIRM }

    public static final Type<BeastActionPacket> TYPE = new Type<>(MyHunterXH.id("beast_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BeastActionPacket> CODEC = StreamCodec.of(
            (buf, msg) -> { buf.writeEnum(msg.kind); buf.writeUtf(msg.id, 64); },
            buf -> new BeastActionPacket(buf.readEnum(Kind.class), buf.readUtf(64)));

    public static void handleServer(BeastActionPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer p && p.isAlive()) BeastBonds.act(p, msg.kind, msg.id);
        });
    }

    @Override public Type<BeastActionPacket> type() { return TYPE; }
}
