package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.exam.PersonalityTest;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Cliente -> servidor: resultado de la creación de personaje. Lleva las respuestas del test
 * de personalidad (un índice por pregunta), la raza y, si es humana, el linaje. El servidor guarda la
 * inclinación calculada (orientativa, NO asigna Nen) y aplica lo que dé cada cosa.
 */
public record SubmitCharacterPacket(List<Integer> answers, String race, String clan) implements CustomPacketPayload {

    public static final Type<SubmitCharacterPacket> TYPE =
            new Type<>(MyHunterXH.id("submit_character"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SubmitCharacterPacket> CODEC =
            StreamCodec.of(SubmitCharacterPacket::encode, SubmitCharacterPacket::decode);

    private static void encode(RegistryFriendlyByteBuf buf, SubmitCharacterPacket p) {
        buf.writeVarInt(p.answers.size());
        for (int a : p.answers) buf.writeVarInt(a);
        buf.writeUtf(p.race);
        buf.writeUtf(p.clan);
    }

    private static SubmitCharacterPacket decode(RegistryFriendlyByteBuf buf) {
        int n = buf.readVarInt();
        List<Integer> answers = new ArrayList<>(n);
        for (int i = 0; i < n; i++) answers.add(buf.readVarInt());
        return new SubmitCharacterPacket(answers, buf.readUtf(48), buf.readUtf(48));
    }

    public static void handleServer(SubmitCharacterPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            INenCapability cap = NenCapabilityProvider.get(player);
            if (cap.isCharacterCreated()) return; // solo una vez

            int[] idx = new int[payload.answers.size()];
            for (int i = 0; i < idx.length; i++) idx[i] = payload.answers.get(i);
            cap.setPersonalityLeaning(PersonalityTest.leaning(idx));

            Races.become(player, Race.byId(payload.race), HunterClan.byName(payload.clan));

            cap.setCharacterCreated(true);
            NenCapabilityProvider.sync(player);
            boolean human = cap.race().is(Race.HUMANA);
            player.displayClientMessage(human ? Component.translatable("character.myhunterxh.created", Component.translatable(cap.getHunterClan().getTranslationKey()))
                    : Component.translatable("character.myhunterxh.created.race", cap.race().race().label()), false);
        });
    }

    @Override
    public Type<SubmitCharacterPacket> type() { return TYPE; }
}
