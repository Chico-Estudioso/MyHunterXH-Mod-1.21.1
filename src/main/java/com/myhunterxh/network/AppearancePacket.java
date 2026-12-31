package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.robe.Appearance;
import com.myhunterxh.robe.Robes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** La opción de Personalización en la Tarjeta del Cazador. */
public record AppearancePacket(Appearance mode) implements CustomPacketPayload {
    public static final Type<AppearancePacket> TYPE = new Type<>(MyHunterXH.id("appearance"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AppearancePacket> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeEnum(p.mode), buf -> new AppearancePacket(buf.readEnum(Appearance.class)));

    public static void handleServer(AppearancePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer p) Robes.choose(p, payload.mode);
        });
    }

    @Override public Type<AppearancePacket> type() { return TYPE; }
}
