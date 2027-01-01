package com.myhunterxh.clinic;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/** Los pulsos que hay: cada uno, un ritmo que se repite. Los cuatro primeros están en el libro. */
public enum Pulse {
    FAST(400, 0),
    SLOW(1200, 0),
    /** Dos y se salta uno. */
    SKIP(2100, 0, 700),
    DOUBLE(1250, 0, 280),
    /** Tres, y descansa: el de Lázaro, y el que les deja un día a quienes cura. */
    HIS(2000, 0, 330, 660),
    /** El de cualquiera que esté bien. */
    CALM(800, 0);

    public static final List<Pulse> BOOK = List.of(FAST, SLOW, SKIP, DOUBLE);
    /** Lo que hay que seguirlo para que valga, en milisegundos, y los golpes que como poco. */
    private static final int ENOUGH = 3000, LEAST = 4;

    /** Lo que dura una vuelta, en milisegundos. */
    public final int cycle;
    private final int[] beats;

    Pulse(int cycle, int... beats) {
        this.cycle = cycle;
        this.beats = beats;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public Component label() { return Clinic.tr("pulse." + id()); }

    /** Los golpes de cada vuelta. */
    public int beats() { return beats.length; }

    /** Cuándo cae ese golpe, contando desde cero, en milisegundos. */
    public long at(int beat) { return (long) cycle * (beat / beats.length) + beats[beat % beats.length]; }

    /** Cuántos hay que seguir: dos vueltas enteras, o las que hagan falta para llegar a tres segundos. */
    public int needs() { return Math.max(LEAST, Math.max(2, Math.ceilDiv(ENOUGH, cycle)) * beats.length); }

    public static Pulse of(int i) { return values()[Math.floorMod(i, values().length)]; }
}
