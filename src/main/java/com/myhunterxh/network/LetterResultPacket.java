package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.letter.Glyph;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> cliente: cómo ha quedado una letra. {@code written}, si ha salido; {@code learned}, si es la primera vez; {@code improved}, si mejora su mejor nota;
 * {@code why}, por qué no se ha podido ni empezar, o vacío.
 */
public record LetterResultPacket(String glyph, int note, int best, boolean written, boolean learned, boolean improved, String why) implements CustomPacketPayload {

    public static final Type<LetterResultPacket> TYPE = new Type<>(MyHunterXH.id("letter_result"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LetterResultPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.glyph);
                buf.writeVarInt(p.note);
                buf.writeVarInt(p.best);
                buf.writeBoolean(p.written);
                buf.writeBoolean(p.learned);
                buf.writeBoolean(p.improved);
                buf.writeUtf(p.why);
            },
            buf -> new LetterResultPacket(buf.readUtf(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readUtf()));

    public static LetterResultPacket failed(Glyph g, String why) { return new LetterResultPacket(g.id, 0, 0, false, false, false, why); }

    public static void handleClient(LetterResultPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.ClientScreenOpener.letterResult(payload));
    }

    @Override
    public Type<LetterResultPacket> type() { return TYPE; }
}
