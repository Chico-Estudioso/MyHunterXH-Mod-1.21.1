package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.render.hatsu.Lookalikes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien los vea: estos dos se han cambiado de sitio. Llega antes que sus posiciones: así cambian de golpe, y nadie ve a uno cruzarse con el otro. */
public record CloneSwapPacket(int entityId, int copyId) implements CustomPacketPayload {

    public static final Type<CloneSwapPacket> TYPE = new Type<>(MyHunterXH.id("clone_swap"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CloneSwapPacket> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, CloneSwapPacket::entityId, ByteBufCodecs.VAR_INT, CloneSwapPacket::copyId, CloneSwapPacket::new);

    public static void handleClient(CloneSwapPacket packet, IPayloadContext context) { context.enqueueWork(() -> Lookalikes.swap(packet.entityId, packet.copyId)); }

    @Override
    public Type<CloneSwapPacket> type() { return TYPE; }
}
