package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> quien lo ve, y él mismo: con qué bestia está fundido alguien y qué hace ella ahora. Solo se ve.
 *
 * @param pair  vacío si se ha separado
 * @param color el del aura de quien la lleva: con él se tiñe
 */
public record FusionLookPacket(int entityId, String pair, int color, Act act) implements CustomPacketPayload {

    /**
     * {@code STAY}: ya estaba fundido cuando has llegado. {@code WIND} y {@code RUSH}: la bestia sale y pega. {@code LOCK}: su ráfaga ha
     * chocado con otra y sigue hasta que se resuelva. {@code REST}: vuelve dentro.
     */
    public enum Act { STAY, FUSE, WIND, RUSH, LOCK, REST, LEAVE }

    public static final Type<FusionLookPacket> TYPE = new Type<>(MyHunterXH.id("fusion_look"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FusionLookPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeUtf(p.pair);
                buf.writeInt(p.color);
                buf.writeEnum(p.act);
            },
            buf -> new FusionLookPacket(buf.readVarInt(), buf.readUtf(), buf.readInt(), buf.readEnum(Act.class)));

    public static FusionLookPacket of(Player p, Pair pair, Act act) {
        return new FusionLookPacket(p.getId(), act == Act.LEAVE ? "" : pair.id, NenCapabilityProvider.get(p).auraColor(), act);
    }

    public static void handleClient(FusionLookPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.fusion.FusedLooks.receive(payload));
    }

    @Override
    public Type<FusionLookPacket> type() { return TYPE; }
}
