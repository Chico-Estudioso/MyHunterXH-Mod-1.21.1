package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien lo ve, y él mismo: por dónde va el puño que ha soltado un Armazón. Uno por tick mientras vuela. Solo se ve. */
public record FormFistPacket(int entityId, Vec3 at) implements CustomPacketPayload {

    public static final Type<FormFistPacket> TYPE = new Type<>(MyHunterXH.id("form_fist"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FormFistPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeVec3(p.at);
            },
            buf -> new FormFistPacket(buf.readVarInt(), buf.readVec3()));

    public static void handleClient(FormFistPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.race.form.FormLooks.fist(payload));
    }

    @Override
    public Type<FormFistPacket> type() { return TYPE; }
}
