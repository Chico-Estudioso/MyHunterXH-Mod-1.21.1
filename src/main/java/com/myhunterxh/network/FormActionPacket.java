package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.race.form.Forms;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: quiere transformarse o volver, o ha pulsado o soltado algo con otra forma ({@link Forms}). Lo que pasa lo decide el servidor. */
public record FormActionPacket(int what, boolean down) implements CustomPacketPayload {

    public static final Type<FormActionPacket> TYPE = new Type<>(MyHunterXH.id("form_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FormActionPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.what);
                buf.writeBoolean(p.down);
            },
            buf -> new FormActionPacket(buf.readVarInt(), buf.readBoolean()));

    public static void handleServer(FormActionPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) Forms.handle(p, payload.what, payload.down);
        });
    }

    @Override
    public Type<FormActionPacket> type() { return TYPE; }
}
