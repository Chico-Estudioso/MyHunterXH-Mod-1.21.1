package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.trick.Hearts;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Arrays;

/**
 * Servidor -> quien lo ve, y él mismo: los corazones que lleva alguien con Cinco corazones, del color del Hatsu que guarda cada uno, cuál va delante y si se le
 * ven (solo con el Hatsu en la barra). Solo se ve.
 */
public record HeartsLookPacket(int entityId, int[] colors, int front, boolean shown) implements CustomPacketPayload {

    public static final Type<HeartsLookPacket> TYPE = new Type<>(MyHunterXH.id("hearts_look"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HeartsLookPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeVarIntArray(p.colors);
                buf.writeVarInt(p.front);
                buf.writeBoolean(p.shown);
            },
            buf -> new HeartsLookPacket(buf.readVarInt(), buf.readVarIntArray(), buf.readVarInt(), buf.readBoolean()));

    public static HeartsLookPacket of(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        TrickState state = cap.tricks();
        int[] colors = state.hearts().stream().mapToInt(h -> {
            HatsuTechnique kept = h.hatsu();
            return (kept == null ? NenType.UNKNOWN : kept.type()).getColor() & 0xFFFFFF;
        }).toArray();
        return new HeartsLookPacket(p.getId(), colors, state.wornIndex(), Loadout.slot(cap, Hearts.ID) >= 0);
    }

    /** ¿Se vería igual? Un {@code record} no sabe comparar una lista de números. */
    public boolean looksLike(HeartsLookPacket o) { return o != null && entityId == o.entityId && front == o.front && shown == o.shown && Arrays.equals(colors, o.colors); }

    public static void handleClient(HeartsLookPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.render.hatsu.HatsuRenderer.hearts(payload));
    }

    @Override
    public Type<HeartsLookPacket> type() { return TYPE; }
}
