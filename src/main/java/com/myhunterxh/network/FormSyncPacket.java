package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> cliente: qué formas tiene, cuánto le falta para repetir y, si se está transformando o ya lo está, cómo va.
 *
 * @param live vacío si está en su cuerpo
 */
public record FormSyncPacket(CompoundTag state, CompoundTag live) implements CustomPacketPayload {

    public static final Type<FormSyncPacket> TYPE = new Type<>(MyHunterXH.id("form_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FormSyncPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeNbt(p.state);
                buf.writeNbt(p.live);
            },
            buf -> new FormSyncPacket(tag(buf), tag(buf)));

    private static CompoundTag tag(RegistryFriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return tag == null ? new CompoundTag() : tag;
    }

    public static void handleClient(FormSyncPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.race.form.ClientForm.apply(payload.state, payload.live));
    }

    @Override
    public Type<FormSyncPacket> type() { return TYPE; }
}
