package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> cliente: adónde apunta la brújula, y en qué mundo está. {@link #NONE} la quita. Se manda siempre desde
 * {@link com.myhunterxh.phone.Compass}, que es quien recuerda el rumbo.
 */
public record GpsTargetPacket(BlockPos target, String dimension, String label) implements CustomPacketPayload {

    public static final GpsTargetPacket NONE = new GpsTargetPacket(BlockPos.ZERO, "", "");

    public static final Type<GpsTargetPacket> TYPE = new Type<>(MyHunterXH.id("gps_target"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GpsTargetPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.target);
                buf.writeUtf(p.dimension);
                buf.writeUtf(p.label, 64);
            },
            buf -> new GpsTargetPacket(buf.readBlockPos(), buf.readUtf(), buf.readUtf(64)));

    public static void handleClient(GpsTargetPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.dimension.isEmpty()) ClientNenData.clearGpsTarget();
            // Puede llegar un texto o una clave de traducción; un texto sin clave se queda igual.
            else ClientNenData.setGpsTarget(payload.target, ResourceLocation.tryParse(payload.dimension), Component.translatable(payload.label).getString());
        });
    }

    @Override
    public Type<GpsTargetPacket> type() { return TYPE; }
}
