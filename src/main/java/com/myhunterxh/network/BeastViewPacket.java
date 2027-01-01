package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.screen.BeastScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BeastViewPacket(CompoundTag data) implements CustomPacketPayload {
    public static final Type<BeastViewPacket> TYPE = new Type<>(MyHunterXH.id("beast_view"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BeastViewPacket> CODEC = StreamCodec.of(
            (buf, msg) -> buf.writeNbt(msg.data),
            buf -> new BeastViewPacket(java.util.Objects.requireNonNullElseGet(buf.readNbt(), CompoundTag::new)));

    public static void handleClient(BeastViewPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> BeastScreen.receive(msg.data));
    }

    @Override public Type<BeastViewPacket> type() { return TYPE; }
}
