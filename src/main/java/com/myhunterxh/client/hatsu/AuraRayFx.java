package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Rayo (Mau del Emisor). Lanzar: tres guiones se juntan entre las dos manos y sale la fila entera de un tirón. Dura: los guiones corren hacia delante a empujones, uno por cada golpe, y donde dan se amontonan: se
 * aplastan, se cruzan unos con otros y van cayendo. Desaparecer: se corta por detrás, y lo que queda de fila acaba de llegar.
 * Cada aviso dice dónde está dando ({@link Cast#struck}). A quien lo lanza, si no le da a nadie, le acaba donde mira.
 */
public final class AuraRayFx extends HatsuFx {

    /** Lo que va de golpe a golpe, lo que corre en cada uno, lo que hay de guión a guión, y lo que tarda en irse. */
    private static final double BEAT = 0.25, STEP = 4.2, GAP = 0.70, FADE = 0.40, FAST = 150;

    @Override public boolean follows() { return true; }
    @Override public boolean faces() { return true; }
    @Override public boolean bites() { return true; }
    @Override public boolean owns() { return true; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts; }
    @Override public double holds() { return 0.16; }
    @Override public double hands() { return 2.0; }
    @Override public double shock(Cast c) { return c.t < 0 || c.t > c.lasts ? 0 : 0.05 * push(c.t); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.beacon.activate", 0.7F, 1.9F), new Cue(When.LOOSE, 0, "entity.blaze.shoot", 0.5F, 1.8F), new Cue(When.AGAIN, 0, "entity.blaze.hurt", 0.25F, 1.9F));

    /** Lo fuerte que va el empujón ahora: de 1, recién dado, a 0. */
    private static double push(double t) { double u = t / BEAT - Math.floor(t / BEAT); return (1 - u) * (1 - u); }

    /** Lo que han corrido. */
    private static double run(double t) { double u = t / BEAT - Math.floor(t / BEAT); return STEP * (Math.floor(t / BEAT) + 1 - (1 - u) * (1 - u) * (1 - u)); }

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.t > c.lasts ? new AuraPainter.Focus[0] : new AuraPainter.Focus[] {c.focus(1, 0.14 + 0.06 * push(c.t)), c.focus(-1, 0.14 + 0.06 * push(c.t))}); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.body == null) return;
        double[] hand = lerp(c.hand(s, 1), c.hand(s, -1), 0.5);
        double[] goal = c.target != null && c.wide > 0 ? add(c.target, new double[] {0, c.tall, 0}, 1) : c.mine ? s.stop(s.eye(), add(s.eye(), s.ahead(), c.reach)) : c.struck != null ? c.struck : s.stop(hand, add(hand, norm(c.aim), c.reach));
        double[] way = norm(sub(goal, hand));
        if (c.target != null && c.wide > 0) goal = add(goal, way, -c.wide * 0.9);
        hand = add(hand, way, c.mine ? 0.10 : 0.28);
        double far = length(sub(goal, hand)), cut = Math.max(0, c.t - c.lasts) * 70, front = (c.t - 0.03) * FAST, kick = push(c.t), flow = run(Math.min(c.t, c.lasts) + Math.max(0, c.t - c.lasts) * 2) % GAP;
        muzzle(s, c, hand, way, kick);
        if (front <= 0) return;
        for (double d = flow; d < Math.min(far, front); d += GAP) {
            if (d < cut) continue;
            double near = clamp(d / (c.mine ? 2.2 : 0.7)), longs = (0.34 + 0.22 * kick) * (0.45 + 0.55 * near), wide = (0.10 + 0.03 * kick) * (0.35 + 0.65 * near);
            dash(s, c, d, hand, way, Math.min(longs, 2 * (far - d) + 0.1), wide, kick);
        }
        if (front > far) heap(s, c, goal, way);
    }

    private static void dash(Stage s, Cast c, double d, double[] hand, double[] way, double longs, double wide, double kick) { Gleam.dash(s, c, add(hand, way, d), way, longs, wide, 0.7 + 0.3 * kick); }

    /** Tres guiones que dan vueltas a la salida y se cierran con cada empujón. */
    private static void muzzle(Stage s, Cast c, double[] at, double[] way, double kick) {
        double grow = snap(span(c.t, 0, 0.06)) * (1 - span(c.t, c.lasts, c.lasts + 0.12)), r = (c.mine ? 0.07 : 0.17) * (1.25 - 0.45 * kick) + 0.5 * (1 - span(c.t, 0, 0.05));
        if (grow <= 0.02) return;
        double[][] xy = sides(way);
        for (int k = 0; k < 3; k++) {
            double a = 2.0944 * k + c.t * 7;
            double[] out = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a));
            Gleam.dash(s, c, add(at, out, r), add(way, out, -0.75), (c.mine ? 0.11 : 0.20) * grow, (c.mine ? 0.022 : 0.055) * grow, 0.7 + 0.3 * kick);
        }
    }

    /** Donde da: cada empujón deja tres, que llegan de frente, se aplastan, se quedan cruzados y caen. */
    private static void heap(Stage s, Cast c, double[] goal, double[] way) {
        double[][] xy = sides(way);
        int last = (int) Math.floor(Math.min(c.t, c.lasts) / BEAT);
        for (int n = Math.max(0, last - 3); n <= last; n++) {
            double ago = c.t - n * BEAT - 0.02;
            if (ago < 0) continue;
            for (int k = 0; k < 3; k++) {
                int own = c.seed + n * 13 + k * 5;
                double a = 2.0944 * k + n * 1.1 + AuraPainter.rnd(own, 1), live = 0.55 + 0.25 * AuraPainter.rnd(own, 2);
                if (ago > live) continue;
                double in = span(ago, 0, 0.06), slip = Math.max(0, ago - 0.30), left = 1 - smooth(span(ago, live - 0.2, live));
                double[] out = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), at = add(add(goal, way, -0.10 - 0.10 * k * in), out, 0.06 + 0.17 * snap(in));
                at[1] -= 3.2 * slip * slip;
                Gleam.dash(s, c, at, add(way, out, -1.5 * in), (0.42 - 0.18 * in) * left, 0.095 * left, 1 - 0.4 * span(ago, 0.05, 0.4));
            }
            flash(s, c, add(goal, way, -0.12), 0.34, 0.1, n * 3, ago);
            Gleam.bits(s, c, goal, scaled(way, -0.6), 3, 2.0, 0.9, n, ago);
        }
    }
}
