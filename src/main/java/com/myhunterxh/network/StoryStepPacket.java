package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> cliente: de la lista de misiones, lo que la pantalla no puede saber sola. Lo escribe {@link com.myhunterxh.story.StoryGuide}.
 *
 * @param step    lo que toca en la historia ({@link com.myhunterxh.story.StoryGuide#encode}), o vacío en las primeras misiones
 * @param clan    lo que aconseja hacer la Sede de su clan, o nada si no tiene
 * @param caldera ya le han hablado de La Caldera
 */
public record StoryStepPacket(String step, Component clan, boolean caldera) implements CustomPacketPayload {

    public static final Type<StoryStepPacket> TYPE = new Type<>(MyHunterXH.id("story_step"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryStepPacket> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeUtf(p.step);
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, p.clan);
        buf.writeBoolean(p.caldera);
    }, buf -> new StoryStepPacket(buf.readUtf(), ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf), buf.readBoolean()));

    public static void handleClient(StoryStepPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientNenData.setStory(payload));
    }

    @Override
    public Type<StoryStepPacket> type() { return TYPE; }
}
