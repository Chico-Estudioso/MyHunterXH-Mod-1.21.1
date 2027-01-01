package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> quien lo ve, y él mismo: qué forma lleva alguien y qué gesto acaba de hacer. Solo se ve. */
public record FormLookPacket(int entityId, String form, Act act) implements CustomPacketPayload {

    /**
     * {@code STAY}: ya la llevaba cuando has llegado. {@code USE}: lo suyo, en las de viaje. {@code STRIKE}: el clic de las de pelea; las cuatro siguientes,
     * sus casillas, y {@code THROW}, lo que hace después con quien ha agarrado. {@code REST}: suelta lo que mantenía. {@code OTHER}: el clic, con la otra mano.
     * {@code CATCH}: le vuelve el puño que había soltado.
     */
    public enum Act { STAY, CHANGE, LEAVE, USE, STRIKE, FIRST, SECOND, THIRD, FOURTH, THROW, REST, OTHER, CATCH }

    public static final Type<FormLookPacket> TYPE = new Type<>(MyHunterXH.id("form_look"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FormLookPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeUtf(p.form);
                buf.writeEnum(p.act);
            },
            buf -> new FormLookPacket(buf.readVarInt(), buf.readUtf(), buf.readEnum(Act.class)));

    public static void handleClient(FormLookPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.race.form.FormLooks.receive(payload));
    }

    @Override
    public Type<FormLookPacket> type() { return TYPE; }
}
