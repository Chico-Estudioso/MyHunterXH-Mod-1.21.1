package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.matter.Shape;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: qué quiere que le salga de un Hatsu que sabe hacer varias cosas ({@link Shape}). */
public record PickShapePacket(String technique, String shape) implements CustomPacketPayload {

    public static final Type<PickShapePacket> TYPE = new Type<>(MyHunterXH.id("pick_shape"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PickShapePacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.technique);
                buf.writeUtf(p.shape);
            },
            buf -> new PickShapePacket(buf.readUtf(), buf.readUtf()));

    public static void handleServer(PickShapePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer p)) return;
            INenCapability cap = NenCapabilityProvider.get(p);
            if (!cap.hasLearnedHatsu(payload.technique) || Shape.of(payload.technique).stream().noneMatch(s -> s.id().equals(payload.shape))) return;
            cap.setShape(payload.technique, payload.shape);
            NenCapabilityProvider.sync(p);
        });
    }

    @Override
    public Type<PickShapePacket> type() { return TYPE; }
}
