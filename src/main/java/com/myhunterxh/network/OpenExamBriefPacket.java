package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientScreenOpener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: el Examinador enseña lo que viene, antes de apuntar a nadie. */
public record OpenExamBriefPacket() implements CustomPacketPayload {

    public static final Type<OpenExamBriefPacket> TYPE = new Type<>(MyHunterXH.id("open_exam_brief"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenExamBriefPacket> CODEC = StreamCodec.unit(new OpenExamBriefPacket());

    public static void handleClient(OpenExamBriefPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientScreenOpener.openExamBrief();
        });
    }

    @Override
    public Type<OpenExamBriefPacket> type() { return TYPE; }
}
