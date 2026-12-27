package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.race.piece.Pieces;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: lo que pide la pantalla de las piezas del cuerpo. */
public record PieceActionPacket(Kind kind, String arg) implements CustomPacketPayload {

    public enum Kind {
        /** Hacerse una y ponérsela: "pieza:nota". */
        MAKE,
        /** Un autómata se pone una de las que guarda. */
        SWAP,
        /** Quitarse la de un sitio. */
        OFF,
        /** Abrir la bodega. */
        HOLD
    }

    public static final Type<PieceActionPacket> TYPE = new Type<>(MyHunterXH.id("piece_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PieceActionPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeEnum(p.kind);
                buf.writeUtf(p.arg, 64);
            },
            buf -> new PieceActionPacket(buf.readEnum(Kind.class), buf.readUtf(64)));

    public static void handleServer(PieceActionPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) Pieces.act(p, payload.kind, payload.arg);
        });
    }

    @Override
    public Type<PieceActionPacket> type() { return TYPE; }
}
