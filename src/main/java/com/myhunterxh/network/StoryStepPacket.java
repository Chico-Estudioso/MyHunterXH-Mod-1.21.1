package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: lo que toca en la historia, para el panel de misiones. Lo escribe {@link com.myhunterxh.story.StoryGuide#encode}. */
public record StoryStepPacket(String step) implements CustomPacketPayload {

    public static final Type<StoryStepPacket> TYPE = new Type<>(MyHunterXH.id("story_step"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryStepPacket> CODEC =
            StreamCodec.of((buf, p) -> buf.writeUtf(p.step), buf -> new StoryStepPacket(buf.readUtf()));

    public static void handleClient(StoryStepPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientNenData.setStory(payload.step));
    }

    @Override
    public Type<StoryStepPacket> type() { return TYPE; }
}
