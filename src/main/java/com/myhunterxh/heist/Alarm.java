package com.myhunterxh.heist;

import com.myhunterxh.common.config.NenConfig;

/**
 * La alarma de un golpe, de 0 a {@link #FULL}: sube mientras alguien te ve y baja cuando te pierde. Vale igual para los sitios del mundo que para los de la
 * trama. Quién ve a quién no lo sabe: se lo dicen.
 */
public final class Alarm {

    public static final int FULL = 100;
    /** Lo que tarda en empezar a bajar, y lo que hay que estar sin que te vean para que se olviden de ti, en ticks. */
    private static final int LINGERS = 20, FORGETS = 60;

    /** Lo que acaba de pasar. */
    public enum Turn { NONE,
        /** Magna se ha puesto a cantar. */
        SINGS,
        /** Ha llegado arriba. */
        FULL,
        /** Con el nombre: ya no se acuerdan de por qué gritaban. */
        FORGOTTEN }

    private double level;
    private int unseen;
    private boolean sung, seen, shouting;

    public double level() { return level; }
    public boolean isSeen() { return seen; }
    public boolean hasSung() { return sung; }
    /** ¿Están gritando? Solo con el nombre: sin él, lo que empieza es la huida. */
    public boolean isShouting() { return shouting; }

    /** Un ruido. */
    public void add(double much) { level = Math.min(FULL, level + much); }

    public void clear() {
        level = unseen = 0;
        sung = seen = shouting = false;
    }

    void sung(boolean already) { sung = already; }

    /**
     * Pasa un rato.
     *
     * @param near   a cuántos bloques está quien lo ve, o negativo si no lo ve nadie
     * @param sings  si viene Magna
     * @param nobody si lleva el nombre: sube el doble, pero en cuanto lo pierden se olvidan
     */
    public Turn tick(int ticks, double near, boolean sings, boolean nobody) {
        NenConfig c = NenConfig.COMMON;
        double part = ticks / 20.0;
        seen = near >= 0;
        if (seen) {
            unseen = 0;
            level += c.heistRise.get() * part * (near < c.heistClose.get() ? 2 : 1) * (nobody ? 2 : 1);
        } else if ((unseen += ticks) > LINGERS && !shouting) level = Math.max(0, level - c.heistFall.get() * part);
        if (shouting) {
            if (unseen < FORGETS) return Turn.NONE;
            shouting = false;
            level = 0;
            return Turn.FORGOTTEN;
        }
        if (sings && !sung && level >= FULL / 2.0) {
            sung = true;
            level = Math.max(0, FULL / 2.0 - c.heistSongDrop.get());
            return Turn.SINGS;
        }
        if (level < FULL) return Turn.NONE;
        level = FULL;
        shouting = nobody;
        return Turn.FULL;
    }
}
