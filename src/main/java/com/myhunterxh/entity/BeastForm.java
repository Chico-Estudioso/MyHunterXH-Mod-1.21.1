package com.myhunterxh.entity;

import com.myhunterxh.fusion.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Cómo se mueve cada bestia de Nen que ya tiene cuerpo propio. Los pasos salen de su animación en {@code art_templates/modelos}: con ellos la
 * pata no patina, vaya a la velocidad que vaya.
 *
 * @param walk bloques que avanza por tick al paso, a velocidad normal de la animación
 * @param run  y al galope
 */
public record BeastForm(double walk, double run) {

    private static final Map<Pair, BeastForm> ALL = Map.of(
            Pair.PEGASO, new BeastForm(0.0554, 0.316),
            Pair.GRIFO, new BeastForm(0.0504, 0.295),
            Pair.DRAGON, new BeastForm(0.0468, 0.265), // pesado: va más despacio que las demás
            Pair.CERBERO, new BeastForm(0.0651, 0.396), // y este, el que más corre
            Pair.KUKULKAN, new BeastForm(0.067, 0.33), // no pisa: es lo que avanza la ola por su cuerpo
            Pair.HIDRA, new BeastForm(0.0444, 0.244), // la más lenta: patas cortas
            Pair.KRAKEN, new BeastForm(0.0504, 0.2486), // seis brazos: al paso, por turnos; corriendo, de tres en tres
            Pair.FENIX, new BeastForm(0.06, 0.34), // no pisa: es el aire que coge en cada aleteo
            Pair.BLOOP, new BeastForm(0.042, 0.183));

    /** La de esa pareja, o null si todavía no tiene modelo. */
    @Nullable
    public static BeastForm of(@Nullable Pair pair) { return pair == null ? null : ALL.get(pair); }

    /** A partir de qué velocidad deja de andar y corre. */
    boolean isRun(double pace, boolean was) { return pace > walk + (run - walk) * (was ? 0.2 : 0.35); }
}
