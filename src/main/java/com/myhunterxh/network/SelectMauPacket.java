package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauUnlocks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente → servidor: qué Mau (触) queda en la novena ranura de la barra. */
public record SelectMauPacket(String mauId) implements CustomPacketPayload {

    public static final Type<SelectMauPacket> TYPE = new Type<>(MyHunterXH.id("select_mau"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectMauPacket> CODEC =
            StreamCodec.of(
                    (buf, p) -> buf.writeUtf(p.mauId),
                    buf -> new SelectMauPacket(buf.readUtf()));

    public static void handleServer(SelectMauPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            INenCapability cap = NenCapabilityProvider.get(player);
            // Su pantalla ya la ha cambiado: contestar que sí haría que, al girar deprisa, volviera atrás un momento. Si no vale, se le dice cuál lleva.
            if (!MauUnlocks.choose(cap, MauRegistry.byId(payload.mauId))) NenCapabilityProvider.sync(player);
        });
    }

    @Override
    public Type<SelectMauPacket> type() {
        return TYPE;
    }
}
