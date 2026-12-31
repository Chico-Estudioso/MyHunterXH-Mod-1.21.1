package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.prestige.PrestigeGear;
import com.myhunterxh.profession.Professions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Elige profesión. Cuándo se puede lo dice {@link Professions#canChoose}. */
public record SelectRolePacket(String role) implements CustomPacketPayload {

    public static final Type<SelectRolePacket> TYPE = new Type<>(MyHunterXH.id("select_role"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectRolePacket> CODEC =
            StreamCodec.of((buf, p) -> buf.writeUtf(p.role), buf -> new SelectRolePacket(buf.readUtf()));

    public static void handleServer(SelectRolePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            INenCapability cap = NenCapabilityProvider.get(player);
            if (!cap.isNenUnlocked()) return;
            if (!Professions.canChoose(cap) || cap.getHunterRole() != HunterRole.NONE && PrestigeGear.isBusy(player)) {
                player.displayClientMessage(Component.translatable("notice.myhunterxh.role_taken"), true);
                return;
            }
            HunterRole chosen = HunterRole.byName(payload.role);
            if (chosen == HunterRole.NONE) return;
            Professions.choose(player, cap, chosen);
            NenCapabilityProvider.sync(player);
            player.displayClientMessage(Component.translatable("role.myhunterxh.chosen",
                    Component.translatable(chosen.getTranslationKey())), false);
        });
    }

    @Override
    public Type<SelectRolePacket> type() { return TYPE; }
}
