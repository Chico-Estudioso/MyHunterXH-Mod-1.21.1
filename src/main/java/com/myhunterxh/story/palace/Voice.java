package com.myhunterxh.story.palace;

import com.myhunterxh.story.Speech;
import com.myhunterxh.story.palace.PalaceStory.Host;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * La voz del Palacio. No se ve a nadie: sale por el chat, firmada con interrogaciones, cada vez que alguien entra en la sala. Es la de quien lo controla todo, y el
 * juego no dice quién es hasta el final ({@code docs/GUION-HISTORIA.md}, arco 4).
 */
final class Voice {

    /** Ticks fuera de la sala para que volver a entrar cuente como otra visita. */
    private static final int AWAY = 600;
    /** Cuántas cosas distintas dice al entrar, según quién espere. */
    private static final Map<Host, Integer> LINES = Map.of(Host.FLOWER, 2, Host.PILLAR, 2, Host.FIRST, 2, Host.NOBODY, 3);

    /** En qué tick estaba cada uno dentro por última vez. */
    private static final Map<UUID, Integer> INSIDE = new HashMap<>();

    private Voice() {}

    static Component line(String key, Object... args) { return Component.translatable("palace.myhunterxh." + key, args); }

    static void say(ServerPlayer p, String key) { Speech.tell(p, line(key)); }

    /** Está en la sala. True si acaba de entrar. */
    static boolean enters(ServerPlayer p) {
        int now = p.server.getTickCount();
        Integer last = INSIDE.put(p.getUUID(), now);
        return last == null || now < last || now - last > AWAY;
    }

    /** Lo que le dice al entrar, si no tenía nada más importante que contarle. */
    static void greet(ServerPlayer p, Host who) { say(p, "enter." + who.name().toLowerCase(java.util.Locale.ROOT) + "." + (1 + p.getRandom().nextInt(LINES.get(who)))); }

    static void forget(ServerPlayer p) { INSIDE.remove(p.getUUID()); }

    static void forgetAll() { INSIDE.clear(); }
}
