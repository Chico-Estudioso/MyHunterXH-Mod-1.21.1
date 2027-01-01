package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Cómo va la alarma de un golpe.
 *
 * @param level de 0 a 100; negativo, no hay golpe
 * @param seen  lo está viendo alguien ahora mismo
 * @param left  segundos que les quedan a los que esperan; negativo, todavía no hay que correr
 */
public record AlarmPacket(int level, boolean seen, int left) implements CustomPacketPayload {

    public static final AlarmPacket NONE = new AlarmPacket(-1, false, -1);

    public static final Type<AlarmPacket> TYPE = new Type<>(MyHunterXH.id("alarm"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AlarmPacket> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeVarInt(p.level);
        buf.writeBoolean(p.seen);
        buf.writeVarInt(p.left);
    }, buf -> new AlarmPacket(buf.readVarInt(), buf.readBoolean(), buf.readVarInt()));

    public static void handleClient(AlarmPacket payload, IPayloadContext context) { context.enqueueWork(() -> ClientNenData.setAlarm(payload.level < 0 ? null : payload)); }

    @Override
    public Type<AlarmPacket> type() { return TYPE; }
}
