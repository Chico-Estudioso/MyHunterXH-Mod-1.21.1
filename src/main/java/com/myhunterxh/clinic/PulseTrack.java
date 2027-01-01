package com.myhunterxh.clinic;

/**
 * Seguir un pulso con el dedo. Cada golpe se da cuando suena; uno de más o uno que se escapa, y se empieza a contar otra vez. Quien falla varias veces tiene algo más
 * de margen, y con escucharlo un rato también vale: no hay forma de quedarse ahí. Sin clases de Minecraft y en milisegundos.
 */
public final class PulseTrack {

    /** Lo que tarda en sonar el primero. */
    public static final int WAIT = 700;
    /** Lo que puede ir antes o después, lo que crece con cada fallo y hasta dónde. */
    private static final int LOOSE = 130, MORE = 12, MOST = 190;
    /** Con escucharlo esto, ya se sabe cuál es. */
    public static final int LISTEN = 10_000;

    public final Pulse pulse;
    private final long start;
    /** Los que ya han sonado, y el primero del que aún no se sabe si se ha dado. */
    private int sounded, open;
    private boolean hit;
    private int streak, missed;
    private boolean followed;

    public PulseTrack(Pulse pulse, long now) {
        this.pulse = pulse;
        start = now + WAIT;
    }

    public int streak() { return streak; }
    public int missed() { return missed; }
    public boolean isFollowed() { return followed; }
    public boolean isHeard(long now) { return now - start >= LISTEN; }
    /** ¿Ya se puede decir cuál es? */
    public boolean isKnown(long now) { return followed || isHeard(now); }
    /** Cuándo suena ese. */
    public long at(int beat) { return start + pulse.at(beat); }
    public int sounded() { return sounded; }

    private int loose() { return Math.min(MOST, LOOSE + missed * MORE); }

    /** Pasa el tiempo. Cuántos han sonado desde la última vez. */
    public int update(long now) {
        int fresh = 0;
        for (; at(sounded) <= now; sounded++) fresh++;
        for (; at(open) + loose() < now; open++) {
            if (!hit) lose();
            hit = false;
        }
        return fresh;
    }

    /** Un toque. True si cae en un golpe. */
    public boolean tap(long now) {
        update(now);
        for (int beat = open; beat <= open + 1; beat++) {
            if (Math.abs(now - at(beat)) > loose() || beat == open && hit) continue;
            if (beat > open && !hit) lose();
            open = beat;
            hit = true;
            if (++streak >= pulse.needs()) followed = true;
            return true;
        }
        lose();
        return false;
    }

    private void lose() {
        if (streak > 0) missed++;
        streak = 0;
    }
}
