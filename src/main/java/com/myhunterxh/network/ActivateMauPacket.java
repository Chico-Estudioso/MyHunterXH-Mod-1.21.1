package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.fusion.Fusions;
import com.myhunterxh.fusion.Stillness;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.hatsu.trick.Vessel;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauMarks;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.nen.mau.kit.LooseEye;
import com.myhunterxh.nen.system.NenCombat;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.story.Tutorial;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/**
 * Cliente → servidor: lanza una Mau (触), con la novena ranura de la barra o con el gesto (agachado y clic derecho, con las manos vacías). Aquí se mira si
 * se puede, y se gasta el aura y se pone la recarga, que es una para todas.
 *
 * @param gesture ha salido con el gesto, que se puede apagar ({@link QuickUse}); la tecla no
 */
public record ActivateMauPacket(String mau, boolean gesture) implements CustomPacketPayload {

    public static final Type<ActivateMauPacket> TYPE = new Type<>(MyHunterXH.id("activate_mau"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ActivateMauPacket> CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeUtf(p.mau);
                        buf.writeBoolean(p.gesture);
                    },
                    buf -> new ActivateMauPacket(buf.readUtf(), buf.readBoolean()));

    /** La recarga de las Maus, en el mapa de las de los Hatsus (que ya baja cada tick). */
    public static final String MAU_COOLDOWN_KEY = "mau";

    public static void handleServer(ActivateMauPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) fire(player, MauRegistry.byId(payload.mau), payload.gesture);
        });
    }

    /** Lanza esa Mau, si la tiene y puede. */
    public static MauTechnique.Result fire(ServerPlayer player, @Nullable MauTechnique mau, boolean gesture) {
        INenCapability cap = NenCapabilityProvider.get(player);
        if (LooseEye.isOut(player)) { // con el ojo fuera, cualquiera de las dos lo trae de vuelta
            LooseEye.back(player);
            return MauTechnique.Result.HALF;
        }
        if (!cap.isNenUnlocked() || gesture && QuickUse.MAU.isOff(cap) || isBusy(player)) return MauTechnique.Result.NO;
        if (cap.getNenType() == NenType.UNKNOWN) return says(player, Component.translatable("mau.myhunterxh.no_type"));
        if (mau == null || !MauUnlocks.has(cap, mau) || cap.getHatsuCooldown(MAU_COOLDOWN_KEY) > 0) return MauTechnique.Result.NO;
        if (NenCombat.isLockedOut(cap)) return says(player, Component.translatable("nen.myhunterxh.fail.collapse", (cap.getCollapseLockout() + 19) / 20));
        if (cap.getCurrentAura() < mau.role().aura()) return says(player, Component.translatable("mau.myhunterxh.no_aura"));

        // Lanzar con el aura apagada o en Zetsu la enciende, como un Hatsu.
        Stances.wake(player, cap);
        // Hay que avisar antes de que salga: quien aprende de lo que ve se puede quitar.
        if (mau.isAimed()) Minds.launching(player, mau.id(), false);
        MauTechnique.Result[] out = {MauTechnique.Result.NO};
        // Así su daño es el de un Hatsu: no gasta el Ko, pesa entero y quien aprende se puede quitar.
        HatsuTechnique.asHatsu(mau.id(), () -> out[0] = mau.cast().cast(player, cap));
        if (out[0] == MauTechnique.Result.NO) {
            if (mau.isAimed()) Minds.fizzled(player, mau.id());
            NenCapabilityProvider.sync(player);
            return out[0];
        }
        CastAnim.release(player, mau.gesture());
        if (out[0] == MauTechnique.Result.DONE) {
            cap.consumeAura(mau.role().aura(), false);
            cap.setHatsuCooldown(MAU_COOLDOWN_KEY, mau.role().rest());
            cap.incrementAbilityUsage("mau");
            Tutorial.once(player, "mau", Loadout.mauKey(cap, "tutorial.myhunterxh.mau"));
        }
        NenCapabilityProvider.sync(player);
        return out[0];
    }

    /** No está para eso: en un choque, parado en el tiempo, con otro cuerpo, encerrado o sin poder moverse. */
    private static boolean isBusy(ServerPlayer p) {
        return !p.isAlive() || p.isSpectator() || p.isSleeping() || Clashes.holds(p) || Stillness.holds(p) || Forms.isBusy(p) || Fusions.of(p) != null || Vessel.isInside(p)
                || MauMarks.has(p, MauMarks.Mark.BELL);
    }

    private static MauTechnique.Result says(ServerPlayer player, Component why) {
        player.displayClientMessage(why, true);
        return MauTechnique.Result.NO;
    }

    @Override
    public Type<ActivateMauPacket> type() {
        return TYPE;
    }
}
