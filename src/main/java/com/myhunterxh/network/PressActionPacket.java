package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.caldera.Press;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: prensa ese montón o, si no dice ninguno, échale carbón. */
public record PressActionPacket(String pile) implements CustomPacketPayload {

    public static final Type<PressActionPacket> TYPE = new Type<>(MyHunterXH.id("press_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PressActionPacket> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeUtf(p.pile, 96), buf -> new PressActionPacket(buf.readUtf(96)));

    public static void handleServer(PressActionPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) Press.act(p, payload.pile);
        });
    }

    @Override
    public Type<PressActionPacket> type() { return TYPE; }
}
