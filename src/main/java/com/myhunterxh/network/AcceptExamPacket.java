package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.exam.HunterExam;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: quiere presentarse. Solo vale junto al Examinador, y eso lo mira el servidor. */
public record AcceptExamPacket() implements CustomPacketPayload {

    public static final Type<AcceptExamPacket> TYPE = new Type<>(MyHunterXH.id("accept_exam"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AcceptExamPacket> CODEC = StreamCodec.unit(new AcceptExamPacket());

    public static void handleServer(AcceptExamPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) HunterExam.get().accept(p);
        });
    }

    @Override
    public Type<AcceptExamPacket> type() { return TYPE; }
}
