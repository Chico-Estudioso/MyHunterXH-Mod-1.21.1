package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientScreenOpener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: abre la foto del archivo del Examen. Por dónde va ya lo sabe: está en lo suyo. */
public record OpenPlotPhotoPacket() implements CustomPacketPayload {

    public static final Type<OpenPlotPhotoPacket> TYPE = new Type<>(MyHunterXH.id("open_plot_photo"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPlotPhotoPacket> CODEC = StreamCodec.of((buf, p) -> {}, buf -> new OpenPlotPhotoPacket());

    public static void handleClient(OpenPlotPhotoPacket payload, IPayloadContext context) { context.enqueueWork(ClientScreenOpener::openPlotPhoto); }

    @Override
    public Type<OpenPlotPhotoPacket> type() { return TYPE; }
}
