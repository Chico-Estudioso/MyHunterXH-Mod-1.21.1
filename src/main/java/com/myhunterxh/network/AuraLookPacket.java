package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Innate;
import com.myhunterxh.nen.system.AuraLook;
import com.myhunterxh.prestige.Keepsake;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor -> quien lo tiene a la vista: lo que se ve del Nen de otro jugador o de un enemigo. Nada más: lo suyo no le importa a nadie.
 *
 * @param nenType su tipo, que es el color. El de un enemigo no se cuenta aquí: sale blanca, y el suyo llega con {@link AuraTypePacket} a quien lo mira con Gyo
 * @param power lo grande que es su aura, de 0 a 10
 * @param fill  la que le queda: con {@link AuraLook#PLENTY} no se nota, y hacia 0 encoge y parpadea
 */
public record AuraLookPacket(int entityId, boolean on, String nenType, String technique, String tint, String title,
                             String rest, String trail, boolean litEyes, int power, int fill) implements CustomPacketPayload {

    public static final Type<AuraLookPacket> TYPE = new Type<>(MyHunterXH.id("aura_look"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AuraLookPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeBoolean(p.on);
                buf.writeUtf(p.nenType);
                buf.writeUtf(p.technique);
                buf.writeUtf(p.tint);
                buf.writeUtf(p.title);
                buf.writeUtf(p.rest);
                buf.writeUtf(p.trail);
                buf.writeBoolean(p.litEyes);
                buf.writeVarInt(p.power);
                buf.writeVarInt(p.fill);
            },
            buf -> new AuraLookPacket(buf.readVarInt(), buf.readBoolean(), buf.readUtf(32), buf.readUtf(32), buf.readUtf(64), buf.readUtf(64),
                    buf.readUtf(32), buf.readUtf(32), buf.readBoolean(), buf.readVarInt(), buf.readVarInt()));

    public static AuraLookPacket of(LivingEntity p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        boolean secret = p instanceof Mob;
        return new AuraLookPacket(p.getId(), cap.isNenUnlocked() && cap.isNenActivated() && !(secret && p.isInvisible()), (secret ? NenType.UNKNOWN : cap.getNenType()).getSerialName(),
                AuraLook.stance(p, cap).getSerialName(), secret ? "" : cap.nameless().tint(), cap.nameless().title(),
                worn(cap, Keepsake.Slot.REST), worn(cap, Keepsake.Slot.TRAIL), cap.getHatsuCooldown(Innate.EYES) > 0,
                AuraLook.power(cap.getHunterLevel()), AuraLook.fill(p, cap));
    }

    private static String worn(INenCapability cap, Keepsake.Slot slot) {
        Keepsake k = cap.prestige().worn(slot);
        return k == null || !k.isOwned(cap) ? "" : k.id;
    }

    public static void handleClient(AuraLookPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientNenData.applyLook(payload));
    }

    @Override
    public Type<AuraLookPacket> type() { return TYPE; }
}
