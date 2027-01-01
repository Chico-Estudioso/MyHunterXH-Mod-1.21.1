package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.trick.Tricks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: lo que ha elegido en la pantalla de un Hatsu. {@code extra} lleva el dibujo de Tinta viva. Lo que no valga se queda en lo primero. */
public record PickTrickPacket(String trick, int first, int second, CompoundTag extra) implements CustomPacketPayload {

    public static final Type<PickTrickPacket> TYPE = new Type<>(MyHunterXH.id("pick_trick"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PickTrickPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.trick);
                buf.writeVarInt(p.first);
                buf.writeVarInt(p.second);
                buf.writeNbt(p.extra);
            },
            buf -> new PickTrickPacket(buf.readUtf(), buf.readVarInt(), buf.readVarInt(), HostLookPacket.tag(buf)));

    public static void handleServer(PickTrickPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> { if (context.player() instanceof ServerPlayer p) Tricks.pick(p, payload); });
    }

    @Override
    public Type<PickTrickPacket> type() { return TYPE; }
}
