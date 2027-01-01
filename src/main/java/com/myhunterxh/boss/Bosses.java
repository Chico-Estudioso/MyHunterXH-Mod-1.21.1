package com.myhunterxh.boss;

import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.island.IslandAccess;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro ordenado de los jefes de Greed Island (la progresión de antagonistas canónicos). El
 * orden define la dificultad creciente; las cartas invocan al primer jefe aún no derrotado.
 */
public final class Bosses {

    private Bosses() {}

    private static final Map<String, BossDef> BY_ID = new LinkedHashMap<>();
    private static final List<BossDef> ORDER;
    /** Desde qué estrella contestan las cartas de jefe. */
    private static final HunterRank FIRST = HunterRank.STAR_3;

    static {
        //                       id            tipo                nivel vida golpe   xp  jenny  vida  golpe    xp  jenny
        register(new BossDef("illumi",     ModEntities.ILLUMI,     39, 1.65, 6.5,  200,  300,  3.50,  8.0,  600,  900));
        register(new BossDef("hisoka",     ModEntities.HISOKA,     40, 1.20, 7.0,  300,  450,  2.10,  8.5,  900, 1350));
        register(new BossDef("razor",      ModEntities.RAZOR,      42, 1.40, 8.0,  400,  600,  2.70,  9.0, 1200, 1800));
        register(new BossDef("pouf",       ModEntities.POUF,       44, 1.35, 7.5,  500,  750,  2.10,  8.5, 1500, 2250));
        register(new BossDef("uvogin",     ModEntities.UVOGIN,     46, 0.80, 8.5,  600,  900,  1.30,  9.5, 1800, 2700));
        register(new BossDef("neferpitou", ModEntities.NEFERPITOU, 48, 0.95, 8.0,  800, 1200,  1.35,  9.0, 2400, 3600));
        register(new BossDef("meruem",     ModEntities.MERUEM,     50, 1.10, 8.0, 1200, 2000,  1.45,  9.5, 3600, 6000));
        ORDER = List.copyOf(BY_ID.values());
    }

    private static void register(BossDef def) {
        BY_ID.put(def.id(), def);
    }

    public static BossDef byId(String id) {
        return BY_ID.get(id);
    }

    public static List<BossDef> ordered() {
        return ORDER;
    }

    /** Primer jefe de la progresión que el jugador aún no ha derrotado, o {@code null} si están todos. */
    public static BossDef firstUndefeated(INenCapability cap) {
        for (BossDef def : ORDER) {
            if (!cap.hasDefeatedBoss(def.id())) return def;
        }
        return null;
    }

    /**
     * Lo que le falta a alguien para que le conteste la carta de un jefe, o {@code null} si ya puede. Hay que ser ★3 o haberse ganado la isla: la carta del
     * primero se fabrica con casi nada, y vencerle da la llave. Sin esto, con buen equipo de Minecraft se saltaba medio mod recién aprobado el Examen.
     */
    public static @Nullable Component tooSoon(INenCapability cap) {
        if (cap.getHunterRank().ordinal() >= FIRST.ordinal() || IslandAccess.canEnter(cap)) return null;
        return Component.translatable("card.myhunterxh.too_soon", FIRST.getDisplayName());
    }

    /** True si el jugador ha derrotado a todos los jefes (hito hacia la Pórpora Dimensión). */
    public static boolean allDefeated(INenCapability cap) {
        for (BossDef def : ORDER) {
            if (!cap.hasDefeatedBoss(def.id())) return false;
        }
        return true;
    }
}
