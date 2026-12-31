package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Onda de Vacío. Cargar: el aire se dobla en aros alrededor del puño, cada vez más prietos. Lanzar: el puño se para en seco y es el aire el que sigue, abriendo un aro a cada paso. Golpear: todo se hunde hacia un
 * punto, hay un instante sin nada, y estalla. Desaparecer: el frío se queda en el suelo y en quien estuviera cerca.
 */
public final class VoidFx extends HatsuFx {

    static final double STOP = 0.09, FLY = 0.20, SINK = 0.17, BLAST = STOP + FLY + SINK, GONE = 1.9, HURTS = 3.0;
    /** El aire no tiene color: es blanco por un lado y oscuro por el otro. */
    private static final int AIR = 0xF4FBFF, SHADE = 0x5B6B7C, COLD = 0xE6F6FF;

    @Override public double ends(Cast c) { return GONE; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - BLAST; return u < 0 ? c.t >= 0 && c.t < STOP ? 0.15 : 0 : 0.7 * Math.max(0, 1 - u / 0.45); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "entity.breeze.inhale", 0.8F, 1.0F), new Cue(When.LOOSE, 0, "entity.player.attack.strong", 1.0F, 0.6F), new Cue(When.LOOSE, STOP, "entity.breeze.shoot", 1.2F, 0.8F), new Cue(When.LOOSE, STOP + FLY, "entity.breeze.inhale", 1.4F, 1.8F),
            new Cue(When.LOOSE, BLAST, "entity.generic.explode", 1.0F, 1.2F), new Cue(When.LOOSE, BLAST, "entity.wind_charge.wind_burst", 1.6F, 0.6F), new Cue(When.LOOSE, BLAST + 0.05, "block.glass.break", 1.0F, 0.7F));

    /** Un aro de aire, de cara a donde va. */
    private static void air(Stage s, double[] mid, double[][] x, double r, double wide, double alpha) {
        if (alpha <= 0 || r <= 0.01) return;
        int many = 24;
        double[] out = norm(sub(mid, s.eye()));
        for (int k = 0; k < many; k++) for (int n = 0; n < 2; n++) {
            double a = k * 6.2832 / many, b = (k + 1) * 6.2832 / many, r0 = r + (n == 0 ? 0 : wide), r1 = r0 + wide * (n == 0 ? 1 : 0.7);
            double[] p = add(scaled(x[0], Math.cos(a)), x[1], Math.sin(a)), q = add(scaled(x[0], Math.cos(b)), x[1], Math.sin(b));
            s.glow(new double[][] {add(mid, p, r1), add(mid, q, r1), add(mid, q, r0), add(mid, p, r0)}, plain(n == 0 ? AIR : SHADE), 0xFFFFFF, alpha * (n == 0 ? 0.85 : 0.45));
        }
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > GONE) return;
        double near = c.mine ? 0.55 : 1;
        double[] fist = c.hand(s, 1), way = c.t < 0 || c.struck == null ? norm(c.aim) : norm(sub(point(c), fist));
        double[][] x = sides(way);
        if (c.t < STOP) { // los aros, apretándose
            double grow = c.t < 0 ? c.charge : 1, tight = c.t < 0 ? 0 : c.t / STOP;
            int many = 2 + (int) (2.99 * grow);
            for (int k = 0; k < many; k++) {
                double v = c.t < 0 ? (c.since * (0.9 + 0.5 * grow) + k / (double) many) % 1 : 1 - tight * 0.3, r = ((0.75 + 0.45 * grow) * (1 - v) + 0.20) * near;
                air(s, add(fist, way, (0.34 * (k - many / 2.0) + 0.35 * (1 - v)) * near), x, r, 0.055 * near * (0.6 + 0.8 * grow), Math.min(1, v * 3) * (0.55 + 0.45 * grow));
            }
            for (int k = 0; k < 10 && c.t < 0; k++) { // lo que se traga
                int key = c.seed + k * 17, turn = (int) (c.since * 2.2 + k * 0.1);
                double v = (c.since * 2.2 + k * 0.1) % 1, a = AuraPainter.rnd(key, turn) * 6.2832, r = (1.5 + grow) * (1 - v) * near;
                double[] d = add(add(scaled(x[0], Math.cos(a)), x[1], Math.sin(a)), way, 0.4), at = add(fist, d, r + 0.2 * near);
                if (at[1] > 0.1) streak(s, at, add(at, d, 0.35 * near), 0.016 * near, AIR, v);
            }
        }
        if (c.t < 0 || c.struck == null) return;
        double[] to = point(c);
        double far = length(sub(to, fist)), u = span(c.t, STOP, STOP + FLY), sink = c.t - STOP - FLY, blast = c.t - BLAST;
        flash(s, c, add(fist, way, 0.5 * near), 0.9 * near, 0, 1, c.t - STOP + 0.02);
        // El aire, a pasos.
        int steps = (int) Math.max(4, far / 1.5);
        for (int k = 1; k < steps && u > 0; k++) {
            double d = far * k / steps, age = c.t - STOP - FLY * k / steps;
            if (age < 0 || age > 0.42 || c.mine && d < 1.5) continue;
            air(s, add(fist, way, d), x, 0.34 + 0.95 * (1 - Math.exp(-age * 8)) * (0.6 + 0.4 * c.charge), 0.11 * (1 - age), 1 - age / 0.42);
        }
        if (u > 0 && u < 1) { double[] head = add(fist, way, far * u); for (int k = 0; k < 3; k++) air(s, add(head, way, -0.18 * k), x, 0.62 - 0.15 * k, 0.11, 1); }
        // Se hunde hacia un punto.
        if (sink >= 0 && blast < 0) {
            double v = sink / SINK;
            for (int k = 0; k < 3; k++) { double w = clamp(v * 1.5 - k * 0.25); if (w > 0 && w < 1) { double[][] f = {s.right(), s.up()}; air(s, to, f, (HURTS + 0.4 - 0.5 * k) * (1 - w * w), 0.15, w * 1.5); } }
            for (int k = 0; k < 20; k++) { double a = k * 2.399, b = Math.asin(1 - 2 * AuraPainter.rnd(c.seed + k, 5)), w = clamp(v * 1.4 - 0.4 * AuraPainter.rnd(c.seed + k, 6)); double[] d = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}, p = add(to, d, 3.2 * (1 - w * w)); if (w > 0 && w < 1 && p[1] > s.floor(p[0], p[2])) streak(s, p, add(p, d, 0.7), 0.035, k % 3 == 0 ? SHADE : AIR, w); }
            hole(s, c, to, 0.30 * v, 0.8 * v);
        }
        if (blast < 0) return;
        double[] foot = {to[0], c.spot == null ? s.floor(to[0], to[2]) : c.spot[1], to[2]};
        flash(s, c, to, 2.1, 0.8, 3, blast);
        double[][] f = {s.right(), s.up()};
        if (blast < 0.4) air(s, to, f, 0.4 + HURTS * (1 - Math.exp(-blast * 9)), 0.16 * (1 - blast / 0.4), 1 - blast / 0.4);
        wave(s, c, foot, HURTS, blast);
        if (c.crater > 0 && c.spot != null) scuff(s, c, blast);
        double left = 1 - span(c.t, GONE - 0.5, GONE);
        ice(s, c.dyed(AuraPainter.mix(c.rgb, 0x9FD8FF, 0.8F)), to[0], to[2], HURTS, (float) span(blast, 0.02, 0.25), (float) left);
        for (int k = 0; k < 22; k++) { // el frío
            int key = c.seed * 5 + k * 13;
            double a = k * 2.399, wait = 0.12 * AuraPainter.rnd(key, 1), age = blast - wait, d = 0.4 + (HURTS - 0.4) * (1 - Math.exp(-age * 5)) * (0.5 + 0.5 * AuraPainter.rnd(key, 2));
            if (age >= 0) puff(s, new double[] {to[0] + Math.cos(a) * d, s.floor(to[0] + Math.cos(a) * d, to[2] + Math.sin(a) * d) + 0.3 + (0.4 + 1.2 * AuraPainter.rnd(key, 3)) * (1 - Math.exp(-age * 4)), to[2] + Math.sin(a) * d}, 0.40 + 0.25 * AuraPainter.rnd(key, 4), COLD, key, (int) (age * 11), 0.35);
        }
    }

    private static double[] point(Cast c) { return c.wall ? c.struck : new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]}; }
}
