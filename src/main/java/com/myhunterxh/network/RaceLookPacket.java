package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.race.RaceLooks;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien lo ve, y él mismo: de qué raza es un jugador. {@code open}: abrirle su carnet. */
public record RaceLookPacket(int entityId, CompoundTag look, boolean open) implements CustomPacketPayload {

    public static final Type<RaceLookPacket> TYPE = new Type<>(MyHunterXH.id("race_look"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaceLookPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeNbt(p.look);
                buf.writeBoolean(p.open);
            },
            buf -> {
                int id = buf.readVarInt();
                CompoundTag tag = buf.readNbt();
                return new RaceLookPacket(id, tag == null ? new CompoundTag() : tag, buf.readBoolean());
            });

    /** Lo que ven los demás. */
    public static RaceLookPacket seen(Player p) { return new RaceLookPacket(p.getId(), NenCapabilityProvider.get(p).race().look(), false); }

    /** Todo lo suyo, y cómo va con los suyos. */
    public static RaceLookPacket own(Player p, boolean open) {
        INenCapability cap = NenCapabilityProvider.get(p);
        CompoundTag tag = cap.race().own();
        tag.put("village", cap.village().save());
        return new RaceLookPacket(p.getId(), tag, open);
    }

    public static void handleClient(RaceLookPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> RaceLooks.receive(payload));
    }

    @Override
    public Type<RaceLookPacket> type() { return TYPE; }
}
