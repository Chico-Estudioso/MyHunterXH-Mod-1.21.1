package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hunt.game.Recording;
import com.myhunterxh.letter.Letters;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: ha trazado una letra, o la copia si no manda trazo. Manda por dónde ha ido el ratón, no la nota: la nota la pone el servidor. */
public record WriteLetterPacket(String glyph, int surface, String technique, int[] samples) implements CustomPacketPayload {

    public static final Type<WriteLetterPacket> TYPE = new Type<>(MyHunterXH.id("write_letter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WriteLetterPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.glyph, 32);
                buf.writeVarInt(p.surface);
                buf.writeUtf(p.technique, 64);
                buf.writeVarInt(p.samples.length);
                for (int s : p.samples) buf.writeMedium(s);
            },
            buf -> {
                String glyph = buf.readUtf(32);
                int surface = buf.readVarInt();
                String technique = buf.readUtf(64);
                int size = buf.readVarInt();
                if (size < 0 || size > Recording.MAX) throw new DecoderException("Trazo demasiado largo: " + size);
                int[] samples = new int[size];
                for (int i = 0; i < size; i++) samples[i] = buf.readUnsignedMedium();
                return new WriteLetterPacket(glyph, surface, technique, samples);
            });

    public static void handleServer(WriteLetterPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) Letters.write(p, payload.glyph, payload.surface, payload.technique, payload.samples);
        });
    }

    @Override
    public Type<WriteLetterPacket> type() { return TYPE; }
}
