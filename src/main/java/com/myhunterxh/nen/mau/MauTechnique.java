package com.myhunterxh.nen.mau;

import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/**
 * Una Mau (触): el instinto de un tipo de Nen. Aquí solo va quién es; lo que hace está en {@code nen/mau/kit/}, y quien la lanza, gasta el aura y pone la
 * recarga es {@link com.myhunterxh.network.ActivateMauPacket}.
 *
 * @param gesture con qué movimiento sale
 * @param isAimed va a por alguien: quien aprende de lo que ve se la acaba sabiendo y se quita ({@link com.myhunterxh.foe.Minds})
 */
public record MauTechnique(String id, NenType type, MauRole role, CastFocus gesture, boolean isAimed, Cast cast) {

    /** Qué ha pasado al lanzarla. */
    public enum Result {
        /** No ha salido: ni gasta ni deja recarga. */
        NO,
        /** Ha salido. */
        DONE,
        /** A medias: falta otro toque. Gasta cuando se acabe. */
        HALF
    }

    @FunctionalInterface
    public interface Cast {
        Result cast(ServerPlayer p, INenCapability cap);
    }

    public MutableComponent title() { return Component.translatable("mau.myhunterxh." + id); }
    public MutableComponent text() { return Component.translatable("mau.myhunterxh." + id + ".desc"); }
}
