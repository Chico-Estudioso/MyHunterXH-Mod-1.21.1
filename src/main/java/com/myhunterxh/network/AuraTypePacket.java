package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien lo ha mirado con Gyo: de qué color es de verdad el aura de alguien. Hasta entonces, {@link AuraLookPacket} la da blanca. */
public record AuraTypePacket(int entityId, String nenType, String tint) implements CustomPacketPayload {

    public static final Type<AuraTypePacket> TYPE = new Type<>(MyHunterXH.id("aura_type"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AuraTypePacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeUtf(p.nenType);
                buf.writeUtf(p.tint);
            },
            buf -> new AuraTypePacket(buf.readVarInt(), buf.readUtf(32), buf.readUtf(64)));

    public static AuraTypePacket of(LivingEntity e) {
        INenCapability cap = NenCapabilityProvider.get(e);
        return new AuraTypePacket(e.getId(), cap.getNenType().getSerialName(), cap.nameless().tint());
    }

    public static void handleClient(AuraTypePacket payload, IPayloadContext context) { context.enqueueWork(() -> ClientNenData.applyType(payload)); }

    @Override
    public Type<AuraTypePacket> type() { return TYPE; }
}
