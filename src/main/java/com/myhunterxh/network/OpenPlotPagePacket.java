package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientScreenOpener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: abre la pantalla de esa trama, la foto del archivo o el mapa a medias. Por dónde va ya lo sabe: está en lo suyo. */
public record OpenPlotPagePacket(String plot) implements CustomPacketPayload {

    public static final Type<OpenPlotPagePacket> TYPE = new Type<>(MyHunterXH.id("open_plot_page"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPlotPagePacket> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, OpenPlotPagePacket::plot, OpenPlotPagePacket::new);

    public static void handleClient(OpenPlotPagePacket payload, IPayloadContext context) { context.enqueueWork(() -> ClientScreenOpener.openPlotPage(payload.plot())); }

    @Override
    public Type<OpenPlotPagePacket> type() { return TYPE; }
}
