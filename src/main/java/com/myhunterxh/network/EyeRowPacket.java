package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Races;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Altura de los ojos en la skin propia. Solo cambia el dibujo. */
public record EyeRowPacket(int offset) implements CustomPacketPayload {
    public static final Type<EyeRowPacket> TYPE = new Type<>(MyHunterXH.id("eye_row"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EyeRowPacket> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeVarInt(p.offset), buf -> new EyeRowPacket(buf.readVarInt()));

    public static void handleServer(EyeRowPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer p) || payload.offset < -1 || payload.offset > 1) return;
            var state = NenCapabilityProvider.get(p).race();
            if (state.eyeOffset() == payload.offset) return;
            state.setEyeOffset(payload.offset);
            Races.share(p);
        });
    }

    @Override
    public Type<EyeRowPacket> type() { return TYPE; }
}
