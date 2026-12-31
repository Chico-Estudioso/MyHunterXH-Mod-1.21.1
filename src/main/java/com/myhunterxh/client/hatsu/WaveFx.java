package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Onda de Nen. Lanzar: las dos palmas empujan y el aire se abre en embudo, justo hasta donde llega. Dura: aros que corren hacia fuera sin parar. Golpear: dos veces por segundo sale uno más gordo, que es
 * cuando empuja. Desaparecer: deja de salir aire y los últimos aros se van solos.
 */
public final class WaveFx extends HatsuFx {

    /** Lo que se abre a cada lado y lo que tarda un aro en llegar al final. */
    static final double OPEN = Math.toRadians(28), RUN = 0.42, FADE = 0.45;

    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts + 0.1; }
    @Override public double hands() { return 0.2; }
    @Override public double shock(Cast c) { return c.again >= 0 && c.t < c.lasts ? 0.16 * Math.max(0, 1 - c.again / 0.2) : 0; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.breeze.shoot", 1.0F, 0.7F), new Cue(When.LOOSE, 0.05, "item.elytra.flying", 0.25F, 1.6F), new Cue(When.AGAIN, 0, "entity.breeze.idle_air", 1.0F, 0.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > c.lasts ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.20), c.focus(-1, 0.20)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] way = norm(c.aim), from = c.mine ? add(s.eye(), s.up(), -0.45) : lerp(c.hand(s, 1), c.hand(s, -1), 0.5);
        double[][] xy = sides(way);
        double reach = c.reach, slope = Math.tan(OPEN);
        // Los aros que corren: uno cada poco, y el del empujón, más gordo.
        double step = 0.125;
        for (int k = 0; k <= (int) (c.t / step); k++) {
            double born = k * step, age = c.t - born;
            if (age > RUN || born > c.lasts) continue;
            ring(s, c, from, way, xy, reach, slope, age, k % 4 == 0);
        }
        if (c.t < c.lasts + 0.05) { // la boca, en las palmas
            if (!c.mine) swirl(s, c, add(from, way, 0.35), scaled(xy[0], 0.62), scaled(xy[1], 0.62), 0.35, 0.8);
            if (!c.mine) flash(s, c, from, 0.55, 0.3, 3, c.again);
        }
        // Rayas de aire por todo el embudo, y lo que levanta del suelo.
        double going = 1 - span(c.t, c.lasts, c.lasts + 0.3);
        for (int k = 0; k < 34; k++) {
            double u = (c.t * 2.6 + k * 0.618) % 1, a = k * 2.399, r = 0.15 + 0.8 * Math.sqrt(AuraPainter.rnd(k, 3)), d = 0.5 + u * (reach - 0.5);
            if (going <= k / 34.0 || d > c.t / RUN * reach || c.mine && d < 1.6) continue;
            double[] n = add(scaled(xy[0], Math.cos(a) * r), xy[1], Math.sin(a) * r), p = add(add(from, way, d), n, d * slope), q = add(add(from, way, d + 0.9), n, (d + 0.9) * slope);
            streak(s, p, q, 0.035 + 0.02 * u, k % 3 == 0 ? 0xFFFFFF : k % 3 == 1 ? c.pale() : c.vivid(), 0.8 * Math.sin(Math.PI * u));
        }
        for (int k = 0; k < 16; k++) {
            double u = (c.t * 1.5 + k * 0.618) % 1, side = (AuraPainter.rnd(k, 5) - 0.5) * 1.7, d = 1.5 + u * (reach - 1.5);
            if (going <= k / 16.0 || d > c.t / RUN * reach) continue;
            double[] p = add(add(from, way, d), xy[0], side * d * slope);
            double low = s.floor(p[0], p[2]);
            if (p[1] - low > 0.6 + d * slope || low > p[1] + 1) continue;
            puff(s, new double[] {p[0], low + 0.25 + 0.3 * u, p[2]}, 0.30 + 0.25 * u, 0xA8977F, k, (int) (u * FxPainter.PUFF_LIFE));
            if (k % 4 == 0) s.bit(new double[] {p[0], low + 0.15 + 0.7 * Math.sin(Math.PI * u), p[2]}, new double[] {u * 9, k, u * 7}, 0.13, k % 8 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
    }

    private static void ring(Stage s, Cast c, double[] from, double[] way, double[][] xy, double reach, double slope, double age, boolean big) {
        double u = age / RUN, d = 0.4 + (reach - 0.4) * u;
        if (c.mine && d < 1.4) return;
        double r = d * slope;
        double alpha = (big ? 1 : 0.55) * (1 - span(u, 0.7, 1));
        wave(s, c, add(from, way, d), scaled(xy[0], r / 0.92), scaled(xy[1], r / 0.92), 0.12 + 0.30 * u, alpha);
        if (big) wave(s, c, add(from, way, d - 0.35), scaled(xy[0], r / 0.92 * 0.82), scaled(xy[1], r / 0.92 * 0.82), 0.14 + 0.30 * u, alpha * 0.7);
    }
}
