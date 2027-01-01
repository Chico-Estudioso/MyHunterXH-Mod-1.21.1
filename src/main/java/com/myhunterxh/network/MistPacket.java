package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.matter.MistVeil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: hay un Campo de niebla ahí, o ha dejado de haberlo ({@code left} a cero). Cada pantalla se lo pinta a los suyos. */
public record MistPacket(int id, Vec3 center, float radius, float sight, int left, int caster) implements CustomPacketPayload {

    public static final Type<MistPacket> TYPE = new Type<>(MyHunterXH.id("mist"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MistPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.id);
                buf.writeVec3(p.center);
                buf.writeFloat(p.radius);
                buf.writeFloat(p.sight);
                buf.writeVarInt(p.left);
                buf.writeVarInt(p.caster);
            },
            buf -> new MistPacket(buf.readVarInt(), buf.readVec3(), buf.readFloat(), buf.readFloat(), buf.readVarInt(), buf.readVarInt()));

    public static void handleClient(MistPacket payload, IPayloadContext context) { context.enqueueWork(() -> MistVeil.receive(payload)); }

    @Override
    public Type<MistPacket> type() { return TYPE; }
}
