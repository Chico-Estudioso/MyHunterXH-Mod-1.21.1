package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.story.palace.PalaceStory;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: lo que ha elegido al renacer, el Hatsu que recuerda o el tipo al que se abre. Las dos vacías: lo deja para más tarde. */
public record RecallPacket(String hatsu, String opens) implements CustomPacketPayload {

    public static final RecallPacket LATER = new RecallPacket("", "");

    public static final Type<RecallPacket> TYPE = new Type<>(MyHunterXH.id("recall"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RecallPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.hatsu);
                buf.writeUtf(p.opens);
            },
            buf -> new RecallPacket(buf.readUtf(64), buf.readUtf(32)));

    public static void handleServer(RecallPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) PalaceStory.chosen(p, payload.hatsu, payload.opens);
        });
    }

    @Override
    public Type<RecallPacket> type() { return TYPE; }
}
