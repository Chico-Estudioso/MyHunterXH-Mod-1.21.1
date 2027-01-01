package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.hatsu.trick.Vessel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien lo ve, y él mismo: en qué criatura va metido alguien con Dos en uno. {@code host}, vacío si vuelve a ser él. Solo se ve. */
public record HostLookPacket(int entityId, String host, float width, float height, float eyes, CompoundTag look) implements CustomPacketPayload {

    public static final Type<HostLookPacket> TYPE = new Type<>(MyHunterXH.id("host_look"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HostLookPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeUtf(p.host);
                buf.writeFloat(p.width);
                buf.writeFloat(p.height);
                buf.writeFloat(p.eyes);
                buf.writeNbt(p.look);
            },
            buf -> new HostLookPacket(buf.readVarInt(), buf.readUtf(), buf.readFloat(), buf.readFloat(), buf.readFloat(), tag(buf)));

    static CompoundTag tag(RegistryFriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return tag == null ? new CompoundTag() : tag;
    }

    public static HostLookPacket of(ServerPlayer p) {
        TrickState.Body body = Vessel.body(p);
        return body == null ? new HostLookPacket(p.getId(), "", 0, 0, 0, new CompoundTag())
                : new HostLookPacket(p.getId(), BuiltInRegistries.ENTITY_TYPE.getKey(body.type()).toString(), body.size().width(), body.size().height(), body.size().eyeHeight(), body.look());
    }

    public static void handleClient(HostLookPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.entity.HostBodies.receive(payload));
    }

    @Override
    public Type<HostLookPacket> type() { return TYPE; }
}
