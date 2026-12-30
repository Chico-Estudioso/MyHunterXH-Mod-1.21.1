package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> quien lo vea: un Hatsu con aspecto propio ha dado a alguien.
 *
 * @param at     los pies de quien lo recibe
 * @param power  lo fuerte que ha sido
 * @param crater hasta dónde se abre el suelo, o 0
 */
public record HatsuHitPacket(int entityId, String technique, int color, float charge, int targetId, Vec3 at, float power, int crater) implements CustomPacketPayload {

    public static final Type<HatsuHitPacket> TYPE = new Type<>(MyHunterXH.id("hatsu_hit"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HatsuHitPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeUtf(p.technique);
                buf.writeInt(p.color);
                buf.writeFloat(p.charge);
                buf.writeVarInt(p.targetId);
                buf.writeVec3(p.at);
                buf.writeFloat(p.power);
                buf.writeVarInt(p.crater);
            },
            buf -> new HatsuHitPacket(buf.readVarInt(), buf.readUtf(), buf.readInt(), buf.readFloat(), buf.readVarInt(), buf.readVec3(), buf.readFloat(), buf.readVarInt()));

    public static void handleClient(HatsuHitPacket payload, IPayloadContext context) { context.enqueueWork(() -> HatsuRenderer.hit(payload)); }

    @Override
    public Type<HatsuHitPacket> type() { return TYPE; }
}
