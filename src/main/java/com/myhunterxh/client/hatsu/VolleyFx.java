package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Ráfaga de Nen. Cargar: las estrellas salen de la punta del dedo de una en una y le dan vueltas al brazo; cuantas más, más cargada va. Lanzar: se abren en abanico. Vuelan: cada una por su lado,
 * hasta que ven a alguien y tuercen. Golpear: se clavan una detrás de otra, cada una con su chispa de cuatro puntas.
 */
public final class VolleyFx extends HatsuFx {

    static final String MODEL = "nen_volley";
    static final double LEAVE = 0.04, FADE = 0.42;

    static int many(Cast c) { return 3 + Math.round(c.charge * 3); }

    /** Cuándo llega cada una. En el ensayo, las de fuera dan más vuelta. */
    private static double hit(Cast c, int k) {
        if (c.down.length > k) return c.down[k] < 0 ? 1e9 : c.down[k];
        return LEAVE + (c.struck == null ? 1.4 : length(c.struck) / 24) + 0.045 * k;
    }

    @Override public double ends(Cast c) {
        double last = 0;
        for (int k = 0; k < many(c); k++) last = Math.max(last, hit(c, k));
        return Math.min(last, 4) + FADE;
    }
    @Override public double hands() { return 0.4; }
    @Override public int swarm() { return 6; }
    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "block.amethyst_block.chime", 0.6F, 1.0F), new Cue(When.CHARGE, 0.34, "block.amethyst_block.chime", 0.6F, 1.25F), new Cue(When.CHARGE, 0.67, "block.amethyst_block.chime", 0.6F, 1.5F),
            new Cue(When.CHARGE, 1, "block.amethyst_block.chime", 0.8F, 1.8F), new Cue(When.LOOSE, 0, "entity.firework_rocket.launch", 0.8F, 1.5F), new Cue(When.LOOSE, 0.05, "entity.breeze.shoot", 0.6F, 1.6F),
            new Cue(When.HIT, 0, "entity.firework_rocket.blast", 0.7F, 1.6F));

    @Override public Look aura(Cast c) { return c.t > 0.25 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.12 + 0.10 * c.charge)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1), aim = norm(c.aim), x = sides(aim)[0], y = sides(aim)[1];
        double near = c.mine ? 0.34 : 1, size = 0.62 + 0.14 * c.charge;
        int many = many(c), tint = AuraPainter.mix(0xF0E8E4, c.rgb, 0.26F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F);
        if (c.t < LEAVE) { // le dan vueltas al brazo, por delante de la mano
            for (int k = 0; k < many; k++) {
                double in = snap(span(c.t < 0 ? c.since * 3.2 : 9, 0.4 * k, 0.4 * k + 0.5));
                if (in <= 0) continue;
                double a = c.since * 7 + k * 6.2832 / many, r = 0.46 * near * (0.4 + 0.6 * in), e = a - 0.5;
                double[] at = add(add(add(hand, x, Math.cos(a) * r), y, Math.sin(a) * r), aim, 0.24 * near), back = add(add(add(hand, x, Math.cos(e) * r), y, Math.sin(e) * r), aim, 0.24 * near);
                star(s, at, sub(at, back), size * 0.62 * near * in, c.since * 9 + k, tint, shine);
                streak(s, at, back, 0.045 * near, c.vivid(), 0.8);
            }
            s.sprite(add(hand, aim, 0.05), 0.16 * near, 0.16 * near, DomeFx.core(c), 0xFFFFFF, 0.9);
            return;
        }
        if (!c.mine) flash(s, c, add(hand, aim, 0.3), 0.7, 0.3, 3, c.t - LEAVE);
        for (int k = 0; k < many; k++) {
            if (c.swarm.length > 0 && k >= c.swarm.length) break; // de verdad han salido menos
            double hit = hit(c, k), after = c.t - hit;
            if (after > FADE) continue;
            double[] at = where(c, hand, x, y, k, Math.min(c.t, hit)), back = c.swarm.length > 0 ? behind(c, k) : where(c, hand, x, y, k, Math.min(c.t, hit) - 0.012), way = sub(at, back);
            if (length(way) < 1e-4) way = aim;
            double left = 1 - span(after, 0.10, FADE);
            star(s, at, way, size * (0.4 + 0.6 * left), c.t < hit ? c.t * 22 + k : hit * 22 + k, tint, shine);
            if (after < 0.12 && c.swarm.length == 0) // la cola, por donde ha venido de verdad
                for (int n = 0; n < 7; n++) {
                    double a = Math.min(c.t, hit) - 0.022 * n, b = a - 0.022;
                    if (b < LEAVE) break;
                    streak(s, where(c, hand, x, y, k, a), where(c, hand, x, y, k, b), 0.13 * (1 - n / 7.0), n < 2 ? c.pale() : c.vivid(), 0.9 * (1 - n / 8.0) * (1 - span(after, 0, 0.12)));
                }
            else if (after < 0.12) {
                double[][] been = c.swarm[k];
                for (int n = 0; n + 1 < been.length && n < 4; n++) if (!c.mine || c.t > 0.15) streak(s, been[n], been[n + 1], 0.13 * (1 - n / 4.0), n < 1 ? c.pale() : c.vivid(), 0.9 * (1 - n / 5.0) * (1 - span(after, 0, 0.12)));
            }
            if (after < 0) continue;
            flash(s, c, at, 0.55 + 0.1 * (k % 3), 0.4, 11 + k, after);
            for (int n = 0; n < 4; n++) { // la chispa de cuatro puntas
                double a = n * 1.5708 + 0.4 * k, u = span(after, 0, 0.18);
                double[] d = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a));
                if (u < 1) streak(s, add(at, d, 0.25 + 0.9 * u), add(at, d, 0.25 + 0.9 * u + 0.8 * (1 - u)), 0.06 * (1 - u) + 0.01, c.pale(), 1 - u);
            }
            if (left < 1) flecks(s, c, at, 3, 60 + k * 9, (float) left, 1);
        }
    }

    /** De verdad, por dónde acaba de pasar. */
    private static double[] behind(Cast c, int k) { return c.swarm[k][Math.min(1, c.swarm[k].length - 1)]; }

    private static void star(Stage s, double[] at, double[] way, double size, double roll, int tint, int shine) {
        double[] m = mul(facing(at, way, roll), scale(PX * size));
        s.bone(MODEL, "star", m, tint, shine, 0.6);
        s.bone(MODEL, "core", m, 0xFFFFFF, shine, 1);
    }

    /** Dónde está cada una en ese momento: se abren y luego tuercen hacia el pecho de quien lo recibe. */
    private static double[] where(Cast c, double[] hand, double[] x, double[] y, int k, double t) {
        if (c.swarm.length > k) return c.swarm[k][0];
        double a = k * 6.2832 / many(c) + 0.6, u = span(t, LEAVE, hit(c, k));
        double[] out = add(scaled(x, Math.cos(a)), y, 0.75 * Math.sin(a) + 0.35), goal = c.struck == null ? add(add(hand, norm(c.aim), 34), out, 5) : add(add(add(new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]}, x, 0.16 * Math.cos(a)), y, 0.30 * Math.sin(a)), norm(c.aim), -0.35);
        double whole = length(sub(goal, hand));
        return bend(hand, add(add(hand, norm(c.aim), whole * 0.35), out, 1.9), add(add(hand, norm(c.aim), whole * 0.72), out, 1.5), goal, u);
    }
}
